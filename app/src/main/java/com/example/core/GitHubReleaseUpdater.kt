package com.example.core

import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.example.AppConfig
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

data class GitHubReleaseInfo(
    val tagName: String,
    val buildNumber: Int,
    val title: String,
    val rawNotes: String,
    val cleanNotes: String,
    val isForceUpdate: Boolean,
    val apkAssetName: String,
    val apkDownloadUrl: String,
    val apkSizeBytes: Long,
    val htmlUrl: String
)

sealed interface ReleaseCheckResult {
    data class UpdateAvailable(val release: GitHubReleaseInfo) : ReleaseCheckResult
    data class UpToDate(val currentBuild: Int, val latestTag: String) : ReleaseCheckResult
    data object NoInternet : ReleaseCheckResult
    data class RateLimited(val retryAfterSeconds: Long?) : ReleaseCheckResult
    data class NoRelease(val reason: String) : ReleaseCheckResult
    data class Error(val message: String) : ReleaseCheckResult
}

sealed interface ApkDownloadState {
    data object Idle : ApkDownloadState
    data class Downloading(
        val progress: Float, // 0f..1f, or -1f when Content-Length is unknown
        val bytesRead: Long,
        val totalBytes: Long
    ) : ApkDownloadState
    data object Verifying : ApkDownloadState
    data class ReadyToInstall(val apkFile: File, val versionCode: Long) : ApkDownloadState
    data class PermissionRequired(val apkFile: File, val versionCode: Long) : ApkDownloadState
    data class Failed(val message: String) : ApkDownloadState
}

sealed interface ApkVerificationResult {
    data class Valid(val apkFile: File, val packageName: String, val versionCode: Long) : ApkVerificationResult
    data class Invalid(val reason: String) : ApkVerificationResult
}

/**
 * Robust GitHub Releases in-app APK updater (no Play Store, no authentication).
 * - Checks https://api.github.com/repos/USERNAME/REPO/releases/latest
 * - Parses numeric tags like "build-57" and updates only when buildNumber > BuildConfig.VERSION_CODE
 * - Downloads the .apk asset to cache/updates/ with progress, cleanup, and retry support
 * - Verifies package name, SHA-256 signing certificate, and strictly higher versionCode before install
 * - Installs via FileProvider after ensuring "Allow unknown apps" permission is granted
 */
object GitHubReleaseUpdater {

    private const val UPDATES_DIR = "updates"
    private val buildTagRegex = Regex("^build-(\\d+)$", RegexOption.IGNORE_CASE)
    private val forceTagRegex = Regex("\\[force]", RegexOption.IGNORE_CASE)

    private val apiClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    private val downloadClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    internal fun parseBuildNumberFromTag(tag: String?): Int? {
        val trimmed = tag?.trim().orEmpty()
        return buildTagRegex.matchEntire(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    internal fun isForceUpdate(notes: String?): Boolean {
        return !notes.isNullOrBlank() && forceTagRegex.containsMatchIn(notes)
    }

    internal fun stripForceTag(notes: String?): String {
        if (notes.isNullOrBlank()) return ""
        return notes.replace(forceTagRegex, "")
            .lines()
            .joinToString("\n") { it.trimEnd() }
            .trim()
    }

    internal fun parseLatestReleaseJson(
        body: String,
        installedVersionCode: Int
    ): ReleaseCheckResult {
        if (body.isBlank()) return ReleaseCheckResult.NoRelease("Empty response from GitHub.")
        val json = runCatching { JSONObject(body) }.getOrNull()
            ?: return ReleaseCheckResult.Error("Invalid release response from GitHub.")

        if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
            return ReleaseCheckResult.NoRelease("No public stable release found.")
        }

        val tagName = json.optString("tag_name", "").trim()
        val buildNumber = parseBuildNumberFromTag(tagName)
            ?: return ReleaseCheckResult.NoRelease("Latest tag '$tagName' is not in build-<number> format.")

        if (buildNumber <= installedVersionCode) {
            return ReleaseCheckResult.UpToDate(currentBuild = installedVersionCode, latestTag = tagName)
        }

        val assets = json.optJSONArray("assets")
            ?: return ReleaseCheckResult.NoRelease("Release $tagName has no downloadable assets.")

        var apkName = ""
        var apkUrl = ""
        var apkSize = 0L
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "").trim()
            val url = asset.optString("browser_download_url", "").trim()
            if (name.endsWith(".apk", ignoreCase = true) && url.startsWith("https://")) {
                apkName = name
                apkUrl = url
                apkSize = asset.optLong("size", 0L).coerceAtLeast(0L)
                break
            }
        }

        if (apkUrl.isEmpty()) {
            return ReleaseCheckResult.NoRelease("Release $tagName does not contain an HTTPS .apk asset.")
        }

        val rawNotes = json.optString("body", "").trim()
        val force = isForceUpdate(rawNotes)
        val cleanNotes = stripForceTag(rawNotes)
            .ifBlank { "Bug fixes, stability improvements, and performance enhancements." }
        val title = json.optString("name", "").trim().ifBlank { "Update $tagName" }
        val htmlUrl = json.optString("html_url", "").trim().takeIf { it.startsWith("https://") }.orEmpty()

        return ReleaseCheckResult.UpdateAvailable(
            GitHubReleaseInfo(
                tagName = tagName,
                buildNumber = buildNumber,
                title = title,
                rawNotes = rawNotes,
                cleanNotes = cleanNotes,
                isForceUpdate = force,
                apkAssetName = apkName,
                apkDownloadUrl = apkUrl,
                apkSizeBytes = apkSize,
                htmlUrl = htmlUrl
            )
        )
    }

    suspend fun checkLatestRelease(
        context: Context,
        isOnline: Boolean,
        apiUrl: String = AppConfig.GITHUB_LATEST_RELEASE_API_URL
    ): ReleaseCheckResult = withContext(Dispatchers.IO) {
        if (!isOnline) return@withContext ReleaseCheckResult.NoInternet
        val installedCode = getInstalledVersionCode(context)

        try {
            val request = Request.Builder()
                .url(apiUrl)
                .header("Accept", "application/vnd.github+json")
                .header("X-GitHub-Api-Version", "2022-11-28")
                .header("User-Agent", "${AppConfig.APP_NAME}/${BuildConfig.VERSION_NAME}")
                .build()

            apiClient.newCall(request).execute().use { response ->
                val code = response.code
                val remaining = response.header("X-RateLimit-Remaining")
                val retryAfter = response.header("Retry-After")?.toLongOrNull()

                if (code == 429 || (code == 403 && remaining == "0")) {
                    return@withContext ReleaseCheckResult.RateLimited(retryAfter)
                }
                if (code == 404) {
                    return@withContext ReleaseCheckResult.NoRelease("No published release found yet.")
                }
                if (!response.isSuccessful) {
                    return@withContext ReleaseCheckResult.Error("GitHub returned HTTP $code.")
                }
                val body = response.body?.string().orEmpty()
                parseLatestReleaseJson(body, installedCode)
            }
        } catch (ce: kotlinx.coroutines.CancellationException) {
            throw ce
        } catch (_: UnknownHostException) {
            ReleaseCheckResult.NoInternet
        } catch (_: SocketTimeoutException) {
            ReleaseCheckResult.Error("Connection timed out while checking for updates.")
        } catch (e: Exception) {
            ReleaseCheckResult.Error(e.localizedMessage ?: "Unable to check for updates.")
        }
    }

    fun getInstalledVersionCode(context: Context): Int {
        val buildCode = BuildConfig.VERSION_CODE
        return runCatching {
            val pm = context.packageManager
            val info = getPackageInfoCompat(pm, context.packageName, 0)
            maxOf(getVersionCodeLong(info).toInt(), buildCode)
        }.getOrDefault(buildCode)
    }

    fun getInstalledVersionCodeLong(context: Context): Long {
        val buildCode = BuildConfig.VERSION_CODE.toLong()
        return runCatching {
            val pm = context.packageManager
            val info = getPackageInfoCompat(pm, context.packageName, 0)
            maxOf(getVersionCodeLong(info), buildCode)
        }.getOrDefault(buildCode)
    }

    private fun updatesDirectory(context: Context): File {
        return File(context.cacheDir, UPDATES_DIR).apply { if (!exists()) mkdirs() }
    }

    /**
     * Removes any old, complete, or partial APK files from cache/updates/.
     */
    fun cleanupOldDownloads(context: Context) {
        runCatching {
            val dir = File(context.cacheDir, UPDATES_DIR)
            if (dir.exists() && dir.isDirectory) {
                dir.listFiles()?.forEach { file ->
                    if (file.isFile) runCatching { file.delete() }
                }
            }
        }
    }

    suspend fun downloadApkWithProgress(
        context: Context,
        release: GitHubReleaseInfo,
        onProgress: (bytesRead: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        if (!release.apkDownloadUrl.startsWith("https://")) {
            return@withContext Result.failure(IllegalArgumentException("Insecure or invalid APK download URL."))
        }

        // Always delete previous/partial downloads before starting a fresh download.
        cleanupOldDownloads(context)

        val dir = updatesDirectory(context)
        val safeName = "noor-e-huda-build-${release.buildNumber}.apk"
        val finalFile = File(dir, safeName)
        val partFile = File(dir, "$safeName.part")

        try {
            val request = Request.Builder()
                .url(release.apkDownloadUrl)
                .header("User-Agent", "${AppConfig.APP_NAME}/${BuildConfig.VERSION_NAME}")
                .build()

            downloadClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val code = response.code
                    return@withContext Result.failure(
                        IllegalStateException(
                            if (code == 429 || code == 403) "Download temporarily rate limited (HTTP $code)."
                            else "Download failed (HTTP $code)."
                        )
                    )
                }

                val body = response.body
                    ?: return@withContext Result.failure(IllegalStateException("Empty download stream."))

                val totalBytes = when {
                    body.contentLength() > 0L -> body.contentLength()
                    release.apkSizeBytes > 0L -> release.apkSizeBytes
                    else -> -1L
                }

                var downloaded = 0L
                val buffer = ByteArray(16 * 1024)
                var lastEmitTime = 0L

                body.byteStream().use { input ->
                    FileOutputStream(partFile).use { output ->
                        while (true) {
                            coroutineContext.ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read

                            val now = System.currentTimeMillis()
                            if (now - lastEmitTime >= 80L || (totalBytes > 0L && downloaded >= totalBytes)) {
                                lastEmitTime = now
                                onProgress(downloaded, totalBytes)
                            }
                        }
                        output.flush()
                    }
                }

                if (downloaded <= 0L) {
                    partFile.delete()
                    return@withContext Result.failure(IllegalStateException("Downloaded APK file is empty."))
                }
                if (totalBytes > 0L && downloaded < totalBytes) {
                    partFile.delete()
                    return@withContext Result.failure(IllegalStateException("Download was incomplete. Please retry."))
                }
            }

            if (finalFile.exists()) finalFile.delete()
            if (!partFile.renameTo(finalFile)) {
                partFile.copyTo(finalFile, overwrite = true)
                partFile.delete()
            }
            Result.success(finalFile)
        } catch (ce: kotlinx.coroutines.CancellationException) {
            runCatching { partFile.delete() }
            runCatching { finalFile.delete() }
            throw ce
        } catch (e: UnknownHostException) {
            runCatching { partFile.delete() }
            Result.failure(IllegalStateException("No internet connection. Please retry when online."))
        } catch (_: SocketTimeoutException) {
            runCatching { partFile.delete() }
            Result.failure(IllegalStateException("Download timed out. Please retry."))
        } catch (e: Exception) {
            runCatching { partFile.delete() }
            runCatching { finalFile.delete() }
            Result.failure(IllegalStateException(e.localizedMessage ?: "Download failed. Please retry."))
        }
    }

    /**
     * Strictly verifies the downloaded APK before launching the system installer:
     * 1. Valid readable APK archive
     * 2. Same package name as the installed app
     * 3. Higher versionCode than the installed app
     * 4. Matching SHA-256 signing certificate(s)
     * Deletes the APK file immediately if any verification fails.
     */
    fun verifyDownloadedApk(
        context: Context,
        apkFile: File,
        installedVersionCode: Long = getInstalledVersionCodeLong(context)
    ): ApkVerificationResult {
        if (!apkFile.exists() || apkFile.length() <= 0L) {
            runCatching { apkFile.delete() }
            return ApkVerificationResult.Invalid("Downloaded APK file is missing or empty.")
        }

        val pm = context.packageManager
        val signingFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }

        val archiveInfo = runCatching {
            getPackageArchiveInfoCompat(pm, apkFile.absolutePath, signingFlag)
        }.getOrNull()

        if (archiveInfo == null) {
            runCatching { apkFile.delete() }
            return ApkVerificationResult.Invalid("Downloaded file is not a valid Android APK.")
        }

        archiveInfo.applicationInfo?.sourceDir = apkFile.absolutePath
        archiveInfo.applicationInfo?.publicSourceDir = apkFile.absolutePath

        if (archiveInfo.packageName != context.packageName) {
            runCatching { apkFile.delete() }
            return ApkVerificationResult.Invalid(
                "Package mismatch (${archiveInfo.packageName} != ${context.packageName}). Update blocked for safety."
            )
        }

        val archiveVersionCode = getVersionCodeLong(archiveInfo)
        if (archiveVersionCode <= installedVersionCode) {
            runCatching { apkFile.delete() }
            return ApkVerificationResult.Invalid(
                "APK version ($archiveVersionCode) is not newer than installed ($installedVersionCode)."
            )
        }

        val installedInfo = runCatching {
            getPackageInfoCompat(pm, context.packageName, signingFlag)
        }.getOrNull()

        if (installedInfo == null) {
            runCatching { apkFile.delete() }
            return ApkVerificationResult.Invalid("Could not verify installed app signature.")
        }

        val installedCerts = extractCertSha256Digests(installedInfo)
        val apkCerts = extractCertSha256Digests(archiveInfo)

        if (installedCerts.isEmpty() || apkCerts.isEmpty() || installedCerts != apkCerts) {
            runCatching { apkFile.delete() }
            return ApkVerificationResult.Invalid(
                "Signing certificate does not match the installed app. Update blocked for safety."
            )
        }

        return ApkVerificationResult.Valid(
            apkFile = apkFile,
            packageName = archiveInfo.packageName,
            versionCode = archiveVersionCode
        )
    }

    fun canRequestPackageInstalls(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun createUnknownAppsSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                "package:${context.packageName}".toUri()
            )
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }

    fun createInstallIntent(context: Context, apkFile: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun getVersionCodeLong(info: PackageInfo): Long {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            info.longVersionCode
        } else {
            @Suppress("DEPRECATION")
            info.versionCode.toLong()
        }
    }

    private fun getPackageInfoCompat(pm: PackageManager, packageName: String, flags: Int): PackageInfo {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(packageName, flags)
        }
    }

    private fun getPackageArchiveInfoCompat(pm: PackageManager, archivePath: String, flags: Int): PackageInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageArchiveInfo(archivePath, PackageManager.PackageInfoFlags.of(flags.toLong()))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageArchiveInfo(archivePath, flags)
        }
    }

    private fun extractCertSha256Digests(info: PackageInfo): Set<String> {
        val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            }
        } else {
            @Suppress("DEPRECATION")
            info.signatures
        } ?: return emptySet()

        val md = MessageDigest.getInstance("SHA-256")
        return signatures.map { sig ->
            md.reset()
            md.digest(sig.toByteArray()).joinToString("") { "%02x".format(it) }
        }.toSet()
    }
}
