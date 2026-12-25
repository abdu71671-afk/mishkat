package com.mishkat.quran.core.format

/**
 * تحويل الأرقام القياسية إلى الأرقام العربية الشرقية (٠١٢٣٤٥٦٧٨٩).
 */
fun Int.toEasternArabicDigits(): String {
    val eastern = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return toString().map { ch ->
        if (ch in '0'..'9') eastern[ch - '0'] else ch
    }.joinToString("")
}

fun String.toEasternArabicDigits(): String {
    val eastern = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return map { ch ->
        if (ch in '0'..'9') eastern[ch - '0'] else ch
    }.joinToString("")
}
