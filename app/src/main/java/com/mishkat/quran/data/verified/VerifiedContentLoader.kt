package com.mishkat.quran.data.verified

import android.content.Context
import org.json.JSONObject

data class VerifiedDhikrItem(
    val id: String,
    val category: String,
    val categoryAr: String,
    val text: String,
    val count: Int,
    val source: String
)

data class VerifiedHadithItem(
    val id: String,
    val collection: String,
    val collectionAr: String,
    val number: Int,
    val text: String,
    val source: String
)

object VerifiedContentLoader {
    @Volatile
    private var cachedAdhkar: List<VerifiedDhikrItem>? = null

    @Volatile
    private var cachedHadiths: List<VerifiedHadithItem>? = null

    fun loadAdhkar(context: Context): List<VerifiedDhikrItem> {
        cachedAdhkar?.let { return it }
        return runCatching {
            val raw = context.assets.open("adhkar_hisn_verified.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONObject(raw).getJSONArray("items")
            val list = mutableListOf<VerifiedDhikrItem>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    VerifiedDhikrItem(
                        id = o.getString("id"),
                        category = o.getString("category"),
                        categoryAr = o.getString("categoryAr"),
                        text = o.getString("text"),
                        count = o.optInt("count", 1).coerceAtLeast(1),
                        source = o.optString("source", "")
                    )
                )
            }
            cachedAdhkar = list
            list
        }.getOrElse { emptyList() }
    }

    fun loadHadiths(context: Context): List<VerifiedHadithItem> {
        cachedHadiths?.let { return it }
        return runCatching {
            val raw = context.assets.open("hadith_verified.json")
                .bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONObject(raw).getJSONArray("items")
            val list = mutableListOf<VerifiedHadithItem>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    VerifiedHadithItem(
                        id = o.getString("id"),
                        collection = o.getString("collection"),
                        collectionAr = o.getString("collectionAr"),
                        number = o.optInt("number", 0),
                        text = o.getString("text"),
                        source = o.optString("source", "")
                    )
                )
            }
            cachedHadiths = list
            list
        }.getOrElse { emptyList() }
    }
}
