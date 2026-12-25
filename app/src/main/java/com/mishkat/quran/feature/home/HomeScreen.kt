package com.mishkat.quran.feature.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.IntegrityStatusDialog
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatPrimaryButton
import com.mishkat.quran.core.components.OfflineShieldBadge
import com.mishkat.quran.core.integrity.QuranIntegrityValidator
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.model.UserPreferences
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    preferences: UserPreferences,
    homeUiState: HomeUiState,
    integrityReport: QuranIntegrityValidator.IntegrityReport,
    onOpenSearch: () -> Unit,
    onResumeReading: (surahId: Int, ayahNumber: Int, pageNumber: Int) -> Unit,
    onOpenSurahInMushaf: (surah: Surah) -> Unit,
    onPlaySurahInAudio: (surah: Surah) -> Unit,
    onOpenKhatmah: () -> Unit,
    onOpenHifz: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenHifzQuiz: () -> Unit,
    onOpenTajweedGuide: () -> Unit,
    onOpenAdhkarTasbih: () -> Unit,
    onOpenPrayerQibla: () -> Unit,
    onOpenReadingStats: () -> Unit
) {
    var showIntegrityDialog by rememberSaveable { mutableStateOf(false) }
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors

    val mushafProgress = (preferences.lastReadPage.toFloat() / 604f).coerceIn(0f, 1f)
    val mushafProgressPercent = (mushafProgress * 100f).roundToInt().coerceIn(0, 100)
    val dailyTarget = preferences.dailyWirdPages.coerceAtLeast(1)
    val completedToday = preferences.khatmahCompletedPagesToday.coerceAtLeast(0)
    val remainingToday = (dailyTarget - completedToday).coerceAtLeast(0)
    val dailyProgress = (completedToday.toFloat() / dailyTarget.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        // الترويسة العربية: مشكاة + التحية + البحث + درع الأوفلاين
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_greeting),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                IconButton(
                    onClick = onOpenSearch,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = extended.cardSurface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.home_search_cd)
                    )
                }
                OfflineShieldBadge()
            }
        }

        // كبسولة العودة الفورية باللون الزمردي الداكن (#0F4C3A)
        MishkatCard(
            containerColor = extended.heroEmerald,
            borderColor = extended.goldAccent.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_resume_badge),
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.goldAccent
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = stringResource(
                            R.string.home_resume_surah_format,
                            preferences.lastReadSurahNameArabic
                        ),
                        style = MaterialTheme.typography.headlineSmall,
                        color = extended.onHeroEmerald
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = stringResource(
                            R.string.home_resume_details_format,
                            preferences.lastReadAyahNumber,
                            preferences.lastReadPage
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = extended.onHeroEmerald.copy(alpha = 0.85f)
                    )
                }

                GoldProgressRing(
                    progress = mushafProgress,
                    label = stringResource(R.string.home_progress_percent_format, mushafProgressPercent),
                    trackColor = extended.onHeroEmerald.copy(alpha = 0.22f),
                    progressColor = extended.goldAccent,
                    textColor = extended.onHeroEmerald
                )
            }

            Spacer(modifier = Modifier.height(spacing.md))

            MishkatPrimaryButton(
                text = stringResource(R.string.home_resume_cta),
                leadingIcon = Icons.Rounded.AutoStories,
                onClick = {
                    onResumeReading(
                        preferences.lastReadSurahId,
                        preferences.lastReadAyahNumber,
                        preferences.lastReadPage
                    )
                },
                containerColor = extended.goldAccent,
                contentColor = extended.onGoldContainer,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // بطاقتان متجاورتان: الختمة اليومية ومراجعة الحفظ
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            MishkatCard(
                onClick = onOpenKhatmah,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.home_khatmah_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                LinearProgressIndicator(
                    progress = { dailyProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = extended.goldAccent,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = if (remainingToday == 0) {
                        stringResource(R.string.home_khatmah_done_today)
                    } else {
                        stringResource(R.string.home_khatmah_remaining_format, remainingToday)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            MishkatCard(
                onClick = onOpenHifz,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stringResource(R.string.home_hifz_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = homeUiState.dueHifzReviewCount.toString(),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = extended.goldAccent
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = if (homeUiState.dueHifzReviewCount == 0) {
                        stringResource(R.string.home_hifz_zero_due)
                    } else {
                        stringResource(R.string.home_hifz_due_format, homeUiState.dueHifzReviewCount)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }


        // شبكة أدوات مشكاة السريعة (٨ أدوات فعّالة)
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Text(
                text = stringResource(R.string.home_quick_tools_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            val tools = listOf(
                Triple(R.string.tool_khatmah, Icons.Rounded.BookmarkAdded, onOpenKhatmah),
                Triple(R.string.tool_hifz_studio, Icons.Rounded.School, onOpenHifz),
                Triple(R.string.tool_mutashabihat_quiz, Icons.Rounded.Quiz, onOpenHifzQuiz),
                Triple(R.string.tool_tajweed_guide, Icons.Rounded.MenuBook, onOpenTajweedGuide),
                Triple(R.string.tool_adhkar_tasbih, Icons.Rounded.AutoAwesome, onOpenAdhkarTasbih),
                Triple(R.string.tool_prayer_qibla, Icons.Rounded.Explore, onOpenPrayerQibla),
                Triple(R.string.tool_tadabbur_journal, Icons.Rounded.EditNote, onOpenLibrary),
                Triple(R.string.tool_reading_stats, Icons.Rounded.BarChart, onOpenReadingStats)
            )
            tools.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    pair.forEach { (labelRes, icon, action) ->
                        QuickToolTile(
                            label = stringResource(labelRes),
                            icon = icon,
                            onClick = action,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // قائمة السور المفضلة السريعة
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Text(
                text = stringResource(R.string.home_favorites_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.home_favorites_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (homeUiState.favoriteSurahs.isEmpty()) {
            MishkatCard(
                onClick = { showIntegrityDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.search_db_missing_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = stringResource(R.string.search_db_missing_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                homeUiState.favoriteSurahs.forEach { surah ->
                    FavoriteSurahRow(
                        surah = surah,
                        onOpen = { onOpenSurahInMushaf(surah) },
                        onPlay = { onPlaySurahInAudio(surah) }
                    )
                }
            }
        }
    }

    if (showIntegrityDialog) {
        IntegrityStatusDialog(
            report = integrityReport,
            onDismiss = { showIntegrityDialog = false }
        )
    }
}

@Composable
private fun FavoriteSurahRow(
    surah: Surah,
    onOpen: () -> Unit,
    onPlay: () -> Unit
) {
    val extended = MishkatThemeTokens.colors
    val spacing = MishkatThemeTokens.spacing

    MishkatCard(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(extended.goldContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = surah.id.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    color = extended.onGoldContainer
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_resume_surah_format, surah.arabicName),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.home_surah_meta_format,
                        surah.revelationType,
                        surah.ayahCount,
                        surah.startPage
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onPlay,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.home_play_surah_cd, surah.arabicName)
                )
            }
        }
    }
}

@Composable
private fun GoldProgressRing(
    progress: Float,
    label: String,
    trackColor: Color,
    progressColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier.size(68.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 6.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                color = progressColor,
                startAngle = -90f,
                sweepAngle = 360f * progress.coerceIn(0f, 1f),
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor
        )
    }
}


@Composable
private fun QuickToolTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MishkatThemeTokens.colors
    val spacing = MishkatThemeTokens.spacing
    MishkatCard(
        onClick = onClick,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(extended.goldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = extended.onGoldContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Start,
                maxLines = 2,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
