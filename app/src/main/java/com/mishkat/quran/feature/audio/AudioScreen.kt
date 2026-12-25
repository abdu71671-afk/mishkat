package com.mishkat.quran.feature.audio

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatPrimaryButton
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.components.OfflineShieldBadge
import com.mishkat.quran.core.theme.MishkatColors
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.domain.model.AudioPlaybackState
import com.mishkat.quran.domain.model.RepeatModeOption
import com.mishkat.quran.domain.model.SleepTimerOption
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.model.VerifiedReciters
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AudioScreen(
    playbackState: AudioPlaybackState,
    surahs: List<Surah>,
    onPlaySurah: (Surah) -> Unit,
    onTogglePlayPause: () -> Unit,
    onPreviousAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onSelectReciter: (String) -> Unit,
    onSelectRepeatMode: (RepeatModeOption) -> Unit,
    onChangeSilentPause: (Int) -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectSleepTimer: (SleepTimerOption) -> Unit,
    onOpenCommuteMode: () -> Unit,
    onOpenDownloadManager: () -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val activeReciter = VerifiedReciters.byId(playbackState.currentReciterId)
    val featuredSurahs = surahs.filter { it.id in listOf(1, 18, 36, 55, 67, 112) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.audio_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            OfflineShieldBadge()
        }

        // بطاقة المشغل الرئيسية
        MishkatCard(
            containerColor = extended.heroEmerald,
            borderColor = extended.goldAccent.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    R.string.audio_now_playing_format,
                    playbackState.currentSurahNameArabic,
                    playbackState.currentAyahNumber
                ),
                style = MaterialTheme.typography.titleLarge,
                color = extended.onHeroEmerald
            )
            Text(
                text = activeReciter.nameArabic,
                style = MaterialTheme.typography.bodyMedium,
                color = extended.goldAccent
            )
            Text(
                text = stringResource(
                    if (playbackState.isPlayingOfflineCache) R.string.audio_source_offline
                    else R.string.audio_source_stream
                ),
                style = MaterialTheme.typography.labelSmall,
                color = extended.onHeroEmerald.copy(alpha = 0.78f)
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPreviousAyah) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.audio_prev_cd),
                        tint = extended.onHeroEmerald
                    )
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (playbackState.isPlaying) R.string.audio_pause_cd else R.string.audio_play_cd
                        ),
                        tint = MishkatColors.GoldAccent
                    )
                }
                IconButton(onClick = onNextAyah) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.audio_next_cd),
                        tint = extended.onHeroEmerald
                    )
                }
            }
            playbackState.errorMessageRes?.let { resId ->
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = stringResource(resId),
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.goldContainer
                )
            }
        }

        // أزرار وضع التنقل ومدير التحميلات
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            MishkatPrimaryButton(
                text = stringResource(R.string.audio_open_commute),
                leadingIcon = Icons.Rounded.DirectionsCar,
                onClick = onOpenCommuteMode,
                modifier = Modifier.weight(1f)
            )
        }
        MishkatSecondaryButton(
            text = stringResource(R.string.audio_open_downloads),
            leadingIcon = Icons.Rounded.Download,
            onClick = onOpenDownloadManager,
            modifier = Modifier.fillMaxWidth()
        )

        // اختيار القارئ (10 قراء معتمدين)
        Text(
            text = stringResource(R.string.audio_reciters_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            VerifiedReciters.all.forEach { reciter ->
                FilterChip(
                    selected = reciter.id == playbackState.currentReciterId,
                    onClick = { onSelectReciter(reciter.id) },
                    label = { Text(text = reciter.nameArabic) }
                )
            }
        }

        // تشغيل سريع للسور
        if (featuredSurahs.isNotEmpty()) {
            Text(
                text = stringResource(R.string.audio_quick_surahs_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                featuredSurahs.forEach { surah ->
                    FilterChip(
                        selected = surah.id == playbackState.currentSurahId,
                        onClick = { onPlaySurah(surah) },
                        label = { Text(text = surah.arabicName) }
                    )
                }
            }
        }

        // التكرار وفاصل الصمت
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.audio_repeat_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                listOf(
                    RepeatModeOption.ONCE to R.string.audio_repeat_1x,
                    RepeatModeOption.THREE to R.string.audio_repeat_3x,
                    RepeatModeOption.FIVE to R.string.audio_repeat_5x,
                    RepeatModeOption.INFINITE to R.string.audio_repeat_inf
                ).forEach { (option, labelRes) ->
                    FilterChip(
                        selected = playbackState.repeatMode == option,
                        onClick = { onSelectRepeatMode(option) },
                        label = { Text(text = stringResource(labelRes)) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = stringResource(R.string.audio_silent_pause_format, playbackState.silentPauseSeconds),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = playbackState.silentPauseSeconds.toFloat(),
                onValueChange = { onChangeSilentPause(it.roundToInt()) },
                valueRange = 0f..10f,
                steps = 9
            )
        }

        // سرعة التشغيل
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.audio_speed_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                listOf(0.85f, 1.0f, 1.15f, 1.25f).forEach { speed ->
                    FilterChip(
                        selected = playbackState.playbackSpeed == speed,
                        onClick = { onSelectSpeed(speed) },
                        label = { Text(text = String.format("%.2f", speed)) }
                    )
                }
            }
        }

        // مؤقت النوم
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.audio_sleep_timer_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                listOf(
                    SleepTimerOption.OFF to R.string.audio_timer_off,
                    SleepTimerOption.MIN_15 to R.string.audio_timer_15,
                    SleepTimerOption.MIN_30 to R.string.audio_timer_30,
                    SleepTimerOption.MIN_45 to R.string.audio_timer_45,
                    SleepTimerOption.END_OF_SURAH to R.string.audio_timer_end_surah
                ).forEach { (option, labelRes) ->
                    FilterChip(
                        selected = playbackState.sleepTimer == option,
                        onClick = { onSelectSleepTimer(option) },
                        label = { Text(text = stringResource(labelRes)) }
                    )
                }
            }
            if (playbackState.sleepTimerRemainingSeconds > 0) {
                Spacer(modifier = Modifier.height(spacing.xs))
                val minutesLeft = (playbackState.sleepTimerRemainingSeconds + 59) / 60
                Text(
                    text = stringResource(R.string.audio_timer_remaining_format, minutesLeft),
                    style = MaterialTheme.typography.labelLarge,
                    color = extended.goldAccent
                )
            }
        }
    }
}
