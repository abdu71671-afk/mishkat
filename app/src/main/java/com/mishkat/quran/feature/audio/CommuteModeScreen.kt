package com.mishkat.quran.feature.audio

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.theme.MishkatColors
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.domain.model.AudioPlaybackState
import com.mishkat.quran.domain.model.VerifiedReciters

@Composable
fun CommuteModeScreen(
    playbackState: AudioPlaybackState,
    onTogglePlayPause: () -> Unit,
    onPreviousAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onPreviousSurah: () -> Unit,
    onNextSurah: () -> Unit,
    onBack: () -> Unit
) {
    val reciter = VerifiedReciters.byId(playbackState.currentReciterId)
    val spacing = MishkatThemeTokens.spacing
    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MishkatColors.AmoledBackground)
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onDragEnd = {
                        if (dragAccumulated > 100f) {
                            onNextAyah()
                        } else if (dragAccumulated < -100f) {
                            onPreviousAyah()
                        }
                        dragAccumulated = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                    }
                )
            }
            .padding(horizontal = spacing.xl, vertical = spacing.lg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.search_back_cd),
                    tint = MishkatColors.AmoledText
                )
            }
            Text(
                text = stringResource(R.string.commute_title),
                style = MaterialTheme.typography.titleLarge,
                color = MishkatColors.GoldAccent
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.lg)
        ) {
            Text(
                text = stringResource(R.string.home_resume_surah_format, playbackState.currentSurahNameArabic),
                style = MaterialTheme.typography.displaySmall,
                color = MishkatColors.AmoledText,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${playbackState.currentAyahNumber} / ${playbackState.totalAyahsInSurah}",
                style = MaterialTheme.typography.headlineMedium,
                color = MishkatColors.GoldAccent
            )
            Text(
                text = reciter.nameArabic,
                style = MaterialTheme.typography.titleLarge,
                color = MishkatColors.AmoledTextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(spacing.md))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledIconButton(
                    onClick = onPreviousAyah,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MishkatColors.AmoledSurface,
                        contentColor = MishkatColors.AmoledText
                    ),
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.audio_prev_cd),
                        modifier = Modifier.size(36.dp)
                    )
                }

                FilledIconButton(
                    onClick = onTogglePlayPause,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MishkatColors.GoldAccent,
                        contentColor = MishkatColors.OnGold
                    ),
                    modifier = Modifier.size(104.dp)
                ) {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (playbackState.isPlaying) R.string.audio_pause_cd else R.string.audio_play_cd
                        ),
                        modifier = Modifier.size(52.dp)
                    )
                }

                FilledIconButton(
                    onClick = onNextAyah,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MishkatColors.AmoledSurface,
                        contentColor = MishkatColors.AmoledText
                    ),
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.audio_next_cd),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Text(
                text = stringResource(R.string.commute_swipe_hint),
                style = MaterialTheme.typography.bodyMedium,
                color = MishkatColors.AmoledTextMuted,
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            MishkatSecondaryButton(
                text = stringResource(R.string.commute_prev_surah),
                onClick = onPreviousSurah,
                modifier = Modifier.weight(1f)
            )
            MishkatSecondaryButton(
                text = stringResource(R.string.commute_next_surah),
                onClick = onNextSurah,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
