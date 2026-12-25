package com.mishkat.quran.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val id: Int,
    val arabicName: String,
    val revelationType: String,
    val ayahCount: Int,
    val startPage: Int,
    val themeRibbonArabic: String
)

@Entity(
    tableName = "ayahs",
    indices = [
        Index(value = ["surahId"]),
        Index(value = ["pageNumber"]),
        Index(value = ["juzNumber"]),
        Index(value = ["surahId", "ayahNumber"], unique = true)
    ]
)
data class AyahEntity(
    @PrimaryKey val id: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val textUthmani: String,
    val textImlaeiForSearch: String,
    val pageNumber: Int,
    val juzNumber: Int,
    val hizbQuarter: Int
)

@Entity(
    tableName = "tafsirs",
    indices = [Index(value = ["ayahId"])]
)
data class TafsirEntity(
    @PrimaryKey val id: Int,
    val ayahId: Int,
    val sourceName: String,
    val textArabic: String
)

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["surahId", "ayahNumber"])]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahId: Int,
    val ayahNumber: Int,
    val pageNumber: Int,
    val colorTag: String,
    val isKhatmahMarker: Boolean,
    val createdAtMillis: Long
)

@Entity(
    tableName = "tadabbur_notes",
    indices = [Index(value = ["surahId", "ayahNumber"])]
)
data class TadabburNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahId: Int,
    val ayahNumber: Int,
    val noteText: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(
    tableName = "hifz_reviews",
    indices = [Index(value = ["nextReviewAtMillis"])]
)
data class HifzReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val surahId: Int,
    val ayahNumber: Int,
    val errorCount: Int,
    val stageDays: Int,
    val nextReviewAtMillis: Long,
    val lastReviewedAtMillis: Long
)
