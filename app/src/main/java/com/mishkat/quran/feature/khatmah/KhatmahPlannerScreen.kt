package com.mishkat.quran.feature.khatmah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatPrimaryButton
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.domain.model.UserPreferences
import com.mishkat.quran.domain.usecase.CalculateKhatmahUseCase
import com.mishkat.quran.feature.onboarding.formatWirdPages

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KhatmahPlannerScreen(
    preferences: UserPreferences,
    onSelectDuration: (days: Int, dailyPages: Int) -> Unit,
    onChangeCustomDailyPages: (Int) -> Unit,
    onMarkWirdDone: (nextStartPage: Int, completedPages: Int) -> Unit,
    onToggleMercyStreak: (Boolean) -> Unit,
    onToggleExcusedToday: (Boolean) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val haptic = LocalHapticFeedback.current
    val extended = MishkatThemeTokens.colors
    val calc = remember { CalculateKhatmahUseCase() }
    val plan = calc(
        targetDays = preferences.khatmahTargetDays,
        customDailyPages = preferences.dailyWirdPages,
        currentPage = preferences.khatmahCurrentPage
    )
    var doneNotice by remember { mutableStateOf(false) }

    val timeOptions = listOf(
        5 to R.string.time_fajr,
        8 to R.string.time_morning,
        16 to R.string.time_afternoon,
        20 to R.string.time_evening,
        22 to R.string.time_qiyam
    )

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
                text = stringResource(R.string.khatmah_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // بطاقة التقدم اليومي ونطاق الصفحات
        MishkatCard(
            containerColor = extended.heroEmerald,
            borderColor = extended.goldAccent.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.khatmah_daily_range_title),
                style = MaterialTheme.typography.labelLarge,
                color = extended.goldAccent
            )
            Spacer(modifier = Modifier.height(spacing.xxs))
            Text(
                text = stringResource(
                    R.string.khatmah_daily_range_format,
                    plan.startPage,
                    plan.endPage,
                    plan.dailyPages
                ),
                style = MaterialTheme.typography.titleLarge,
                color = extended.onHeroEmerald
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            LinearProgressIndicator(
                progress = { plan.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = extended.goldAccent,
                trackColor = extended.onHeroEmerald.copy(alpha = 0.25f)
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.khatmah_progress_format, plan.startPage - 1),
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.onHeroEmerald.copy(alpha = 0.85f)
                )
                Text(
                    text = stringResource(R.string.khatmah_streak_format, preferences.khatmahStreakDays),
                    style = MaterialTheme.typography.labelLarge,
                    color = extended.goldAccent
                )
            }
            Spacer(modifier = Modifier.height(spacing.md))
            MishkatPrimaryButton(
                text = stringResource(R.string.khatmah_mark_done),
                leadingIcon = Icons.Rounded.CheckCircle,
                onClick = {
                    val nextPage = if (plan.endPage >= 604) 1 else plan.endPage + 1
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onMarkWirdDone(nextPage, plan.dailyPages)
                    doneNotice = true
                },
                containerColor = extended.goldAccent,
                contentColor = extended.onGoldContainer,
                modifier = Modifier.fillMaxWidth()
            )
            if (doneNotice) {
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = stringResource(R.string.khatmah_done_notice),
                    style = MaterialTheme.typography.labelLarge,
                    color = extended.onHeroEmerald
                )
            }
        }

        // مدة الختمة المستهدفة
        Text(
            text = stringResource(R.string.khatmah_duration_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            listOf(
                15 to R.string.khatmah_days_15,
                30 to R.string.khatmah_days_30,
                60 to R.string.khatmah_days_60
            ).forEach { (days, labelRes) ->
                val calcDaily = calc(days, null, preferences.khatmahCurrentPage).dailyPages
                FilterChip(
                    selected = preferences.khatmahTargetDays == days,
                    onClick = { onSelectDuration(days, calcDaily) },
                    label = { Text(text = stringResource(labelRes)) }
                )
            }
        }

        // تعديل عدد الصفحات اليومي يدويًا
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onChangeCustomDailyPages(preferences.dailyWirdPages - 1) },
                    enabled = preferences.dailyWirdPages > 1
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = stringResource(R.string.library_decrease_wird)
                    )
                }
                Text(
                    text = formatWirdPages(preferences.dailyWirdPages),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = { onChangeCustomDailyPages(preferences.dailyWirdPages + 1) },
                    enabled = preferences.dailyWirdPages < 20
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.library_increase_wird)
                    )
                }
            }
        }

        // نظام الاستمرارية الرحيم (Mercy Streak & وضع الأعذار)
        MishkatCard(
            onClick = { onToggleMercyStreak(!preferences.mercyStreakEnabled) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.khatmah_mercy_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.khatmah_mercy_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = preferences.mercyStreakEnabled,
                    onCheckedChange = onToggleMercyStreak
                )
            }
        }

        if (preferences.mercyStreakEnabled) {
            MishkatCard(
                onClick = { onToggleExcusedToday(!preferences.excusedToday) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.khatmah_excused_today_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.khatmah_excused_today_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.excusedToday,
                        onCheckedChange = onToggleExcusedToday
                    )
                }
            }
        }

        // التذكير اليومي الهادئ (WorkManager)
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.khatmah_reminder_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = preferences.quietReminderEnabled,
                    onCheckedChange = { enabled ->
                        onUpdateReminder(enabled, preferences.reminderHour, 0)
                    }
                )
            }
            if (preferences.quietReminderEnabled) {
                Spacer(modifier = Modifier.height(spacing.xs))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    timeOptions.forEach { (hour, labelRes) ->
                        FilterChip(
                            selected = preferences.reminderHour == hour,
                            onClick = { onUpdateReminder(true, hour, 0) },
                            label = { Text(text = stringResource(labelRes)) }
                        )
                    }
                }
            }
        }
    }
}
