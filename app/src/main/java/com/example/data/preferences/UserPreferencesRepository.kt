package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_preferences")

// Dedicated isolated DataStore strictly for live remote content, theme, banner, dynamic settings & update preferences.
// Physically separated from user preferences, Quran bookmarks, last-read position, and Tasbeeh history.
private val Context.remoteThemeDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_remote_theme")

data class UserPreferences(
    val darkTheme: Boolean = false,
    val languageCode: String = "en", // en, ur, ar, hi, bn
    val fontScaleIndex: Int = 1, // 0=Small, 1=Medium, 2=Large
    val quranArabicFontSp: Int = 28, // 18..42
    val showUrduTranslation: Boolean = true,
    val showEnglishTranslation: Boolean = true,
    val quranContinuousPlay: Boolean = true,
    val quranAutoScroll: Boolean = true,
    val lastReadSurahId: Int = 1,
    val lastReadParaNumber: Int = 1,
    val lastReadAyahNumber: Int = 1,
    val lastReadMode: String = "surah", // surah | para
    val cityName: String = "Karachi",
    val countryName: String = "Pakistan",
    val latitude: Double = 24.8607,
    val longitude: Double = 67.0011,
    val timezoneOffsetHours: Double = 5.0,
    val isHanafiAsr: Boolean = true,
    val tasbeehPresetIndex: Int = 0,
    val tasbeehCount: Int = 0,
    val tasbeehGoal: Int = 33,
    val tasbeehUnlimited: Boolean = false,
    val tasbeehHapticEnabled: Boolean = true,
    val prayerNotificationsEnabled: Boolean = false,
    val userName: String = "Believer",
    val kidsStars: Int = 0
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val LANGUAGE = stringPreferencesKey("language_code")
        val FONT_SCALE = intPreferencesKey("font_scale_index")
        val QURAN_FONT_SP = intPreferencesKey("quran_arabic_font_sp")
        val SHOW_URDU = booleanPreferencesKey("show_urdu")
        val SHOW_ENGLISH = booleanPreferencesKey("show_english")
        val QURAN_CONTINUOUS = booleanPreferencesKey("quran_continuous_play")
        val QURAN_AUTO_SCROLL = booleanPreferencesKey("quran_auto_scroll")
        val LAST_SURAH = intPreferencesKey("last_read_surah")
        val LAST_PARA = intPreferencesKey("last_read_para")
        val LAST_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_MODE = stringPreferencesKey("last_read_mode")
        val CITY_NAME = stringPreferencesKey("city_name")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TZ_OFFSET = doublePreferencesKey("tz_offset")
        val HANAFI_ASR = booleanPreferencesKey("hanafi_asr")
        val TASBEEH_PRESET = intPreferencesKey("tasbeeh_preset")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TASBEEH_GOAL = intPreferencesKey("tasbeeh_goal")
        val TASBEEH_UNLIMITED = booleanPreferencesKey("tasbeeh_unlimited")
        val TASBEEH_HAPTIC = booleanPreferencesKey("tasbeeh_haptic")
        val PRAYER_NOTIF = booleanPreferencesKey("prayer_notifications")
        val USER_NAME = stringPreferencesKey("user_name")
        val KIDS_STARS = intPreferencesKey("kids_stars")
        val WELCOME_SEEN_ONCE = booleanPreferencesKey("welcome_seen_once")
        val WELCOME_LAST_SHOWN_EPOCH_DAY = longPreferencesKey("welcome_last_shown_epoch_day")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { p ->
        UserPreferences(
            darkTheme = p[Keys.DARK_THEME] ?: false,
            languageCode = p[Keys.LANGUAGE] ?: "en",
            fontScaleIndex = p[Keys.FONT_SCALE] ?: 1,
            quranArabicFontSp = (p[Keys.QURAN_FONT_SP] ?: 28).coerceIn(18, 42),
            showUrduTranslation = p[Keys.SHOW_URDU] ?: true,
            showEnglishTranslation = p[Keys.SHOW_ENGLISH] ?: true,
            quranContinuousPlay = p[Keys.QURAN_CONTINUOUS] ?: true,
            quranAutoScroll = p[Keys.QURAN_AUTO_SCROLL] ?: true,
            lastReadSurahId = p[Keys.LAST_SURAH] ?: 1,
            lastReadParaNumber = p[Keys.LAST_PARA] ?: 1,
            lastReadAyahNumber = p[Keys.LAST_AYAH] ?: 1,
            lastReadMode = p[Keys.LAST_MODE] ?: "surah",
            cityName = p[Keys.CITY_NAME] ?: "Karachi",
            countryName = p[Keys.COUNTRY_NAME] ?: "Pakistan",
            latitude = p[Keys.LATITUDE] ?: 24.8607,
            longitude = p[Keys.LONGITUDE] ?: 67.0011,
            timezoneOffsetHours = p[Keys.TZ_OFFSET] ?: 5.0,
            isHanafiAsr = p[Keys.HANAFI_ASR] ?: true,
            tasbeehPresetIndex = p[Keys.TASBEEH_PRESET] ?: 0,
            tasbeehCount = p[Keys.TASBEEH_COUNT] ?: 0,
            tasbeehGoal = p[Keys.TASBEEH_GOAL] ?: 33,
            tasbeehUnlimited = p[Keys.TASBEEH_UNLIMITED] ?: false,
            tasbeehHapticEnabled = p[Keys.TASBEEH_HAPTIC] ?: true,
            prayerNotificationsEnabled = p[Keys.PRAYER_NOTIF] ?: false,
            userName = p[Keys.USER_NAME] ?: "Believer",
            kidsStars = p[Keys.KIDS_STARS] ?: 0
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setFontScaleIndex(index: Int) {
        val clamped = index.coerceIn(0, 2)
        val linkedSp = when (clamped) {
            0 -> 22
            1 -> 28
            else -> 36
        }
        context.dataStore.edit {
            it[Keys.FONT_SCALE] = clamped
            it[Keys.QURAN_FONT_SP] = linkedSp
        }
    }

    suspend fun setQuranArabicFontSp(sp: Int) {
        val clamped = sp.coerceIn(18, 42)
        val scaleIndex = when {
            clamped <= 24 -> 0
            clamped <= 32 -> 1
            else -> 2
        }
        context.dataStore.edit {
            it[Keys.QURAN_FONT_SP] = clamped
            it[Keys.FONT_SCALE] = scaleIndex
        }
    }

    suspend fun adjustQuranArabicFontSp(delta: Int) {
        context.dataStore.edit {
            val current = (it[Keys.QURAN_FONT_SP] ?: 28).coerceIn(18, 42)
            val clamped = (current + delta).coerceIn(18, 42)
            val scaleIndex = when {
                clamped <= 24 -> 0
                clamped <= 32 -> 1
                else -> 2
            }
            it[Keys.QURAN_FONT_SP] = clamped
            it[Keys.FONT_SCALE] = scaleIndex
        }
    }

    suspend fun setShowUrdu(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_URDU] = show }
    }

    suspend fun toggleShowUrdu() {
        context.dataStore.edit {
            val current = it[Keys.SHOW_URDU] ?: true
            it[Keys.SHOW_URDU] = !current
        }
    }

    suspend fun setShowEnglish(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_ENGLISH] = show }
    }

    suspend fun toggleShowEnglish() {
        context.dataStore.edit {
            val current = it[Keys.SHOW_ENGLISH] ?: true
            it[Keys.SHOW_ENGLISH] = !current
        }
    }

    suspend fun setLastRead(surahId: Int, paraNumber: Int, ayahNumber: Int, mode: String) {
        context.dataStore.edit {
            it[Keys.LAST_SURAH] = surahId
            it[Keys.LAST_PARA] = paraNumber
            it[Keys.LAST_AYAH] = ayahNumber
            it[Keys.LAST_MODE] = mode
        }
    }

    suspend fun setLocation(city: String, country: String, lat: Double, lon: Double, tzOffset: Double) {
        context.dataStore.edit {
            it[Keys.CITY_NAME] = city
            it[Keys.COUNTRY_NAME] = country
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            it[Keys.TZ_OFFSET] = tzOffset
        }
    }

    suspend fun setHanafiAsr(hanafi: Boolean) {
        context.dataStore.edit { it[Keys.HANAFI_ASR] = hanafi }
    }

    suspend fun setQuranContinuousPlay(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QURAN_CONTINUOUS] = enabled }
    }

    suspend fun setQuranAutoScroll(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QURAN_AUTO_SCROLL] = enabled }
    }

    suspend fun setTasbeehState(presetIndex: Int, count: Int, goal: Int, unlimited: Boolean? = null) {
        context.dataStore.edit {
            it[Keys.TASBEEH_PRESET] = presetIndex
            it[Keys.TASBEEH_COUNT] = count
            it[Keys.TASBEEH_GOAL] = goal.coerceAtLeast(1)
            if (unlimited != null) it[Keys.TASBEEH_UNLIMITED] = unlimited
        }
    }

    suspend fun setTasbeehUnlimited(unlimited: Boolean) {
        context.dataStore.edit { it[Keys.TASBEEH_UNLIMITED] = unlimited }
    }

    suspend fun setTasbeehHaptic(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TASBEEH_HAPTIC] = enabled }
    }

    suspend fun setPrayerNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRAYER_NOTIF] = enabled }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifEmpty { "Believer" } }
    }

    suspend fun addKidsStars(delta: Int) {
        context.dataStore.edit {
            val current = it[Keys.KIDS_STARS] ?: 0
            it[Keys.KIDS_STARS] = (current + delta).coerceAtLeast(0)
        }
    }

    suspend fun shouldShowWelcomeScreen(policy: com.example.AppConfig.WelcomeScreenPolicy): Boolean {
        if (policy == com.example.AppConfig.WelcomeScreenPolicy.EVERY_COLD_START) return true
        val p = context.dataStore.data.first()
        val seenOnce = p[Keys.WELCOME_SEEN_ONCE] ?: false
        return when (policy) {
            com.example.AppConfig.WelcomeScreenPolicy.EVERY_COLD_START -> true
            com.example.AppConfig.WelcomeScreenPolicy.FIRST_INSTALL_ONLY -> !seenOnce
            com.example.AppConfig.WelcomeScreenPolicy.ONCE_PER_DAY -> {
                val todayEpochDay = System.currentTimeMillis() / 86_400_000L
                val lastDay = p[Keys.WELCOME_LAST_SHOWN_EPOCH_DAY] ?: -1L
                !seenOnce || lastDay != todayEpochDay
            }
        }
    }

    suspend fun markWelcomeScreenShown() {
        val todayEpochDay = System.currentTimeMillis() / 86_400_000L
        context.dataStore.edit {
            it[Keys.WELCOME_SEEN_ONCE] = true
            it[Keys.WELCOME_LAST_SHOWN_EPOCH_DAY] = todayEpochDay
        }
    }

    // Isolated remote theme + live content + update preference keys — never touches user preferences or Room data
    private val remoteThemeKey = stringPreferencesKey("remote_theme_config_json")
    private val liveContentKey = stringPreferencesKey("live_content_state_json")
    private val updatePrefsKey = stringPreferencesKey("update_preferences_json")

    val remoteTheme: Flow<RemoteThemeConfig> = context.remoteThemeDataStore.data.map { p ->
        val live = p[liveContentKey]?.let { LiveContentState.fromJsonString(it) }
        if (live != null && live.lastContentRevision > 0) live.theme
        else RemoteThemeConfig.fromJsonString(p[remoteThemeKey])
    }

    suspend fun saveRemoteTheme(config: RemoteThemeConfig) {
        context.remoteThemeDataStore.edit {
            it[remoteThemeKey] = config.toJsonString()
        }
    }

    val liveContentState: Flow<LiveContentState> = context.remoteThemeDataStore.data.map { p ->
        val raw = p[liveContentKey]
        if (!raw.isNullOrBlank()) {
            LiveContentState.fromJsonString(raw)
        } else {
            val legacyTheme = RemoteThemeConfig.fromJsonString(p[remoteThemeKey])
            LiveContentState(
                theme = legacyTheme,
                banner = RemoteBannerConfig(
                    enabled = legacyTheme.bannerEnabled,
                    title = legacyTheme.bannerTitle
                )
            )
        }
    }

    suspend fun saveLiveContentState(state: LiveContentState) {
        context.remoteThemeDataStore.edit {
            it[liveContentKey] = state.toJsonString()
            it[remoteThemeKey] = state.theme.toJsonString()
        }
    }

    suspend fun updateLiveContentState(transform: (LiveContentState) -> LiveContentState) {
        context.remoteThemeDataStore.edit { p ->
            val current = p[liveContentKey]?.takeIf { it.isNotBlank() }?.let {
                LiveContentState.fromJsonString(it)
            } ?: LiveContentState(theme = RemoteThemeConfig.fromJsonString(p[remoteThemeKey]))
            val updated = transform(current)
            p[liveContentKey] = updated.toJsonString()
            p[remoteThemeKey] = updated.theme.toJsonString()
        }
    }

    val updatePreferences: Flow<UpdatePreferencesState> = context.remoteThemeDataStore.data.map { p ->
        UpdatePreferencesState.fromJsonString(p[updatePrefsKey])
    }

    suspend fun saveUpdatePreferences(prefs: UpdatePreferencesState) {
        context.remoteThemeDataStore.edit {
            it[updatePrefsKey] = prefs.toJsonString()
        }
    }

    suspend fun updateUpdatePreferences(transform: (UpdatePreferencesState) -> UpdatePreferencesState) {
        context.remoteThemeDataStore.edit { p ->
            val current = UpdatePreferencesState.fromJsonString(p[updatePrefsKey])
            p[updatePrefsKey] = transform(current).toJsonString()
        }
    }
}
