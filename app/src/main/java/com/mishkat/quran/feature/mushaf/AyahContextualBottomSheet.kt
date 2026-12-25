package com.mishkat.quran.feature.mushaf

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Spellcheck
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.components.WarmSkeletonCardGroup
import com.mishkat.quran.core.share.VerseCardExporter
import com.mishkat.quran.core.share.VerseCardTemplate
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.core.theme.QuranVerseTextStyle
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.model.Bookmark

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AyahContextualBottomSheet(
    state: AyahSheetState,
    khatmahMarker: Bookmark?,
    onDismiss: () -> Unit,
    onListen: (Ayah) -> Unit,
    onHifzRepeat: (Ayah) -> Unit,
    onSaveBookmarkColor: (Ayah, String) -> Unit,
    onRemoveBookmark: (Bookmark) -> Unit,
    onToggleKhatmahMarker: (Ayah, Boolean) -> Unit,
    onSaveTadabburNote: (Ayah, String) -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors

    var showFullTafsirDialog by remember { mutableStateOf(false) }
    var showBookmarkPicker by remember { mutableStateOf(false) }
    var showTadabburDialog by remember { mutableStateOf(false) }
    var showWordInspector by remember { mutableStateOf(false) }
    var showShareTemplates by remember { mutableStateOf(false) }
    var tadabburInput by remember { mutableStateOf("") }
    var feedbackRes by remember { mutableStateOf<Int?>(null) }

    val isKhatmahOnThisAyah = khatmahMarker?.surahId == state.ayah.surahId &&
        khatmahMarker.ayahNumber == state.ayah.ayahNumber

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
            // عنوان الآية
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(
                            R.string.ayah_sheet_title_format,
                            state.surahNameArabic,
                            state.ayah.ayahNumber
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(
                            R.string.ayah_sheet_meta_format,
                            state.ayah.pageNumber,
                            state.ayah.juzNumber
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // نص الآية الموثق
            MishkatCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = state.ayah.textUthmani,
                    style = QuranVerseTextStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start
                )
            }

            // الأزرار الأيقونية الخمسة العربية
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                AyahActionPill(
                    icon = Icons.Rounded.Headphones,
                    label = stringResource(R.string.ayah_action_listen),
                    onClick = {
                        onListen(state.ayah)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
                AyahActionPill(
                    icon = Icons.Rounded.Repeat,
                    label = stringResource(R.string.ayah_action_hifz),
                    onClick = {
                        onHifzRepeat(state.ayah)
                        feedbackRes = R.string.hifz_logged_notice
                    },
                    modifier = Modifier.weight(1f)
                )
                AyahActionPill(
                    icon = Icons.Rounded.MenuBook,
                    label = stringResource(R.string.ayah_action_tafsir),
                    onClick = { showFullTafsirDialog = true },
                    modifier = Modifier.weight(1f)
                )
                AyahActionPill(
                    icon = if (state.permanentBookmark != null) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    label = stringResource(R.string.ayah_action_bookmark),
                    onClick = { showBookmarkPicker = !showBookmarkPicker },
                    modifier = Modifier.weight(1f)
                )
                AyahActionPill(
                    icon = Icons.Rounded.EditNote,
                    label = stringResource(R.string.ayah_action_tadabbur),
                    onClick = { showTadabburDialog = true },
                    modifier = Modifier.weight(1f)
                )
            }

            feedbackRes?.let { resId ->
                Text(
                    text = stringResource(resId),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }

            // اختيار ألوان العلامة الدائمة
            if (showBookmarkPicker) {
                val colorOptions = listOf(
                    Triple("emerald", R.string.bookmark_color_emerald, Color(0xFF0F4C3A)),
                    Triple("gold", R.string.bookmark_color_gold, Color(0xFFC59B43)),
                    Triple("ruby", R.string.bookmark_color_ruby, Color(0xFF8E2430)),
                    Triple("indigo", R.string.bookmark_color_indigo, Color(0xFF2B4162))
                )
                MishkatCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.ayah_bookmark_colors_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        colorOptions.forEach { (tag, labelRes, swatch) ->
                            val selected = state.permanentBookmark?.colorTag == tag
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    if (selected && state.permanentBookmark != null) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onRemoveBookmark(state.permanentBookmark)
                                        feedbackRes = R.string.bookmark_removed_notice
                                    } else {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onSaveBookmarkColor(state.ayah, tag)
                                        feedbackRes = R.string.bookmark_saved_notice
                                    }
                                },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                    )
                                },
                                label = { Text(text = stringResource(labelRes)) }
                            )
                        }
                    }
                }
            }

            // علامة الختمة المتحركة المنفصلة
            MishkatCard(
                onClick = { onToggleKhatmahMarker(state.ayah, isKhatmahOnThisAyah) },
                containerColor = if (isKhatmahOnThisAyah) extended.goldContainer.copy(alpha = 0.5f) else extended.cardSurface,
                borderColor = if (isKhatmahOnThisAyah) extended.goldAccent else extended.cardBorder,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.ayah_khatmah_marker_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(
                                if (isKhatmahOnThisAyah) R.string.ayah_khatmah_marker_active
                                else R.string.ayah_khatmah_marker_desc
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isKhatmahOnThisAyah,
                        onCheckedChange = { onToggleKhatmahMarker(state.ayah, isKhatmahOnThisAyah) }
                    )
                }
            }

            // أزرار المشاركة كبطاقة ومفتش الكلمة
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                MishkatSecondaryButton(
                    text = stringResource(R.string.ayah_action_share_card),
                    leadingIcon = Icons.Rounded.Share,
                    onClick = { showShareTemplates = !showShareTemplates },
                    modifier = Modifier.weight(1f)
                )
                MishkatSecondaryButton(
                    text = stringResource(R.string.ayah_action_word_inspector),
                    leadingIcon = Icons.Rounded.Spellcheck,
                    onClick = { showWordInspector = true },
                    modifier = Modifier.weight(1f)
                )
            }


            if (showShareTemplates) {
                MishkatCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.share_card_templates_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val templates = listOf(
                            VerseCardTemplate.WARM_PARCHMENT to R.string.share_template_warm,
                            VerseCardTemplate.ROYAL_EMERALD to R.string.share_template_emerald,
                            VerseCardTemplate.NIGHT_BLACK to R.string.share_template_night
                        )
                        templates.forEach { (tpl, labelRes) ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    val res = VerseCardExporter.shareVerseCard(
                                        context = context,
                                        surahNameArabic = state.surahNameArabic,
                                        ayahNumber = state.ayah.ayahNumber,
                                        textUthmani = state.ayah.textUthmani,
                                        template = tpl
                                    )
                                    if (res.isFailure) {
                                        feedbackRes = R.string.share_card_error
                                    }
                                    showShareTemplates = false
                                },
                                label = { Text(text = stringResource(labelRes)) }
                            )
                        }
                    }
                }
            }

            // معاينة فورية للتفسير الميسر مع ذكر المصدر
            MishkatCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.tafsir_preview_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                when {
                    state.isLoading -> WarmSkeletonCardGroup()
                    state.tafsir != null -> {
                        Text(
                            text = state.tafsir.textArabic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(spacing.xs))
                        Text(
                            text = stringResource(R.string.tafsir_source_prefix, state.tafsir.sourceName),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { showFullTafsirDialog = true }) {
                            Text(text = stringResource(R.string.tafsir_read_full))
                        }
                    }
                    else -> {
                        Text(
                            text = stringResource(R.string.tafsir_missing_text),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showFullTafsirDialog) {
        AlertDialog(
            onDismissRequest = { showFullTafsirDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.tafsir_preview_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = state.tafsir?.textArabic ?: stringResource(R.string.tafsir_missing_text),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    state.tafsir?.let { tafsir ->
                        Text(
                            text = stringResource(R.string.tafsir_source_prefix, tafsir.sourceName),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFullTafsirDialog = false }) {
                    Text(text = stringResource(R.string.integrity_close))
                }
            }
        )
    }

    if (showTadabburDialog) {
        AlertDialog(
            onDismissRequest = { showTadabburDialog = false },
            title = { Text(text = stringResource(R.string.tadabbur_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tadabburInput,
                        onValueChange = { tadabburInput = it },
                        placeholder = { Text(text = stringResource(R.string.tadabbur_placeholder)) },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    if (state.notes.isNotEmpty()) {
                        state.notes.take(2).forEach { note ->
                            Text(
                                text = "• ${note.noteText}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (tadabburInput.isNotBlank()) {
                            onSaveTadabburNote(state.ayah, tadabburInput)
                            tadabburInput = ""
                            feedbackRes = R.string.tadabbur_saved_notice
                        }
                        showTadabburDialog = false
                    }
                ) {
                    Text(text = stringResource(R.string.tadabbur_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTadabburDialog = false }) {
                    Text(text = stringResource(R.string.tadabbur_cancel))
                }
            }
        )
    }

    if (showWordInspector) {
        WordInspectorDialog(
            ayahTextUthmani = state.ayah.textUthmani,
            onDismiss = { showWordInspector = false }
        )
    }
}

@Composable
private fun AyahActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extended = MishkatThemeTokens.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = extended.cardSurface,
        border = BorderStroke(1.dp, extended.cardBorder.copy(alpha = 0.6f)),
        modifier = modifier.padding(horizontal = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
