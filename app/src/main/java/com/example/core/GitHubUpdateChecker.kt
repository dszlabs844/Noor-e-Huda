package com.example.core

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.example.AppConfig
import com.example.BuildConfig
import com.example.data.preferences.DynamicSettingsItem
import com.example.data.preferences.LiveContentState
import com.example.data.preferences.MaintenanceConfig
import com.example.data.preferences.RemoteBannerConfig
import com.example.data.preferences.RemoteThemeConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.SocketTimeoutException
import java.net.URI
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

data class UnifiedManifest(
    val versionCode: Int = 0,
    val versionName: String = "",
    val apkUrl: String = "",
    val browserFallbackUrl: String = "",
    val forceUpdate: Boolean = false,
    val changelog: String = "",
    val contentRevision: Int = 0,
    val contentPackUrl: String = "",
    val banner: RemoteBannerConfig? = null,
    val theme: RemoteThemeConfig? = null,
    val stringsOverride: Map<String, String>? = null,
    val featureFlags: Map<String, Boolean>? = null,
    val dynamicSettingsItems: List<DynamicSettingsItem>? = null,
    val maintenance: MaintenanceConfig? = null
)

sealed interface ManifestFetchResult {
    data object Offline : ManifestFetchResult
    data object NotConfigured : ManifestFetchResult
    data class Success(val manifest: UnifiedManifest, val sourceUrl: String, val sourceHost: String) : ManifestFetchResult
    data class Unavailable(val reason: String) : ManifestFetchResult
}

/**
 * Zero-login multi-channel update checker supporting:
 * - Primary URL + optional mirror failover endpoints (never crashes on offline/timeout/404/500).
 * - Channel A: Live contentRevision sync (contentPackUrl, banner, theme, stringsOverride,
 *   featureFlags, dynamicSettingsItems, maintenance) without requiring a new APK versionCode.
 * - Channel B: Unlimited integer versionCode APK updates routed directly to a public HTTPS
 *   download or releases page in Chrome/external browser via Intent.ACTION_VIEW.
 */
object GitHubUpdateChecker {

    private val hexColorRegex = Regex("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{8})$")

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .callTimeout(12, TimeUnit.SECONDS)
        .build()

    fun getInstalledVersionInfo(context: Context): Pair<Int, String> {
        val buildCode = BuildConfig.VERSION_CODE
        val buildName = BuildConfig.VERSION_NAME.ifBlank { AppConfig.APP_VERSION }
        return runCatching {
            val pm = context.packageManager
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, 0)
            }
            val code = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                info.versionCode
            }
            val name = info.versionName ?: buildName
            maxOf(code, buildCode) to name
        }.getOrElse {
            buildCode to buildName
        }
    }

    internal fun sanitizeHexColor(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        return if (hexColorRegex.matches(trimmed)) trimmed else ""
    }

    /**
     * Validates a direct public HTTPS URL and strictly blocks login/signin redirects
     * so users without GitHub accounts are never sent to an authentication screen.
     */
    internal fun sanitizePublicHttpsUrl(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (!trimmed.startsWith("https://")) return ""
        val lower = trimmed.lowercase()
        if (lower.contains("github.com/login") ||
            lower.contains("github.com/signup") ||
            lower.contains("/login?") ||
            lower.contains("/signin") ||
            lower.contains("/oauth/")
        ) {
            return ""
        }
        return runCatching {
            val uri = URI(trimmed)
            if (uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()) trimmed else ""
        }.getOrDefault("")
    }

    internal fun extractHost(url: String): String {
        return runCatching { URI(url).host.orEmpty() }.getOrDefault("")
    }

    private fun parseStringsMap(obj: JSONObject?): Map<String, String>? {
        if (obj == null) return null
        return buildMap {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k, "").trim()
                if (v.isNotEmpty()) put(k, v)
            }
        }
    }

    private fun parseFlagsMap(obj: JSONObject?): Map<String, Boolean>? {
        if (obj == null) return null
        return buildMap {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                if (obj.opt(k) is Boolean) put(k, obj.optBoolean(k))
            }
        }
    }

    private fun parseDynamicItems(json: JSONObject): List<DynamicSettingsItem>? {
        val arr = json.optJSONArray("dynamicSettingsItems") ?: return null
        return buildList {
            for (i in 0 until arr.length()) {
                val raw = DynamicSettingsItem.fromJson(arr.optJSONObject(i)) ?: continue
                val cleanIcon = sanitizePublicHttpsUrl(raw.iconUrl)
                val cleanTarget = if (raw.actionType == "browser") {
                    sanitizePublicHttpsUrl(raw.target)
                } else {
                    raw.target
                }
                if (raw.actionType == "browser" && cleanTarget.isEmpty()) continue
                add(raw.copy(iconUrl = cleanIcon, target = cleanTarget))
            }
        }
    }

    private fun parseSafeTheme(obj: JSONObject?): RemoteThemeConfig? {
        if (obj == null) return null
        val parsed = RemoteThemeConfig.fromJson(obj)
        return parsed.copy(
            primaryColorHex = sanitizeHexColor(parsed.primaryColorHex),
            accentColorHex = sanitizeHexColor(parsed.accentColorHex).ifEmpty { AppConfig.DEFAULT_ACCENT_HEX }
        )
    }

    /**
     * Parses unified schema JSON (and gracefully falls back to legacy snake_case keys).
     * Unknown fields are safely ignored.
     */
    internal fun parseUnifiedManifest(body: String): UnifiedManifest? {
        if (body.isBlank()) return null
        val json = runCatching { JSONObject(body) }.getOrNull() ?: return null

        val versionCode = when {
            json.has("versionCode") -> json.optInt("versionCode", 0)
            else -> json.optInt("latest_version_code", 0)
        }.coerceAtLeast(0)

        val versionName = json.optString("versionName", "")
            .ifBlank { json.optString("latest_version_name", "") }
            .trim()

        val apkUrl = sanitizePublicHttpsUrl(
            json.optString("apkUrl", "").ifBlank { json.optString("apk_url", "") }
        )
        val browserFallbackUrl = sanitizePublicHttpsUrl(
            json.optString("browserFallbackUrl", "").ifBlank { AppConfig.BROWSER_FALLBACK_URL }
        )
        val forceUpdate = json.optBoolean("forceUpdate", false)
        val changelog = json.optString("changelog", "").trim()
        val contentRevision = json.optInt("contentRevision", 0).coerceAtLeast(0)
        val contentPackUrl = sanitizePublicHttpsUrl(json.optString("contentPackUrl", ""))

        val bannerObj = json.optJSONObject("banner")
        val themeObj = json.optJSONObject("theme") ?: json.optJSONObject("remote_theme")
        val parsedTheme = parseSafeTheme(themeObj)
        val parsedBanner = if (bannerObj != null) {
            val b = RemoteBannerConfig.fromJson(bannerObj)
            b.copy(actionUrl = sanitizePublicHttpsUrl(b.actionUrl))
        } else if (parsedTheme != null && parsedTheme.bannerEnabled && parsedTheme.bannerTitle.isNotBlank()) {
            RemoteBannerConfig(enabled = true, title = parsedTheme.bannerTitle)
        } else {
            null
        }

        val maintenance = json.optJSONObject("maintenance")?.let { MaintenanceConfig.fromJson(it) }

        return UnifiedManifest(
            versionCode = versionCode,
            versionName = versionName,
            apkUrl = apkUrl,
            browserFallbackUrl = browserFallbackUrl,
            forceUpdate = forceUpdate,
            changelog = changelog,
            contentRevision = contentRevision,
            contentPackUrl = contentPackUrl,
            banner = parsedBanner,
            theme = parsedTheme,
            stringsOverride = parseStringsMap(json.optJSONObject("stringsOverride")),
            featureFlags = parseFlagsMap(json.optJSONObject("featureFlags")),
            dynamicSettingsItems = parseDynamicItems(json),
            maintenance = maintenance
        )
    }

    /**
     * Merges a manifest (and optional fetched content pack JSON) into the cached LiveContentState.
     * Existing cached values remain intact when remote fields are omitted.
     */
    internal fun mergeIntoLiveState(
        current: LiveContentState,
        manifest: UnifiedManifest,
        contentPackJson: String?,
        sourceHost: String,
        checkedAtMs: Long
    ): LiveContentState {
        val pack = if (!contentPackJson.isNullOrBlank()) parseUnifiedManifest(contentPackJson) else null
        val mergedStrings = current.stringsOverride +
            manifest.stringsOverride.orEmpty() +
            pack?.stringsOverride.orEmpty()
        val mergedFlags = current.featureFlags +
            manifest.featureFlags.orEmpty() +
            pack?.featureFlags.orEmpty()
        val mergedBanner = pack?.banner ?: manifest.banner ?: current.banner
        val mergedTheme = pack?.theme ?: manifest.theme ?: current.theme
        val mergedItems = pack?.dynamicSettingsItems ?: manifest.dynamicSettingsItems ?: current.dynamicSettingsItems
        val mergedMaintenance = pack?.maintenance ?: manifest.maintenance ?: current.maintenance
        val nextRev = maxOf(current.lastContentRevision, manifest.contentRevision, pack?.contentRevision ?: 0)

        return current.copy(
            lastContentRevision = nextRev,
            banner = mergedBanner,
            theme = mergedTheme,
            stringsOverride = mergedStrings,
            featureFlags = mergedFlags,
            dynamicSettingsItems = mergedItems,
            maintenance = mergedMaintenance,
            lastCheckedEpochMs = checkedAtMs,
            lastSourceStatus = if (sourceHost.isNotBlank()) "Live • $sourceHost" else "Live",
            lastSourceHost = sourceHost,
            latestRemoteVersionCode = if (manifest.versionCode > 0) manifest.versionCode else current.latestRemoteVersionCode,
            latestRemoteVersionName = manifest.versionName.ifBlank { current.latestRemoteVersionName },
            latestApkUrl = manifest.apkUrl.ifBlank { current.latestApkUrl },
            latestBrowserFallbackUrl = manifest.browserFallbackUrl.ifBlank { current.latestBrowserFallbackUrl },
            forceUpdate = manifest.forceUpdate
        )
    }

    /**
     * Resolves the direct zero-login browser URL for APK downloads or releases fallback.
     */
    internal fun resolveApkBrowserUrl(
        apkUrl: String,
        browserFallbackUrl: String,
        preferChromeFallback: Boolean
    ): String {
        val cleanApk = sanitizePublicHttpsUrl(apkUrl)
        val cleanFallback = sanitizePublicHttpsUrl(
            browserFallbackUrl.ifBlank { AppConfig.BROWSER_FALLBACK_URL }
        )
        return if (preferChromeFallback && cleanFallback.isNotEmpty()) {
            cleanFallback
        } else {
            cleanApk.ifEmpty { cleanFallback }
        }
    }

    suspend fun fetchManifestWithFailover(isOnline: Boolean): ManifestFetchResult = withContext(Dispatchers.IO) {
        if (!isOnline) return@withContext ManifestFetchResult.Offline
        val endpoints = AppConfig.updateEndpoints()
        if (endpoints.isEmpty()) return@withContext ManifestFetchResult.NotConfigured

        var lastReason = "Server unavailable"
        for (url in endpoints) {
            try {
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("Cache-Control", "no-cache")
                    .header("User-Agent", "${AppConfig.APP_NAME}/${BuildConfig.VERSION_NAME}")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        lastReason = "HTTP ${response.code}"
                        return@use
                    }
                    val body = response.body?.string().orEmpty()
                    val manifest = parseUnifiedManifest(body)
                    if (manifest != null) {
                        return@withContext ManifestFetchResult.Success(
                            manifest = manifest,
                            sourceUrl = url,
                            sourceHost = extractHost(url)
                        )
                    } else {
                        lastReason = "Invalid JSON"
                    }
                }
            } catch (_: SocketTimeoutException) {
                lastReason = "Timed out"
            } catch (_: UnknownHostException) {
                lastReason = "Host unreachable"
            } catch (_: Exception) {
                lastReason = "Network error"
            }
        }
        ManifestFetchResult.Unavailable(lastReason)
    }

    suspend fun fetchContentPackSafely(url: String): String? = withContext(Dispatchers.IO) {
        val safeUrl = sanitizePublicHttpsUrl(url)
        if (safeUrl.isEmpty()) return@withContext null
        runCatching {
            val request = Request.Builder()
                .url(safeUrl)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-cache")
                .header("User-Agent", "${AppConfig.APP_NAME}/${BuildConfig.VERSION_NAME}")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()?.takeIf { it.isNotBlank() }
            }
        }.getOrNull()
    }
}
