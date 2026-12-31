package com.example

object AppConfig {
    const val APP_NAME = "Noor-e-Huda"
    const val APP_VERSION = "1.0.0"
    const val VERSION_CODE = 1
    const val PACKAGE_ID = "com.aistudio.noorehuda.qtrmzk"
    const val DEVELOPER_NAME = "DSZ Studio"
    const val SUPPORT_EMAIL = "dszlabs.844@gmail.com"

    // Public GitHub repository for the in-app GitHub Releases APK updater (replace USERNAME/REPO with yours).
    const val GITHUB_REPO = "dszlabs844/Noor-e-Huda"
    const val GITHUB_LATEST_RELEASE_API_URL = "https://api.github.com/repos/$GITHUB_REPO/releases/latest"

    /**
     * Controls how often Step 1 (Dera Shah Zubair 2027 Welcome Screen) appears on launch:
     * - EVERY_COLD_START: Always show Step 1 -> Tap to Open -> Step 2 -> Home (default)
     * - ONCE_PER_DAY: Show Step 1 once per calendar day, otherwise go straight to Step 2
     * - FIRST_INSTALL_ONLY: Show Step 1 only on the very first install launch
     */
    enum class WelcomeScreenPolicy {
        EVERY_COLD_START,
        ONCE_PER_DAY,
        FIRST_INSTALL_ONLY
    }

    val WELCOME_SCREEN_POLICY: WelcomeScreenPolicy = WelcomeScreenPolicy.EVERY_COLD_START

    /**
     * =========================================================================
     * MULTI-CHANNEL ZERO-LOGIN UPDATE SYSTEM (`version.json` + FAILOVER MIRRORS)
     * =========================================================================
     * Host a single public `version.json` file (GitHub Releases asset, GitHub Pages,
     * Netlify, or public raw URL) — users NEVER need a GitHub account or login.
     *
     * Examples:
     *   Primary: "https://raw.githubusercontent.com/<user>/<repo>/main/version.json"
     *   Mirror:  "https://<user>.github.io/<repo>/version.json"
     *   Mirror:  "https://<site>.netlify.app/version.json"
     *
     * UNIFIED `version.json` SCHEMA (unknown fields are safely ignored):
     * {
     *   "versionCode": 2,
     *   "versionName": "1.0.2",
     *   "apkUrl": "https://github.com/<user>/<repo>/releases/download/v1.0.2/noor-e-huda-v1.0.2.apk",
     *   "browserFallbackUrl": "https://github.com/<user>/<repo>/releases/latest",
     *   "forceUpdate": false,
     *   "changelog": "Improvements and bug fixes",
     *   "contentRevision": 24,
     *   "contentPackUrl": "https://example.com/content-rev-24.json",
     *   "banner": { "enabled": true, "title": "Ramadan Mubarak", "subtitle": "", "actionUrl": "" },
     *   "theme": { "mode": "system", "accentHex": "#FFC107" },
     *   "stringsOverride": {},
     *   "featureFlags": {},
     *   "dynamicSettingsItems": [
     *     {
     *       "id": "channel_link",
     *       "title": "Official Channel",
     *       "subtitle": "Open in browser",
     *       "iconUrl": "https://example.com/icon.png",
     *       "actionType": "browser",
     *       "target": "https://example.com"
     *     }
     *   ],
     *   "maintenance": { "enabled": false, "message": "" }
     * }
     *
     * DATA PRESERVATION:
     *   - APK updates MUST keep `applicationId = "com.aistudio.noorehuda.qtrmzk"` and the same
     *     signing key so Android preserves Room DB rows, Tasbeeh history, bookmarks, and preferences.
     *   - Leave VERSION_JSON_URL empty ("") until your public JSON URL is hosted.
     * =========================================================================
     */
    const val VERSION_JSON_URL = ""

    // Optional failover mirror HTTPS URLs tried in order if VERSION_JSON_URL fails or times out.
    val VERSION_JSON_MIRROR_URLS: List<String> = emptyList()

    // Optional public releases/download page opened in Chrome if apkUrl is missing or Chrome fallback is preferred.
    const val BROWSER_FALLBACK_URL = ""

    const val DEFAULT_ACCENT_HEX = "#FFC107"

    val isUpdateSystemConfigured: Boolean
        get() = updateEndpoints().isNotEmpty()

    fun updateEndpoints(): List<String> {
        return (listOf(VERSION_JSON_URL) + VERSION_JSON_MIRROR_URLS)
            .map { it.trim() }
            .filter { url ->
                val lower = url.lowercase()
                lower.startsWith("https://") &&
                    !lower.contains("github.com/login") &&
                    !lower.contains("github.com/signup") &&
                    !lower.contains("/login?") &&
                    !lower.contains("/signin") &&
                    !lower.contains("/oauth/")
            }
            .distinct()
    }

    // Official Google TEST AdMob unit IDs (replace with production IDs before release)
    const val ADMOB_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"
    const val ADMOB_INTERSTITIAL_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val INTERSTITIAL_COOLDOWN_MS = 60_000L

    const val PLAY_STORE_MARKET_URL = "market://details?id=$PACKAGE_ID"
    const val PLAY_STORE_WEB_URL = "https://play.google.com/store/apps/details?id=$PACKAGE_ID"
}
