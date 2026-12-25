package com.mishkat.quran.domain.model

enum class ReadingMode(val storageKey: String) {
    PAGES("pages"),
    FLOW("flow");

    companion object {
        fun fromStorageKey(key: String?): ReadingMode =
            entries.firstOrNull { it.storageKey == key } ?: PAGES
    }
}
