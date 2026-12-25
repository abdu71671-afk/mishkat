package com.mishkat.quran.domain.model

import androidx.annotation.StringRes
import com.mishkat.quran.R

enum class MishkatThemeMode(
    val storageKey: String,
    @StringRes val labelRes: Int,
    @StringRes val descriptionRes: Int,
    val isDark: Boolean
) {
    WARM_PARCHMENT(
        storageKey = "warm_parchment",
        labelRes = R.string.theme_warm_parchment,
        descriptionRes = R.string.theme_warm_parchment_desc,
        isDark = false
    ),
    PURE_LIGHT(
        storageKey = "pure_light",
        labelRes = R.string.theme_pure_light,
        descriptionRes = R.string.theme_pure_light_desc,
        isDark = false
    ),
    DEEP_SLATE_DARK(
        storageKey = "deep_slate_dark",
        labelRes = R.string.theme_deep_slate_dark,
        descriptionRes = R.string.theme_deep_slate_dark_desc,
        isDark = true
    ),
    AMOLED_QIYAM(
        storageKey = "amoled_qiyam",
        labelRes = R.string.theme_amoled_qiyam,
        descriptionRes = R.string.theme_amoled_qiyam_desc,
        isDark = true
    );

    companion object {
        fun fromStorageKey(key: String?): MishkatThemeMode =
            entries.firstOrNull { it.storageKey == key } ?: WARM_PARCHMENT
    }
}
