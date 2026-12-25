package com.mishkat.quran.core.theme
import com.mishkat.quran.R

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * خط واجهة المستخدم العربي.
 * لتفعيل IBM Plex Sans Arabic بعد وضع ملفات الخط داخل res/font/:
 * استبدل FontFamily.SansSerif بتعريف FontFamily(Font(R.font.ibm_plex_sans_arabic_regular, ...))
 */
val MishkatUiFontFamily: FontFamily = FontFamily.SansSerif

/**
 * خط النص القرآني العثماني.
 * لتفعيل KFGQPC Uthmanic Script HAFS بعد وضع ملف الخط داخل res/font/:
 * استبدل FontFamily.Serif بتعريف FontFamily(Font(R.font.kfgqpc_uthmanic_script_hafs))
 */
val MishkatQuranFontFamily: FontFamily = FontFamily.Serif

val MishkatTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 38.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 34.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 26.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    labelLarge = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MishkatUiFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)

val QuranVerseTextStyle = TextStyle(
    fontFamily = MishkatQuranFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = 24.sp,
    lineHeight = 46.sp
)
