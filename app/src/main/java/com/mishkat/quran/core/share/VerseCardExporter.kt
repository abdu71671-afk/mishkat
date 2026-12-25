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

enum class VerseCardTemplate(
    val bgHex: String,
    val borderHex: String,
    val accentHex: String,
    val textHex: String,
    val headerHex: String
) {
    WARM_PARCHMENT(
        bgHex = "#FAF6EE",
        borderHex = "#0F4C3A",
        accentHex = "#C59B43",
        textHex = "#1A221F",
        headerHex = "#0F4C3A"
    ),
    ROYAL_EMERALD(
        bgHex = "#0F4C3A",
        borderHex = "#C59B43",
        accentHex = "#C59B43",
        textHex = "#FAF6EE",
        headerHex = "#FAF6EE"
    ),
    NIGHT_BLACK(
        bgHex = "#000000",
        borderHex = "#C59B43",
        accentHex = "#C59B43",
        textHex = "#EDE8DC",
        headerHex = "#EDE8DC"
    )
}

object VerseCardExporter {

    fun shareVerseCard(
        context: Context,
        surahNameArabic: String,
        ayahNumber: Int,
        textUthmani: String,
        template: VerseCardTemplate = VerseCardTemplate.WARM_PARCHMENT
    ): Result<Unit> {
        return runCatching {
            val quranTypeface = runCatching {
                ResourcesCompat.getFont(context, R.font.amiri_quran)
            }.getOrNull() ?: Typeface.SERIF

            val bitmap = renderCardBitmap(
                appName = context.getString(R.string.app_name),
                surahNameArabic = surahNameArabic,
                ayahNumber = ayahNumber,
                textUthmani = textUthmani,
                template = template,
                quranTypeface = quranTypeface
            )
            val shareDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val outFile = File(shareDir, "mishkat_ayah_${surahNameArabic}_${ayahNumber}_${template.name}.png")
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
        }.map { Unit }
    }

    private fun renderCardBitmap(
        appName: String,
        surahNameArabic: String,
        ayahNumber: Int,
        textUthmani: String,
        template: VerseCardTemplate,
        quranTypeface: Typeface
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.parseColor(template.bgHex))

        val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(template.borderHex)
            style = Paint.Style.STROKE
            strokeWidth = 10f
        }
        canvas.drawRoundRect(RectF(54f, 54f, width - 54f, height - 54f), 44f, 44f, outerPaint)

        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(template.accentHex)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawRoundRect(RectF(78f, 78f, width - 78f, height - 78f), 32f, 32f, accentPaint)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(template.headerHex)
            textSize = 48f
            textAlign = Paint.Align.CENTER
            typeface = quranTypeface
        }
        canvas.drawText("سورة $surahNameArabic", width / 2f, 185f, headerPaint)

        val displayText = "$textUthmani ﴿${ayahNumber.toEasternArabicDigits()}﴾"
        val versePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(template.textHex)
            textSize = if (textUthmani.length > 220) 42f else 54f
            typeface = quranTypeface
        }
        val textWidth = width - 220
        val verseLayout = StaticLayout.Builder
            .obtain(displayText, 0, displayText.length, versePaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(28f, 1.2f)
            .build()

        val textY = ((height - verseLayout.height) / 2f).coerceAtLeast(260f)
        canvas.save()
        canvas.translate(110f, textY)
        verseLayout.draw(canvas)
        canvas.restore()

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(template.accentHex)
            textSize = 38f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("الآية ${ayahNumber.toEasternArabicDigits()}", width / 2f, height - 180f, metaPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(template.headerHex)
            textSize = 34f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(appName, width / 2f, height - 120f, brandPaint)

        return bitmap
    }
}
