package com.mishkat.quran.domain.repository

import com.mishkat.quran.core.integrity.QuranIntegrityValidator
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.model.AyahWithSurah
import com.mishkat.quran.domain.model.Bookmark
import com.mishkat.quran.domain.model.HifzReview
import com.mishkat.quran.domain.model.SearchResults
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.model.TadabburNote
import com.mishkat.quran.domain.model.TafsirEntry
import kotlinx.coroutines.flow.Flow

interface QuranRepository {
    fun observeAllSurahs(): Flow<List<Surah>>
    fun observeFavoriteSurahs(surahIds: List<Int>): Flow<List<Surah>>
    fun observeDueHifzReviewCount(nowMillis: Long): Flow<Int>
    fun observeDueHifzReviews(nowMillis: Long): Flow<List<HifzReview>>
    fun observeAllBookmarks(): Flow<List<Bookmark>>
    fun observeKhatmahMarker(): Flow<Bookmark?>
    fun observeAllTadabburNotes(): Flow<List<TadabburNote>>
    suspend fun getSurahById(surahId: Int): Surah?
    suspend fun getAyahBySurahAndNumber(surahId: Int, ayahNumber: Int): Ayah?
    suspend fun getAyahsByPage(pageNumber: Int): List<Ayah>
    suspend fun getAyahsBySurah(surahId: Int): List<Ayah>
    suspend fun getAyahsByJuz(juzNumber: Int): List<Ayah>
    suspend fun getFirstPageForJuz(juzNumber: Int): Int?
    suspend fun getTafsirForAyah(ayahId: Int): TafsirEntry?
    suspend fun getPermanentBookmark(surahId: Int, ayahNumber: Int): Bookmark?
    suspend fun savePermanentBookmark(surahId: Int, ayahNumber: Int, pageNumber: Int, colorTag: String)
    suspend fun removeBookmark(bookmark: Bookmark)
    suspend fun setKhatmahMarker(surahId: Int, ayahNumber: Int, pageNumber: Int)
    suspend fun clearKhatmahMarker()
    suspend fun saveTadabburNote(surahId: Int, ayahNumber: Int, noteText: String)
    suspend fun updateTadabburNote(note: TadabburNote, newText: String)
    suspend fun deleteTadabburNote(note: TadabburNote)
    suspend fun getTadabburNotesForAyah(surahId: Int, ayahNumber: Int): List<TadabburNote>
    suspend fun logHifzReviewTarget(surahId: Int, ayahNumber: Int)
    suspend fun markHifzMastered(surahId: Int, ayahNumber: Int)
    suspend fun findMutashabihatOffline(referenceAyah: Ayah): List<AyahWithSurah>
    suspend fun searchOffline(rawQuery: String): SearchResults
    suspend fun verifyDatabaseIntegrity(): QuranIntegrityValidator.IntegrityReport
}
