package com.mishkat.quran.data.audio

import com.mishkat.quran.domain.model.ReciterInfo

object EveryAyahUrlBuilder {
    private const val BASE_URL = "https://everyayah.com/data"

    fun buildAyahFileName(surahId: Int, ayahNumber: Int): String {
        val s = surahId.coerceIn(1, 114).toString().padStart(3, '0')
        val a = ayahNumber.coerceAtLeast(1).toString().padStart(3, '0')
        return "$s$a.mp3"
    }

    fun buildAyahUrl(reciter: ReciterInfo, surahId: Int, ayahNumber: Int): String {
        val fileName = buildAyahFileName(surahId, ayahNumber)
        return "$BASE_URL/${reciter.everyAyahFolder}/$fileName"
    }
}
