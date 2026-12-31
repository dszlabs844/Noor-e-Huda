package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.GitHubReleaseUpdater
import com.example.core.GitHubUpdateChecker
import com.example.core.ManifestFetchResult
import com.example.core.ReleaseCheckResult
import com.example.data.preferences.LiveContentState
import com.example.data.preferences.RemoteBannerConfig
import com.example.data.preferences.RemoteThemeConfig
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `unified schema parses live and binary fields and ignores unknown keys`() {
        val json = """
            {
              "versionCode": 25,
              "versionName": "2.5.0",
              "apkUrl": "https://github.com/dsz/noor-e-huda/releases/download/v2.5.0/app.apk",
              "browserFallbackUrl": "https://github.com/dsz/noor-e-huda/releases/latest",
              "forceUpdate": true,
              "changelog": "Major v25 update",
              "contentRevision": 24,
              "contentPackUrl": "https://dsz.github.io/noor-e-huda/content-rev-24.json",
              "banner": {
                "enabled": true,
                "title": "Ramadan Mubarak",
                "subtitle": "Daily khatam reminders active",
                "actionUrl": "https://dsz.github.io/noor-e-huda/ramadan"
              },
              "theme": {
                "mode": "dark",
                "accentHex": "#FFC107"
              },
              "stringsOverride": {
                "home_greeting": "Ramadan Kareem"
              },
              "featureFlags": {
                "show_ramadan_card": true,
                "experimental_note": false
              },
              "dynamicSettingsItems": [
                {
                  "id": "channel_link",
                  "title": "Official Channel",
                  "subtitle": "Open in browser",
                  "iconUrl": "https://dsz.github.io/noor-e-huda/icon.png",
                  "actionType": "browser",
                  "target": "https://dsz.github.io/noor-e-huda"
                },
                {
                  "id": "blocked_login",
                  "title": "Bad Login Link",
                  "actionType": "browser",
                  "target": "https://github.com/login?return_to=repo"
                }
              ],
              "maintenance": {
                "enabled": true,
                "message": "Scheduled audio mirror refresh"
              },
              "unknownFutureField": {
                "nested": 123
              }
            }
        """.trimIndent()

        val manifest = GitHubUpdateChecker.parseUnifiedManifest(json)
        assertNotNull(manifest)
        manifest!!
        assertEquals(25, manifest.versionCode)
        assertEquals("2.5.0", manifest.versionName)
        assertEquals("https://github.com/dsz/noor-e-huda/releases/download/v2.5.0/app.apk", manifest.apkUrl)
        assertEquals("https://github.com/dsz/noor-e-huda/releases/latest", manifest.browserFallbackUrl)
        assertTrue(manifest.forceUpdate)
        assertEquals("Major v25 update", manifest.changelog)
        assertEquals(24, manifest.contentRevision)
        assertEquals("https://dsz.github.io/noor-e-huda/content-rev-24.json", manifest.contentPackUrl)
        assertEquals("Ramadan Mubarak", manifest.banner?.title)
        assertEquals("Daily khatam reminders active", manifest.banner?.subtitle)
        assertTrue(manifest.banner?.enabled == true)
        assertEquals("dark", manifest.theme?.mode)
        assertEquals("#FFC107", manifest.theme?.accentColorHex)
        assertEquals("Ramadan Kareem", manifest.stringsOverride?.get("home_greeting"))
        assertEquals(true, manifest.featureFlags?.get("show_ramadan_card"))
        assertEquals(false, manifest.featureFlags?.get("experimental_note"))
        // Login-redirecting dynamic browser item must be dropped
        assertEquals(1, manifest.dynamicSettingsItems?.size)
        assertEquals("channel_link", manifest.dynamicSettingsItems?.first()?.id)
        assertTrue(manifest.maintenance?.enabled == true)
        assertEquals("Scheduled audio mirror refresh", manifest.maintenance?.message)
    }

    @Test
    fun `channel a content pack merge preserves omitted cached fields`() {
        val existing = LiveContentState(
            lastContentRevision = 10,
            banner = RemoteBannerConfig(enabled = true, title = "Existing Banner"),
            stringsOverride = mapOf("home_greeting" to "Assalamu Alaikum", "footer" to "DSZ Studio"),
            featureFlags = mapOf("keep_me" to true)
        )
        val manifest = GitHubUpdateChecker.parseUnifiedManifest(
            """
            {
              "versionCode": 1,
              "versionName": "1.0",
              "contentRevision": 12,
              "stringsOverride": {
                "home_greeting": "Jummah Mubarak"
              }
            }
            """.trimIndent()
        )!!
        val contentPack = """
            {
              "contentRevision": 13,
              "featureFlags": {
                "new_flag": true
              },
              "theme": {
                "mode": "light",
                "accentHex": "#FFC107"
              }
            }
        """.trimIndent()

        val merged = GitHubUpdateChecker.mergeIntoLiveState(
            current = existing,
            manifest = manifest,
            contentPackJson = contentPack,
            sourceHost = "dsz.github.io",
            checkedAtMs = 1_700_000_000_000L
        )

        assertEquals(13, merged.lastContentRevision)
        assertEquals("Existing Banner", merged.banner.title)
        assertEquals("light", merged.theme.mode)
        assertEquals("#FFC107", merged.theme.accentColorHex)
        assertEquals("Jummah Mubarak", merged.stringsOverride["home_greeting"])
        assertEquals("DSZ Studio", merged.stringsOverride["footer"])
        assertEquals(true, merged.featureFlags["keep_me"])
        assertEquals(true, merged.featureFlags["new_flag"])
        assertEquals("dsz.github.io", merged.lastSourceHost)
        assertEquals("Live • dsz.github.io", merged.lastSourceStatus)
        assertEquals(1_700_000_000_000L, merged.lastCheckedEpochMs)

        val roundTrip = LiveContentState.fromJsonString(merged.toJsonString())
        assertEquals(merged, roundTrip)
    }

    @Test
    fun `zero login url sanitization and apk browser resolution`() {
        assertEquals("", GitHubUpdateChecker.sanitizePublicHttpsUrl("http://example.com/app.apk"))
        assertEquals("", GitHubUpdateChecker.sanitizePublicHttpsUrl("https://github.com/login?next=/r"))
        assertEquals("", GitHubUpdateChecker.sanitizePublicHttpsUrl("https://example.com/signin"))
        assertEquals("", GitHubUpdateChecker.sanitizePublicHttpsUrl("https://example.com/oauth/authorize"))

        val apk = "https://github.com/dsz/noor-e-huda/releases/download/v2/noor.apk"
        val fallback = "https://dsz.netlify.app/releases"
        assertEquals(apk, GitHubUpdateChecker.sanitizePublicHttpsUrl(apk))
        assertEquals(fallback, GitHubUpdateChecker.sanitizePublicHttpsUrl(fallback))

        assertEquals(apk, GitHubUpdateChecker.resolveApkBrowserUrl(apk, fallback, preferChromeFallback = false))
        assertEquals(fallback, GitHubUpdateChecker.resolveApkBrowserUrl(apk, fallback, preferChromeFallback = true))
        assertEquals(fallback, GitHubUpdateChecker.resolveApkBrowserUrl("", fallback, preferChromeFallback = false))
        assertEquals(fallback, GitHubUpdateChecker.resolveApkBrowserUrl("https://github.com/login", fallback, preferChromeFallback = false))
    }

    @Test
    fun `invalid hex color and blank banner fail safely and round trip`() {
        val json = """
            {
              "versionCode": 1,
              "versionName": "1.0.0",
              "theme": {
                "themeId": "test_theme",
                "primaryHex": "not-a-color",
                "accentHex": "#GGHHII"
              },
              "banner": {
                "enabled": true,
                "title": "   ",
                "subtitle": ""
              }
            }
        """.trimIndent()

        val manifest = GitHubUpdateChecker.parseUnifiedManifest(json)
        assertNotNull(manifest)
        val theme = manifest!!.theme
        assertNotNull(theme)
        assertEquals("", theme!!.primaryColorHex)
        assertEquals(AppConfig.DEFAULT_ACCENT_HEX, theme.accentColorHex)
        assertFalse(manifest.banner?.enabled == true)

        val roundTrip = RemoteThemeConfig.fromJsonString(theme.toJsonString())
        assertEquals(theme, roundTrip)
    }

    @Test
    fun `github release tag parsing and force update handling`() {
        assertEquals(57, GitHubReleaseUpdater.parseBuildNumberFromTag("build-57"))
        assertEquals(100, GitHubReleaseUpdater.parseBuildNumberFromTag("BUILD-100"))
        assertEquals(null, GitHubReleaseUpdater.parseBuildNumberFromTag("v1.0.2"))
        assertEquals(null, GitHubReleaseUpdater.parseBuildNumberFromTag("build-abc"))

        assertTrue(GitHubReleaseUpdater.isForceUpdate("Critical security fix [force]\nPlease update."))
        assertTrue(GitHubReleaseUpdater.isForceUpdate("[FORCE] Required"))
        assertFalse(GitHubReleaseUpdater.isForceUpdate("Regular bug fixes"))
        assertEquals("Critical security fix\nPlease update.", GitHubReleaseUpdater.stripForceTag("Critical security fix [force]\nPlease update."))
    }

    @Test
    fun `github release json detects update, force flag, up to date, and missing apk`() {
        val updateJson = """
            {
              "tag_name": "build-57",
              "name": "Noor-e-Huda Build 57",
              "body": "Faster Quran search [force]\nImproved Qibla calibration",
              "html_url": "https://github.com/USERNAME/REPO/releases/tag/build-57",
              "draft": false,
              "prerelease": false,
              "assets": [
                {
                  "name": "checksums.txt",
                  "size": 128,
                  "browser_download_url": "https://github.com/USERNAME/REPO/releases/download/build-57/checksums.txt"
                },
                {
                  "name": "noor-e-huda-release.apk",
                  "size": 20971520,
                  "browser_download_url": "https://github.com/USERNAME/REPO/releases/download/build-57/noor-e-huda-release.apk"
                }
              ]
            }
        """.trimIndent()

        val avail = GitHubReleaseUpdater.parseLatestReleaseJson(updateJson, installedVersionCode = 1)
        assertTrue(avail is ReleaseCheckResult.UpdateAvailable)
        val release = (avail as ReleaseCheckResult.UpdateAvailable).release
        assertEquals(57, release.buildNumber)
        assertEquals("build-57", release.tagName)
        assertTrue(release.isForceUpdate)
        assertFalse(release.cleanNotes.contains("[force]", ignoreCase = true))
        assertEquals("noor-e-huda-release.apk", release.apkAssetName)
        assertEquals(20971520L, release.apkSizeBytes)

        val upToDate = GitHubReleaseUpdater.parseLatestReleaseJson(updateJson, installedVersionCode = 57)
        assertTrue(upToDate is ReleaseCheckResult.UpToDate)

        val noApkJson = """
            {
              "tag_name": "build-60",
              "body": "Notes only",
              "assets": []
            }
        """.trimIndent()
        val noApk = GitHubReleaseUpdater.parseLatestReleaseJson(noApkJson, installedVersionCode = 1)
        assertTrue(noApk is ReleaseCheckResult.NoRelease)
    }

    @Test
    fun `settings options persist across repository recreation and atomic update toggles`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo1 = UserPreferencesRepository(context)
        repo1.setDarkTheme(true)
        repo1.setLanguage("ur")
        repo1.setFontScaleIndex(2)
        repo1.setHanafiAsr(false)
        repo1.setTasbeehHaptic(false)
        repo1.setPrayerNotifications(true)
        repo1.setUserName("Test User")
        repo1.updateUpdatePreferences { it.copy(autoCheckEnabled = false) }
        repo1.updateUpdatePreferences { it.copy(liveContentSyncEnabled = false) }
        repo1.updateUpdatePreferences { it.copy(preferChromeFallback = true) }

        val repo2 = UserPreferencesRepository(context)
        val saved = repo2.preferences.first()
        assertTrue(saved.darkTheme)
        assertEquals("ur", saved.languageCode)
        assertEquals(2, saved.fontScaleIndex)
        assertEquals(36, saved.quranArabicFontSp)
        assertFalse(saved.isHanafiAsr)
        assertFalse(saved.tasbeehHapticEnabled)
        assertTrue(saved.prayerNotificationsEnabled)
        assertEquals("Test User", saved.userName)

        val savedUpdatePrefs = repo2.updatePreferences.first()
        assertFalse(savedUpdatePrefs.autoCheckEnabled)
        assertFalse(savedUpdatePrefs.liveContentSyncEnabled)
        assertTrue(savedUpdatePrefs.dynamicSettingsEnabled)
        assertTrue(savedUpdatePrefs.preferChromeFallback)
    }

    @Test
    fun `backend update calls handle offline and invalid responses without throwing`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val releaseOffline = GitHubReleaseUpdater.checkLatestRelease(context, isOnline = false)
        assertTrue(releaseOffline is ReleaseCheckResult.NoInternet)

        val releaseBadJson = GitHubReleaseUpdater.parseLatestReleaseJson("{not valid json", installedVersionCode = 1)
        assertTrue(releaseBadJson is ReleaseCheckResult.Error)

        val releaseEmpty = GitHubReleaseUpdater.parseLatestReleaseJson("   ", installedVersionCode = 1)
        assertTrue(releaseEmpty is ReleaseCheckResult.NoRelease)

        val manifestOffline = GitHubUpdateChecker.fetchManifestWithFailover(isOnline = false)
        assertTrue(manifestOffline is ManifestFetchResult.Offline)
    }

    @Test
    fun `welcome screen policy persists and github repo remains intact`() = runTest {
        assertEquals("dszlabs844/Noor-e-Huda", AppConfig.GITHUB_REPO)
        assertEquals(AppConfig.WelcomeScreenPolicy.EVERY_COLD_START, AppConfig.WELCOME_SCREEN_POLICY)

        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = UserPreferencesRepository(context)
        assertTrue(repo.shouldShowWelcomeScreen(AppConfig.WelcomeScreenPolicy.EVERY_COLD_START))
        assertTrue(repo.shouldShowWelcomeScreen(AppConfig.WelcomeScreenPolicy.FIRST_INSTALL_ONLY))
        assertTrue(repo.shouldShowWelcomeScreen(AppConfig.WelcomeScreenPolicy.ONCE_PER_DAY))

        repo.markWelcomeScreenShown()

        val repo2 = UserPreferencesRepository(context)
        assertTrue(repo2.shouldShowWelcomeScreen(AppConfig.WelcomeScreenPolicy.EVERY_COLD_START))
        assertFalse(repo2.shouldShowWelcomeScreen(AppConfig.WelcomeScreenPolicy.FIRST_INSTALL_ONLY))
        assertFalse(repo2.shouldShowWelcomeScreen(AppConfig.WelcomeScreenPolicy.ONCE_PER_DAY))
    }

    @Test
    fun `typography builds cleanly for English, Urdu, and Arabic locales`() {
        val enType = com.example.ui.theme.buildNoorTypography("en")
        val urType = com.example.ui.theme.buildNoorTypography("ur")
        val arType = com.example.ui.theme.buildNoorTypography("ar")

        assertEquals(com.example.ui.theme.CinzelFamily, enType.headlineLarge.fontFamily)
        assertEquals(com.example.ui.theme.InterFamily, enType.bodyMedium.fontFamily)
        assertEquals(com.example.ui.theme.NotoNastaliqUrduFamily, urType.headlineLarge.fontFamily)
        assertEquals(com.example.ui.theme.NotoSansArabicFamily, urType.labelLarge.fontFamily)
        assertEquals(com.example.ui.theme.NotoNaskhArabicFamily, arType.headlineLarge.fontFamily)
        assertEquals(com.example.ui.theme.NotoSansArabicFamily, arType.bodyMedium.fontFamily)
    }
}
