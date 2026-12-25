package com.mishkat.quran.core.tajweed

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

enum class TajweedRule(
    val lightColor: Color,
    val darkColor: Color
) {
    IDGHAM_GHUNNAH(lightColor = Color(0xFF1B7F5A), darkColor = Color(0xFF52D1A0)),
    IDGHAM_NO_GHUNNAH(lightColor = Color(0xFF6B7C85), darkColor = Color(0xFFAAB8C2)),
    IQLAB(lightColor = Color(0xFF2874A6), darkColor = Color(0xFF6BB6E8)),
    IKHFA(lightColor = Color(0xFFB45309), darkColor = Color(0xFFF3A75A)),
    IZHAR(lightColor = Color(0xFF0F766E), darkColor = Color(0xFF5EEAD4)),
    GHUNNAH(lightColor = Color(0xFF15803D), darkColor = Color(0xFF6EE7B7)),
    QALQALAH(lightColor = Color(0xFF1D4ED8), darkColor = Color(0xFF7CA7FA)),
    MADD(lightColor = Color(0xFF9F1239), darkColor = Color(0xFFFB7185));

    fun colorFor(isDark: Boolean): Color = if (isDark) darkColor else lightColor
}

/**
 * ملوّن قواعد التجويد المبني على القواعد الحتمية.
 * يحافظ حرفيًا على النص القرآني العثماني دون إضافة أو حذف أو تعديل أي حرف أو تشكيل.
 */
object TajweedHighlighter {

    private val qalqalahLetters = setOf('ق', 'ط', 'ب', 'ج', 'د')
    private val idghamGhunnahLetters = setOf('ي', 'ن', 'م', 'و')
    private val idghamNoGhunnahLetters = setOf('ل', 'ر')
    private val izharLetters = setOf('ء', 'أ', 'إ', 'آ', 'ه', 'ع', 'ح', 'غ', 'خ')
    private val ikhfaLetters = setOf(
        'ت', 'ث', 'ج', 'د', 'ذ', 'ز', 'س', 'ش', 'ص', 'ض', 'ط', 'ظ', 'ف', 'ق', 'ك'
    )
    private val tanweenMarks = setOf('ً', 'ٌ', 'ٍ')
    private const val SUKUN = 'ْ'
    private const val SUKUN_SMALL_HIGH = 'ۡ'
    private const val SHADDAH = 'ّ'
    private const val MADD_MARK = 'ٓ'
    private const val SMALL_HIGH_MEEM = 'ۢ'
    private const val FATHA = 'َ'
    private const val DAMMA = 'ُ'
    private const val KASRA = 'ِ'

    private fun isDiacritic(ch: Char): Boolean {
        val code = ch.code
        return code in 0x064B..0x065F ||
            code == 0x0670 ||
            code in 0x06D6..0x06DC ||
            code in 0x06DF..0x06E8 ||
            code in 0x06EA..0x06ED
    }

    private fun nextBaseLetterIndex(text: String, fromIndex: Int): Int {
        var i = fromIndex
        while (i < text.length) {
            val ch = text[i]
            if (!ch.isWhitespace() && !isDiacritic(ch)) {
                return i
            }
            i++
        }
        return -1
    }

    private fun markEndIndex(text: String, startIndex: Int): Int {
        var i = startIndex + 1
        while (i < text.length && isDiacritic(text[i])) {
            i++
        }
        return i
    }

    private fun ruleRangeMap(text: String): List<Triple<Int, Int, TajweedRule>> {
        val spans = mutableListOf<Triple<Int, Int, TajweedRule>>()
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (isDiacritic(ch) || ch.isWhitespace()) {
                i++
                continue
            }
            val end = markEndIndex(text, i)
            val marks = if (end > i + 1) text.substring(i + 1, end) else ""
            val hasSukoon = marks.contains(SUKUN) || marks.contains(SUKUN_SMALL_HIGH)
            val hasShaddah = marks.contains(SHADDAH)
            val hasTanween = marks.any { it in tanweenMarks }
            val hasSmallMeem = marks.contains(SMALL_HIGH_MEEM)
            val hasMaddMark = marks.contains(MADD_MARK)
            val nextIdx = nextBaseLetterIndex(text, end)
            val nextChar = if (nextIdx != -1) text[nextIdx] else null

            when {
                // المدود الفرعية (وجود علامة المد فوق الحرف)
                hasMaddMark -> {
                    spans.add(Triple(i, end, TajweedRule.MADD))
                }
                // الإقلاب (نون ساكنة أو تنوين متبوع بباء أو وجود ميم الإقلاب)
                hasSmallMeem || ((ch == 'ن' && (hasSukoon || marks.isEmpty())) && nextChar == 'ب') || (hasTanween && nextChar == 'ب') -> {
                    spans.add(Triple(i, end, TajweedRule.IQLAB))
                }
                // الغنة المشددة (نون أو ميم مشددة)
                (ch == 'ن' || ch == 'م') && hasShaddah -> {
                    spans.add(Triple(i, end, TajweedRule.GHUNNAH))
                }
                // أحكام النون الساكنة والتنوين
                (ch == 'ن' && (hasSukoon || (marks.isEmpty() && nextChar != null))) || hasTanween -> {
                    if (nextChar != null) {
                        val rule = when (nextChar) {
                            in idghamGhunnahLetters -> TajweedRule.IDGHAM_GHUNNAH
                            in idghamNoGhunnahLetters -> TajweedRule.IDGHAM_NO_GHUNNAH
                            in izharLetters -> TajweedRule.IZHAR
                            in ikhfaLetters -> TajweedRule.IKHFA
                            else -> null
                        }
                        if (rule != null) {
                            spans.add(Triple(i, end, rule))
                        }
                    }
                }
                // إخفاء شفوي / إدغام مثلين صغير (ميم ساكنة)
                ch == 'م' && hasSukoon -> {
                    if (nextChar == 'ب') {
                        spans.add(Triple(i, end, TajweedRule.IKHFA))
                    } else if (nextChar == 'م') {
                        spans.add(Triple(i, end, TajweedRule.IDGHAM_GHUNNAH))
                    }
                }
                // القلقلة (حروف قطب جد الساكنة أو عند الوقف بعلامات بسيطة)
                ch in qalqalahLetters && hasSukoon -> {
                    spans.add(Triple(i, end, TajweedRule.QALQALAH))
                }
                // مد طبيعي مبسط لحروف المد غير المتحركة
                (ch == 'ا' || ch == 'ى') && marks.isEmpty() && !hasMaddMark -> {
                    // لا نلوّن كل ألف حتى تبقى الصفحة هادئة ومريحة للعين
                }
                else -> {
                    if (marks.contains(FATHA) || marks.contains(DAMMA) || marks.contains(KASRA)) {
                        // نص عادي بلون القراءة الأساسي
                    }
                }
            }
            i = end
        }
        return spans
    }

    fun annotate(textUthmani: String, isDark: Boolean): AnnotatedString {
        return buildAnnotatedString {
            append(textUthmani)
            ruleRangeMap(textUthmani).forEach { (start, end, rule) ->
                if (start in 0..length && end in start..length) {
                    addStyle(
                        style = SpanStyle(color = rule.colorFor(isDark)),
                        start = start,
                        end = end
                    )
                }
            }
        }
    }
}
