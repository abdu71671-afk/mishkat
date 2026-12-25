package com.mishkat.quran.core.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.mishkat.quran.domain.model.MishkatThemeMode
import java.util.Calendar

@Immutable
data class MishkatExtendedColors(
    val goldAccent: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val heroEmerald: Color,
    val onHeroEmerald: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val skeletonBase: Color,
    val skeletonHighlight: Color
)

val LocalMishkatColors = staticCompositionLocalOf {
    MishkatExtendedColors(
        goldAccent = MishkatColors.GoldAccent,
        goldContainer = MishkatColors.GoldContainerLight,
        onGoldContainer = MishkatColors.OnGold,
        heroEmerald = MishkatColors.EmeraldPrimary,
        onHeroEmerald = MishkatColors.OnEmerald,
        cardSurface = MishkatColors.WarmParchmentSurface,
        cardBorder = MishkatColors.WarmParchmentOutline,
        skeletonBase = MishkatColors.WarmParchmentSurface,
        skeletonHighlight = MishkatColors.WarmParchmentSurfaceHigh
    )
}

private val WarmParchmentScheme: ColorScheme = lightColorScheme(
    primary = MishkatColors.EmeraldPrimary,
    onPrimary = MishkatColors.OnEmerald,
    primaryContainer = MishkatColors.EmeraldContainerLight,
    onPrimaryContainer = MishkatColors.EmeraldPrimary,
    secondary = MishkatColors.GoldAccent,
    onSecondary = MishkatColors.OnGold,
    secondaryContainer = MishkatColors.GoldContainerLight,
    onSecondaryContainer = MishkatColors.OnGold,
    background = MishkatColors.WarmParchmentBackground,
    onBackground = MishkatColors.WarmParchmentText,
    surface = MishkatColors.WarmParchmentSurface,
    onSurface = MishkatColors.WarmParchmentText,
    surfaceVariant = MishkatColors.WarmParchmentSurfaceHigh,
    onSurfaceVariant = MishkatColors.WarmParchmentTextMuted,
    outline = MishkatColors.WarmParchmentOutline,
    error = MishkatColors.ErrorLight
)

private val PureLightScheme: ColorScheme = lightColorScheme(
    primary = MishkatColors.EmeraldPrimary,
    onPrimary = MishkatColors.OnEmerald,
    primaryContainer = MishkatColors.EmeraldContainerLight,
    onPrimaryContainer = MishkatColors.EmeraldPrimary,
    secondary = MishkatColors.GoldAccent,
    onSecondary = MishkatColors.OnGold,
    secondaryContainer = MishkatColors.GoldContainerLight,
    onSecondaryContainer = MishkatColors.OnGold,
    background = MishkatColors.PureLightBackground,
    onBackground = MishkatColors.PureLightText,
    surface = MishkatColors.PureLightSurface,
    onSurface = MishkatColors.PureLightText,
    surfaceVariant = MishkatColors.PureLightSurfaceHigh,
    onSurfaceVariant = MishkatColors.PureLightTextMuted,
    outline = MishkatColors.PureLightOutline,
    error = MishkatColors.ErrorLight
)

private val DeepSlateDarkScheme: ColorScheme = darkColorScheme(
    primary = MishkatColors.GoldAccent,
    onPrimary = MishkatColors.OnGold,
    primaryContainer = MishkatColors.EmeraldPrimary,
    onPrimaryContainer = MishkatColors.DeepSlateText,
    secondary = MishkatColors.EmeraldLightAccent,
    onSecondary = MishkatColors.DeepSlateText,
    secondaryContainer = MishkatColors.GoldContainerDark,
    onSecondaryContainer = MishkatColors.DeepSlateText,
    background = MishkatColors.DeepSlateBackground,
    onBackground = MishkatColors.DeepSlateText,
    surface = MishkatColors.DeepSlateSurface,
    onSurface = MishkatColors.DeepSlateText,
    surfaceVariant = MishkatColors.DeepSlateSurfaceHigh,
    onSurfaceVariant = MishkatColors.DeepSlateTextMuted,
    outline = MishkatColors.DeepSlateOutline,
    error = MishkatColors.ErrorDark
)

private val AmoledQiyamScheme: ColorScheme = darkColorScheme(
    primary = MishkatColors.GoldAccent,
    onPrimary = MishkatColors.OnGold,
    primaryContainer = MishkatColors.AmoledSurface,
    onPrimaryContainer = MishkatColors.AmoledText,
    secondary = MishkatColors.EmeraldLightAccent,
    onSecondary = MishkatColors.AmoledText,
    secondaryContainer = MishkatColors.GoldContainerDark,
    onSecondaryContainer = MishkatColors.AmoledText,
    background = MishkatColors.AmoledBackground,
    onBackground = MishkatColors.AmoledText,
    surface = MishkatColors.AmoledSurface,
    onSurface = MishkatColors.AmoledText,
    surfaceVariant = MishkatColors.AmoledSurfaceHigh,
    onSurfaceVariant = MishkatColors.AmoledTextMuted,
    outline = MishkatColors.AmoledOutline,
    error = MishkatColors.ErrorDark
)

private fun circadianWarmthFraction(): Float {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 9..15 -> 0.0f
        in 6..8 -> 0.12f
        in 16..18 -> 0.16f
        in 19..21 -> 0.28f
        else -> 0.36f
    }
}

private fun applyCircadianWarmth(scheme: ColorScheme, fraction: Float): ColorScheme {
    if (fraction <= 0f) return scheme
    val warmTint = Color(0xFFE8D8B5)
    return scheme.copy(
        background = lerp(scheme.background, warmTint, fraction),
        surface = lerp(scheme.surface, warmTint, fraction * 0.8f)
    )
}

private fun extendedColorsFor(mode: MishkatThemeMode): MishkatExtendedColors = when (mode) {
    MishkatThemeMode.WARM_PARCHMENT -> MishkatExtendedColors(
        goldAccent = MishkatColors.GoldAccent,
        goldContainer = MishkatColors.GoldContainerLight,
        onGoldContainer = MishkatColors.OnGold,
        heroEmerald = MishkatColors.EmeraldPrimary,
        onHeroEmerald = MishkatColors.OnEmerald,
        cardSurface = MishkatColors.WarmParchmentSurface,
        cardBorder = MishkatColors.WarmParchmentOutline,
        skeletonBase = MishkatColors.WarmParchmentSurface,
        skeletonHighlight = MishkatColors.WarmParchmentSurfaceHigh
    )

    MishkatThemeMode.PURE_LIGHT -> MishkatExtendedColors(
        goldAccent = MishkatColors.GoldAccent,
        goldContainer = MishkatColors.GoldContainerLight,
        onGoldContainer = MishkatColors.OnGold,
        heroEmerald = MishkatColors.EmeraldPrimary,
        onHeroEmerald = MishkatColors.OnEmerald,
        cardSurface = MishkatColors.PureLightSurface,
        cardBorder = MishkatColors.PureLightOutline,
        skeletonBase = MishkatColors.PureLightSurface,
        skeletonHighlight = MishkatColors.PureLightSurfaceHigh
    )

    MishkatThemeMode.DEEP_SLATE_DARK -> MishkatExtendedColors(
        goldAccent = MishkatColors.GoldAccent,
        goldContainer = MishkatColors.GoldContainerDark,
        onGoldContainer = MishkatColors.DeepSlateText,
        heroEmerald = MishkatColors.EmeraldPrimary,
        onHeroEmerald = MishkatColors.DeepSlateText,
        cardSurface = MishkatColors.DeepSlateSurface,
        cardBorder = MishkatColors.DeepSlateOutline,
        skeletonBase = MishkatColors.DeepSlateSurface,
        skeletonHighlight = MishkatColors.DeepSlateSurfaceHigh
    )

    MishkatThemeMode.AMOLED_QIYAM -> MishkatExtendedColors(
        goldAccent = MishkatColors.GoldAccent,
        goldContainer = MishkatColors.GoldContainerDark,
        onGoldContainer = MishkatColors.AmoledText,
        heroEmerald = MishkatColors.AmoledSurface,
        onHeroEmerald = MishkatColors.AmoledText,
        cardSurface = MishkatColors.AmoledSurface,
        cardBorder = MishkatColors.AmoledOutline,
        skeletonBase = MishkatColors.AmoledSurface,
        skeletonHighlight = MishkatColors.AmoledSurfaceHigh
    )
}

@Composable
fun MishkatTheme(
    themeMode: MishkatThemeMode = MishkatThemeMode.WARM_PARCHMENT,
    circadianPaperMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val baseScheme = when (themeMode) {
        MishkatThemeMode.WARM_PARCHMENT -> WarmParchmentScheme
        MishkatThemeMode.PURE_LIGHT -> PureLightScheme
        MishkatThemeMode.DEEP_SLATE_DARK -> DeepSlateDarkScheme
        MishkatThemeMode.AMOLED_QIYAM -> AmoledQiyamScheme
    }
    val colorScheme = if (circadianPaperMode && !themeMode.isDark) {
        applyCircadianWarmth(baseScheme, circadianWarmthFraction())
    } else {
        baseScheme
    }
    val extendedColors = extendedColorsFor(themeMode)
    val spacing = MishkatSpacing()

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !themeMode.isDark
                controller.isAppearanceLightNavigationBars = !themeMode.isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalMishkatColors provides extendedColors,
        LocalMishkatSpacing provides spacing
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MishkatTypography,
            shapes = MishkatShapes,
            content = content
        )
    }
}

object MishkatThemeTokens {
    val colors: MishkatExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMishkatColors.current

    val spacing: MishkatSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalMishkatSpacing.current
}
