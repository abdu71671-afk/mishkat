package com.mishkat.quran.data.repository

import android.content.Context
import com.mishkat.quran.core.integrity.QuranIntegrityValidator
import com.mishkat.quran.data.local.LocalDatabaseContract
import com.mishkat.quran.data.local.MishkatDatabase
import com.mishkat.quran.data.local.entity.AyahEntity
import com.mishkat.quran.data.local.entity.BookmarkEntity
import com.mishkat.quran.data.local.entity.HifzReviewEntity
import com.mishkat.quran.data.local.entity.SurahEntity
import com.mishkat.quran.data.local.entity.TadabburNoteEntity
import com.mishkat.quran.data.local.entity.TafsirEntity
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.model.AyahWithSurah
import com.mishkat.quran.domain.model.Bookmark
import com.mishkat.quran.domain.model.HifzReview
import com.mishkat.quran.domain.model.PageSearchResult
import com.mishkat.quran.domain.model.SearchResults
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.model.TadabburNote
import com.mishkat.quran.domain.model.TafsirEntry
import com.mishkat.quran.domain.repository.QuranRepository
import com.mishkat.quran.domain.usecase.ScheduleSpacedReviewUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class QuranRepositoryImpl(
    private val context: Context,
    private val database: MishkatDatabase
) : QuranRepository {

    private val spacedReview = ScheduleSpacedReviewUseCase()

    override fun observeAllSurahs(): Flow<List<Surah>> =
        database.surahDao().observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeFavoriteSurahs(surahIds: List<Int>): Flow<List<Surah>> =
        database.surahDao().observeByIds(surahIds).map { list -> list.map { it.toDomain() } }

    override fun observeDueHifzReviewCount(nowMillis: Long): Flow<Int> =
        database.hifzReviewDao().observeDueCount(nowMillis)

    override fun observeDueHifzReviews(nowMillis: Long): Flow<List<HifzReview>> =
        database.hifzReviewDao().observeDueReviews(nowMillis).map { list -> list.map { it.toDomain() } }

    override fun observeAllBookmarks(): Flow<List<Bookmark>> =
        database.bookmarkDao().observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeKhatmahMarker(): Flow<Bookmark?> =
        database.bookmarkDao().observeKhatmahMarker().map { it?.toDomain() }

    override fun observeAllTadabburNotes(): Flow<List<TadabburNote>> =
        database.tadabburDao().observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getSurahById(surahId: Int): Surah? = withContext(Dispatchers.IO) {
        database.surahDao().getById(surahId)?.toDomain()
    }

    override suspend fun getAyahBySurahAndNumber(surahId: Int, ayahNumber: Int): Ayah? =
        withContext(Dispatchers.IO) {
            database.ayahDao().getBySurahAndNumber(surahId, ayahNumber)?.toDomain()
        }

    override suspend fun getAyahsByPage(pageNumber: Int): List<Ayah> = withContext(Dispatchers.IO) {
        database.ayahDao().getByPage(pageNumber.coerceIn(1, 604)).map { it.toDomain() }
    }

    override suspend fun getAyahsBySurah(surahId: Int): List<Ayah> = withContext(Dispatchers.IO) {
        database.ayahDao().getBySurah(surahId.coerceIn(1, 114)).map { it.toDomain() }
    }

    override suspend fun getAyahsByJuz(juzNumber: Int): List<Ayah> = withContext(Dispatchers.IO) {
        database.ayahDao().getByJuz(juzNumber.coerceIn(1, 30)).map { it.toDomain() }
    }

    override suspend fun getFirstPageForJuz(juzNumber: Int): Int? = withContext(Dispatchers.IO) {
        database.ayahDao().getFirstInJuz(juzNumber.coerceIn(1, 30))?.pageNumber
    }

    override suspend fun getTafsirForAyah(ayahId: Int): TafsirEntry? = withContext(Dispatchers.IO) {
        database.tafsirDao().getByAyahId(ayahId)?.toDomain()
    }

    override suspend fun getPermanentBookmark(surahId: Int, ayahNumber: Int): Bookmark? =
        withContext(Dispatchers.IO) {
            database.bookmarkDao().getPermanentBookmark(surahId, ayahNumber)?.toDomain()
        }

    override suspend fun savePermanentBookmark(
        surahId: Int,
        ayahNumber: Int,
        pageNumber: Int,
        colorTag: String
    ) = withContext(Dispatchers.IO) {
        val existing = database.bookmarkDao().getPermanentBookmark(surahId, ayahNumber)
        database.bookmarkDao().insert(
            BookmarkEntity(
                id = existing?.id ?: 0L,
                surahId = surahId,
                ayahNumber = ayahNumber,
                pageNumber = pageNumber,
                colorTag = colorTag,
                isKhatmahMarker = false,
                createdAtMillis = System.currentTimeMillis()
            )
        )
        Unit
    }

    override suspend fun removeBookmark(bookmark: Bookmark) = withContext(Dispatchers.IO) {
        database.bookmarkDao().delete(
            BookmarkEntity(
                id = bookmark.id,
                surahId = bookmark.surahId,
                ayahNumber = bookmark.ayahNumber,
                pageNumber = bookmark.pageNumber,
                colorTag = bookmark.colorTag,
                isKhatmahMarker = bookmark.isKhatmahMarker,
                createdAtMillis = bookmark.createdAtMillis
            )
        )
    }

    override suspend fun setKhatmahMarker(surahId: Int, ayahNumber: Int, pageNumber: Int) =
        withContext(Dispatchers.IO) {
            database.bookmarkDao().clearKhatmahMarker()
            database.bookmarkDao().insert(
                BookmarkEntity(
                    surahId = surahId,
                    ayahNumber = ayahNumber,
                    pageNumber = pageNumber,
                    colorTag = "khatmah_gold",
                    isKhatmahMarker = true,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Unit
        }

    override suspend fun clearKhatmahMarker() = withContext(Dispatchers.IO) {
        database.bookmarkDao().clearKhatmahMarker()
    }

    override suspend fun saveTadabburNote(surahId: Int, ayahNumber: Int, noteText: String) =
        withContext(Dispatchers.IO) {
            val cleaned = noteText.trim()
            if (cleaned.isEmpty()) return@withContext
            val now = System.currentTimeMillis()
            database.tadabburDao().insert(
                TadabburNoteEntity(
                    surahId = surahId,
                    ayahNumber = ayahNumber,
                    noteText = cleaned,
                    createdAtMillis = now,
                    updatedAtMillis = now
                )
            )
            Unit
        }

    override suspend fun updateTadabburNote(note: TadabburNote, newText: String) =
        withContext(Dispatchers.IO) {
            val cleaned = newText.trim()
            if (cleaned.isEmpty()) return@withContext
            database.tadabburDao().update(
                TadabburNoteEntity(
                    id = note.id,
                    surahId = note.surahId,
                    ayahNumber = note.ayahNumber,
                    noteText = cleaned,
                    createdAtMillis = note.createdAtMillis,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }

    override suspend fun deleteTadabburNote(note: TadabburNote) = withContext(Dispatchers.IO) {
        database.tadabburDao().delete(
            TadabburNoteEntity(
                id = note.id,
                surahId = note.surahId,
                ayahNumber = note.ayahNumber,
                noteText = note.noteText,
                createdAtMillis = note.createdAtMillis,
                updatedAtMillis = note.updatedAtMillis
            )
        )
    }

    override suspend fun getTadabburNotesForAyah(surahId: Int, ayahNumber: Int): List<TadabburNote> =
        withContext(Dispatchers.IO) {
            database.tadabburDao().getNotesForAyah(surahId, ayahNumber).map { it.toDomain() }
        }

    override suspend fun logHifzReviewTarget(surahId: Int, ayahNumber: Int) =
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val stage = spacedReview.nextStageDays(currentStageDays = 1, wasMastered = false)
            val nextAt = spacedReview.nextReviewTimestampMillis(now, stage)
            val existing = database.hifzReviewDao().getByAyah(surahId, ayahNumber)
            if (existing != null) {
                database.hifzReviewDao().update(
                    existing.copy(
                        errorCount = existing.errorCount + 1,
                        stageDays = stage,
                        nextReviewAtMillis = nextAt,
                        lastReviewedAtMillis = now
                    )
                )
            } else {
                database.hifzReviewDao().insert(
                    HifzReviewEntity(
                        surahId = surahId,
                        ayahNumber = ayahNumber,
                        errorCount = 1,
                        stageDays = stage,
                        nextReviewAtMillis = nextAt,
                        lastReviewedAtMillis = now
                    )
                )
            }
            Unit
        }

    override suspend fun markHifzMastered(surahId: Int, ayahNumber: Int) =
        withContext(Dispatchers.IO) {
            val existing = database.hifzReviewDao().getByAyah(surahId, ayahNumber) ?: return@withContext
            val now = System.currentTimeMillis()
            val nextStage = spacedReview.nextStageDays(existing.stageDays, wasMastered = true)
            database.hifzReviewDao().update(
                existing.copy(
                    stageDays = nextStage,
                    nextReviewAtMillis = spacedReview.nextReviewTimestampMillis(now, nextStage),
                    lastReviewedAtMillis = now
                )
            )
        }

    override suspend fun findMutashabihatOffline(referenceAyah: Ayah): List<AyahWithSurah> =
        withContext(Dispatchers.IO) {
            val words = referenceAyah.textImlaeiForSearch
                .split(Regex("""\s+"""))
                .filter { it.length >= 2 }
            if (words.size < 3) return@withContext emptyList()

            val probePhrases = buildList {
                if (words.size >= 4) add(words.take(4).joinToString(" "))
                add(words.take(3).joinToString(" "))
                add(words.takeLast(3).joinToString(" "))
            }.distinct()

            val candidates = mutableMapOf<Int, AyahEntity>()
            for (phrase in probePhrases) {
                database.ayahDao().searchAyahs(phrase, phrase, limit = 20).forEach { entity ->
                    if (entity.id != referenceAyah.id) {
                        candidates[entity.id] = entity
                    }
                }
                if (candidates.size >= 5) break
            }

            val surahCache = mutableMapOf<Int, String>()
            candidates.values.take(5).map { entity ->
                val sName = surahCache.getOrPut(entity.surahId) {
                    database.surahDao().getById(entity.surahId)?.arabicName ?: ""
                }
                AyahWithSurah(ayah = entity.toDomain(), surahNameArabic = sName)
            }
        }

    override suspend fun searchOffline(rawQuery: String): SearchResults = withContext(Dispatchers.IO) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return@withContext SearchResults()

        val pageCandidate = convertArabicDigits(trimmed).toIntOrNull()
        val pageMatch = if (pageCandidate != null && pageCandidate in 1..604) {
            val firstAyah = database.ayahDao().getFirstOnPage(pageCandidate)
            val surah = firstAyah?.let { database.surahDao().getById(it.surahId) }
            if (firstAyah != null && surah != null) {
                PageSearchResult(
                    pageNumber = pageCandidate,
                    surahId = surah.id,
                    surahNameArabic = surah.arabicName,
                    firstAyahNumber = firstAyah.ayahNumber
                )
            } else null
        } else null

        val normalized = normalizeArabicForSearch(trimmed)
        val matchedSurahs = database.surahDao().searchByName(trimmed).map { it.toDomain() }
        val matchedAyahEntities = if (pageCandidate == null) {
            database.ayahDao().searchAyahs(normalizedQuery = normalized, rawQuery = trimmed, limit = 80)
        } else emptyList()

        val surahNameCache = mutableMapOf<Int, String>()
        val matchedAyahs = matchedAyahEntities.map { entity ->
            val surahName = surahNameCache.getOrPut(entity.surahId) {
                database.surahDao().getById(entity.surahId)?.arabicName ?: ""
            }
            AyahWithSurah(ayah = entity.toDomain(), surahNameArabic = surahName)
        }

        SearchResults(surahs = matchedSurahs, ayahs = matchedAyahs, pageMatch = pageMatch)
    }

    override suspend fun verifyDatabaseIntegrity(): QuranIntegrityValidator.IntegrityReport =
        withContext(Dispatchers.IO) {
            val surahCount = database.surahDao().countSurahs()
            val ayahCount = database.ayahDao().countAyahs()
            val dbFile = File(context.getDatabasePath(LocalDatabaseContract.DATABASE_NAME).absolutePath)
            val observedSha256 = if (dbFile.exists() && dbFile.isFile) {
                QuranIntegrityValidator.computeSha256(dbFile)
            } else null
            val assetSha256 = computeAssetSha256IfExists()
            QuranIntegrityValidator.validateCountsAndChecksum(
                observedSurahCount = surahCount,
                observedAyahCount = ayahCount,
                observedSha256 = assetSha256 ?: observedSha256,
                expectedSha256 = LocalDatabaseContract.EXPECTED_DB_SHA256
            )
        }

    private fun computeAssetSha256IfExists(): String? {
        return try {
            val digest = java.security.MessageDigest.getInstance("SHA-256")
            context.assets.open(LocalDatabaseContract.DATABASE_ASSET_PATH).use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var read = input.read(buffer)
                while (read != -1) {
                    digest.update(buffer, 0, read)
                    read = input.read(buffer)
                }
            }
            digest.digest().joinToString("") { "%02x".format(it) }
        } catch (_: Exception) {
            null
        }
    }

    private fun SurahEntity.toDomain() = Surah(id, arabicName, revelationType, ayahCount, startPage, themeRibbonArabic)
    private fun AyahEntity.toDomain() = Ayah(id, surahId, ayahNumber, textUthmani, textImlaeiForSearch, pageNumber, juzNumber, hizbQuarter)
    private fun TafsirEntity.toDomain() = TafsirEntry(id, ayahId, sourceName, textArabic)
    private fun BookmarkEntity.toDomain() = Bookmark(id, surahId, ayahNumber, pageNumber, colorTag, isKhatmahMarker, createdAtMillis)
    private fun TadabburNoteEntity.toDomain() = TadabburNote(id, surahId, ayahNumber, noteText, createdAtMillis, updatedAtMillis)
    private fun HifzReviewEntity.toDomain() = HifzReview(id, surahId, ayahNumber, errorCount, stageDays, nextReviewAtMillis, lastReviewedAtMillis)

    private fun normalizeArabicForSearch(input: String): String {
        val noDiacritics = input.replace(DIACRITICS_REGEX, "")
        return noDiacritics
            .replace('ٱ', 'ا').replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
            .replace('ى', 'ي').replace('ة', 'ه').replace("ـ", "").trim()
    }

    private fun convertArabicDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(
                when (ch) {
                    '٠' -> '0'; '١' -> '1'; '٢' -> '2'; '٣' -> '3'; '٤' -> '4'
                    '٥' -> '5'; '٦' -> '6'; '٧' -> '7'; '٨' -> '8'; '٩' -> '9'
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    companion object {
        private val DIACRITICS_REGEX =
            Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06DC\u06DF-\u06E8\u06EA-\u06ED]")
    }
}
