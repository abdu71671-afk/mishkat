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
import com.mishkat.quran.R
import java.io.File
import java.io.FileOutputStream

object VerseCardExporter {

    fun shareVerseCard(
        context: Context,
        surahNameArabic: String,
        ayahNumber: Int,
        textUthmani: String
    ): Result<Unit> {
        return runCatching {
            val bitmap = renderCardBitmap(
                appName = context.getString(R.string.app_name),
                surahNameArabic = surahNameArabic,
                ayahNumber = ayahNumber,
                textUthmani = textUthmani
            )
            val shareDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val outFile = File(shareDir, "mishkat_ayah_${surahNameArabic}_$ayahNumber.png")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(
                shareIntent,
                context.getString(R.string.share_card_chooser_title)
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    private fun renderCardBitmap(
        appName: String,
        surahNameArabic: String,
        ayahNumber: Int,
        textUthmani: String
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // خلفية الورق الدافئ (#FAF6EE)
        canvas.drawColor(Color.parseColor("#FAF6EE"))

        // إطار زمردي خارجي (#0F4C3A)
        val emeraldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C3A")
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
        canvas.drawRoundRect(RectF(54f, 54f, width - 54f, height - 54f), 44f, 44f, emeraldPaint)

        // إطار ذهبي داخلي (#C59B43)
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C59B43")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(RectF(78f, 78f, width - 78f, height - 78f), 32f, 32f, goldPaint)

        // عنوان السورة أعلى البطاقة
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C3A")
            textSize = 46f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("سورة $surahNameArabic", width / 2f, 185f, headerPaint)

        // نص الآية العثماني
        val versePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1A221F")
            textSize = if (textUthmani.length > 220) 42f else 54f
            typeface = Typeface.SERIF
        }
        val textWidth = width - 220
        val verseLayout = StaticLayout.Builder
            .obtain(textUthmani, 0, textUthmani.length, versePaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(26f, 1.15f)
            .build()

        val textY = ((height - verseLayout.height) / 2f).coerceAtLeast(260f)
        canvas.save()
        canvas.translate(110f, textY)
        verseLayout.draw(canvas)
        canvas.restore()

        // تذييل رقم الآية وهوية مِشْكاة
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C59B43")
            textSize = 38f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("الآية $ayahNumber", width / 2f, height - 180f, metaPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C3A")
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(appName, width / 2f, height - 120f, brandPaint)

        return bitmap
    }
}
