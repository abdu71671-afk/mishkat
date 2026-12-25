package com.mishkat.quran.data.audio

import android.content.Context
import com.mishkat.quran.R
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.model.DownloadProgressState
import com.mishkat.quran.domain.model.ReciterInfo
import com.mishkat.quran.domain.model.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class OfflineAudioCacheManager(private val context: Context) {

    private val _state = MutableStateFlow(DownloadProgressState())
    val state: StateFlow<DownloadProgressState> = _state.asStateFlow()

    private fun rootDir(): File = File(context.filesDir, "audio").apply { mkdirs() }

    private fun reciterDir(reciterId: String): File =
        File(rootDir(), reciterId).apply { mkdirs() }

    fun getLocalAyahFile(reciterId: String, surahId: Int, ayahNumber: Int): File {
        val fileName = EveryAyahUrlBuilder.buildAyahFileName(surahId, ayahNumber)
        return File(reciterDir(reciterId), fileName)
    }

    fun getCachedAyahFileIfExists(reciterId: String, surahId: Int, ayahNumber: Int): File? {
        val file = getLocalAyahFile(reciterId, surahId, ayahNumber)
        return if (file.exists() && file.length() > 1024L) file else null
    }

    suspend fun refreshStats(reciterId: String, allSurahs: List<Surah>) = withContext(Dispatchers.IO) {
        val totalBytes = calculateDirectorySize(rootDir())
        val cachedSurahs = mutableSetOf<Int>()
        val dir = reciterDir(reciterId)
        val existingNames = dir.list()?.toSet().orEmpty()
        allSurahs.forEach { surah ->
            val firstFile = EveryAyahUrlBuilder.buildAyahFileName(surah.id, 1)
            val lastFile = EveryAyahUrlBuilder.buildAyahFileName(surah.id, surah.ayahCount)
            if (existingNames.contains(firstFile) && existingNames.contains(lastFile)) {
                cachedSurahs.add(surah.id)
            }
        }
        _state.update {
            it.copy(
                totalCacheBytes = totalBytes,
                cachedSurahIds = cachedSurahs
            )
        }
    }

    suspend fun downloadSurah(reciter: ReciterInfo, surah: Surah) = withContext(Dispatchers.IO) {
        if (_state.value.isDownloading) return@withContext
        val total = surah.ayahCount
        _state.update {
            it.copy(
                isDownloading = true,
                targetLabelArabic = context.getString(R.string.home_resume_surah_format, surah.arabicName),
                completedCount = 0,
                totalCount = total,
                statusMessageRes = null
            )
        }

        var hadError = false
        for (ayahNum in 1..total) {
            val ok = downloadSingleAyah(reciter, surah.id, ayahNum)
            if (!ok) hadError = true
            _state.update { it.copy(completedCount = ayahNum) }
        }

        val totalBytes = calculateDirectorySize(rootDir())
        _state.update {
            it.copy(
                isDownloading = false,
                totalCacheBytes = totalBytes,
                cachedSurahIds = if (!hadError) it.cachedSurahIds + surah.id else it.cachedSurahIds,
                statusMessageRes = if (hadError) R.string.download_partial_error else R.string.download_complete
            )
        }
    }

    suspend fun downloadJuz(reciter: ReciterInfo, juzNumber: Int, ayahsInJuz: List<Ayah>) =
        withContext(Dispatchers.IO) {
            if (_state.value.isDownloading || ayahsInJuz.isEmpty()) return@withContext
            val total = ayahsInJuz.size
            _state.update {
                it.copy(
                    isDownloading = true,
                    targetLabelArabic = context.getString(R.string.index_juz_item_format, juzNumber),
                    completedCount = 0,
                    totalCount = total,
                    statusMessageRes = null
                )
            }
            var hadError = false
            ayahsInJuz.forEachIndexed { idx, ayah ->
                val ok = downloadSingleAyah(reciter, ayah.surahId, ayah.ayahNumber)
                if (!ok) hadError = true
                _state.update { it.copy(completedCount = idx + 1) }
            }
            _state.update {
                it.copy(
                    isDownloading = false,
                    totalCacheBytes = calculateDirectorySize(rootDir()),
                    statusMessageRes = if (hadError) R.string.download_partial_error else R.string.download_complete
                )
            }
        }

    suspend fun deleteSurahCache(reciterId: String, surah: Surah) = withContext(Dispatchers.IO) {
        for (ayahNum in 1..surah.ayahCount) {
            val file = getLocalAyahFile(reciterId, surah.id, ayahNum)
            if (file.exists()) file.delete()
        }
        _state.update {
            it.copy(
                totalCacheBytes = calculateDirectorySize(rootDir()),
                cachedSurahIds = it.cachedSurahIds - surah.id,
                statusMessageRes = R.string.download_deleted_notice
            )
        }
    }

    suspend fun clearAllCache() = withContext(Dispatchers.IO) {
        rootDir().deleteRecursively()
        rootDir().mkdirs()
        _state.update {
            it.copy(
                totalCacheBytes = 0L,
                cachedSurahIds = emptySet(),
                statusMessageRes = R.string.download_cache_cleared
            )
        }
    }

    private fun downloadSingleAyah(reciter: ReciterInfo, surahId: Int, ayahNumber: Int): Boolean {
        val targetFile = getLocalAyahFile(reciter.id, surahId, ayahNumber)
        if (targetFile.exists() && targetFile.length() > 1024L) return true
        val urlString = EveryAyahUrlBuilder.buildAyahUrl(reciter, surahId, ayahNumber)
        var connection: HttpURLConnection? = null
        return try {
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 15_000
                requestMethod = "GET"
            }
            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                val tempFile = File(targetFile.parentFile, "${targetFile.name}.tmp")
                connection.inputStream.use { input ->
                    FileOutputStream(tempFile).use { output ->
                        input.copyTo(output)
                    }
                }
                if (tempFile.length() > 1024L) {
                    tempFile.renameTo(targetFile)
                    true
                } else {
                    tempFile.delete()
                    false
                }
            } else {
                false
            }
        } catch (_: Exception) {
            false
        } finally {
            connection?.disconnect()
        }
    }

    private fun calculateDirectorySize(dir: File): Long {
        if (!dir.exists()) return 0L
        var size = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) size += file.length()
        }
        return size
    }

    companion object {
        fun formatBytesArabic(bytes: Long): String {
            return when {
                bytes <= 0L -> "0 ميجابايت"
                bytes < 1024L * 1024L -> "${(bytes / 1024.0).toInt()} كيلوبايت"
                else -> String.format("%.1f ميجابايت", bytes / (1024.0 * 1024.0))
            }
        }
    }
}
