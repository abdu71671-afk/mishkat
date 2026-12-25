package com.mishkat.quran.domain.model

data class UserPreferences(
    val themeMode: MishkatThemeMode = MishkatThemeMode.WARM_PARCHMENT,
    val onboardingCompleted: Boolean = false,
    val dailyWirdPages: Int = DEFAULT_DAILY_WIRD_PAGES,
    val quietReminderEnabled: Boolean = false,
    val reminderHour: Int = DEFAULT_REMINDER_HOUR,
    val reminderMinute: Int = DEFAULT_REMINDER_MINUTE,
    val lastReadSurahId: Int = DEFAULT_SURAH_ID,
    val lastReadSurahNameArabic: String = DEFAULT_SURAH_NAME,
    val lastReadAyahNumber: Int = DEFAULT_AYAH_NUMBER,
    val lastReadPage: Int = DEFAULT_PAGE_NUMBER,
    val khatmahCompletedPagesToday: Int = 0,
    val khatmahTargetDays: Int = DEFAULT_KHATMAH_DAYS,
    val khatmahCurrentPage: Int = 1,
    val khatmahStreakDays: Int = 0,
    val mercyStreakEnabled: Boolean = true,
    val excusedToday: Boolean = false,
    val khatmahLastCompletedEpochDay: Long = -1L,
    val selectedAudioSurahId: Int = DEFAULT_SURAH_ID,
    val defaultReciterId: String = "husary",
    val defaultHifzFullMask: Boolean = true,
    val hifzRemindersEnabled: Boolean = false,
    val quranFontSizeSp: Float = DEFAULT_FONT_SIZE_SP,
    val readingMode: ReadingMode = ReadingMode.PAGES,
    val circadianPaperMode: Boolean = false,
    val qiyamAutoScrollSpeed: Float = DEFAULT_QIYAM_SCROLL_SPEED,
    val tajweedColorsEnabled: Boolean = false,
    val hifzNewPortion: String = "",
    val hifzNearReview: String = "",
    val hifzFarReview: String = ""
) {
    companion object {
        const val MIN_DAILY_WIRD_PAGES = 1
        const val MAX_DAILY_WIRD_PAGES = 20
        const val DEFAULT_DAILY_WIRD_PAGES = 4
        const val DEFAULT_KHATMAH_DAYS = 30
        const val DEFAULT_REMINDER_HOUR = 6
        const val DEFAULT_REMINDER_MINUTE = 0
        const val DEFAULT_SURAH_ID = 1
        const val DEFAULT_SURAH_NAME = "الفاتحة"
        const val DEFAULT_AYAH_NUMBER = 1
        const val DEFAULT_PAGE_NUMBER = 1
        const val MIN_FONT_SIZE_SP = 18f
        const val MAX_FONT_SIZE_SP = 40f
        const val DEFAULT_FONT_SIZE_SP = 24f
        const val MIN_QIYAM_SCROLL_SPEED = 0.5f
        const val MAX_QIYAM_SCROLL_SPEED = 2.5f
        const val DEFAULT_QIYAM_SCROLL_SPEED = 1.0f
    }
}
