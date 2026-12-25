package com.mishkat.quran.feature.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatArchEmblem
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatPrimaryButton
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.theme.MishkatColors
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.domain.model.MishkatThemeMode
import com.mishkat.quran.domain.model.UserPreferences
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    preferences: UserPreferences,
    onSelectTheme: (MishkatThemeMode) -> Unit,
    onSelectDailyWird: (Int) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onComplete: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm)
    ) {
        // الشريط العلوي: رقم الخطوة وزر التخطي
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(
                    R.string.onboarding_step_indicator,
                    pagerState.currentPage + 1,
                    3
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onComplete) {
                Text(
                    text = stringResource(R.string.onboarding_skip),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // مؤشر النقاط
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = spacing.xs),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                val isCurrent = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .width(if (isCurrent) 24.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCurrent) extended.goldAccent
                            else MaterialTheme.colorScheme.outline
                        )
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> OnboardingStepPrivacy()
                1 -> OnboardingStepThemeAndWird(
                    selectedTheme = preferences.themeMode,
                    selectedWirdPages = preferences.dailyWirdPages,
                    onSelectTheme = onSelectTheme,
                    onSelectWird = onSelectDailyWird
                )
                else -> OnboardingStepReminder(
                    enabled = preferences.quietReminderEnabled,
                    selectedHour = preferences.reminderHour,
                    onToggle = { isEnabled ->
                        onUpdateReminder(isEnabled, preferences.reminderHour, 0)
                    },
                    onSelectHour = { hour ->
                        onUpdateReminder(true, hour, 0)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        // أزرار التنقل السفلية
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (pagerState.currentPage > 0) {
                MishkatSecondaryButton(
                    text = stringResource(R.string.onboarding_previous),
                    leadingIcon = Icons.Rounded.ArrowForward,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            MishkatPrimaryButton(
                text = if (pagerState.currentPage < 2) {
                    stringResource(R.string.onboarding_next)
                } else {
                    stringResource(R.string.onboarding_start)
                },
                leadingIcon = if (pagerState.currentPage < 2) Icons.Rounded.ArrowBack else Icons.Rounded.CheckCircle,
                onClick = {
                    if (pagerState.currentPage < 2) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        onComplete()
                    }
                },
                modifier = Modifier.weight(if (pagerState.currentPage > 0) 1.4f else 1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepPrivacy() {
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = spacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MishkatCard(
            containerColor = extended.heroEmerald,
            borderColor = extended.goldAccent.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = spacing.lg),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MishkatArchEmblem(
                    color = MishkatColors.GoldAccent,
                    modifier = Modifier.size(92.dp)
                )
                Spacer(modifier = Modifier.height(spacing.md))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    color = extended.onHeroEmerald
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.xl))

        Text(
            text = stringResource(R.string.onboarding_step1_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(spacing.xs))
        Text(
            text = stringResource(R.string.onboarding_step1_desc),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(spacing.lg))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                R.string.onboarding_step1_badge_1,
                R.string.onboarding_step1_badge_2,
                R.string.onboarding_step1_badge_3
            ).forEach { resId ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = extended.goldContainer,
                    border = BorderStroke(1.dp, extended.goldAccent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = extended.goldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(resId),
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.onGoldContainer
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepThemeAndWird(
    selectedTheme: MishkatThemeMode,
    selectedWirdPages: Int,
    onSelectTheme: (MishkatThemeMode) -> Unit,
    onSelectWird: (Int) -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val wirdOptions = listOf(1, 2, 4, 6, 10, 20)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = spacing.sm)
    ) {
        Text(
            text = stringResource(R.string.onboarding_step2_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(spacing.xxs))
        Text(
            text = stringResource(R.string.onboarding_step2_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(spacing.md))

        MishkatThemeMode.entries.forEach { mode ->
            val isSelected = mode == selectedTheme
            val swatchBg = when (mode) {
                MishkatThemeMode.WARM_PARCHMENT -> MishkatColors.WarmParchmentBackground
                MishkatThemeMode.PURE_LIGHT -> MishkatColors.PureLightBackground
                MishkatThemeMode.DEEP_SLATE_DARK -> MishkatColors.DeepSlateBackground
                MishkatThemeMode.AMOLED_QIYAM -> MishkatColors.AmoledBackground
            }
            val swatchSurface = when (mode) {
                MishkatThemeMode.WARM_PARCHMENT -> MishkatColors.WarmParchmentSurface
                MishkatThemeMode.PURE_LIGHT -> MishkatColors.PureLightSurface
                MishkatThemeMode.DEEP_SLATE_DARK -> MishkatColors.DeepSlateSurface
                MishkatThemeMode.AMOLED_QIYAM -> MishkatColors.AmoledSurface
            }

            MishkatCard(
                onClick = { onSelectTheme(mode) },
                containerColor = if (isSelected) extended.goldContainer.copy(alpha = 0.45f) else extended.cardSurface,
                borderColor = if (isSelected) extended.goldAccent else extended.cardBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = spacing.xs)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    ThemePreviewSwatch(bg = swatchBg, surface = swatchSurface)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(mode.labelRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(mode.descriptionRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = extended.goldAccent
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(spacing.md))
        Text(
            text = stringResource(R.string.onboarding_wird_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(spacing.xs))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            wirdOptions.forEach { pages ->
                FilterChip(
                    selected = pages == selectedWirdPages,
                    onClick = { onSelectWird(pages) },
                    label = {
                        Text(
                            text = formatWirdPages(pages),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OnboardingStepReminder(
    enabled: Boolean,
    selectedHour: Int,
    onToggle: (Boolean) -> Unit,
    onSelectHour: (Int) -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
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
            .padding(vertical = spacing.md),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.onboarding_step3_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(spacing.xs))
        Text(
            text = stringResource(R.string.onboarding_step3_desc),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(spacing.xl))

        MishkatCard(
            onClick = { onToggle(!enabled) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = if (enabled) extended.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.onboarding_reminder_toggle_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                if (enabled) R.string.onboarding_reminder_toggle_on
                                else R.string.onboarding_reminder_toggle_off
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle
                )
            }
        }

        if (enabled) {
            Spacer(modifier = Modifier.height(spacing.lg))
            Text(
                text = stringResource(R.string.onboarding_reminder_time_label),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timeOptions.forEach { (hour, labelRes) ->
                    FilterChip(
                        selected = selectedHour == hour,
                        onClick = { onSelectHour(hour) },
                        label = {
                            Text(
                                text = stringResource(labelRes),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemePreviewSwatch(bg: Color, surface: Color) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, MishkatColors.GoldAccent.copy(alpha = 0.6f)),
        modifier = Modifier.size(44.dp)
    ) {
        Box(contentAlignment = Alignment.BottomCenter) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .background(surface)
            )
            Box(
                modifier = Modifier
                    .padding(bottom = 14.dp)
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MishkatColors.GoldAccent)
            )
        }
    }
}

@Composable
fun formatWirdPages(pages: Int): String = when (pages) {
    1 -> stringResource(R.string.onboarding_wird_page_single)
    2 -> stringResource(R.string.onboarding_wird_pages_dual)
    in 3..10 -> stringResource(R.string.onboarding_wird_pages_format, pages)
    else -> stringResource(R.string.onboarding_wird_pages_many, pages)
}
