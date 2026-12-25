package com.mishkat.quran.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mishkat.quran.core.components.AudioMiniPlayer
import com.mishkat.quran.core.components.MishkatBottomNavBar
import com.mishkat.quran.core.backup.LocalJsonBackupManager
import com.mishkat.quran.core.components.MishkatNavigationRail
import com.mishkat.quran.core.integrity.QuranIntegrityValidator
import com.mishkat.quran.data.audio.AudioPlaybackController
import com.mishkat.quran.data.audio.OfflineAudioCacheManager
import com.mishkat.quran.data.prefs.PreferencesDataStore
import com.mishkat.quran.data.reminder.KhatmahReminderScheduler
import com.mishkat.quran.domain.model.AppTab
import com.mishkat.quran.domain.model.MishkatThemeMode
import com.mishkat.quran.domain.model.ReadingMode
import com.mishkat.quran.domain.model.UserPreferences
import com.mishkat.quran.domain.model.VerifiedReciters
import com.mishkat.quran.domain.repository.QuranRepository
import com.mishkat.quran.feature.audio.AudioScreen
import com.mishkat.quran.feature.audio.CommuteModeScreen
import com.mishkat.quran.feature.audio.OfflineDownloadManagerScreen
import com.mishkat.quran.feature.hifz.HifzQuizScreen
import com.mishkat.quran.feature.hifz.HifzSessionScreen
import com.mishkat.quran.feature.tajweed.TajweedGuideScreen
import com.mishkat.quran.feature.tools.AdhkarTasbihScreen
import com.mishkat.quran.feature.tools.HadithLibraryScreen
import com.mishkat.quran.feature.tools.PrayerQiblaScreen
import com.mishkat.quran.feature.tools.ReadingStatsScreen
import com.mishkat.quran.feature.home.HomeScreen
import com.mishkat.quran.feature.home.HomeViewModel
import com.mishkat.quran.feature.khatmah.KhatmahPlannerScreen
import com.mishkat.quran.feature.library.LibraryScreen
import com.mishkat.quran.feature.library.SettingsScreen
import com.mishkat.quran.feature.mushaf.MushafScreen
import com.mishkat.quran.feature.mushaf.MushafViewModel
import com.mishkat.quran.feature.onboarding.OnboardingScreen
import com.mishkat.quran.feature.search.PersistentSearchScreen
import com.mishkat.quran.feature.search.SearchViewModel
import com.mishkat.quran.feature.splash.SplashScreen
import kotlinx.coroutines.launch

@Composable
fun MishkatNavGraph(
    preferences: UserPreferences,
    preferencesDataStore: PreferencesDataStore,
    quranRepository: QuranRepository,
    backupManager: LocalJsonBackupManager,
    audioController: AudioPlaybackController,
    audioCacheManager: OfflineAudioCacheManager,
    integrityReport: QuranIntegrityValidator.IntegrityReport,
    onSelectTheme: (MishkatThemeMode) -> Unit,
    onSelectDailyWird: (Int) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onUpdateLastRead: (Int, String, Int, Int) -> Unit,
    onSelectAudioSurah: (Int) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onChangeReadingMode: (ReadingMode) -> Unit,
    onToggleCircadian: (Boolean) -> Unit,
    onChangeQiyamSpeed: (Float) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onCompleteOnboarding: suspend () -> Unit,
    onResetOnboarding: () -> Unit
) {
    val rootNavController = rememberNavController()
    val rootScope = rememberCoroutineScope()

    NavHost(
        navController = rootNavController,
        startDestination = MishkatDestination.Splash.route
    ) {
        composable(MishkatDestination.Splash.route) {
            SplashScreen(
                isNightTheme = preferences.themeMode.isDark,
                onFinished = {
                    val target = if (preferences.onboardingCompleted) {
                        MishkatDestination.MainShell.route
                    } else {
                        MishkatDestination.Onboarding.route
                    }
                    rootNavController.navigate(target) {
                        popUpTo(MishkatDestination.Splash.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(MishkatDestination.Onboarding.route) {
            OnboardingScreen(
                preferences = preferences,
                onSelectTheme = onSelectTheme,
                onSelectDailyWird = onSelectDailyWird,
                onUpdateReminder = onUpdateReminder,
                onComplete = {
                    rootScope.launch {
                        onCompleteOnboarding()
                        rootNavController.navigate(MishkatDestination.MainShell.route) {
                            popUpTo(MishkatDestination.Onboarding.route) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        composable(MishkatDestination.MainShell.route) {
            MainAdaptiveShell(
                preferences = preferences,
                preferencesDataStore = preferencesDataStore,
                quranRepository = quranRepository,
                backupManager = backupManager,
                audioController = audioController,
                audioCacheManager = audioCacheManager,
                integrityReport = integrityReport,
                onSelectTheme = onSelectTheme,
                onSelectDailyWird = onSelectDailyWird,
                onUpdateReminder = onUpdateReminder,
                onUpdateLastRead = onUpdateLastRead,
                onSelectAudioSurah = onSelectAudioSurah,
                onChangeFontSize = onChangeFontSize,
                onChangeReadingMode = onChangeReadingMode,
                onToggleCircadian = onToggleCircadian,
                onChangeQiyamSpeed = onChangeQiyamSpeed,
                onToggleTajweed = onToggleTajweed,
                onReplayOnboarding = {
                    onResetOnboarding()
                    rootNavController.navigate(MishkatDestination.Onboarding.route) {
                        popUpTo(MishkatDestination.MainShell.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}

@Composable
private fun MainAdaptiveShell(
    preferences: UserPreferences,
    preferencesDataStore: PreferencesDataStore,
    quranRepository: QuranRepository,
    backupManager: LocalJsonBackupManager,
    audioController: AudioPlaybackController,
    audioCacheManager: OfflineAudioCacheManager,
    integrityReport: QuranIntegrityValidator.IntegrityReport,
    onSelectTheme: (MishkatThemeMode) -> Unit,
    onSelectDailyWird: (Int) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onUpdateLastRead: (Int, String, Int, Int) -> Unit,
    onSelectAudioSurah: (Int) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onChangeReadingMode: (ReadingMode) -> Unit,
    onToggleCircadian: (Boolean) -> Unit,
    onChangeQiyamSpeed: (Float) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onReplayOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val useNavigationRail = LocalConfiguration.current.screenWidthDp >= 600
    var isReaderImmersive by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val isFullScreenSubRoute = currentRoute in setOf(
        MishkatDestination.Search.route,
        MishkatDestination.CommuteMode.route,
        MishkatDestination.DownloadManager.route,
        MishkatDestination.KhatmahPlanner.route,
        MishkatDestination.HifzSession.route,
        MishkatDestination.HifzQuiz.route,
        MishkatDestination.TajweedGuide.route,
        MishkatDestination.AdhkarTasbih.route,
        MishkatDestination.HadithLibrary.route,
        MishkatDestination.PrayerQibla.route,
        MishkatDestination.ReadingStats.route,
        MishkatDestination.Settings.route
    )
    val showChrome = !isFullScreenSubRoute && !(currentRoute == AppTab.MUSHAF.route && isReaderImmersive)

    val homeViewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(quranRepository))
    val searchViewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory(quranRepository))
    val mushafViewModel: MushafViewModel = viewModel(factory = MushafViewModel.Factory(quranRepository))

    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()
    val searchUiState by searchViewModel.uiState.collectAsStateWithLifecycle()
    val allSurahs by mushafViewModel.allSurahs.collectAsStateWithLifecycle()
    val khatmahMarker by mushafViewModel.khatmahMarker.collectAsStateWithLifecycle()
    val allBookmarks by quranRepository.observeAllBookmarks().collectAsStateWithLifecycle(initialValue = emptyList())
    val allTadabburNotes by quranRepository.observeAllTadabburNotes().collectAsStateWithLifecycle(initialValue = emptyList())
    val dueHifzReviews by quranRepository.observeDueHifzReviews(System.currentTimeMillis())
        .collectAsStateWithLifecycle(initialValue = emptyList())
    val audioState by audioController.state.collectAsStateWithLifecycle()
    val downloadState by audioCacheManager.state.collectAsStateWithLifecycle()

    val navigateToTab: (AppTab) -> Unit = { tab ->
        if (tab != AppTab.MUSHAF) isReaderImmersive = false
        tabNavController.navigate(tab.route) {
            popUpTo(tabNavController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showMiniPlayer = audioState.hasActiveSession &&
        currentRoute != AppTab.AUDIO.route &&
        currentRoute != MishkatDestination.CommuteMode.route &&
        !(currentRoute == AppTab.MUSHAF.route && isReaderImmersive)

    Scaffold(
        bottomBar = {
            Column {
                if (showMiniPlayer) {
                    AudioMiniPlayer(
                        state = audioState,
                        onOpenAudioHub = { navigateToTab(AppTab.AUDIO) },
                        onTogglePlayPause = audioController::togglePlayPause,
                        onPrevious = audioController::previousAyah,
                        onNext = audioController::nextAyah,
                        onDismiss = audioController::stopAndDismiss
                    )
                }
                if (showChrome && !useNavigationRail) {
                    MishkatBottomNavBar(
                        currentRoute = currentRoute,
                        onTabSelected = navigateToTab
                    )
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showChrome && useNavigationRail) {
                MishkatNavigationRail(
                    currentRoute = currentRoute,
                    onTabSelected = navigateToTab
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = tabNavController,
                    startDestination = AppTab.HOME.route
                ) {
                    composable(AppTab.HOME.route) {
                        HomeScreen(
                            preferences = preferences,
                            homeUiState = homeUiState,
                            integrityReport = integrityReport,
                            onOpenSearch = {
                                tabNavController.navigate(MishkatDestination.Search.route) { launchSingleTop = true }
                            },
                            onResumeReading = { surahId, ayahNumber, pageNumber ->
                                onUpdateLastRead(surahId, preferences.lastReadSurahNameArabic, ayahNumber, pageNumber)
                                navigateToTab(AppTab.MUSHAF)
                            },
                            onOpenSurahInMushaf = { surah ->
                                onUpdateLastRead(surah.id, surah.arabicName, 1, surah.startPage)
                                navigateToTab(AppTab.MUSHAF)
                            },
                            onPlaySurahInAudio = { surah ->
                                onSelectAudioSurah(surah.id)
                                audioController.playSurahAyah(surah, 1)
                                navigateToTab(AppTab.AUDIO)
                            },
                            onOpenKhatmah = {
                                tabNavController.navigate(MishkatDestination.KhatmahPlanner.route) { launchSingleTop = true }
                            },
                            onOpenHifz = {
                                tabNavController.navigate(MishkatDestination.HifzSession.route) { launchSingleTop = true }
                            },
                            onOpenLibrary = { navigateToTab(AppTab.LIBRARY) },
                            onOpenHifzQuiz = {
                                tabNavController.navigate(MishkatDestination.HifzQuiz.route) { launchSingleTop = true }
                            },
                            onOpenTajweedGuide = {
                                tabNavController.navigate(MishkatDestination.TajweedGuide.route) { launchSingleTop = true }
                            },
                            onOpenAdhkarTasbih = {
                                tabNavController.navigate(MishkatDestination.AdhkarTasbih.route) { launchSingleTop = true }
                            },
                            onOpenPrayerQibla = {
                                tabNavController.navigate(MishkatDestination.PrayerQibla.route) { launchSingleTop = true }
                            },
                            onOpenReadingStats = {
                                tabNavController.navigate(MishkatDestination.ReadingStats.route) { launchSingleTop = true }
                            }
                        )
                    }
                    composable(MishkatDestination.Search.route) {
                        PersistentSearchScreen(
                            uiState = searchUiState,
                            onQueryChange = searchViewModel::onQueryChange,
                            onFilterChange = searchViewModel::onFilterChange,
                            onClearQuery = searchViewModel::clearQuery,
                            onBack = { tabNavController.popBackStack() },
                            onSelectSurah = { surah ->
                                onUpdateLastRead(surah.id, surah.arabicName, 1, surah.startPage)
                                navigateToTab(AppTab.MUSHAF)
                            },
                            onSelectAyah = { match ->
                                onUpdateLastRead(match.ayah.surahId, match.surahNameArabic, match.ayah.ayahNumber, match.ayah.pageNumber)
                                navigateToTab(AppTab.MUSHAF)
                            },
                            onSelectPage = { surahId, surahName, ayahNumber, pageNumber ->
                                onUpdateLastRead(surahId, surahName, ayahNumber, pageNumber)
                                navigateToTab(AppTab.MUSHAF)
                            }
                        )
                    }
                    composable(AppTab.MUSHAF.route) {
                        MushafScreen(
                            preferences = preferences,
                            viewModel = mushafViewModel,
                            integrityReport = integrityReport,
                            onSelectTheme = onSelectTheme,
                            onChangeFontSize = onChangeFontSize,
                            onChangeReadingMode = onChangeReadingMode,
                            onToggleCircadian = onToggleCircadian,
                            onToggleTajweed = onToggleTajweed,
                            onOpenTajweedGuide = {
                                tabNavController.navigate(MishkatDestination.TajweedGuide.route) { launchSingleTop = true }
                            },
                            onChangeQiyamSpeed = onChangeQiyamSpeed,
                onToggleTajweed = onToggleTajweed,
                            onPersistLastRead = onUpdateLastRead,
                            activeAudioSurahId = if (audioState.hasActiveSession) audioState.currentSurahId else null,
                            activeAudioAyahNumber = if (audioState.hasActiveSession) audioState.currentAyahNumber else null,
                            onListenFromAyah = { surahId, ayahNumber ->
                                val surah = allSurahs.firstOrNull { it.id == surahId }
                                if (surah != null) audioController.playSurahAyah(surah, ayahNumber)
                                onSelectAudioSurah(surahId)
                                navigateToTab(AppTab.AUDIO)
                            },
                            onImmersiveChange = { isReaderImmersive = it },
                            onBackHome = { navigateToTab(AppTab.HOME) }
                        )
                    }
                    composable(AppTab.AUDIO.route) {
                        AudioScreen(
                            playbackState = audioState,
                            surahs = allSurahs,
                            onPlaySurah = { surah -> audioController.playSurahAyah(surah, 1) },
                            onTogglePlayPause = audioController::togglePlayPause,
                            onPreviousAyah = audioController::previousAyah,
                            onNextAyah = audioController::nextAyah,
                            onSelectReciter = audioController::selectReciter,
                            onSelectRepeatMode = audioController::setRepeatMode,
                            onChangeSilentPause = audioController::setSilentPauseSeconds,
                            onSelectSpeed = audioController::setPlaybackSpeed,
                            onSelectSleepTimer = audioController::setSleepTimer,
                            onOpenCommuteMode = {
                                tabNavController.navigate(MishkatDestination.CommuteMode.route) { launchSingleTop = true }
                            },
                            onOpenDownloadManager = {
                                tabNavController.navigate(MishkatDestination.DownloadManager.route) { launchSingleTop = true }
                            }
                        )
                    }
                    composable(MishkatDestination.CommuteMode.route) {
                        CommuteModeScreen(
                            playbackState = audioState,
                            onTogglePlayPause = audioController::togglePlayPause,
                            onPreviousAyah = audioController::previousAyah,
                            onNextAyah = audioController::nextAyah,
                            onPreviousSurah = {
                                val prev = allSurahs.firstOrNull { it.id == audioState.currentSurahId - 1 }
                                if (prev != null) audioController.playSurahAyah(prev, 1)
                            },
                            onNextSurah = {
                                val next = allSurahs.firstOrNull { it.id == audioState.currentSurahId + 1 }
                                if (next != null) audioController.playSurahAyah(next, 1)
                            },
                            onBack = { tabNavController.popBackStack() }
                        )
                    }
                    composable(MishkatDestination.DownloadManager.route) {
                        val activeReciter = VerifiedReciters.byId(audioState.currentReciterId)
                        OfflineDownloadManagerScreen(
                            reciterId = audioState.currentReciterId,
                            downloadState = downloadState,
                            surahs = allSurahs,
                            onRefresh = { scope.launch { audioCacheManager.refreshStats(activeReciter.id, allSurahs) } },
                            onDownloadSurah = { surah -> scope.launch { audioCacheManager.downloadSurah(activeReciter, surah) } },
                            onDownloadJuz = { juz ->
                                scope.launch {
                                    val ayahs = quranRepository.getAyahsByJuz(juz)
                                    audioCacheManager.downloadJuz(activeReciter, juz, ayahs)
                                }
                            },
                            onDeleteSurah = { surah -> scope.launch { audioCacheManager.deleteSurahCache(activeReciter.id, surah) } },
                            onClearAll = { scope.launch { audioCacheManager.clearAllCache() } },
                            onBack = { tabNavController.popBackStack() }
                        )
                    }
                    composable(MishkatDestination.KhatmahPlanner.route) {
                        KhatmahPlannerScreen(
                            preferences = preferences,
                            onSelectDuration = { days, dailyPages ->
                                scope.launch { preferencesDataStore.setKhatmahTargetDays(days, dailyPages) }
                            },
                            onChangeCustomDailyPages = onSelectDailyWird,
                            onMarkWirdDone = { nextStartPage, completedPages ->
                                scope.launch {
                                    val todayEpoch = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)
                                    val newStreak = if (preferences.khatmahLastCompletedEpochDay == todayEpoch) {
                                        preferences.khatmahStreakDays
                                    } else {
                                        preferences.khatmahStreakDays + 1
                                    }
                                    preferencesDataStore.markKhatmahWirdDone(nextStartPage, completedPages, newStreak, todayEpoch)
                                }
                            },
                            onToggleMercyStreak = { enabled ->
                                scope.launch { preferencesDataStore.setMercyStreakEnabled(enabled) }
                            },
                            onToggleExcusedToday = { excused ->
                                scope.launch { preferencesDataStore.setExcusedToday(excused) }
                            },
                            onUpdateReminder = { enabled, hour, minute ->
                                onUpdateReminder(enabled, hour, minute)
                                KhatmahReminderScheduler.scheduleDailyReminder(context, enabled, hour, minute)
                            },
                            onBack = { tabNavController.popBackStack() }
                        )
                    }
                    composable(MishkatDestination.HifzSession.route) {
                        HifzSessionScreen(
                            surahs = allSurahs,
                            dueReviews = dueHifzReviews,
                            hifzNewPortion = preferences.hifzNewPortion,
                            hifzNearReview = preferences.hifzNearReview,
                            hifzFarReview = preferences.hifzFarReview,
                            onSaveHifzPlan = { newP, nearR, farR ->
                                scope.launch { preferencesDataStore.setHifzPlan(newP, nearR, farR) }
                            },
                            onOpenQuiz = {
                                tabNavController.navigate(MishkatDestination.HifzQuiz.route) { launchSingleTop = true }
                            },
                            quranRepository = quranRepository,
                            onBack = { tabNavController.popBackStack() }
                        )
                    }
                    composable(MishkatDestination.HifzQuiz.route) {
                        HifzQuizScreen(
                            surahs = allSurahs,
                            quranRepository = quranRepository,
                            onBack = { tabNavController.popBackStack() }
                        )
                    }
                    composable(MishkatDestination.TajweedGuide.route) {
                        TajweedGuideScreen(
                            isDark = preferences.themeMode.isDark,
                            quranRepository = quranRepository,
                            onBack = { tabNavController.popBackStack() }
                        )
                    }
                    composable(MishkatDestination.AdhkarTasbih.route) {
                        AdhkarTasbihScreen(
                            onOpenHadith = {
                                tabNavController.navigate(MishkatDestination.HadithLibrary.route) { launchSingleTop = true }
                            },
                            onBack = { tabNavController.popBackStack() }
                        )
                    }
                    composable(MishkatDestination.HadithLibrary.route) {
                        HadithLibraryScreen(onBack = { tabNavController.popBackStack() })
                    }
                    composable(MishkatDestination.PrayerQibla.route) {
                        PrayerQiblaScreen(onBack = { tabNavController.popBackStack() })
                    }
                    composable(MishkatDestination.ReadingStats.route) {
                        ReadingStatsScreen(
                            preferences = preferences,
                            bookmarksCount = allBookmarks.size,
                            tadabburNotesCount = allTadabburNotes.size,
                            dueHifzCount = dueHifzReviews.size,
                            onBack = { tabNavController.popBackStack() }
                        )
                    }
                    composable(AppTab.LIBRARY.route) {
                        LibraryScreen(
                            surahs = allSurahs,
                            bookmarks = allBookmarks,
                            khatmahMarker = khatmahMarker,
                            tadabburNotes = allTadabburNotes,
                            quranRepository = quranRepository,
                            onJumpToAyah = { surahId, sName, ayahNum, pageNum ->
                                onUpdateLastRead(surahId, sName, ayahNum, pageNum)
                                navigateToTab(AppTab.MUSHAF)
                            },
                            onDeleteBookmark = { bm -> scope.launch { quranRepository.removeBookmark(bm) } },
                            onUpdateNote = { note, text -> scope.launch { quranRepository.updateTadabburNote(note, text) } },
                            onDeleteNote = { note -> scope.launch { quranRepository.deleteTadabburNote(note) } },
                            onOpenKhatmah = {
                                tabNavController.navigate(MishkatDestination.KhatmahPlanner.route) { launchSingleTop = true }
                            },
                            onOpenHifz = {
                                tabNavController.navigate(MishkatDestination.HifzSession.route) { launchSingleTop = true }
                            },
                            onOpenSettings = {
                                tabNavController.navigate(MishkatDestination.Settings.route) { launchSingleTop = true }
                            }
                        )
                    }
                    composable(MishkatDestination.Settings.route) {
                        SettingsScreen(
                            preferences = preferences,
                            integrityReport = integrityReport,
                            backupManager = backupManager,
                            onSelectTheme = onSelectTheme,
                            onToggleCircadian = onToggleCircadian,
                            onToggleTajweed = onToggleTajweed,
                            onOpenTajweedGuide = {
                                tabNavController.navigate(MishkatDestination.TajweedGuide.route) { launchSingleTop = true }
                            },
                            onChangeFontSize = onChangeFontSize,
                            onChangeReadingMode = onChangeReadingMode,

                            onSelectDefaultReciter = { reciterId ->
                                audioController.selectReciter(reciterId)
                                scope.launch { preferencesDataStore.setDefaultReciterId(reciterId) }
                            },
                            onOpenDownloads = {
                                tabNavController.navigate(MishkatDestination.DownloadManager.route) { launchSingleTop = true }
                            },
                            onUpdateReminder = { enabled, hour, minute ->
                                onUpdateReminder(enabled, hour, minute)
                                KhatmahReminderScheduler.scheduleDailyReminder(context, enabled, hour, minute)
                            },
                            onToggleMercyStreak = { enabled ->
                                scope.launch { preferencesDataStore.setMercyStreakEnabled(enabled) }
                            },
                            onToggleExcusedToday = { excused ->
                                scope.launch { preferencesDataStore.setExcusedToday(excused) }
                            },
                            onOpenKhatmah = {
                                tabNavController.navigate(MishkatDestination.KhatmahPlanner.route) { launchSingleTop = true }
                            },
                            onChangeDefaultHifzMask = { fullMask ->
                                scope.launch { preferencesDataStore.setDefaultHifzFullMask(fullMask) }
                            },
                            onToggleHifzReminders = { enabled ->
                                scope.launch { preferencesDataStore.setHifzRemindersEnabled(enabled) }
                            },
                            onOpenHifz = {
                                tabNavController.navigate(MishkatDestination.HifzSession.route) { launchSingleTop = true }
                            },
                            onReplayOnboarding = onReplayOnboarding,
                            onBack = { tabNavController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
