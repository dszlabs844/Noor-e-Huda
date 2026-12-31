package com.example.ui

import android.app.Application
import android.location.Location
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.AppConfig
import com.example.core.ApkDownloadState
import com.example.core.ApkVerificationResult
import com.example.core.BackupExporter
import com.example.core.GitHubReleaseInfo
import com.example.core.GitHubReleaseUpdater
import com.example.core.GitHubUpdateChecker
import com.example.core.ManifestFetchResult
import com.example.core.NetworkConnectivityMonitor
import com.example.core.NextPrayerInfo
import com.example.core.PrayerSchedule
import com.example.core.PrayerTimesCalculator
import com.example.core.QiblaCalculator
import com.example.core.ReleaseCheckResult
import com.example.core.TtsAudioHelper
import kotlinx.coroutines.Dispatchers
import com.example.data.content.IslamicContent
import com.example.data.content.OfflineCity
import com.example.data.local.AyahBookmarkEntity
import com.example.data.local.DuaBookmarkEntity
import com.example.data.local.KidsCompletedItemEntity
import com.example.data.local.NoorDatabase
import com.example.data.local.SurahBookmarkEntity
import com.example.data.local.TasbeehSessionEntity
import com.example.data.preferences.LiveContentState
import com.example.data.preferences.RemoteThemeConfig
import com.example.data.preferences.UpdatePreferencesState
import com.example.data.preferences.UpdateSyncStatus
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.quran.Ayah
import com.example.data.quran.ParaInfo
import com.example.data.quran.QuranRepository
import com.example.data.quran.QuranSearchResult
import com.example.data.quran.Surah
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

sealed interface QuranLoadState {
    data object Loading : QuranLoadState
    data class Ready(val surahs: List<Surah>, val paras: List<ParaInfo>) : QuranLoadState
    data class Error(val message: String) : QuranLoadState
}

enum class TopDestination(val route: String) {
    HOME("home"),
    QURAN("quran"),
    QIBLA("qibla"),
    TASBEEH("tasbeeh"),
    SETTINGS("settings")
}

sealed interface AppScreen {
    data object Welcome : AppScreen
    data object Splash : AppScreen
    data object Main : AppScreen
    data class SurahReader(val surahId: Int, val initialAyah: Int = 1) : AppScreen
    data class ParaReader(val paraNumber: Int, val initialAyahSurahId: Int = 0, val initialAyahNumber: Int = 1) : AppScreen
    data object Duas : AppScreen
    data object KidsMode : AppScreen
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = NoorDatabase.getInstance(application)
    private val dao = db.noorDao()
    private val prefsRepo = UserPreferencesRepository(application)
    private val quranRepo = QuranRepository(application)
    private val networkMonitor = NetworkConnectivityMonitor(application)
    val ttsHelper = TtsAudioHelper(application)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences()
    )

    val remoteTheme: StateFlow<RemoteThemeConfig> = prefsRepo.remoteTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = RemoteThemeConfig()
    )

    val liveContentState: StateFlow<LiveContentState> = prefsRepo.liveContentState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = LiveContentState()
    )

    val updatePrefs: StateFlow<UpdatePreferencesState> = prefsRepo.updatePreferences.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UpdatePreferencesState()
    )

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    val surahBookmarks: StateFlow<List<SurahBookmarkEntity>> = dao.observeSurahBookmarks().stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    val ayahBookmarks: StateFlow<List<AyahBookmarkEntity>> = dao.observeAyahBookmarks().stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    val duaBookmarks: StateFlow<List<DuaBookmarkEntity>> = dao.observeDuaBookmarks().stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    val recentTasbeehSessions: StateFlow<List<TasbeehSessionEntity>> = dao.observeRecentTasbeehSessions().stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    val kidsCompletedItems: StateFlow<List<KidsCompletedItemEntity>> = dao.observeKidsCompletedItems().stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )

    private val _quranState = MutableStateFlow<QuranLoadState>(QuranLoadState.Loading)
    val quranState: StateFlow<QuranLoadState> = _quranState.asStateFlow()

    private val initialLaunchScreen: AppScreen =
        if (AppConfig.WELCOME_SCREEN_POLICY == AppConfig.WelcomeScreenPolicy.EVERY_COLD_START) {
            AppScreen.Welcome
        } else {
            AppScreen.Splash
        }

    private val _currentScreen = MutableStateFlow<AppScreen>(initialLaunchScreen)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedTab = MutableStateFlow(TopDestination.HOME)
    val selectedTab: StateFlow<TopDestination> = _selectedTab.asStateFlow()

    private val _verseIndex = MutableStateFlow(0)
    val verseIndex: StateFlow<Int> = _verseIndex.asStateFlow()

    private val _prayerSchedule = MutableStateFlow(
        PrayerTimesCalculator.calculate(24.8607, 67.0011, 5.0, true)
    )
    val prayerSchedule: StateFlow<PrayerSchedule> = _prayerSchedule.asStateFlow()

    private val _nextPrayer = MutableStateFlow(
        PrayerTimesCalculator.computeNextPrayer(_prayerSchedule.value)
    )
    val nextPrayer: StateFlow<NextPrayerInfo> = _nextPrayer.asStateFlow()

    private val _searchResults = MutableStateFlow<List<QuranSearchResult>>(emptyList())
    val searchResults: StateFlow<List<QuranSearchResult>> = _searchResults.asStateFlow()
    private var searchJob: Job? = null

    private val _updateSyncStatus = MutableStateFlow<UpdateSyncStatus>(UpdateSyncStatus.Idle)
    val updateSyncStatus: StateFlow<UpdateSyncStatus> = _updateSyncStatus.asStateFlow()

    private val _openBrowserUrlEvent = MutableStateFlow<String?>(null)
    val openBrowserUrlEvent: StateFlow<String?> = _openBrowserUrlEvent.asStateFlow()

    private val _availableRelease = MutableStateFlow<GitHubReleaseInfo?>(null)
    val availableRelease: StateFlow<GitHubReleaseInfo?> = _availableRelease.asStateFlow()

    private val _showUpdateDialog = MutableStateFlow(false)
    val showUpdateDialog: StateFlow<Boolean> = _showUpdateDialog.asStateFlow()

    private val _apkDownloadState = MutableStateFlow<ApkDownloadState>(ApkDownloadState.Idle)
    val apkDownloadState: StateFlow<ApkDownloadState> = _apkDownloadState.asStateFlow()

    private val _releaseCheckResult = MutableStateFlow<ReleaseCheckResult?>(null)
    val releaseCheckResult: StateFlow<ReleaseCheckResult?> = _releaseCheckResult.asStateFlow()

    private val _isCheckingRelease = MutableStateFlow(false)
    val isCheckingRelease: StateFlow<Boolean> = _isCheckingRelease.asStateFlow()

    private var downloadJob: Job? = null
    private var autoCheckedForOnline = false
    private var autoCheckedGitHubRelease = false

    init {
        networkMonitor.start()
        viewModelScope.launch(Dispatchers.IO) {
            GitHubReleaseUpdater.cleanupOldDownloads(application)
        }
        loadQuranData()
        startPrayerTicker()
        observePreferencesForPrayer()
        observeConnectivityForAutoUpdate()
        if (AppConfig.WELCOME_SCREEN_POLICY != AppConfig.WelcomeScreenPolicy.EVERY_COLD_START) {
            viewModelScope.launch {
                val showWelcome = runCatching {
                    prefsRepo.shouldShowWelcomeScreen(AppConfig.WELCOME_SCREEN_POLICY)
                }.getOrDefault(true)
                if (showWelcome && _currentScreen.value is AppScreen.Splash) {
                    _currentScreen.value = AppScreen.Welcome
                }
            }
        }
        // Pick daily default verse index based on day-of-year
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        _verseIndex.value = dayOfYear % IslamicContent.verseOfDayRefs.size
    }

    private fun loadQuranData() {
        viewModelScope.launch {
            runCatching {
                quranRepo.loadQuran()
            }.onSuccess { (surahs, paras) ->
                _quranState.value = QuranLoadState.Ready(surahs, paras)
            }.onFailure { e ->
                _quranState.value = QuranLoadState.Error(e.localizedMessage ?: "Failed to load Quran data.")
            }
        }
    }

    private fun startPrayerTicker() {
        viewModelScope.launch {
            while (isActive) {
                val p = preferences.value
                val sched = PrayerTimesCalculator.calculate(
                    latitude = p.latitude,
                    longitude = p.longitude,
                    timezoneOffsetHours = p.timezoneOffsetHours,
                    isHanafiAsr = p.isHanafiAsr
                )
                _prayerSchedule.value = sched
                _nextPrayer.value = PrayerTimesCalculator.computeNextPrayer(sched)
                delay(1000L)
            }
        }
    }

    private fun observePreferencesForPrayer() {
        viewModelScope.launch {
            preferences.collect { p ->
                val sched = PrayerTimesCalculator.calculate(
                    latitude = p.latitude,
                    longitude = p.longitude,
                    timezoneOffsetHours = p.timezoneOffsetHours,
                    isHanafiAsr = p.isHanafiAsr
                )
                _prayerSchedule.value = sched
                _nextPrayer.value = PrayerTimesCalculator.computeNextPrayer(sched)
            }
        }
    }

    private fun observeConnectivityForAutoUpdate() {
        viewModelScope.launch {
            isOnline.collect { online ->
                if (!online) return@collect
                val savedPrefs = runCatching { prefsRepo.updatePreferences.first() }.getOrDefault(updatePrefs.value)
                if (!savedPrefs.autoCheckEnabled) return@collect
                if (!autoCheckedGitHubRelease) {
                    autoCheckedGitHubRelease = true
                    checkGitHubReleaseInternal(manual = false)
                }
                if (!autoCheckedForOnline && AppConfig.isUpdateSystemConfigured) {
                    autoCheckedForOnline = true
                    performUpdateSync(manual = false)
                }
            }
        }
    }

    // Navigation
    fun finishWelcome() {
        if (_currentScreen.value is AppScreen.Welcome) {
            _currentScreen.value = AppScreen.Splash
            viewModelScope.launch {
                runCatching { prefsRepo.markWelcomeScreenShown() }
            }
        }
    }

    fun finishSplash() {
        if (_currentScreen.value is AppScreen.Splash) {
            _currentScreen.value = AppScreen.Main
        }
    }

    fun selectTab(tab: TopDestination) {
        ttsHelper.stop()
        _selectedTab.value = tab
        _currentScreen.value = AppScreen.Main
    }

    fun openSurah(surahId: Int, initialAyah: Int = 1) {
        ttsHelper.stop()
        _currentScreen.value = AppScreen.SurahReader(surahId, initialAyah)
    }

    fun openPara(paraNumber: Int, initialAyahSurahId: Int = 0, initialAyahNumber: Int = 1) {
        ttsHelper.stop()
        _currentScreen.value = AppScreen.ParaReader(paraNumber, initialAyahSurahId, initialAyahNumber)
    }

    fun openDuas() {
        ttsHelper.stop()
        _currentScreen.value = AppScreen.Duas
    }

    fun openKidsMode() {
        ttsHelper.stop()
        _currentScreen.value = AppScreen.KidsMode
    }

    fun navigateBackToMain() {
        ttsHelper.stop()
        _currentScreen.value = AppScreen.Main
    }

    // Quran helpers
    fun getSurah(id: Int): Surah? = quranRepo.getSurahById(id)
    fun getParaAyahs(paraNumber: Int): List<Ayah> = quranRepo.getAyahsForPara(paraNumber)

    fun nextVerseOfDay() {
        _verseIndex.value = (_verseIndex.value + 1) % IslamicContent.verseOfDayRefs.size
    }

    fun currentVerseOfDay(): Ayah? {
        val state = _quranState.value
        if (state !is QuranLoadState.Ready) return null
        val ref = IslamicContent.verseOfDayRefs[_verseIndex.value % IslamicContent.verseOfDayRefs.size]
        val surah = state.surahs.firstOrNull { it.id == ref.surahId } ?: return state.surahs.firstOrNull()?.ayahs?.firstOrNull()
        return surah.ayahs.firstOrNull { it.numberInSurah == ref.ayahNumber } ?: surah.ayahs.firstOrNull()
    }

    fun updateSearchQuery(query: String) {
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch {
            delay(280L) // debounced offline search
            _searchResults.value = quranRepo.searchAyahs(query)
        }
    }

    // Bookmarks & Last Read
    fun toggleSurahBookmark(surah: Surah) {
        viewModelScope.launch {
            val exists = surahBookmarks.value.any { it.surahId == surah.id }
            if (exists) {
                dao.deleteSurahBookmark(surah.id)
            } else {
                dao.insertSurahBookmark(
                    SurahBookmarkEntity(
                        surahId = surah.id,
                        surahNameEn = surah.nameEnglish,
                        surahNameAr = surah.nameArabic
                    )
                )
            }
        }
    }

    fun toggleAyahBookmark(ayah: Ayah) {
        viewModelScope.launch {
            val exists = ayahBookmarks.value.any {
                it.surahId == ayah.surahId && it.ayahNumber == ayah.numberInSurah
            }
            if (exists) {
                dao.deleteAyahBookmark(ayah.surahId, ayah.numberInSurah)
            } else {
                dao.insertAyahBookmark(
                    AyahBookmarkEntity(
                        surahId = ayah.surahId,
                        ayahNumber = ayah.numberInSurah,
                        surahNameEn = ayah.surahNameEn,
                        arabicSnippet = ayah.arabic.take(72),
                        paraNumber = ayah.juz
                    )
                )
            }
        }
    }

    fun toggleDuaBookmark(duaId: String, title: String, category: String) {
        viewModelScope.launch {
            val exists = duaBookmarks.value.any { it.duaId == duaId }
            if (exists) {
                dao.deleteDuaBookmark(duaId)
            } else {
                dao.insertDuaBookmark(DuaBookmarkEntity(duaId, title, category))
            }
        }
    }

    fun markLastRead(surahId: Int, paraNumber: Int, ayahNumber: Int, mode: String) {
        viewModelScope.launch {
            prefsRepo.setLastRead(surahId, paraNumber, ayahNumber, mode)
        }
    }

    // Reading Preferences
    fun adjustQuranFontSp(delta: Int) {
        viewModelScope.launch {
            prefsRepo.adjustQuranArabicFontSp(delta)
        }
    }

    fun setFontScaleIndex(index: Int) {
        viewModelScope.launch { prefsRepo.setFontScaleIndex(index) }
    }

    fun toggleUrduTranslation() {
        viewModelScope.launch { prefsRepo.toggleShowUrdu() }
    }

    fun toggleEnglishTranslation() {
        viewModelScope.launch { prefsRepo.toggleShowEnglish() }
    }

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(enabled) }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { prefsRepo.setLanguage(code) }
    }

    fun setHanafiAsr(hanafi: Boolean) {
        viewModelScope.launch { prefsRepo.setHanafiAsr(hanafi) }
    }

    fun setTasbeehHaptic(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setTasbeehHaptic(enabled) }
    }

    fun setPrayerNotifications(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setPrayerNotifications(enabled) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { prefsRepo.setUserName(name) }
    }

    fun selectCity(city: OfflineCity) {
        viewModelScope.launch {
            prefsRepo.setLocation(city.name, city.country, city.latitude, city.longitude, city.timezoneOffsetHours)
        }
    }

    fun applyGpsLocation(location: Location) {
        viewModelScope.launch {
            val tzHours = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
            prefsRepo.setLocation(
                city = String.format(Locale.US, "GPS (%.2f, %.2f)", location.latitude, location.longitude),
                country = "Current Location",
                lat = location.latitude,
                lon = location.longitude,
                tzOffset = tzHours
            )
        }
    }

    // Quran playback preferences
    fun setQuranContinuousPlay(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setQuranContinuousPlay(enabled) }
    }

    fun setQuranAutoScroll(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setQuranAutoScroll(enabled) }
    }

    // Tasbeeh
    fun selectTasbeehPreset(index: Int) {
        viewModelScope.launch {
            prefsRepo.setTasbeehState(index, 0, preferences.value.tasbeehGoal, preferences.value.tasbeehUnlimited)
        }
    }

    fun setTasbeehTarget(goal: Int) {
        val safeGoal = goal.coerceIn(1, 100_000)
        viewModelScope.launch {
            prefsRepo.setTasbeehState(
                presetIndex = preferences.value.tasbeehPresetIndex,
                count = preferences.value.tasbeehCount,
                goal = safeGoal,
                unlimited = false
            )
        }
    }

    fun toggleTasbeehUnlimited() {
        val p = preferences.value
        viewModelScope.launch {
            prefsRepo.setTasbeehUnlimited(!p.tasbeehUnlimited)
        }
    }

    fun setTasbeehUnlimited(unlimited: Boolean) {
        viewModelScope.launch {
            prefsRepo.setTasbeehUnlimited(unlimited)
        }
    }

    fun cycleTasbeehGoal() {
        val goals = listOf(33, 99, 100)
        val currIdx = goals.indexOf(preferences.value.tasbeehGoal)
        val next = goals[(currIdx + 1) % goals.size]
        viewModelScope.launch {
            prefsRepo.setTasbeehState(
                preferences.value.tasbeehPresetIndex,
                preferences.value.tasbeehCount,
                next,
                unlimited = false
            )
        }
    }

    fun incrementTasbeeh(): Boolean {
        val p = preferences.value
        val newCount = p.tasbeehCount + 1
        val presetName = IslamicContent.dhikrPresets.getOrNull(p.tasbeehPresetIndex)?.name ?: "Dhikr"
        val justHitGoal = !p.tasbeehUnlimited && newCount == p.tasbeehGoal
        viewModelScope.launch {
            prefsRepo.setTasbeehState(p.tasbeehPresetIndex, newCount, p.tasbeehGoal, p.tasbeehUnlimited)
            if (justHitGoal) {
                dao.insertTasbeehSession(
                    TasbeehSessionEntity(
                        dhikrName = presetName,
                        count = newCount,
                        goal = p.tasbeehGoal
                    )
                )
            }
        }
        return justHitGoal
    }

    fun resetTasbeeh() {
        val p = preferences.value
        viewModelScope.launch {
            prefsRepo.setTasbeehState(p.tasbeehPresetIndex, 0, p.tasbeehGoal, p.tasbeehUnlimited)
        }
    }

    fun saveTasbeehSession(resetAfter: Boolean = true) {
        val p = preferences.value
        if (p.tasbeehCount <= 0) return
        val presetName = IslamicContent.dhikrPresets.getOrNull(p.tasbeehPresetIndex)?.name ?: "Dhikr"
        viewModelScope.launch {
            dao.insertTasbeehSession(
                TasbeehSessionEntity(
                    dhikrName = presetName,
                    count = p.tasbeehCount,
                    goal = if (p.tasbeehUnlimited) 0 else p.tasbeehGoal
                )
            )
            if (resetAfter) {
                prefsRepo.setTasbeehState(p.tasbeehPresetIndex, 0, p.tasbeehGoal, p.tasbeehUnlimited)
            }
        }
    }

    fun deleteTasbeehSession(id: Int) {
        viewModelScope.launch {
            dao.deleteTasbeehSessionById(id)
        }
    }

    fun clearAllTasbeehSessions() {
        viewModelScope.launch {
            dao.clearAllTasbeehSessions()
        }
    }

    // Kids Mode rewards
    fun completeKidsItem(itemId: String, category: String, stars: Int = 5) {
        viewModelScope.launch {
            val rowId = dao.insertKidsCompletedItem(
                KidsCompletedItemEntity(
                    itemId = itemId,
                    category = category,
                    starsEarned = stars
                )
            )
            if (rowId != -1L) {
                prefsRepo.addKidsStars(stars)
            }
        }
    }

    fun qiblaBearing(): Double {
        val p = preferences.value
        return QiblaCalculator.calculateBearing(p.latitude, p.longitude)
    }

    fun qiblaDistanceKm(): Double {
        val p = preferences.value
        return QiblaCalculator.calculateDistanceKm(p.latitude, p.longitude)
    }

    // Backup export
    suspend fun buildBackupJson(): String {
        return BackupExporter.buildJson(
            prefs = preferences.value,
            surahBookmarks = dao.getAllSurahBookmarks(),
            ayahBookmarks = dao.getAllAyahBookmarks(),
            duaBookmarks = dao.getAllDuaBookmarks(),
            tasbeehSessions = dao.getAllTasbeehSessions()
        )
    }

    // Multi-channel update preference toggles (isolated in noor_remote_theme DataStore)
    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateUpdatePreferences { it.copy(autoCheckEnabled = enabled) }
        }
    }

    fun setLiveContentSync(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateUpdatePreferences { it.copy(liveContentSyncEnabled = enabled) }
        }
    }

    fun setDynamicSettingsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateUpdatePreferences { it.copy(dynamicSettingsEnabled = enabled) }
        }
    }

    fun setPreferChromeFallback(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.updateUpdatePreferences { it.copy(preferChromeFallback = enabled) }
        }
    }

    /**
     * Direct Settings Update Check (Zero Popups / Zero Blocking Dialogs):
     * 1. Silently checks primary + failover version.json immediately.
     * 2. If only contentRevision is newer -> syncs & applies in-place without opening browser.
     * 3. If versionCode > BuildConfig.VERSION_CODE -> opens apkUrl/browserFallbackUrl directly in Chrome.
     * 4. If nothing is new or offline -> sets tiny inline status text and returns cleanly.
     */
    fun checkForUpdatesDirectly() {
        val existing = _availableRelease.value
        if (existing != null && _apkDownloadState.value !is ApkDownloadState.Idle) {
            _showUpdateDialog.value = true
            return
        }
        if (!_isCheckingRelease.value) {
            viewModelScope.launch {
                checkGitHubReleaseInternal(manual = true)
            }
        }
        if (AppConfig.isUpdateSystemConfigured && _updateSyncStatus.value !is UpdateSyncStatus.Checking) {
            viewModelScope.launch {
                performUpdateSync(manual = true)
            }
        }
    }

    private suspend fun checkGitHubReleaseInternal(manual: Boolean) {
        _isCheckingRelease.value = true
        val nowMs = System.currentTimeMillis()
        val result = GitHubReleaseUpdater.checkLatestRelease(
            context = getApplication(),
            isOnline = isOnline.value
        )
        _isCheckingRelease.value = false
        _releaseCheckResult.value = result

        val statusLabel = when (result) {
            is ReleaseCheckResult.UpdateAvailable -> "Update ${result.release.tagName}"
            is ReleaseCheckResult.UpToDate -> "Up to date"
            is ReleaseCheckResult.NoInternet -> "Offline"
            is ReleaseCheckResult.RateLimited -> "Rate limited"
            is ReleaseCheckResult.NoRelease -> "No release"
            is ReleaseCheckResult.Error -> "Check failed"
        }
        runCatching {
            prefsRepo.updateLiveContentState {
                it.copy(
                    lastCheckedEpochMs = nowMs,
                    lastSourceStatus = statusLabel
                )
            }
        }

        when (result) {
            is ReleaseCheckResult.UpdateAvailable -> {
                _availableRelease.value = result.release
                _showUpdateDialog.value = true
            }
            is ReleaseCheckResult.UpToDate -> {
                _availableRelease.value = null
                if (!manual) _showUpdateDialog.value = false
            }
            is ReleaseCheckResult.NoInternet,
            is ReleaseCheckResult.RateLimited,
            is ReleaseCheckResult.NoRelease,
            is ReleaseCheckResult.Error -> {
                // Never crash or block the app on failed update checks.
            }
        }
    }

    fun openUpdateDialog() {
        if (_availableRelease.value != null) {
            _showUpdateDialog.value = true
        }
    }

    fun dismissUpdateDialog() {
        val release = _availableRelease.value
        if (release?.isForceUpdate == true) return
        _showUpdateDialog.value = false
        if (_apkDownloadState.value is ApkDownloadState.Failed) {
            _apkDownloadState.value = ApkDownloadState.Idle
        }
    }

    fun startApkDownloadAndVerify() {
        val release = _availableRelease.value ?: return
        if (_apkDownloadState.value is ApkDownloadState.Downloading ||
            _apkDownloadState.value is ApkDownloadState.Verifying
        ) {
            return
        }
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _apkDownloadState.value = ApkDownloadState.Downloading(progress = 0f, bytesRead = 0L, totalBytes = release.apkSizeBytes)
            val appCtx = getApplication<Application>()
            val downloadResult = GitHubReleaseUpdater.downloadApkWithProgress(
                context = appCtx,
                release = release
            ) { bytesRead, totalBytes ->
                val progress = if (totalBytes > 0L) (bytesRead.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else -1f
                _apkDownloadState.value = ApkDownloadState.Downloading(progress, bytesRead, totalBytes)
            }

            downloadResult.onFailure { err ->
                _apkDownloadState.value = ApkDownloadState.Failed(
                    err.message ?: "Download failed. Please retry."
                )
                return@launch
            }

            val apkFile = downloadResult.getOrNull() ?: run {
                _apkDownloadState.value = ApkDownloadState.Failed("Downloaded APK file is unavailable.")
                return@launch
            }

            _apkDownloadState.value = ApkDownloadState.Verifying
            val verification = kotlinx.coroutines.withContext(Dispatchers.IO) {
                GitHubReleaseUpdater.verifyDownloadedApk(appCtx, apkFile)
            }

            when (verification) {
                is ApkVerificationResult.Valid -> {
                    if (GitHubReleaseUpdater.canRequestPackageInstalls(appCtx)) {
                        _apkDownloadState.value = ApkDownloadState.ReadyToInstall(verification.apkFile, verification.versionCode)
                    } else {
                        _apkDownloadState.value = ApkDownloadState.PermissionRequired(verification.apkFile, verification.versionCode)
                    }
                }
                is ApkVerificationResult.Invalid -> {
                    _apkDownloadState.value = ApkDownloadState.Failed(verification.reason)
                }
            }
        }
    }

    fun cancelApkDownload() {
        downloadJob?.cancel()
        downloadJob = null
        viewModelScope.launch(Dispatchers.IO) {
            GitHubReleaseUpdater.cleanupOldDownloads(getApplication())
        }
        _apkDownloadState.value = ApkDownloadState.Idle
    }

    fun onUnknownAppsPermissionReturned(granted: Boolean, apkFile: java.io.File, versionCode: Long) {
        _apkDownloadState.value = if (granted) {
            ApkDownloadState.ReadyToInstall(apkFile, versionCode)
        } else {
            ApkDownloadState.PermissionRequired(apkFile, versionCode)
        }
    }

    fun consumeOpenBrowserUrlEvent() {
        _openBrowserUrlEvent.value = null
    }

    fun openSafeInternalRoute(route: String) {
        when (route.trim().lowercase()) {
            "home" -> selectTab(TopDestination.HOME)
            "quran" -> selectTab(TopDestination.QURAN)
            "qibla" -> selectTab(TopDestination.QIBLA)
            "tasbeeh" -> selectTab(TopDestination.TASBEEH)
            "duas" -> openDuas()
            "kids", "kidsmode" -> openKidsMode()
            "settings" -> selectTab(TopDestination.SETTINGS)
        }
    }

    private suspend fun performUpdateSync(manual: Boolean) {
        if (manual) _updateSyncStatus.value = UpdateSyncStatus.Checking

        val nowMs = System.currentTimeMillis()
        val currentState = liveContentState.value
        val currentPrefs = updatePrefs.value
        val (installedCode, _) = GitHubUpdateChecker.getInstalledVersionInfo(getApplication())

        when (val fetch = GitHubUpdateChecker.fetchManifestWithFailover(isOnline.value)) {
            is ManifestFetchResult.Offline -> {
                prefsRepo.saveLiveContentState(
                    currentState.copy(lastCheckedEpochMs = nowMs, lastSourceStatus = "Offline")
                )
                if (manual) _updateSyncStatus.value = UpdateSyncStatus.Offline
            }

            is ManifestFetchResult.NotConfigured -> {
                if (manual) _updateSyncStatus.value = UpdateSyncStatus.NotConfigured
            }

            is ManifestFetchResult.Unavailable -> {
                prefsRepo.saveLiveContentState(
                    currentState.copy(lastCheckedEpochMs = nowMs, lastSourceStatus = fetch.reason)
                )
                if (manual) _updateSyncStatus.value = UpdateSyncStatus.Unavailable
            }

            is ManifestFetchResult.Success -> {
                val manifest = fetch.manifest
                val isNewContent = currentPrefs.liveContentSyncEnabled &&
                    manifest.contentRevision > currentState.lastContentRevision
                val contentPackJson = if (isNewContent && manifest.contentPackUrl.isNotEmpty()) {
                    GitHubUpdateChecker.fetchContentPackSafely(manifest.contentPackUrl)
                } else {
                    null
                }

                // Channel A: merge live config when contentRevision increased OR theme changed directly
                val themeChanged = currentPrefs.liveContentSyncEnabled &&
                    manifest.theme != null &&
                    manifest.theme != currentState.theme

                val updatedState = if (isNewContent || themeChanged) {
                    GitHubUpdateChecker.mergeIntoLiveState(
                        current = currentState,
                        manifest = manifest,
                        contentPackJson = contentPackJson,
                        sourceHost = fetch.sourceHost,
                        checkedAtMs = nowMs
                    )
                } else {
                    currentState.copy(
                        lastCheckedEpochMs = nowMs,
                        lastSourceStatus = if (fetch.sourceHost.isNotBlank()) "Live • ${fetch.sourceHost}" else "Live",
                        lastSourceHost = fetch.sourceHost,
                        latestRemoteVersionCode = if (manifest.versionCode > 0) manifest.versionCode else currentState.latestRemoteVersionCode,
                        latestRemoteVersionName = manifest.versionName.ifBlank { currentState.latestRemoteVersionName },
                        latestApkUrl = manifest.apkUrl.ifBlank { currentState.latestApkUrl },
                        latestBrowserFallbackUrl = manifest.browserFallbackUrl.ifBlank { currentState.latestBrowserFallbackUrl },
                        forceUpdate = manifest.forceUpdate
                    )
                }
                prefsRepo.saveLiveContentState(updatedState)

                // Channel B: compare unlimited integer versionCode against installed BuildConfig.VERSION_CODE
                val isNewApk = manifest.versionCode > installedCode
                val browserUrl = GitHubUpdateChecker.resolveApkBrowserUrl(
                    apkUrl = manifest.apkUrl,
                    browserFallbackUrl = manifest.browserFallbackUrl,
                    preferChromeFallback = currentPrefs.preferChromeFallback
                )

                if (manual) {
                    _updateSyncStatus.value = when {
                        isNewApk && browserUrl.isNotEmpty() -> {
                            _openBrowserUrlEvent.value = browserUrl
                            UpdateSyncStatus.OpeningBrowser(
                                manifest.versionName.ifBlank { "v${manifest.versionCode}" }
                            )
                        }
                        isNewContent -> UpdateSyncStatus.ContentUpdated(updatedState.lastContentRevision)
                        themeChanged -> UpdateSyncStatus.ContentUpdated(updatedState.lastContentRevision)
                        else -> UpdateSyncStatus.UpToDate
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        downloadJob?.cancel()
        networkMonitor.stop()
        ttsHelper.shutdown()
    }
}
