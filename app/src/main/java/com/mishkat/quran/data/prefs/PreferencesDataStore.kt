package com.mishkat.quran.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mishkat.quran.domain.model.MishkatThemeMode
import com.mishkat.quran.domain.model.ReadingMode
import com.mishkat.quran.domain.model.UserPreferences
import com.mishkat.quran.domain.usecase.PreferencesGateway
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.mishkatDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mishkat_user_preferences"
)

class PreferencesDataStore(private val context: Context) : PreferencesGateway {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DAILY_WIRD_PAGES = intPreferencesKey("daily_wird_pages")
        val QUIET_REMINDER_ENABLED = booleanPreferencesKey("quiet_reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_READ_SURAH_ID = intPreferencesKey("last_read_surah_id")
        val LAST_READ_SURAH_NAME = stringPreferencesKey("last_read_surah_name")
        val LAST_READ_AYAH_NUMBER = intPreferencesKey("last_read_ayah_number")
        val LAST_READ_PAGE = intPreferencesKey("last_read_page")
        val KHATMAH_PAGES_TODAY = intPreferencesKey("khatmah_pages_today")
        val KHATMAH_TARGET_DAYS = intPreferencesKey("khatmah_target_days")
        val KHATMAH_CURRENT_PAGE = intPreferencesKey("khatmah_current_page")
        val KHATMAH_STREAK_DAYS = intPreferencesKey("khatmah_streak_days")
        val MERCY_STREAK_ENABLED = booleanPreferencesKey("mercy_streak_enabled")
        val EXCUSED_TODAY = booleanPreferencesKey("excused_today")
        val KHATMAH_LAST_EPOCH_DAY = longPreferencesKey("khatmah_last_epoch_day")
        val SELECTED_AUDIO_SURAH_ID = intPreferencesKey("selected_audio_surah_id")
        val DEFAULT_RECITER_ID = stringPreferencesKey("default_reciter_id")
        val DEFAULT_HIFZ_FULL_MASK = booleanPreferencesKey("default_hifz_full_mask")
        val HIFZ_REMINDERS_ENABLED = booleanPreferencesKey("hifz_reminders_enabled")
        val QURAN_FONT_SIZE_SP = floatPreferencesKey("quran_font_size_sp")
        val READING_MODE = stringPreferencesKey("reading_mode")
        val CIRCADIAN_PAPER_MODE = booleanPreferencesKey("circadian_paper_mode")
        val QIYAM_SCROLL_SPEED = floatPreferencesKey("qiyam_scroll_speed")
        val TAJWEED_COLORS_ENABLED = booleanPreferencesKey("tajweed_colors_enabled")
        val HIFZ_NEW_PORTION = stringPreferencesKey("hifz_new_portion")
        val HIFZ_NEAR_REVIEW = stringPreferencesKey("hifz_near_review")
        val HIFZ_FAR_REVIEW = stringPreferencesKey("hifz_far_review")
    }

    override val userPreferences: Flow<UserPreferences> = context.mishkatDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            UserPreferences(
                themeMode = MishkatThemeMode.fromStorageKey(prefs[Keys.THEME_MODE]),
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                dailyWirdPages = (prefs[Keys.DAILY_WIRD_PAGES]
                    ?: UserPreferences.DEFAULT_DAILY_WIRD_PAGES)
                    .coerceIn(UserPreferences.MIN_DAILY_WIRD_PAGES, UserPreferences.MAX_DAILY_WIRD_PAGES),
                quietReminderEnabled = prefs[Keys.QUIET_REMINDER_ENABLED] ?: false,
                reminderHour = prefs[Keys.REMINDER_HOUR] ?: UserPreferences.DEFAULT_REMINDER_HOUR,
                reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: UserPreferences.DEFAULT_REMINDER_MINUTE,
                lastReadSurahId = (prefs[Keys.LAST_READ_SURAH_ID] ?: UserPreferences.DEFAULT_SURAH_ID).coerceIn(1, 114),
                lastReadSurahNameArabic = prefs[Keys.LAST_READ_SURAH_NAME] ?: UserPreferences.DEFAULT_SURAH_NAME,
                lastReadAyahNumber = (prefs[Keys.LAST_READ_AYAH_NUMBER] ?: UserPreferences.DEFAULT_AYAH_NUMBER).coerceAtLeast(1),
                lastReadPage = (prefs[Keys.LAST_READ_PAGE] ?: UserPreferences.DEFAULT_PAGE_NUMBER).coerceIn(1, 604),
                khatmahCompletedPagesToday = (prefs[Keys.KHATMAH_PAGES_TODAY] ?: 0).coerceAtLeast(0),
                khatmahTargetDays = (prefs[Keys.KHATMAH_TARGET_DAYS] ?: UserPreferences.DEFAULT_KHATMAH_DAYS).coerceAtLeast(1),
                khatmahCurrentPage = (prefs[Keys.KHATMAH_CURRENT_PAGE] ?: 1).coerceIn(1, 604),
                khatmahStreakDays = (prefs[Keys.KHATMAH_STREAK_DAYS] ?: 0).coerceAtLeast(0),
                mercyStreakEnabled = prefs[Keys.MERCY_STREAK_ENABLED] ?: true,
                excusedToday = prefs[Keys.EXCUSED_TODAY] ?: false,
                khatmahLastCompletedEpochDay = prefs[Keys.KHATMAH_LAST_EPOCH_DAY] ?: -1L,
                selectedAudioSurahId = (prefs[Keys.SELECTED_AUDIO_SURAH_ID] ?: UserPreferences.DEFAULT_SURAH_ID).coerceIn(1, 114),
                defaultReciterId = prefs[Keys.DEFAULT_RECITER_ID] ?: "husary",
                defaultHifzFullMask = prefs[Keys.DEFAULT_HIFZ_FULL_MASK] ?: true,
                hifzRemindersEnabled = prefs[Keys.HIFZ_REMINDERS_ENABLED] ?: false,
                quranFontSizeSp = (prefs[Keys.QURAN_FONT_SIZE_SP] ?: UserPreferences.DEFAULT_FONT_SIZE_SP)
                    .coerceIn(UserPreferences.MIN_FONT_SIZE_SP, UserPreferences.MAX_FONT_SIZE_SP),
                readingMode = ReadingMode.fromStorageKey(prefs[Keys.READING_MODE]),
                circadianPaperMode = prefs[Keys.CIRCADIAN_PAPER_MODE] ?: false,
                qiyamAutoScrollSpeed = (prefs[Keys.QIYAM_SCROLL_SPEED] ?: UserPreferences.DEFAULT_QIYAM_SCROLL_SPEED)
                    .coerceIn(UserPreferences.MIN_QIYAM_SCROLL_SPEED, UserPreferences.MAX_QIYAM_SCROLL_SPEED),
                tajweedColorsEnabled = prefs[Keys.TAJWEED_COLORS_ENABLED] ?: false,
                hifzNewPortion = prefs[Keys.HIFZ_NEW_PORTION].orEmpty(),
                hifzNearReview = prefs[Keys.HIFZ_NEAR_REVIEW].orEmpty(),
                hifzFarReview = prefs[Keys.HIFZ_FAR_REVIEW].orEmpty()
            )
        }

    override suspend fun setThemeMode(mode: MishkatThemeMode) {
        context.mishkatDataStore.edit { it[Keys.THEME_MODE] = mode.storageKey }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        context.mishkatDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    override suspend fun setDailyWirdPages(pages: Int) {
        context.mishkatDataStore.edit {
            it[Keys.DAILY_WIRD_PAGES] = pages.coerceIn(UserPreferences.MIN_DAILY_WIRD_PAGES, UserPreferences.MAX_DAILY_WIRD_PAGES)
        }
    }

    override suspend fun setQuietReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.mishkatDataStore.edit {
            it[Keys.QUIET_REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    override suspend fun setLastReadPosition(surahId: Int, surahNameArabic: String, ayahNumber: Int, pageNumber: Int) {
        context.mishkatDataStore.edit {
            it[Keys.LAST_READ_SURAH_ID] = surahId.coerceIn(1, 114)
            it[Keys.LAST_READ_SURAH_NAME] = surahNameArabic
            it[Keys.LAST_READ_AYAH_NUMBER] = ayahNumber.coerceAtLeast(1)
            it[Keys.LAST_READ_PAGE] = pageNumber.coerceIn(1, 604)
        }
    }

    override suspend fun setSelectedAudioSurah(surahId: Int) {
        context.mishkatDataStore.edit { it[Keys.SELECTED_AUDIO_SURAH_ID] = surahId.coerceIn(1, 114) }
    }

    override suspend fun setDefaultReciterId(reciterId: String) {
        context.mishkatDataStore.edit { it[Keys.DEFAULT_RECITER_ID] = reciterId }
    }

    override suspend fun setDefaultHifzFullMask(fullMask: Boolean) {
        context.mishkatDataStore.edit { it[Keys.DEFAULT_HIFZ_FULL_MASK] = fullMask }
    }

    override suspend fun setHifzRemindersEnabled(enabled: Boolean) {
        context.mishkatDataStore.edit { it[Keys.HIFZ_REMINDERS_ENABLED] = enabled }
    }

    override suspend fun setQuranFontSizeSp(sizeSp: Float) {
        context.mishkatDataStore.edit {
            it[Keys.QURAN_FONT_SIZE_SP] = sizeSp.coerceIn(UserPreferences.MIN_FONT_SIZE_SP, UserPreferences.MAX_FONT_SIZE_SP)
        }
    }

    override suspend fun setReadingMode(mode: ReadingMode) {
        context.mishkatDataStore.edit { it[Keys.READING_MODE] = mode.storageKey }
    }

    override suspend fun setCircadianPaperMode(enabled: Boolean) {
        context.mishkatDataStore.edit { it[Keys.CIRCADIAN_PAPER_MODE] = enabled }
    }

    override suspend fun setQiyamAutoScrollSpeed(speed: Float) {
        context.mishkatDataStore.edit {
            it[Keys.QIYAM_SCROLL_SPEED] = speed.coerceIn(UserPreferences.MIN_QIYAM_SCROLL_SPEED, UserPreferences.MAX_QIYAM_SCROLL_SPEED)
        }
    }

    override suspend fun setTajweedColorsEnabled(enabled: Boolean) {
        context.mishkatDataStore.edit { it[Keys.TAJWEED_COLORS_ENABLED] = enabled }
    }

    override suspend fun setHifzPlan(newPortion: String, nearReview: String, farReview: String) {
        context.mishkatDataStore.edit {
            it[Keys.HIFZ_NEW_PORTION] = newPortion
            it[Keys.HIFZ_NEAR_REVIEW] = nearReview
            it[Keys.HIFZ_FAR_REVIEW] = farReview
        }
    }

    override suspend fun setKhatmahTargetDays(days: Int, dailyPages: Int) {
        context.mishkatDataStore.edit {
            it[Keys.KHATMAH_TARGET_DAYS] = days.coerceAtLeast(1)
            it[Keys.DAILY_WIRD_PAGES] = dailyPages.coerceIn(1, 40)
        }
    }

    override suspend fun markKhatmahWirdDone(
        nextStartPage: Int,
        completedPagesToday: Int,
        newStreakDays: Int,
        epochDay: Long
    ) {
        context.mishkatDataStore.edit {
            it[Keys.KHATMAH_CURRENT_PAGE] = nextStartPage.coerceIn(1, 604)
            it[Keys.KHATMAH_PAGES_TODAY] = completedPagesToday.coerceAtLeast(0)
            it[Keys.KHATMAH_STREAK_DAYS] = newStreakDays.coerceAtLeast(0)
            it[Keys.KHATMAH_LAST_EPOCH_DAY] = epochDay
            it[Keys.EXCUSED_TODAY] = false
        }
    }

    override suspend fun setMercyStreakEnabled(enabled: Boolean) {
        context.mishkatDataStore.edit { it[Keys.MERCY_STREAK_ENABLED] = enabled }
    }

    override suspend fun setExcusedToday(excused: Boolean) {
        context.mishkatDataStore.edit { it[Keys.EXCUSED_TODAY] = excused }
    }
}
