package com.example.data.preferences

import org.json.JSONArray
import org.json.JSONObject

data class RemoteBannerConfig(
    val enabled: Boolean = false,
    val title: String = "",
    val subtitle: String = "",
    val actionUrl: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("enabled", enabled)
        put("title", title)
        put("subtitle", subtitle)
        put("actionUrl", actionUrl)
    }

    companion object {
        fun fromJson(obj: JSONObject?): RemoteBannerConfig {
            if (obj == null) return RemoteBannerConfig()
            val title = obj.optString("title", "").trim().take(80)
            val subtitle = obj.optString("subtitle", "").trim().take(160)
            val actionUrl = obj.optString("actionUrl", "").trim()
            val enabled = obj.optBoolean("enabled", false) && (title.isNotEmpty() || subtitle.isNotEmpty())
            return RemoteBannerConfig(
                enabled = enabled,
                title = title,
                subtitle = subtitle,
                actionUrl = actionUrl
            )
        }
    }
}

data class RemoteThemeConfig(
    val themeId: String = "default",
    val mode: String = "system", // "system" | "light" | "dark"
    val primaryColorHex: String = "",
    val accentColorHex: String = "#FFC107",
    val bannerTitle: String = "",
    val bannerEnabled: Boolean = false
) {
    val isDefault: Boolean
        get() = (themeId.isBlank() || themeId.equals("default", ignoreCase = true)) &&
            primaryColorHex.isBlank() &&
            mode.equals("system", ignoreCase = true)

    fun toJsonString(): String = toJson().toString()

    fun toJson(): JSONObject = JSONObject().apply {
        put("theme_id", themeId)
        put("mode", mode)
        put("primary_color", primaryColorHex)
        put("accent_color", accentColorHex)
        put("accentHex", accentColorHex)
        put("banner_title", bannerTitle)
        put("banner_enabled", bannerEnabled)
    }

    companion object {
        fun fromJson(obj: JSONObject?): RemoteThemeConfig {
            if (obj == null) return RemoteThemeConfig()
            val modeRaw = obj.optString("mode", "system").trim().lowercase()
            val safeMode = if (modeRaw in setOf("system", "light", "dark")) modeRaw else "system"
            val accent = obj.optString("accentHex", "")
                .ifBlank { obj.optString("accent_color", "") }
                .trim()
            val primary = obj.optString("primary_color", "")
                .ifBlank { obj.optString("primaryHex", "") }
                .trim()
            val themeId = obj.optString("theme_id", "")
                .ifBlank { obj.optString("themeId", "") }
                .trim()
                .ifEmpty { if (primary.isNotEmpty() || accent.isNotEmpty() || safeMode != "system") "live" else "default" }
            val bannerTitle = obj.optString("banner_title", "").trim().take(80)
            val bannerEnabled = obj.optBoolean("banner_enabled", false) && bannerTitle.isNotEmpty()
            return RemoteThemeConfig(
                themeId = themeId,
                mode = safeMode,
                primaryColorHex = primary,
                accentColorHex = accent,
                bannerTitle = bannerTitle,
                bannerEnabled = bannerEnabled
            )
        }

        fun fromJsonString(raw: String?): RemoteThemeConfig {
            if (raw.isNullOrBlank()) return RemoteThemeConfig()
            return runCatching { fromJson(JSONObject(raw)) }.getOrElse { RemoteThemeConfig() }
        }
    }
}

data class DynamicSettingsItem(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val iconUrl: String = "",
    val actionType: String = "browser", // "browser" | "route" | "copy" | "info"
    val target: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("title", title)
        put("subtitle", subtitle)
        put("iconUrl", iconUrl)
        put("actionType", actionType)
        put("target", target)
    }

    companion object {
        fun fromJson(obj: JSONObject?): DynamicSettingsItem? {
            if (obj == null) return null
            val id = obj.optString("id", "").trim()
            val title = obj.optString("title", "").trim().take(60)
            if (id.isEmpty() || title.isEmpty()) return null
            val actionRaw = obj.optString("actionType", "browser").trim().lowercase()
            val safeAction = if (actionRaw in setOf("browser", "route", "copy", "info")) actionRaw else "info"
            return DynamicSettingsItem(
                id = id,
                title = title,
                subtitle = obj.optString("subtitle", "").trim().take(100),
                iconUrl = obj.optString("iconUrl", "").trim(),
                actionType = safeAction,
                target = obj.optString("target", "").trim()
            )
        }
    }
}

data class MaintenanceConfig(
    val enabled: Boolean = false,
    val message: String = ""
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("enabled", enabled)
        put("message", message)
    }

    companion object {
        fun fromJson(obj: JSONObject?): MaintenanceConfig {
            if (obj == null) return MaintenanceConfig()
            val message = obj.optString("message", "").trim().take(200)
            val enabled = obj.optBoolean("enabled", false) && message.isNotEmpty()
            return MaintenanceConfig(enabled = enabled, message = message)
        }
    }
}

data class UpdatePreferencesState(
    val autoCheckEnabled: Boolean = true,
    val liveContentSyncEnabled: Boolean = true,
    val dynamicSettingsEnabled: Boolean = true,
    val preferChromeFallback: Boolean = false
) {
    fun toJsonString(): String = JSONObject().apply {
        put("autoCheckEnabled", autoCheckEnabled)
        put("liveContentSyncEnabled", liveContentSyncEnabled)
        put("dynamicSettingsEnabled", dynamicSettingsEnabled)
        put("preferChromeFallback", preferChromeFallback)
    }.toString()

    companion object {
        fun fromJsonString(raw: String?): UpdatePreferencesState {
            if (raw.isNullOrBlank()) return UpdatePreferencesState()
            return runCatching {
                val obj = JSONObject(raw)
                UpdatePreferencesState(
                    autoCheckEnabled = obj.optBoolean("autoCheckEnabled", true),
                    liveContentSyncEnabled = obj.optBoolean("liveContentSyncEnabled", true),
                    dynamicSettingsEnabled = obj.optBoolean("dynamicSettingsEnabled", true),
                    preferChromeFallback = obj.optBoolean("preferChromeFallback", false)
                )
            }.getOrElse { UpdatePreferencesState() }
        }
    }
}

data class LiveContentState(
    val lastContentRevision: Int = 0,
    val banner: RemoteBannerConfig = RemoteBannerConfig(),
    val theme: RemoteThemeConfig = RemoteThemeConfig(),
    val stringsOverride: Map<String, String> = emptyMap(),
    val featureFlags: Map<String, Boolean> = emptyMap(),
    val dynamicSettingsItems: List<DynamicSettingsItem> = emptyList(),
    val maintenance: MaintenanceConfig = MaintenanceConfig(),
    val lastCheckedEpochMs: Long = 0L,
    val lastSourceStatus: String = "Cached local",
    val lastSourceHost: String = "",
    val latestRemoteVersionCode: Int = 0,
    val latestRemoteVersionName: String = "",
    val latestApkUrl: String = "",
    val latestBrowserFallbackUrl: String = "",
    val forceUpdate: Boolean = false
) {
    fun toJsonString(): String = JSONObject().apply {
        put("lastContentRevision", lastContentRevision)
        put("banner", banner.toJson())
        put("theme", theme.toJson())
        put("stringsOverride", JSONObject(stringsOverride))
        put("featureFlags", JSONObject().apply {
            featureFlags.forEach { (k, v) -> put(k, v) }
        })
        put("dynamicSettingsItems", JSONArray().apply {
            dynamicSettingsItems.forEach { put(it.toJson()) }
        })
        put("maintenance", maintenance.toJson())
        put("lastCheckedEpochMs", lastCheckedEpochMs)
        put("lastSourceStatus", lastSourceStatus)
        put("lastSourceHost", lastSourceHost)
        put("latestRemoteVersionCode", latestRemoteVersionCode)
        put("latestRemoteVersionName", latestRemoteVersionName)
        put("latestApkUrl", latestApkUrl)
        put("latestBrowserFallbackUrl", latestBrowserFallbackUrl)
        put("forceUpdate", forceUpdate)
    }.toString()

    companion object {
        fun fromJsonString(raw: String?): LiveContentState {
            if (raw.isNullOrBlank()) return LiveContentState()
            return runCatching {
                val obj = JSONObject(raw)
                val stringsMap = buildMap {
                    obj.optJSONObject("stringsOverride")?.let { sObj ->
                        val keys = sObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = sObj.optString(k, "").trim()
                            if (v.isNotEmpty()) put(k, v)
                        }
                    }
                }
                val flagsMap = buildMap {
                    obj.optJSONObject("featureFlags")?.let { fObj ->
                        val keys = fObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            if (fObj.opt(k) is Boolean) put(k, fObj.optBoolean(k))
                        }
                    }
                }
                val itemsList = buildList {
                    obj.optJSONArray("dynamicSettingsItems")?.let { arr ->
                        for (i in 0 until arr.length()) {
                            DynamicSettingsItem.fromJson(arr.optJSONObject(i))?.let(::add)
                        }
                    }
                }
                LiveContentState(
                    lastContentRevision = obj.optInt("lastContentRevision", 0).coerceAtLeast(0),
                    banner = RemoteBannerConfig.fromJson(obj.optJSONObject("banner")),
                    theme = RemoteThemeConfig.fromJson(obj.optJSONObject("theme")),
                    stringsOverride = stringsMap,
                    featureFlags = flagsMap,
                    dynamicSettingsItems = itemsList,
                    maintenance = MaintenanceConfig.fromJson(obj.optJSONObject("maintenance")),
                    lastCheckedEpochMs = obj.optLong("lastCheckedEpochMs", 0L).coerceAtLeast(0L),
                    lastSourceStatus = obj.optString("lastSourceStatus", "Cached local").ifBlank { "Cached local" },
                    lastSourceHost = obj.optString("lastSourceHost", ""),
                    latestRemoteVersionCode = obj.optInt("latestRemoteVersionCode", 0).coerceAtLeast(0),
                    latestRemoteVersionName = obj.optString("latestRemoteVersionName", ""),
                    latestApkUrl = obj.optString("latestApkUrl", ""),
                    latestBrowserFallbackUrl = obj.optString("latestBrowserFallbackUrl", ""),
                    forceUpdate = obj.optBoolean("forceUpdate", false)
                )
            }.getOrElse { LiveContentState() }
        }
    }
}

sealed interface UpdateSyncStatus {
    data object Idle : UpdateSyncStatus
    data object Checking : UpdateSyncStatus
    data object UpToDate : UpdateSyncStatus
    data class ContentUpdated(val revision: Int) : UpdateSyncStatus
    data class OpeningBrowser(val versionName: String) : UpdateSyncStatus
    data object Offline : UpdateSyncStatus
    data object Unavailable : UpdateSyncStatus
    data object NotConfigured : UpdateSyncStatus
}
