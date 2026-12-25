package com.mishkat.quran.feature.mushaf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.domain.model.MishkatThemeMode
import com.mishkat.quran.domain.model.ReadingMode
import com.mishkat.quran.domain.model.UserPreferences
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickDisplaySheet(
    preferences: UserPreferences,
    isQiyamActive: Boolean,
    onDismiss: () -> Unit,
    onSelectTheme: (MishkatThemeMode) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onChangeReadingMode: (ReadingMode) -> Unit,
    onToggleCircadian: (Boolean) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onOpenTajweedGuide: () -> Unit,
    onToggleQiyam: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val spacing = MishkatThemeTokens.spacing

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenHorizontal)
                .padding(bottom = spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            Text(
                text = stringResource(R.string.display_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                MishkatThemeMode.entries.forEach { mode ->
                    FilterChip(
                        selected = preferences.themeMode == mode,
                        onClick = { onSelectTheme(mode) },
                        label = { Text(text = stringResource(mode.labelRes)) }
                    )
                }
            }

            Text(
                text = stringResource(R.string.display_reading_mode_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                FilterChip(
                    selected = preferences.readingMode == ReadingMode.PAGES,
                    onClick = { onChangeReadingMode(ReadingMode.PAGES) },
                    label = { Text(text = stringResource(R.string.display_mode_pages)) }
                )
                FilterChip(
                    selected = preferences.readingMode == ReadingMode.FLOW,
                    onClick = { onChangeReadingMode(ReadingMode.FLOW) },
                    label = { Text(text = stringResource(R.string.display_mode_flow)) }
                )
            }

            MishkatCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(
                        R.string.display_font_size_format,
                        preferences.quranFontSizeSp.roundToInt()
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Slider(
                    value = preferences.quranFontSizeSp,
                    onValueChange = onChangeFontSize,
                    valueRange = UserPreferences.MIN_FONT_SIZE_SP..UserPreferences.MAX_FONT_SIZE_SP
                )
            }

            // ألوان التجويد التفاعلية
            MishkatCard(
                onClick = { onToggleTajweed(!preferences.tajweedColorsEnabled) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.display_tajweed_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.display_tajweed_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.tajweedColorsEnabled,
                        onCheckedChange = onToggleTajweed
                    )
                }
                Spacer(modifier = Modifier.height(spacing.xs))
                MishkatSecondaryButton(
                    text = stringResource(R.string.tajweed_open_guide_button),
                    leadingIcon = Icons.Rounded.AutoStories,
                    onClick = {
                        onDismiss()
                        onOpenTajweedGuide()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            MishkatCard(
                onClick = { onToggleCircadian(!preferences.circadianPaperMode) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.display_circadian_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.display_circadian_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.circadianPaperMode,
                        onCheckedChange = onToggleCircadian
                    )
                }
            }

            MishkatCard(
                onClick = { onToggleQiyam(!isQiyamActive) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.display_qiyam_toggle_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.display_qiyam_toggle_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isQiyamActive,
                        onCheckedChange = onToggleQiyam
                    )
                }
            }
        }
    }
}
