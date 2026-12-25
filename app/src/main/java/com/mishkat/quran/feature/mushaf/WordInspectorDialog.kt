package com.mishkat.quran.feature.mushaf

import android.speech.tts.TextToSpeech
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatPrimaryButton
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.core.theme.QuranVerseTextStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordInspectorDialog(
    ayahTextUthmani: String,
    initialWord: String? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val words = remember(ayahTextUthmani) {
        ayahTextUthmani
            .split(Regex("""\s+"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
    }
    var selectedWord by remember(ayahTextUthmani, initialWord) {
        mutableStateOf(initialWord?.takeIf { it.isNotBlank() } ?: words.firstOrNull().orEmpty())
    }
    var ttsStatusRes by remember { mutableStateOf<Int?>(null) }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }
    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.word_inspector_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MishkatCard(
                    containerColor = extended.goldContainer.copy(alpha = 0.45f),
                    borderColor = extended.goldAccent.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = selectedWord,
                        style = QuranVerseTextStyle.copy(fontSize = 36.sp, lineHeight = 56.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                MishkatPrimaryButton(
                    text = stringResource(R.string.word_inspector_pronounce),
                    leadingIcon = Icons.AutoMirrored.Rounded.VolumeUp,
                    onClick = {
                        if (ttsReady) {
                            val localeResult = tts.setLanguage(Locale("ar"))
                            if (localeResult == TextToSpeech.LANG_MISSING_DATA ||
                                localeResult == TextToSpeech.LANG_NOT_SUPPORTED
                            ) {
                                ttsStatusRes = R.string.word_inspector_tts_unavailable
                            } else {
                                tts.speak(selectedWord, TextToSpeech.QUEUE_FLUSH, null, "mishkat_word")
                                ttsStatusRes = R.string.word_inspector_tts_ready
                            }
                        } else {
                            ttsStatusRes = R.string.word_inspector_tts_unavailable
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                ttsStatusRes?.let { resId ->
                    Text(
                        text = stringResource(resId),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }

                Text(
                    text = stringResource(R.string.word_inspector_status_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = stringResource(R.string.word_inspector_status_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = stringResource(R.string.word_inspector_select_hint),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    words.forEachIndexed { idx, w ->
                        FilterChip(
                            selected = w == selectedWord,
                            onClick = {
                                selectedWord = w
                                ttsStatusRes = null
                            },
                            label = {
                                Text(
                                    text = w,
                                    style = QuranVerseTextStyle.copy(fontSize = 18.sp, lineHeight = 26.sp)
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.word_inspector_close))
            }
        }
    )
}
