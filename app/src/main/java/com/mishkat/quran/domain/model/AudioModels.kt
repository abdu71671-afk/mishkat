package com.mishkat.quran.domain.model

import androidx.annotation.StringRes

data class ReciterInfo(
    val id: String,
    val nameArabic: String,
    val styleArabic: String,
    val everyAyahFolder: String,
    val bitrateArabic: String
)

object VerifiedReciters {
    val all: List<ReciterInfo> = listOf(
        ReciterInfo(
            id = "husary",
            nameArabic = "محمود خليل الحصري",
            styleArabic = "مرتّل — حفص عن عاصم",
            everyAyahFolder = "Husary_128kbps",
            bitrateArabic = "جودة عالية"
        ),
        ReciterInfo(
            id = "minshawi",
            nameArabic = "محمد صديق المنشاوي",
            styleArabic = "مرتّل — حفص عن عاصم",
            everyAyahFolder = "Minshawy_Murattal_128kbps",
            bitrateArabic = "جودة عالية"
        ),
        ReciterInfo(
            id = "abdulbasit",
            nameArabic = "عبد الباسط عبد الصمد",
            styleArabic = "مرتّل — حفص عن عاصم",
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps",
            bitrateArabic = "جودة فائقة"
        ),
        ReciterInfo(
            id = "alafasy",
            nameArabic = "مشاري راشد العفاسي",
            styleArabic = "مرتّل — حفص عن عاصم",
            everyAyahFolder = "Alafasy_128kbps",
            bitrateArabic = "جودة عالية"
        ),
        ReciterInfo(
            id = "maher",
            nameArabic = "ماهر المعيقلي",
            styleArabic = "مرتّل — حفص عن عاصم",
            everyAyahFolder = "MaherAlMuaiqly128kbps",
            bitrateArabic = "جودة عالية"
        ),
        ReciterInfo(
            id = "yasser",
            nameArabic = "ياسر الدوسري",
            styleArabic = "مرتّل — حفص عن عاصم",
            everyAyahFolder = "Yasser_Ad-Dussary_128kbps",
            bitrateArabic = "جودة عالية"
        ),
        ReciterInfo(
            id = "sudais",
            nameArabic = "عبد الرحمن السديس",
            styleArabic = "مرتّل — حفص عن عاصم",
            everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps",
            bitrateArabic = "جودة فائقة"
        ),
        ReciterInfo(
            id = "ayman",
            nameArabic = "أيمن رشدي سويد",
            styleArabic = "معلّم — حفص عن عاصم",
            everyAyahFolder = "Ayman_Sowaid_64kbps",
            bitrateArabic = "جودة متوسطة"
        ),
        ReciterInfo(
            id = "ghamadi",
            nameArabic = "سعد الغامدي",
            styleArabic = "مرتّل — حفص عن عاصم",
            everyAyahFolder = "Ghamadi_40kbps",
            bitrateArabic = "حجم خفيف"
        ),
        ReciterInfo(
            id = "ayyoub",
            nameArabic = "محمد أيوب",
            styleArabic = "مرتّل — حفص عن عاصم",
            everyAyahFolder = "Muhammad_Ayyoub_128kbps",
            bitrateArabic = "جودة عالية"
        )
    )

    fun byId(id: String): ReciterInfo = all.firstOrNull { it.id == id } ?: all.first()
}

enum class RepeatModeOption(val count: Int) {
    ONCE(1),
    THREE(3),
    FIVE(5),
    INFINITE(-1)
}

enum class SleepTimerOption(val minutes: Int?) {
    OFF(null),
    MIN_15(15),
    MIN_30(30),
    MIN_45(45),
    END_OF_SURAH(-1)
}

data class AudioPlaybackState(
    val hasActiveSession: Boolean = false,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isPlayingOfflineCache: Boolean = false,
    val currentSurahId: Int = 1,
    val currentSurahNameArabic: String = "الفاتحة",
    val currentAyahNumber: Int = 1,
    val totalAyahsInSurah: Int = 7,
    val currentReciterId: String = VerifiedReciters.all.first().id,
    val repeatMode: RepeatModeOption = RepeatModeOption.ONCE,
    val silentPauseSeconds: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val sleepTimer: SleepTimerOption = SleepTimerOption.OFF,
    val sleepTimerRemainingSeconds: Int = 0,
    @StringRes val errorMessageRes: Int? = null
)

data class DownloadProgressState(
    val isDownloading: Boolean = false,
    val targetLabelArabic: String = "",
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val totalCacheBytes: Long = 0L,
    val cachedSurahIds: Set<Int> = emptySet(),
    @StringRes val statusMessageRes: Int? = null
)
