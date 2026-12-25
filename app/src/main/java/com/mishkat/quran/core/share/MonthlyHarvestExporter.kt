package com.mishkat.quran.core.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.mishkat.quran.R
import com.mishkat.quran.core.format.toEasternArabicDigits
import java.io.File
import java.io.FileOutputStream

object MonthlyHarvestExporter {

    fun shareMonthlyHarvest(
        context: Context,
        pagesRead: Int,
        streakDays: Int,
        bookmarksCount: Int,
        tadabburCount: Int
    ): Result<Unit> {
        return runCatching {
            val bitmap = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.parseColor("#0F4C3A"))

            val gold = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C59B43")
                style = Paint.Style.STROKE
                strokeWidth = 6f
            }
            canvas.drawRoundRect(RectF(56f, 56f, 1024f, 1294f), 40f, 40f, gold)

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C59B43")
                textSize = 54f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            canvas.drawText(context.getString(R.string.harvest_card_title), 540f, 220f, titlePaint)

            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FAF6EE")
                textSize = 46f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("الصفحات المقروءة: ${pagesRead.toEasternArabicDigits()}", 540f, 470f, bodyPaint)
            canvas.drawText("أيام الاستمرارية: ${streakDays.toEasternArabicDigits()}", 540f, 610f, bodyPaint)
            canvas.drawText("العلامات المرجعية: ${bookmarksCount.toEasternArabicDigits()}", 540f, 750f, bodyPaint)
            canvas.drawText("ملاحظات التدبر: ${tadabburCount.toEasternArabicDigits()}", 540f, 890f, bodyPaint)

            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C59B43")
                textSize = 40f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(context.getString(R.string.app_name), 540f, 1180f, brandPaint)

            shareBitmap(context, bitmap, "mishkat_monthly_harvest.png")
        }.map { Unit }
    }

    fun shareHadithCard(
        context: Context,
        hadithText: String,
        source: String
    ): Result<Unit> {
        return runCatching {
            val typeface = runCatching { ResourcesCompat.getFont(context, R.font.amiri_quran) }
                .getOrNull() ?: Typeface.SERIF
            val bitmap = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.parseColor("#FAF6EE"))

            val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F4C3A")
                style = Paint.Style.STROKE
                strokeWidth = 8f
            }
            canvas.drawRoundRect(RectF(52f, 52f, 1028f, 1298f), 36f, 36f, border)

            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#1A221F")
                textSize = if (hadithText.length > 350) 34f else 42f
                this.typeface = typeface
            }
            val layout = StaticLayout.Builder
                .obtain(hadithText.take(650), 0, hadithText.take(650).length, textPaint, 860)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(22f, 1.15f)
                .build()
            val y = ((1350f - layout.height) / 2f).coerceAtLeast(180f)
            canvas.save()
            canvas.translate(110f, y)
            layout.draw(canvas)
            canvas.restore()

            val srcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#C59B43")
                textSize = 32f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(source, 540f, 1200f, srcPaint)

            shareBitmap(context, bitmap, "mishkat_hadith_card.png")
        }.map { Unit }
    }

    private fun shareBitmap(context: Context, bitmap: Bitmap, filename: String) {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, filename)
        FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(intent, context.getString(R.string.share_card_chooser_title))
                .apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        )
    }
}
