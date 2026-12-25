package com.mishkat.quran.data.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.mishkat.quran.MainActivity
import com.mishkat.quran.R
import com.mishkat.quran.data.local.MishkatDatabase
import com.mishkat.quran.data.verified.VerifiedContentLoader
import java.util.Calendar
import java.util.concurrent.TimeUnit

object MishkatNotificationChannels {
    const val CHANNEL_DAILY = "mishkat_daily_guidance"
    const val EXTRA_ROUTE = "mishkat_deep_link_route"
    const val EXTRA_SURAH_ID = "mishkat_deep_link_surah"
    const val EXTRA_AYAH_NUM = "mishkat_deep_link_ayah"

    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_DAILY,
                context.getString(R.string.notif_channel_daily_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_channel_daily_desc)
            }
            mgr.createNotificationChannel(channel)
        }
    }

    fun showNotification(
        context: Context,
        notifId: Int,
        title: String,
        body: String,
        route: String,
        surahId: Int = -1,
        ayahNum: Int = -1
    ) {
        ensureCreated(context)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ROUTE, route)
            if (surahId > 0) putExtra(EXTRA_SURAH_ID, surahId)
            if (ayahNum > 0) putExtra(EXTRA_AYAH_NUM, ayahNum)
        }
        val pi = PendingIntent.getActivity(
            context,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.drawable.ic_mishkat_logo)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }
}

class MishkatDailyNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val kind = inputData.getString(KEY_KIND) ?: return Result.success()
        val cal = Calendar.getInstance()
        val daySeed = cal.get(Calendar.DAY_OF_YEAR)

        when (kind) {
            KIND_DAILY_AYAH -> {
                val db = MishkatDatabase.getInstance(applicationContext)
                val targetSurahId = ((daySeed % 114) + 1).coerceIn(1, 114)
                val ayahs = db.ayahDao().getBySurah(targetSurahId)
                val ayah = if (ayahs.isNotEmpty()) ayahs[daySeed % ayahs.size] else return Result.success()
                val tafsir = db.tafsirDao().getByAyahId(ayah.id)?.textArabic?.take(110).orEmpty()
                val body = if (tafsir.isNotBlank()) "${ayah.textUthmani}\n$tafsir" else ayah.textUthmani
                MishkatNotificationChannels.showNotification(
                    context = applicationContext,
                    notifId = 2001,
                    title = applicationContext.getString(R.string.notif_daily_ayah_title),
                    body = body,
                    route = "mushaf",
                    surahId = ayah.surahId,
                    ayahNum = ayah.ayahNumber
                )
            }
            KIND_DAILY_HADITH -> {
                val list = VerifiedContentLoader.loadHadiths(applicationContext)
                if (list.isNotEmpty()) {
                    val item = list[daySeed % list.size]
                    val snippet = "${item.text.take(160)} — ${item.source}"
                    MishkatNotificationChannels.showNotification(
                        context = applicationContext,
                        notifId = 2002,
                        title = applicationContext.getString(R.string.notif_daily_hadith_title),
                        body = snippet,
                        route = "hadith_library"
                    )
                }
            }
            KIND_ADHKAR -> {
                MishkatNotificationChannels.showNotification(
                    context = applicationContext,
                    notifId = 2003,
                    title = applicationContext.getString(R.string.notif_adhkar_title),
                    body = applicationContext.getString(R.string.notif_adhkar_body),
                    route = "adhkar_tasbih"
                )
            }
            KIND_FRIDAY_KAHF -> {
                if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
                    MishkatNotificationChannels.showNotification(
                        context = applicationContext,
                        notifId = 2004,
                        title = applicationContext.getString(R.string.notif_friday_kahf_title),
                        body = applicationContext.getString(R.string.notif_friday_kahf_body),
                        route = "mushaf",
                        surahId = 18,
                        ayahNum = 1
                    )
                }
            }
        }
        return Result.success()
    }

    companion object {
        const val KEY_KIND = "notif_kind"
        const val KIND_DAILY_AYAH = "daily_ayah"
        const val KIND_DAILY_HADITH = "daily_hadith"
        const val KIND_ADHKAR = "adhkar"
        const val KIND_FRIDAY_KAHF = "friday_kahf"

        fun scheduleAll(context: Context, kind: String, enabled: Boolean, intervalHours: Long = 24L) {
            val wm = WorkManager.getInstance(context)
            val workName = "mishkat_notif_$kind"
            if (!enabled) {
                wm.cancelUniqueWork(workName)
                return
            }
            val req = PeriodicWorkRequestBuilder<MishkatDailyNotificationWorker>(intervalHours, TimeUnit.HOURS)
                .setInputData(Data.Builder().putString(KEY_KIND, kind).build())
                .build()
            wm.enqueueUniquePeriodicWork(workName, ExistingPeriodicWorkPolicy.KEEP, req)
        }

        fun sendTestNotificationNow(context: Context) {
            MishkatNotificationChannels.showNotification(
                context = context,
                notifId = 2099,
                title = context.getString(R.string.notif_test_title),
                body = context.getString(R.string.notif_test_body),
                route = "mushaf",
                surahId = 18,
                ayahNum = 1
            )
        }
    }
}
