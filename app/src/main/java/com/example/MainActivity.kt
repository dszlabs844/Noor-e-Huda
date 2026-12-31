package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.core.net.toUri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.AdManager
import com.example.core.ApkDownloadState
import com.example.core.AudioPlaybackState
import com.example.core.GitHubReleaseUpdater
import com.example.data.content.IslamicContent
import com.example.ui.AppScreen
import com.example.ui.MainViewModel
import com.example.ui.QuranLoadState
import com.example.ui.TopDestination
import com.example.ui.components.BannerAdSlot
import com.example.ui.components.GitHubUpdateDialog
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KidsModeScreen
import com.example.ui.screens.ParaReaderScreen
import com.example.ui.screens.QuranListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbeehQiblaScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.NoorEHudaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoorEHudaRoot()
        }
    }
}

private data class NavItemSpec(
    val destination: TopDestination,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItemSpec(TopDestination.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    NavItemSpec(TopDestination.QURAN, R.string.nav_quran, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    NavItemSpec(TopDestination.QIBLA, R.string.nav_qibla, Icons.Filled.Explore, Icons.Outlined.Explore),
    NavItemSpec(TopDestination.TASBEEH, R.string.nav_tasbeeh, Icons.Filled.TouchApp, Icons.Outlined.TouchApp),
    NavItemSpec(TopDestination.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun NoorEHudaRoot(vm: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val activity = context as? Activity

    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val remoteTheme by vm.remoteTheme.collectAsStateWithLifecycle()
    val liveContent by vm.liveContentState.collectAsStateWithLifecycle()
    val updatePrefs by vm.updatePrefs.collectAsStateWithLifecycle()
    val updateSyncStatus by vm.updateSyncStatus.collectAsStateWithLifecycle()
    val openBrowserUrl by vm.openBrowserUrlEvent.collectAsStateWithLifecycle()
    val availableRelease by vm.availableRelease.collectAsStateWithLifecycle()
    val showUpdateDialog by vm.showUpdateDialog.collectAsStateWithLifecycle()
    val apkDownloadState by vm.apkDownloadState.collectAsStateWithLifecycle()
    val releaseCheckResult by vm.releaseCheckResult.collectAsStateWithLifecycle()
    val isCheckingRelease by vm.isCheckingRelease.collectAsStateWithLifecycle()
    val isOnline by vm.isOnline.collectAsStateWithLifecycle()
    val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val quranState by vm.quranState.collectAsStateWithLifecycle()
    val schedule by vm.prayerSchedule.collectAsStateWithLifecycle()
    val nextPrayer by vm.nextPrayer.collectAsStateWithLifecycle()
    val verseIndex by vm.verseIndex.collectAsStateWithLifecycle()
    val surahBookmarks by vm.surahBookmarks.collectAsStateWithLifecycle()
    val ayahBookmarks by vm.ayahBookmarks.collectAsStateWithLifecycle()
    val duaBookmarks by vm.duaBookmarks.collectAsStateWithLifecycle()
    val recentSessions by vm.recentTasbeehSessions.collectAsStateWithLifecycle()
    val kidsCompleted by vm.kidsCompletedItems.collectAsStateWithLifecycle()
    val searchResults by vm.searchResults.collectAsStateWithLifecycle()
    val playingAudioKey by vm.ttsHelper.playingKey.collectAsStateWithLifecycle()
    val audioPlaybackState by vm.ttsHelper.playbackState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Pause recitation cleanly when app enters background, while surviving screen rotation.
    DisposableEffect(lifecycleOwner, activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && activity?.isChangingConfigurations != true) {
                vm.ttsHelper.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(audioPlaybackState) {
        val err = audioPlaybackState as? AudioPlaybackState.Error ?: return@LaunchedEffect
        Toast.makeText(context, err.message, Toast.LENGTH_SHORT).show()
    }

    var pendingInstallFile by remember { mutableStateOf<Pair<java.io.File, Long>?>(null) }
    var autoLaunchedInstallerVersion by rememberSaveable { mutableStateOf<Long?>(null) }

    val launchApkInstaller: (java.io.File) -> Unit = { apkFile ->
        runCatching {
            context.startActivity(GitHubReleaseUpdater.createInstallIntent(context, apkFile))
        }
    }

    val unknownAppsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val pending = pendingInstallFile
        if (pending != null) {
            val granted = GitHubReleaseUpdater.canRequestPackageInstalls(context)
            vm.onUnknownAppsPermissionReturned(granted, pending.first, pending.second)
            if (granted) {
                pendingInstallFile = null
                autoLaunchedInstallerVersion = pending.second
                launchApkInstaller(pending.first)
            }
        }
    }

    // Auto-launch installer once per verified APK version (avoids re-opening on screen rotation).
    LaunchedEffect(apkDownloadState) {
        val ready = apkDownloadState as? ApkDownloadState.ReadyToInstall ?: return@LaunchedEffect
        if (autoLaunchedInstallerVersion == ready.versionCode) return@LaunchedEffect
        if (GitHubReleaseUpdater.canRequestPackageInstalls(context)) {
            autoLaunchedInstallerVersion = ready.versionCode
            launchApkInstaller(ready.apkFile)
        } else {
            pendingInstallFile = ready.apkFile to ready.versionCode
            vm.onUnknownAppsPermissionReturned(false, ready.apkFile, ready.versionCode)
        }
    }

    val isRtl = IslamicContent.supportedLanguages.firstOrNull { it.first == prefs.languageCode }?.third == true
    val effectiveDarkTheme = when (remoteTheme.mode.lowercase()) {
        "dark" -> true
        "light" -> false
        else -> prefs.darkTheme
    }

    LaunchedEffect(isOnline) {
        if (isOnline) {
            AdManager.ensureInitialized(context, true)
        }
    }

    // Channel B: open direct APK URL (or browserFallbackUrl) immediately in Chrome/external browser — zero login, zero popup.
    LaunchedEffect(openBrowserUrl) {
        val target = openBrowserUrl ?: return@LaunchedEffect
        vm.consumeOpenBrowserUrlEvent()
        if (target.startsWith("https://")) {
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, target.toUri()))
            }
        }
    }

    NoorEHudaTheme(
        darkTheme = effectiveDarkTheme,
        isRtl = isRtl,
        languageCode = prefs.languageCode,
        remoteTheme = remoteTheme
    ) {
        Crossfade(
            targetState = currentScreen,
            animationSpec = tween(durationMillis = 550),
            label = "screen_transition"
        ) { screen ->
            when (screen) {
                is AppScreen.Welcome -> {
                    WelcomeScreen(onOpened = vm::finishWelcome)
                }

                is AppScreen.Splash -> {
                    SplashScreen(onFinished = vm::finishSplash)
                }

                is AppScreen.Main -> {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        val useRail = maxWidth >= 700.dp

                        val mainContent: @Composable (Modifier) -> Unit = { contentModifier ->
                            Box(
                                modifier = contentModifier.fillMaxSize(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .widthIn(max = 840.dp)
                                ) {
                                    val verseOfDay = if (quranState is QuranLoadState.Ready && verseIndex >= 0) {
                                        vm.currentVerseOfDay()
                                    } else null

                                    when (selectedTab) {
                                        TopDestination.HOME -> HomeScreen(
                                            prefs = prefs,
                                            schedule = schedule,
                                            nextPrayer = nextPrayer,
                                            verseOfDay = verseOfDay,
                                            qiblaBearing = vm.qiblaBearing(),
                                            onOpenKidsMode = vm::openKidsMode,
                                            onOpenQibla = { vm.selectTab(TopDestination.QIBLA) },
                                            onOpenTasbeeh = { vm.selectTab(TopDestination.TASBEEH) },
                                            onOpenDuas = vm::openDuas,
                                            onOpenQuran = { vm.selectTab(TopDestination.QURAN) },
                                            onNextVerse = vm::nextVerseOfDay,
                                            onOpenVerseInReader = { sId, aNum ->
                                                AdManager.showInterstitialThen(activity, isOnline) {
                                                    vm.openSurah(sId, aNum)
                                                }
                                            },
                                            remoteTheme = remoteTheme,
                                            liveContent = liveContent
                                        )

                                        TopDestination.QURAN -> QuranListScreen(
                                            quranState = quranState,
                                            prefs = prefs,
                                            surahBookmarks = surahBookmarks,
                                            ayahBookmarks = ayahBookmarks,
                                            searchResults = searchResults,
                                            onSearchQueryChange = vm::updateSearchQuery,
                                            onOpenSurah = { sId, aNum ->
                                                AdManager.showInterstitialThen(activity, isOnline) {
                                                    vm.openSurah(sId, aNum)
                                                }
                                            },
                                            onOpenPara = { pNum, sId, aNum ->
                                                AdManager.showInterstitialThen(activity, isOnline) {
                                                    vm.openPara(pNum, sId, aNum)
                                                }
                                            },
                                            onToggleSurahBookmark = vm::toggleSurahBookmark
                                        )

                                        TopDestination.QIBLA -> TasbeehQiblaScreen(
                                            initialTab = 1,
                                            onTabChange = { tab ->
                                                vm.selectTab(if (tab == 0) TopDestination.TASBEEH else TopDestination.QIBLA)
                                            },
                                            prefs = prefs,
                                            recentSessions = recentSessions,
                                            qiblaBearing = vm.qiblaBearing(),
                                            qiblaDistanceKm = vm.qiblaDistanceKm(),
                                            onSelectPreset = vm::selectTasbeehPreset,
                                            onSetTarget = vm::setTasbeehTarget,
                                            onToggleUnlimited = vm::toggleTasbeehUnlimited,
                                            onIncrementTasbeeh = vm::incrementTasbeeh,
                                            onResetTasbeeh = vm::resetTasbeeh,
                                            onSaveSession = vm::saveTasbeehSession,
                                            onDeleteSession = vm::deleteTasbeehSession,
                                            onSelectCity = vm::selectCity,
                                            onGpsLocation = vm::applyGpsLocation,
                                            onAfterGoalDismiss = {
                                                AdManager.showInterstitialThen(activity, isOnline) {}
                                            }
                                        )

                                        TopDestination.TASBEEH -> TasbeehQiblaScreen(
                                            initialTab = 0,
                                            onTabChange = { tab ->
                                                vm.selectTab(if (tab == 0) TopDestination.TASBEEH else TopDestination.QIBLA)
                                            },
                                            prefs = prefs,
                                            recentSessions = recentSessions,
                                            qiblaBearing = vm.qiblaBearing(),
                                            qiblaDistanceKm = vm.qiblaDistanceKm(),
                                            onSelectPreset = vm::selectTasbeehPreset,
                                            onSetTarget = vm::setTasbeehTarget,
                                            onToggleUnlimited = vm::toggleTasbeehUnlimited,
                                            onIncrementTasbeeh = vm::incrementTasbeeh,
                                            onResetTasbeeh = vm::resetTasbeeh,
                                            onSaveSession = vm::saveTasbeehSession,
                                            onDeleteSession = vm::deleteTasbeehSession,
                                            onSelectCity = vm::selectCity,
                                            onGpsLocation = vm::applyGpsLocation,
                                            onAfterGoalDismiss = {
                                                AdManager.showInterstitialThen(activity, isOnline) {}
                                            }
                                        )

                                        TopDestination.SETTINGS -> SettingsScreen(
                                            prefs = prefs,
                                            liveContent = liveContent,
                                            updatePrefs = updatePrefs,
                                            updateSyncStatus = updateSyncStatus,
                                            savedTasbeehCount = recentSessions.size,
                                            remoteTheme = remoteTheme,
                                            onSetDarkTheme = vm::setDarkTheme,
                                            onSetLanguage = vm::setLanguage,
                                            onSetFontScale = vm::setFontScaleIndex,
                                            onToggleUrdu = vm::toggleUrduTranslation,
                                            onToggleEnglish = vm::toggleEnglishTranslation,
                                            onSetQuranContinuousPlay = vm::setQuranContinuousPlay,
                                            onSetQuranAutoScroll = vm::setQuranAutoScroll,
                                            onSetTasbeehTarget = vm::setTasbeehTarget,
                                            onSetTasbeehUnlimited = vm::setTasbeehUnlimited,
                                            onClearTasbeehHistory = vm::clearAllTasbeehSessions,
                                            onSetPrayerNotifications = vm::setPrayerNotifications,
                                            onSetTasbeehHaptic = vm::setTasbeehHaptic,
                                            onSetHanafiAsr = vm::setHanafiAsr,
                                            onSetUserName = vm::setUserName,
                                            onSelectCity = vm::selectCity,
                                            onBuildBackupJson = vm::buildBackupJson,
                                            onCheckUpdates = vm::checkForUpdatesDirectly,
                                            onSetAutoCheckUpdates = vm::setAutoCheckUpdates,
                                            onSetLiveContentSync = vm::setLiveContentSync,
                                            onSetDynamicSettingsEnabled = vm::setDynamicSettingsEnabled,
                                            onSetPreferChromeFallback = vm::setPreferChromeFallback,
                                            onOpenInternalRoute = vm::openSafeInternalRoute,
                                            availableRelease = availableRelease,
                                            releaseCheckResult = releaseCheckResult,
                                            isCheckingRelease = isCheckingRelease
                                        )
                                    }
                                }
                            }
                        }

                        if (useRail) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .windowInsetsPadding(WindowInsets.safeDrawing)
                            ) {
                                NavigationRail(
                                    modifier = Modifier.fillMaxHeight(),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    navItems.forEach { item ->
                                        val selected = selectedTab == item.destination
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { vm.selectTab(item.destination) },
                                            icon = {
                                                val showBadge = item.destination == TopDestination.SETTINGS && availableRelease != null
                                                BadgedBox(
                                                    badge = { if (showBadge) Badge() }
                                                ) {
                                                    Icon(
                                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                        contentDescription = stringResource(item.labelRes)
                                                    )
                                                }
                                            },
                                            label = { Text(stringResource(item.labelRes)) },
                                            modifier = Modifier.testTag("nav_${item.destination.route}")
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    mainContent(Modifier.weight(1f))
                                    BannerAdSlot(isOnline = isOnline)
                                }
                            }
                        } else {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                contentWindowInsets = WindowInsets.safeDrawing,
                                bottomBar = {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    ) {
                                        BannerAdSlot(isOnline = isOnline)
                                        NavigationBar(
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                            tonalElevation = 2.dp
                                        ) {
                                            navItems.forEach { item ->
                                                val selected = selectedTab == item.destination
                                                NavigationBarItem(
                                                    selected = selected,
                                                    onClick = { vm.selectTab(item.destination) },
                                                    icon = {
                                                        val showBadge = item.destination == TopDestination.SETTINGS && availableRelease != null
                                                        BadgedBox(
                                                            badge = { if (showBadge) Badge() }
                                                        ) {
                                                            Icon(
                                                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                                                contentDescription = stringResource(item.labelRes)
                                                            )
                                                        }
                                                    },
                                                    label = { Text(stringResource(item.labelRes)) },
                                                    modifier = Modifier.testTag("nav_${item.destination.route}")
                                                )
                                            }
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                mainContent(Modifier.padding(innerPadding))
                            }
                        }
                    }
                }

                is AppScreen.SurahReader -> {
                    val surah = vm.getSurah(screen.surahId)
                    if (surah != null) {
                        SurahReaderScreen(
                            surah = surah,
                            initialAyah = screen.initialAyah,
                            prefs = prefs,
                            isSurahBookmarked = surahBookmarks.any { it.surahId == surah.id },
                            ayahBookmarks = ayahBookmarks,
                            playingAudioKey = playingAudioKey,
                            onBack = vm::navigateBackToMain,
                            onToggleSurahBookmark = { vm.toggleSurahBookmark(surah) },
                            onToggleAyahBookmark = vm::toggleAyahBookmark,
                            onMarkLastRead = { sId, pNum, aNum -> vm.markLastRead(sId, pNum, aNum, "surah") },
                            onAdjustFont = vm::adjustQuranFontSp,
                            onToggleUrdu = vm::toggleUrduTranslation,
                            onToggleEnglish = vm::toggleEnglishTranslation,
                            onToggleContinuousPlay = { vm.setQuranContinuousPlay(!prefs.quranContinuousPlay) },
                            onToggleAutoScroll = { vm.setQuranAutoScroll(!prefs.quranAutoScroll) },
                            onPlayAudio = { key, ar, en, onComplete ->
                                vm.ttsHelper.setOnUtteranceCompleted { finishedKey ->
                                    if (finishedKey == key) onComplete?.invoke()
                                }
                                vm.ttsHelper.play(key, ar, en)
                            },
                            onStopAudio = { vm.ttsHelper.stop() },
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        )
                    } else {
                        LaunchedEffect(Unit) { vm.navigateBackToMain() }
                    }
                }

                is AppScreen.ParaReader -> {
                    val ayahs = vm.getParaAyahs(screen.paraNumber)
                    val title = IslamicContent.paraMetadata.getOrNull(screen.paraNumber - 1)?.second
                        ?: "Para ${screen.paraNumber}"
                    ParaReaderScreen(
                        paraNumber = screen.paraNumber,
                        paraTitle = title,
                        ayahs = ayahs,
                        initialSurahId = screen.initialAyahSurahId,
                        initialAyahNumber = screen.initialAyahNumber,
                        prefs = prefs,
                        ayahBookmarks = ayahBookmarks,
                        playingAudioKey = playingAudioKey,
                        onBack = vm::navigateBackToMain,
                        onToggleAyahBookmark = vm::toggleAyahBookmark,
                        onMarkLastRead = { sId, pNum, aNum -> vm.markLastRead(sId, pNum, aNum, "para") },
                        onAdjustFont = vm::adjustQuranFontSp,
                        onToggleUrdu = vm::toggleUrduTranslation,
                        onToggleEnglish = vm::toggleEnglishTranslation,
                        onToggleContinuousPlay = { vm.setQuranContinuousPlay(!prefs.quranContinuousPlay) },
                        onToggleAutoScroll = { vm.setQuranAutoScroll(!prefs.quranAutoScroll) },
                        onPlayAudio = { key, ar, en, onComplete ->
                            vm.ttsHelper.setOnUtteranceCompleted { finishedKey ->
                                if (finishedKey == key) onComplete?.invoke()
                            }
                            vm.ttsHelper.play(key, ar, en)
                        },
                        onStopAudio = { vm.ttsHelper.stop() },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    )
                }

                is AppScreen.Duas -> {
                    DuasScreen(
                        duaBookmarks = duaBookmarks,
                        playingAudioKey = playingAudioKey,
                        onBack = vm::navigateBackToMain,
                        onToggleBookmark = vm::toggleDuaBookmark,
                        onPlayAudio = { key, ar, en ->
                            vm.ttsHelper.setOnUtteranceCompleted(null)
                            vm.ttsHelper.togglePlay(key, ar, en)
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    )
                }

                is AppScreen.KidsMode -> {
                    KidsModeScreen(
                        stars = prefs.kidsStars,
                        completedItems = kidsCompleted,
                        playingAudioKey = playingAudioKey,
                        onExitKidsMode = vm::navigateBackToMain,
                        onOpenQuran = { vm.selectTab(TopDestination.QURAN) },
                        onCompleteItem = vm::completeKidsItem,
                        onPlayAudio = { key, ar, en ->
                            vm.ttsHelper.setOnUtteranceCompleted(null)
                            vm.ttsHelper.togglePlay(key, ar, en)
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    )
                }
            }
        }

        val activeRelease = availableRelease
        if (activeRelease != null && (showUpdateDialog || activeRelease.isForceUpdate)) {
            GitHubUpdateDialog(
                release = activeRelease,
                downloadState = apkDownloadState,
                onUpdateClick = vm::startApkDownloadAndVerify,
                onLaterClick = vm::dismissUpdateDialog,
                onCancelDownload = vm::cancelApkDownload,
                onGrantPermissionAndInstall = { file, versionCode ->
                    pendingInstallFile = file to versionCode
                    runCatching {
                        unknownAppsLauncher.launch(
                            GitHubReleaseUpdater.createUnknownAppsSettingsIntent(context)
                        )
                    }
                },
                onInstallVerifiedApk = { file ->
                    if (GitHubReleaseUpdater.canRequestPackageInstalls(context)) {
                        launchApkInstaller(file)
                    } else {
                        pendingInstallFile = file to activeRelease.buildNumber.toLong()
                        runCatching {
                            unknownAppsLauncher.launch(
                                GitHubReleaseUpdater.createUnknownAppsSettingsIntent(context)
                            )
                        }
                    }
                }
            )
        }
    }
}
