package com.mishkat.quran.feature.tools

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatPrimaryButton
import com.mishkat.quran.core.format.toEasternArabicDigits
import com.mishkat.quran.core.share.MonthlyHarvestExporter
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.domain.model.UserPreferences
import kotlin.math.roundToInt

@Composable
fun ReadingStatsScreen(
    preferences: UserPreferences,
    bookmarksCount: Int,
    tadabburNotesCount: Int,
    dueHifzCount: Int,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val progress = (preferences.lastReadPage.toFloat() / 604f).coerceIn(0f, 1f)
    val percent = (progress * 100f).roundToInt().coerceIn(0, 100)
    val estimatedJuz = (((preferences.lastReadPage - 1) / 20) + 1).coerceIn(1, 30)

    // خريطة حرارية لآخر 90 يومًا (15 عمود × 6 صفوف) بألوان الزمرد المتدرجة
    val heatmapLevels = remember(preferences.khatmahStreakDays, preferences.khatmahCompletedPagesToday) {
        val activeDays = preferences.khatmahStreakDays.coerceIn(0, 90)
        List(90) { idx ->
            val daysAgo = 89 - idx
            when {
                daysAgo == 0 && preferences.khatmahCompletedPagesToday > 0 -> 3
                daysAgo < activeDays -> ((daysAgo % 3) + 1)
                else -> 0
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.search_back_cd)
                )
            }
            Text(
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        MishkatCard(
            containerColor = extended.heroEmerald,
            borderColor = extended.goldAccent.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.stats_progress_title),
                style = MaterialTheme.typography.titleMedium,
                color = extended.goldAccent
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = stringResource(
                    R.string.stats_page_juz_format,
                    preferences.lastReadPage.toEasternArabicDigits(),
                    estimatedJuz.toEasternArabicDigits()
                ),
                style = MaterialTheme.typography.headlineSmall,
                color = extended.onHeroEmerald
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = extended.goldAccent,
                trackColor = extended.onHeroEmerald.copy(alpha = 0.25f)
            )
            Spacer(modifier = Modifier.height(spacing.xxs))
            Text(
                text = stringResource(R.string.home_progress_percent_format, percent),
                style = MaterialTheme.typography.labelLarge,
                color = extended.onHeroEmerald
            )
        }

        // خريطة حرارية لنشاط القراءة خلال 90 يومًا
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.stats_heatmap_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                heatmapLevels.chunked(15).forEach { rowLevels ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowLevels.forEach { lvl ->
                            val cellColor = when (lvl) {
                                3 -> Color(0xFF0F4C3A)
                                2 -> Color(0xFF2D7A62)
                                1 -> Color(0xFF7CB4A2)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            }
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(cellColor)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = stringResource(R.string.stats_mercy_note),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            StatTile(stringResource(R.string.stats_streak_label), preferences.khatmahStreakDays.toEasternArabicDigits(), Modifier.weight(1f))
            StatTile(stringResource(R.string.stats_bookmarks_label), bookmarksCount.toEasternArabicDigits(), Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            StatTile(stringResource(R.string.stats_tadabbur_label), tadabburNotesCount.toEasternArabicDigits(), Modifier.weight(1f))
            StatTile(stringResource(R.string.stats_hifz_due_label), dueHifzCount.toEasternArabicDigits(), Modifier.weight(1f))
        }

        MishkatPrimaryButton(
            text = stringResource(R.string.stats_share_harvest),
            leadingIcon = Icons.Rounded.Share,
            onClick = {
                MonthlyHarvestExporter.shareMonthlyHarvest(
                    context = context,
                    pagesRead = preferences.lastReadPage,
                    streakDays = preferences.khatmahStreakDays,
                    bookmarksCount = bookmarksCount,
                    tadabburCount = tadabburNotesCount
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StatTile(title: String, value: String, modifier: Modifier = Modifier) {
    val extended = MishkatThemeTokens.colors
    MishkatCard(modifier = modifier) {
        Text(
            text = value,
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            color = extended.goldAccent
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
