package com.mishkat.quran.data.audio

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mishkat.quran.data.local.MishkatDatabase
import com.mishkat.quran.domain.model.VerifiedReciters
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

class AudioDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val reciterId = inputData.getString(KEY_RECITER_ID) ?: return Result.failure()
        val mode = inputData.getString(KEY_MODE) ?: MODE_SURAH
        val targetId = inputData.getInt(KEY_TARGET_ID, 1)
        val reciter = VerifiedReciters.byId(reciterId)

        val db = MishkatDatabase.getInstance(applicationContext)
        val targets: List<Pair<Int, Int>> = when (mode) {
            MODE_JUZ -> db.ayahDao().getByJuz(targetId).map { it.surahId to it.ayahNumber }
            MODE_FULL -> {
                val list = mutableListOf<Pair<Int, Int>>()
                for (juz in 1..30) {
                    list.addAll(db.ayahDao().getByJuz(juz).map { it.surahId to it.ayahNumber })
                }
                list
            }
            else -> db.ayahDao().getBySurah(targetId).map { it.surahId to it.ayahNumber }
        }

        if (targets.isEmpty()) return Result.failure()
        val baseDir = File(applicationContext.filesDir, "audio_cache/${reciter.id}")

        targets.forEachIndexed { idx, (surahId, ayahNum) ->
            if (isStopped) return Result.failure()
            val surahDir = File(baseDir, surahId.toString().padStart(3, '0')).apply { mkdirs() }
            val outFile = File(surahDir, "${ayahNum.toString().padStart(3, '0')}.mp3")
            if (!outFile.exists() || outFile.length() == 0L) {
                val urlStr = EveryAyahUrlBuilder.buildAyahUrl(reciter.everyAyahFolder, surahId, ayahNum)
                runCatching {
                    val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 12000
                        readTimeout = 20000
                    }
                    if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                        val tmpFile = File(surahDir, "${outFile.name}.tmp")
                        conn.inputStream.use { input ->
                            FileOutputStream(tmpFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                        if (tmpFile.length() > 0L) tmpFile.renameTo(outFile) else tmpFile.delete()
                    }
                    conn.disconnect()
                }
            }
            setProgressAsync(
                Data.Builder()
                    .putInt(KEY_PROGRESS_DONE, idx + 1)
                    .putInt(KEY_PROGRESS_TOTAL, targets.size)
                    .build()
            )
        }
        return Result.success()
    }

    companion object {
        const val WORK_NAME = "mishkat_bg_audio_download"
        const val KEY_RECITER_ID = "reciter_id"
        const val KEY_MODE = "mode"
        const val KEY_TARGET_ID = "target_id"
        const val KEY_PROGRESS_DONE = "progress_done"
        const val KEY_PROGRESS_TOTAL = "progress_total"
        const val MODE_SURAH = "surah"
        const val MODE_JUZ = "juz"
        const val MODE_FULL = "full"

        fun enqueue(context: Context, reciterId: String, mode: String, targetId: Int) {
            val req = OneTimeWorkRequestBuilder<AudioDownloadWorker>()
                .setInputData(
                    Data.Builder()
                        .putString(KEY_RECITER_ID, reciterId)
                        .putString(KEY_MODE, mode)
                        .putInt(KEY_TARGET_ID, targetId)
                        .build()
                )
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(WORK_NAME, ExistingWorkPolicy.REPLACE, req)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }

        fun getReciterSizeBytes(context: Context, reciterId: String): Long {
            val dir = File(context.filesDir, "audio_cache/$reciterId")
            if (!dir.exists()) return 0L
            return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }

        fun deleteReciterCache(context: Context, reciterId: String) {
            val dir = File(context.filesDir, "audio_cache/$reciterId")
            if (dir.exists()) dir.deleteRecursively()
        }
    }
}
