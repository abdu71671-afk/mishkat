package com.mishkat.quran.domain.usecase

import com.mishkat.quran.domain.model.MishkatThemeMode
import com.mishkat.quran.domain.model.ReadingMode
import com.mishkat.quran.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesGateway {
    val userPreferences: Flow<UserPreferences>
    suspend fun setThemeMode(mode: MishkatThemeMode)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setDailyWirdPages(pages: Int)
    suspend fun setQuietReminder(enabled: Boolean, hour: Int, minute: Int)
    suspend fun setLastReadPosition(surahId: Int, surahNameArabic: String, ayahNumber: Int, pageNumber: Int)
    suspend fun setSelectedAudioSurah(surahId: Int)
    suspend fun setDefaultReciterId(reciterId: String)
    suspend fun setDefaultHifzFullMask(fullMask: Boolean)
    suspend fun setHifzRemindersEnabled(enabled: Boolean)
    suspend fun setQuranFontSizeSp(sizeSp: Float)
    suspend fun setReadingMode(mode: ReadingMode)
    suspend fun setCircadianPaperMode(enabled: Boolean)
    suspend fun setQiyamAutoScrollSpeed(speed: Float)
    suspend fun setTajweedColorsEnabled(enabled: Boolean)
    suspend fun setHifzPlan(newPortion: String, nearReview: String, farReview: String)
    suspend fun setKhatmahTargetDays(days: Int, dailyPages: Int)
    suspend fun markKhatmahWirdDone(nextStartPage: Int, completedPagesToday: Int, newStreakDays: Int, epochDay: Long)
    suspend fun setMercyStreakEnabled(enabled: Boolean)
    suspend fun setExcusedToday(excused: Boolean)
}

class UpdateThemeUseCase(private val gateway: PreferencesGateway) {
    suspend operator fun invoke(mode: MishkatThemeMode) = gateway.setThemeMode(mode)
}

class CompleteOnboardingUseCase(private val gateway: PreferencesGateway) {
    suspend operator fun invoke(completed: Boolean = true) = gateway.setOnboardingCompleted(completed)
}

class UpdateDailyWirdUseCase(private val gateway: PreferencesGateway) {
    suspend operator fun invoke(pages: Int) {
        val clamped = pages.coerceIn(
            UserPreferences.MIN_DAILY_WIRD_PAGES,
            UserPreferences.MAX_DAILY_WIRD_PAGES
        )
        gateway.setDailyWirdPages(clamped)
    }
}

class UpdateQuietReminderUseCase(private val gateway: PreferencesGateway) {
    suspend operator fun invoke(enabled: Boolean, hour: Int, minute: Int) {
        gateway.setQuietReminder(
            enabled = enabled,
            hour = hour.coerceIn(0, 23),
            minute = minute.coerceIn(0, 59)
        )
    }
}

class UpdateLastReadUseCase(private val gateway: PreferencesGateway) {
    suspend operator fun invoke(surahId: Int, surahNameArabic: String, ayahNumber: Int, pageNumber: Int) {
        gateway.setLastReadPosition(
            surahId = surahId.coerceIn(1, 114),
            surahNameArabic = surahNameArabic,
            ayahNumber = ayahNumber.coerceAtLeast(1),
            pageNumber = pageNumber.coerceIn(1, 604)
        )
    }
}
