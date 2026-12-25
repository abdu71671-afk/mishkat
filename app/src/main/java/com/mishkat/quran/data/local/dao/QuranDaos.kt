package com.mishkat.quran.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mishkat.quran.data.local.entity.AyahEntity
import com.mishkat.quran.data.local.entity.BookmarkEntity
import com.mishkat.quran.data.local.entity.HifzReviewEntity
import com.mishkat.quran.data.local.entity.SurahEntity
import com.mishkat.quran.data.local.entity.TadabburNoteEntity
import com.mishkat.quran.data.local.entity.TafsirEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SurahDao {
    @Query("SELECT * FROM surahs ORDER BY id ASC")
    fun observeAll(): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE id IN (:ids) ORDER BY id ASC")
    fun observeByIds(ids: List<Int>): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): SurahEntity?

    @Query("SELECT * FROM surahs WHERE arabicName LIKE '%' || :query || '%' ORDER BY id ASC")
    suspend fun searchByName(query: String): List<SurahEntity>

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun countSurahs(): Int
}

@Dao
interface AyahDao {
    @Query("SELECT * FROM ayahs WHERE pageNumber = :pageNumber ORDER BY id ASC")
    suspend fun getByPage(pageNumber: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE surahId = :surahId ORDER BY ayahNumber ASC")
    suspend fun getBySurah(surahId: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE pageNumber = :pageNumber ORDER BY id ASC LIMIT 1")
    suspend fun getFirstOnPage(pageNumber: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE juzNumber = :juzNumber ORDER BY id ASC LIMIT 1")
    suspend fun getFirstInJuz(juzNumber: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE juzNumber = :juzNumber ORDER BY id ASC")
    suspend fun getByJuz(juzNumber: Int): List<AyahEntity>

    @Query("SELECT * FROM ayahs WHERE surahId = :surahId AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getBySurahAndNumber(surahId: Int, ayahNumber: Int): AyahEntity?

    @Query(
        """
        SELECT * FROM ayahs
        WHERE textImlaeiForSearch LIKE '%' || :normalizedQuery || '%'
           OR textUthmani LIKE '%' || :rawQuery || '%'
        ORDER BY id ASC
        LIMIT :limit
        """
    )
    suspend fun searchAyahs(normalizedQuery: String, rawQuery: String, limit: Int = 80): List<AyahEntity>

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun countAyahs(): Int
}

@Dao
interface TafsirDao {
    @Query("SELECT * FROM tafsirs WHERE ayahId = :ayahId LIMIT 1")
    suspend fun getByAyahId(ayahId: Int): TafsirEntity?
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<BookmarkEntity>>

    @Query("SELECT * FROM bookmarks WHERE isKhatmahMarker = 1 LIMIT 1")
    fun observeKhatmahMarker(): Flow<BookmarkEntity?>

    @Query("SELECT * FROM bookmarks WHERE isKhatmahMarker = 0 AND surahId = :surahId AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getPermanentBookmark(surahId: Int, ayahNumber: Int): BookmarkEntity?

    @Query("DELETE FROM bookmarks WHERE isKhatmahMarker = 1")
    suspend fun clearKhatmahMarker()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(bookmark: BookmarkEntity): Long

    @Delete
    suspend fun delete(bookmark: BookmarkEntity)
}

@Dao
interface TadabburDao {
    @Query("SELECT * FROM tadabbur_notes ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<TadabburNoteEntity>>

    @Query("SELECT * FROM tadabbur_notes WHERE surahId = :surahId AND ayahNumber = :ayahNumber ORDER BY updatedAtMillis DESC")
    suspend fun getNotesForAyah(surahId: Int, ayahNumber: Int): List<TadabburNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: TadabburNoteEntity): Long

    @Update
    suspend fun update(note: TadabburNoteEntity)

    @Delete
    suspend fun delete(note: TadabburNoteEntity)
}

@Dao
interface HifzReviewDao {
    @Query("SELECT COUNT(*) FROM hifz_reviews WHERE nextReviewAtMillis <= :nowMillis")
    fun observeDueCount(nowMillis: Long): Flow<Int>

    @Query("SELECT * FROM hifz_reviews WHERE nextReviewAtMillis <= :nowMillis ORDER BY nextReviewAtMillis ASC")
    fun observeDueReviews(nowMillis: Long): Flow<List<HifzReviewEntity>>

    @Query("SELECT * FROM hifz_reviews WHERE surahId = :surahId AND ayahNumber = :ayahNumber LIMIT 1")
    suspend fun getByAyah(surahId: Int, ayahNumber: Int): HifzReviewEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(review: HifzReviewEntity): Long

    @Update
    suspend fun update(review: HifzReviewEntity)

    @Delete
    suspend fun delete(review: HifzReviewEntity)
}
