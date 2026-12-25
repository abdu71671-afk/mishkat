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
        ReciterInfo("husary", "محمود خليل الحصري", "مرتّل — حفص عن عاصم", "Husary_128kbps", "جودة عالية"),
        ReciterInfo("husary_mujawwad", "محمود خليل الحصري (مجود)", "مجوّد — حفص عن عاصم", "Husary_Mujawwad_64kbps", "جودة متوسطة"),
        ReciterInfo("minshawi", "محمد صديق المنشاوي", "مرتّل — حفص عن عاصم", "Minshawy_Murattal_128kbps", "جودة عالية"),
        ReciterInfo("minshawi_mujawwad", "محمد صديق المنشاوي (مجود)", "مجوّد — حفص عن عاصم", "Minshawy_Mujawwad_192kbps", "جودة فائقة"),
        ReciterInfo("abdulbasit", "عبد الباسط عبد الصمد", "مرتّل — حفص عن عاصم", "Abdul_Basit_Murattal_192kbps", "جودة فائقة"),
        ReciterInfo("abdulbasit_mujawwad", "عبد الباسط عبد الصمد (مجود)", "مجوّد — حفص عن عاصم", "Abdul_Basit_Mujawwad_128kbps", "جودة عالية"),
        ReciterInfo("alafasy", "مشاري راشد العفاسي", "مرتّل — حفص عن عاصم", "Alafasy_128kbps", "جودة عالية"),
        ReciterInfo("maher", "ماهر المعيقلي", "مرتّل — حفص عن عاصم", "MaherAlMuaiqly128kbps", "جودة عالية"),
        ReciterInfo("yasser", "ياسر الدوسري", "مرتّل — حفص عن عاصم", "Yasser_Ad-Dussary_128kbps", "جودة عالية"),
        ReciterInfo("qatami", "ناصر القطامي", "مرتّل — حفص عن عاصم", "Nasser_Alqatami_128kbps", "جودة عالية"),
        ReciterInfo("sudais", "عبد الرحمن السديس", "مرتّل — حفص عن عاصم", "Abdurrahmaan_As-Sudais_192kbps", "جودة فائقة"),
        ReciterInfo("shuraim", "سعود الشريم", "مرتّل — حفص عن عاصم", "Saood_ash-Shuraym_128kbps", "جودة عالية"),
        ReciterInfo("ayman", "أيمن رشدي سويد", "معلّم — حفص عن عاصم", "Ayman_Sowaid_64kbps", "جودة متوسطة"),
        ReciterInfo("ghamadi", "سعد الغامدي", "مرتّل — حفص عن عاصم", "Ghamadi_40kbps", "حجم خفيف"),
        ReciterInfo("ayyoub", "محمد أيوب", "مرتّل — حفص عن عاصم", "Muhammad_Ayyoub_128kbps", "جودة عالية"),
        ReciterInfo("fares", "فارس عباد", "مرتّل — حفص عن عاصم", "Fares_Abbad_64kbps", "جودة متوسطة"),
        ReciterInfo("ajamy", "أحمد بن علي العجمي", "مرتّل — حفص عن عاصم", "Ahmed_ibn_Ali_al-Ajamy_128kbps_ketaballah.net", "جودة عالية"),
        ReciterInfo("hudhaify", "علي بن عبد الرحمن الحذيفي", "مرتّل — حفص عن عاصم", "Hudhaify_128kbps", "جودة عالية"),
        ReciterInfo("rifai", "هاني الرفاعي", "مرتّل — حفص عن عاصم", "Hani_Rifai_192kbps", "جودة فائقة"),
        ReciterInfo("banna", "محمود علي البنا", "مرتّل — حفص عن عاصم", "mahmoud_ali_al_banna_32kbps", "حجم خفيف"),
        ReciterInfo("jibreel", "محمد جبريل", "مرتّل — حفص عن عاصم", "Muhammad_Jibreel_128kbps", "جودة عالية"),
        ReciterInfo("tablawi", "محمد محمود الطبلاوي", "مرتّل — حفص عن عاصم", "Mohammad_al_Tablaway_128kbps", "جودة عالية"),
        ReciterInfo("basfar", "عبد الله بصفر", "مرتّل — حفص عن عاصم", "Abdullah_Basfar_192kbps", "جودة فائقة"),
        ReciterInfo("juhany", "عبد الله عواد الجهني", "مرتّل — حفص عن عاصم", "Abdullaah_3awwaad_Al-Juhaynee_128kbps", "جودة عالية")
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
