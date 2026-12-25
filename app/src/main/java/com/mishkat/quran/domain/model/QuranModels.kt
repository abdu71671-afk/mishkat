package com.mishkat.quran.domain.model

data class Surah(
    val id: Int,
    val arabicName: String,
    val revelationType: String,
    val ayahCount: Int,
    val startPage: Int,
    val themeRibbonArabic: String
)

data class Ayah(
    val id: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val textUthmani: String,
    val textImlaeiForSearch: String,
    val pageNumber: Int,
    val juzNumber: Int,
    val hizbQuarter: Int
)

data class AyahWithSurah(
    val ayah: Ayah,
    val surahNameArabic: String
)

data class TafsirEntry(
    val id: Int,
    val ayahId: Int,
    val sourceName: String,
    val textArabic: String
)

data class Bookmark(
    val id: Long,
    val surahId: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val colorTag: String,
    val isKhatmahMarker: Boolean,
    val createdAtMillis: Long
)

data class TadabburNote(
    val id: Long,
    val surahId: Int,
    val ayahNumber: Int,
    val noteText: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

data class HifzReview(
    val id: Long,
    val surahId: Int,
    val ayahNumber: Int,
    val errorCount: Int,
    val stageDays: Int,
    val nextReviewAtMillis: Long,
    val lastReviewedAtMillis: Long
)

enum class SearchFilter {
    ALL,
    SURAHS,
    AYAHS,
    PAGES
}

data class PageSearchResult(
    val pageNumber: Int,
    val surahId: Int,
    val surahNameArabic: String,
    val firstAyahNumber: Int
)

data class SearchResults(
    val surahs: List<Surah> = emptyList(),
    val ayahs: List<AyahWithSurah> = emptyList(),
    val pageMatch: PageSearchResult? = null
) {
    val isEmpty: Boolean
        get() = surahs.isEmpty() && ayahs.isEmpty() && pageMatch == null
}
