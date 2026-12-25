package com.mishkat.quran

import android.app.Application
import com.mishkat.quran.core.backup.LocalJsonBackupManager
import com.mishkat.quran.data.audio.AudioPlaybackController
import com.mishkat.quran.data.audio.OfflineAudioCacheManager
import com.mishkat.quran.data.local.MishkatDatabase
import com.mishkat.quran.data.prefs.PreferencesDataStore
import com.mishkat.quran.data.repository.QuranRepositoryImpl
import com.mishkat.quran.domain.repository.QuranRepository
import com.mishkat.quran.domain.usecase.CompleteOnboardingUseCase
import com.mishkat.quran.domain.usecase.UpdateDailyWirdUseCase
import com.mishkat.quran.domain.usecase.UpdateLastReadUseCase
import com.mishkat.quran.domain.usecase.UpdateQuietReminderUseCase
import com.mishkat.quran.domain.usecase.UpdateThemeUseCase

class MishkatApplication : Application() {
    lateinit var preferencesDataStore: PreferencesDataStore
        private set

    lateinit var database: MishkatDatabase
        private set

    lateinit var quranRepository: QuranRepository
        private set

    lateinit var backupManager: LocalJsonBackupManager
        private set

    lateinit var audioCacheManager: OfflineAudioCacheManager
        private set

    lateinit var audioController: AudioPlaybackController
        private set

    lateinit var updateThemeUseCase: UpdateThemeUseCase
        private set

    lateinit var completeOnboardingUseCase: CompleteOnboardingUseCase
        private set

    lateinit var updateDailyWirdUseCase: UpdateDailyWirdUseCase
        private set

    lateinit var updateQuietReminderUseCase: UpdateQuietReminderUseCase
        private set

    lateinit var updateLastReadUseCase: UpdateLastReadUseCase
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesDataStore = PreferencesDataStore(applicationContext)
        database = MishkatDatabase.getInstance(applicationContext)
        quranRepository = QuranRepositoryImpl(applicationContext, database)
        backupManager = LocalJsonBackupManager(database, preferencesDataStore)
        audioCacheManager = OfflineAudioCacheManager(applicationContext)
        audioController = AudioPlaybackController(applicationContext, audioCacheManager)
        updateThemeUseCase = UpdateThemeUseCase(preferencesDataStore)
        completeOnboardingUseCase = CompleteOnboardingUseCase(preferencesDataStore)
        updateDailyWirdUseCase = UpdateDailyWirdUseCase(preferencesDataStore)
        updateQuietReminderUseCase = UpdateQuietReminderUseCase(preferencesDataStore)
        updateLastReadUseCase = UpdateLastReadUseCase(preferencesDataStore)
    }
}
