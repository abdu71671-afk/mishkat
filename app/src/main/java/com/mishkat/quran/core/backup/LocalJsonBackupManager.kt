package com.mishkat.quran.core.backup

import com.mishkat.quran.data.local.MishkatDatabase
import com.mishkat.quran.data.local.entity.BookmarkEntity
import com.mishkat.quran.data.local.entity.HifzReviewEntity
import com.mishkat.quran.data.local.entity.TadabburNoteEntity
import com.mishkat.quran.data.prefs.PreferencesDataStore
import com.mishkat.quran.domain.model.MishkatThemeMode
import com.mishkat.quran.domain.model.ReadingMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * مدير النسخ الاحتياطي والاستعادة المحلية بصيغة JSON واحدة.
 * يعمل دون حساب أو خادم خارجي، عبر Android Storage Access Framework.
 */
class LocalJsonBackupManager(
    private val database: MishkatDatabase,
    private val preferencesDataStore: PreferencesDataStore
) : LocalBackupManager {

    override suspend fun exportBackupJson(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val prefs = preferencesDataStore.userPreferences.first()
            val bookmarks = database.bookmarkDao().observeAll().first()
            val notes = database.tadabburDao().observeAll().first()
            val hifz = database.hifzReviewDao().observeDueReviews(Long.MAX_VALUE).first()

            val root = JSONObject().apply {
                put("schemaVersion", 1)
                put("exportedAtMillis", System.currentTimeMillis())

                put(
                    "preferences",
                    JSONObject().apply {
                        put("themeMode", prefs.themeMode.storageKey)
                        put("dailyWirdPages", prefs.dailyWirdPages)
                        put("khatmahTargetDays", prefs.khatmahTargetDays)
                        put("khatmahCurrentPage", prefs.khatmahCurrentPage)
                        put("khatmahStreakDays", prefs.khatmahStreakDays)
                        put("mercyStreakEnabled", prefs.mercyStreakEnabled)
                        put("excusedToday", prefs.excusedToday)
                        put("quietReminderEnabled", prefs.quietReminderEnabled)
                        put("reminderHour", prefs.reminderHour)
                        put("reminderMinute", prefs.reminderMinute)
                        put("quranFontSizeSp", prefs.quranFontSizeSp.toDouble())
                        put("readingMode", prefs.readingMode.storageKey)
                        put("circadianPaperMode", prefs.circadianPaperMode)
                        put("defaultHifzFullMask", prefs.defaultHifzFullMask)
                        put("hifzRemindersEnabled", prefs.hifzRemindersEnabled)
                        put("defaultReciterId", prefs.defaultReciterId)
                    }
                )

                put(
                    "bookmarks",
                    JSONArray().apply {
                        bookmarks.forEach { b ->
                            put(
                                JSONObject().apply {
                                    put("surahId", b.surahId)
                                    put("ayahNumber", b.ayahNumber)
                                    put("pageNumber", b.pageNumber)
                                    put("colorTag", b.colorTag)
                                    put("isKhatmahMarker", b.isKhatmahMarker)
                                    put("createdAtMillis", b.createdAtMillis)
                                }
                            )
                        }
                    }
                )

                put(
                    "tadabburNotes",
                    JSONArray().apply {
                        notes.forEach { n ->
                            put(
                                JSONObject().apply {
                                    put("surahId", n.surahId)
                                    put("ayahNumber", n.ayahNumber)
                                    put("noteText", n.noteText)
                                    put("createdAtMillis", n.createdAtMillis)
                                    put("updatedAtMillis", n.updatedAtMillis)
                                }
                            )
                        }
                    }
                )

                put(
                    "hifzReviews",
                    JSONArray().apply {
                        hifz.forEach { h ->
                            put(
                                JSONObject().apply {
                                    put("surahId", h.surahId)
                                    put("ayahNumber", h.ayahNumber)
                                    put("errorCount", h.errorCount)
                                    put("stageDays", h.stageDays)
                                    put("nextReviewAtMillis", h.nextReviewAtMillis)
                                    put("lastReviewedAtMillis", h.lastReviewedAtMillis)
                                }
                            )
                        }
                    }
                )
            }
            root.toString(2)
        }
    }

    override suspend fun importBackupJson(jsonPayload: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(jsonPayload)
            require(root.has("schemaVersion")) { "Invalid backup format" }

            root.optJSONObject("preferences")?.let { p ->
                preferencesDataStore.setThemeMode(
                    MishkatThemeMode.fromStorageKey(p.optString("themeMode", "warm_parchment"))
                )
                preferencesDataStore.setDailyWirdPages(p.optInt("dailyWirdPages", 4))
                preferencesDataStore.setKhatmahTargetDays(
                    days = p.optInt("khatmahTargetDays", 30),
                    dailyPages = p.optInt("dailyWirdPages", 4)
                )
                preferencesDataStore.setMercyStreakEnabled(p.optBoolean("mercyStreakEnabled", true))
                preferencesDataStore.setExcusedToday(p.optBoolean("excusedToday", false))
                preferencesDataStore.setQuietReminder(
                    enabled = p.optBoolean("quietReminderEnabled", false),
                    hour = p.optInt("reminderHour", 6),
                    minute = p.optInt("reminderMinute", 0)
                )
                preferencesDataStore.setQuranFontSizeSp(p.optDouble("quranFontSizeSp", 24.0).toFloat())
                preferencesDataStore.setReadingMode(
                    ReadingMode.fromStorageKey(p.optString("readingMode", "pages"))
                )
                preferencesDataStore.setCircadianPaperMode(p.optBoolean("circadianPaperMode", false))
                preferencesDataStore.setDefaultHifzFullMask(p.optBoolean("defaultHifzFullMask", true))
                preferencesDataStore.setHifzRemindersEnabled(p.optBoolean("hifzRemindersEnabled", false))
                val reciter = p.optString("defaultReciterId", "")
                if (reciter.isNotBlank()) preferencesDataStore.setDefaultReciterId(reciter)
            }

            root.optJSONArray("bookmarks")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    database.bookmarkDao().insert(
                        BookmarkEntity(
                            surahId = obj.getInt("surahId").coerceIn(1, 114),
                            ayahNumber = obj.getInt("ayahNumber").coerceAtLeast(1),
                            pageNumber = obj.getInt("pageNumber").coerceIn(1, 604),
                            colorTag = obj.optString("colorTag", "emerald"),
                            isKhatmahMarker = obj.optBoolean("isKhatmahMarker", false),
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            root.optJSONArray("tadabburNotes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val noteText = obj.optString("noteText", "").trim()
                    if (noteText.isNotEmpty()) {
                        database.tadabburDao().insert(
                            TadabburNoteEntity(
                                surahId = obj.getInt("surahId").coerceIn(1, 114),
                                ayahNumber = obj.getInt("ayahNumber").coerceAtLeast(1),
                                noteText = noteText,
                                createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                                updatedAtMillis = obj.optLong("updatedAtMillis", System.currentTimeMillis())
                            )
                        )
                    }
                }
            }

            root.optJSONArray("hifzReviews")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    database.hifzReviewDao().insert(
                        HifzReviewEntity(
                            surahId = obj.getInt("surahId").coerceIn(1, 114),
                            ayahNumber = obj.getInt("ayahNumber").coerceAtLeast(1),
                            errorCount = obj.optInt("errorCount", 1).coerceAtLeast(1),
                            stageDays = obj.optInt("stageDays", 1).coerceIn(1, 7),
                            nextReviewAtMillis = obj.optLong("nextReviewAtMillis", System.currentTimeMillis()),
                            lastReviewedAtMillis = obj.optLong("lastReviewedAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.map { Unit }
    }
}
