package com.mishkat.quran.data.local

/**
 * ثوابت قاعدة بيانات المصحف المحلية المعتمدة (Quran Foundation API v4 / مجمع الملك فهد).
 * يُحظر تمامًا توليد أي آية أو تفسير بالذكاء الاصطناعي.
 */
object LocalDatabaseContract {
    const val DATABASE_ASSET_PATH = "databases/mishkat_quran_v1.db"
    const val DATABASE_NAME = "mishkat_quran_v1.db"
    const val EXPECTED_DB_SHA256 = "765e106f64c294532e127d7db0c398257a30a52e2d59fd17ea9ff14657ae4e97"
    const val EXPECTED_SURAH_COUNT = 114
    const val EXPECTED_AYAH_COUNT = 6236
    const val EXPECTED_PAGE_COUNT = 604
    const val TAFSIR_MUYASSAR_SOURCE = "التفسير الميسر — مجمع الملك فهد"
}
