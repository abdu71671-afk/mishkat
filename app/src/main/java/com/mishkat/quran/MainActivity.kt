package com.mishkat.quran

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mishkat.quran.core.integrity.QuranIntegrityValidator
import com.mishkat.quran.core.theme.MishkatTheme
import com.mishkat.quran.domain.model.MishkatThemeMode
import com.mishkat.quran.domain.model.UserPreferences
import com.mishkat.quran.navigation.MishkatNavGraph
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as MishkatApplication

        setContent {
            // لا نُفترض false مطلقًا قبل قراءة القيمة الحقيقية من DataStore
            val loadedPreferences: UserPreferences? by app.preferencesDataStore.userPreferences
                .map<UserPreferences, UserPreferences?> { it }
                .collectAsStateWithLifecycle(initialValue = null)
            val onboardingCompleted: Boolean? by app.preferencesDataStore.userPreferences
                .map<UserPreferences, Boolean?> { it.onboardingCompleted }
                .collectAsStateWithLifecycle(initialValue = null)
            val scope = rememberCoroutineScope()

            var integrityReport by remember {
                mutableStateOf(
                    QuranIntegrityValidator.IntegrityReport(
                        status = QuranIntegrityValidator.Status.DATABASE_NOT_FOUND,
                        observedSurahCount = 0,
                        observedAyahCount = 0,
                        observedSha256 = null,
                        expectedSha256 = null
                    )
                )
            }

            LaunchedEffect(Unit) {
                integrityReport = app.quranRepository.verifyDatabaseIntegrity()
            }

            val prefs = loadedPreferences
            val onboardingFlag = onboardingCompleted
            MishkatTheme(
                themeMode = prefs?.themeMode ?: MishkatThemeMode.WARM_PARCHMENT,
                circadianPaperMode = prefs?.circadianPaperMode ?: false
            ) {
                if (prefs == null || onboardingFlag == null) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {}
                } else {
                    MishkatNavGraph(
                        preferences = prefs.copy(onboardingCompleted = onboardingFlag),
                        preferencesDataStore = app.preferencesDataStore,
                        quranRepository = app.quranRepository,
                        backupManager = app.backupManager,
                        audioController = app.audioController,
                        audioCacheManager = app.audioCacheManager,
                        integrityReport = integrityReport,
                        onSelectTheme = { mode ->
                            scope.launch { app.updateThemeUseCase(mode) }
                        },
                        onSelectDailyWird = { pages ->
                            scope.launch { app.updateDailyWirdUseCase(pages) }
                        },
                        onUpdateReminder = { enabled, hour, minute ->
                            scope.launch { app.updateQuietReminderUseCase(enabled, hour, minute) }
                        },
                        onUpdateLastRead = { surahId, surahName, ayahNumber, pageNumber ->
                            scope.launch {
                                app.updateLastReadUseCase(surahId, surahName, ayahNumber, pageNumber)
                            }
                        },
                        onSelectAudioSurah = { surahId ->
                            scope.launch { app.preferencesDataStore.setSelectedAudioSurah(surahId) }
                        },
                        onChangeFontSize = { sizeSp ->
                            scope.launch { app.preferencesDataStore.setQuranFontSizeSp(sizeSp) }
                        },
                        onChangeReadingMode = { mode ->
                            scope.launch { app.preferencesDataStore.setReadingMode(mode) }
                        },
                        onToggleCircadian = { enabled ->
                            scope.launch { app.preferencesDataStore.setCircadianPaperMode(enabled) }
                        },
                        onChangeQiyamSpeed = { speed ->
                            scope.launch { app.preferencesDataStore.setQiyamAutoScrollSpeed(speed) }
                        },
                        onToggleTajweed = { enabled ->
                            scope.launch { app.preferencesDataStore.setTajweedColorsEnabled(enabled) }
                        },
                        onCompleteOnboarding = {
                            app.completeOnboardingUseCase(true)
                        },
                        onResetOnboarding = {
                            scope.launch { app.completeOnboardingUseCase(false) }
                        }
                    )
                }
            }
        }
    }
}
