package com.mishkat.quran.core.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.theme.MishkatColors
import com.mishkat.quran.domain.model.AudioPlaybackState
import com.mishkat.quran.domain.model.VerifiedReciters

@Composable
fun AudioMiniPlayer(
    state: AudioPlaybackState,
    onOpenAudioHub: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val reciter = VerifiedReciters.byId(state.currentReciterId)

    Surface(
        onClick = onOpenAudioHub,
        shape = RoundedCornerShape(999.dp),
        color = MishkatColors.EmeraldPrimary,
        border = BorderStroke(1.dp, MishkatColors.GoldAccent.copy(alpha = 0.65f)),
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        R.string.audio_now_playing_format,
                        state.currentSurahNameArabic,
                        state.currentAyahNumber
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MishkatColors.OnEmerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = reciter.nameArabic,
                    style = MaterialTheme.typography.labelSmall,
                    color = MishkatColors.GoldAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onPrevious, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.audio_prev_cd),
                    tint = MishkatColors.OnEmerald
                )
            }
            IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(
                        if (state.isPlaying) R.string.audio_pause_cd else R.string.audio_play_cd
                    ),
                    tint = MishkatColors.GoldAccent
                )
            }
            IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.audio_next_cd),
                    tint = MishkatColors.OnEmerald
                )
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.audio_close_cd),
                    tint = MishkatColors.OnEmerald.copy(alpha = 0.78f)
                )
            }
        }
    }
}
