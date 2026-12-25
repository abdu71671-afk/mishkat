package com.mishkat.quran.feature.library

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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.theme.MishkatColors
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.core.theme.QuranVerseTextStyle
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.model.Bookmark
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.model.TadabburNote
import com.mishkat.quran.domain.repository.QuranRepository

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LibraryScreen(
    surahs: List<Surah>,
    bookmarks: List<Bookmark>,
    khatmahMarker: Bookmark?,
    tadabburNotes: List<TadabburNote>,
    quranRepository: QuranRepository,
    onJumpToAyah: (surahId: Int, surahName: String, ayahNumber: Int, pageNumber: Int) -> Unit,
    onDeleteBookmark: (Bookmark) -> Unit,
    onUpdateNote: (TadabburNote, String) -> Unit,
    onDeleteNote: (TadabburNote) -> Unit,
    onOpenKhatmah: () -> Unit,
    onOpenHifz: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val surahMap = remember(surahs) { surahs.associateBy { it.id } }

    var selectedColorFilter by remember { mutableStateOf("all") }
    var editingNote by remember { mutableStateOf<TadabburNote?>(null) }
    var editBuffer by remember { mutableStateOf("") }
    var highlightedAyah by remember { mutableStateOf<Ayah?>(null) }

    val permanentBookmarks = remember(bookmarks, selectedColorFilter) {
        bookmarks
            .filter { !it.isKhatmahMarker }
            .filter { selectedColorFilter == "all" || it.colorTag == selectedColorFilter }
    }

    val highlightSource = tadabburNotes.firstOrNull()
    LaunchedEffect(highlightSource?.surahId, highlightSource?.ayahNumber) {
        highlightedAyah = if (highlightSource != null) {
            quranRepository.getAyahBySurahAndNumber(highlightSource.surahId, highlightSource.ayahNumber)
        } else null
    }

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
                text = stringResource(R.string.library_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.library_settings_button)
                )
            }
        }

        // اختصارات الختمة والحفظ
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            MishkatSecondaryButton(
                text = stringResource(R.string.library_open_khatmah),
                onClick = onOpenKhatmah,
                modifier = Modifier.weight(1f)
            )
            MishkatSecondaryButton(
                text = stringResource(R.string.library_open_hifz),
                onClick = onOpenHifz,
                modifier = Modifier.weight(1f)
            )
        }

        // علامة الختمة المتحركة
        khatmahMarker?.let { marker ->
            val sName = surahMap[marker.surahId]?.arabicName.orEmpty()
            MishkatCard(
                onClick = { onJumpToAyah(marker.surahId, sName, marker.ayahNumber, marker.pageNumber) },
                containerColor = extended.goldContainer.copy(alpha = 0.5f),
                borderColor = extended.goldAccent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = null,
                        tint = MishkatColors.GoldAccent
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.ayah_khatmah_marker_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.ayah_sheet_title_format, sName, marker.ayahNumber),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // بطاقة آية أثرت فيك سابقًا
        if (highlightedAyah != null && highlightSource != null) {
            val sName = surahMap[highlightSource.surahId]?.arabicName.orEmpty()
            MishkatCard(
                onClick = {
                    onJumpToAyah(highlightSource.surahId, sName, highlightSource.ayahNumber, highlightedAyah!!.pageNumber)
                },
                containerColor = extended.heroEmerald,
                borderColor = extended.goldAccent.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.library_highlight_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = extended.goldAccent
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = highlightedAyah!!.textUthmani,
                    style = QuranVerseTextStyle,
                    color = extended.onHeroEmerald
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = highlightSource.noteText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.onHeroEmerald.copy(alpha = 0.85f)
                )
            }
        }

        // العلامات المصنفة
        Text(
            text = stringResource(R.string.library_bookmarks_section),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            listOf(
                "all" to R.string.library_bookmark_filter_all,
                "emerald" to R.string.bookmark_color_emerald,
                "gold" to R.string.bookmark_color_gold,
                "ruby" to R.string.bookmark_color_ruby,
                "indigo" to R.string.bookmark_color_indigo
            ).forEach { (key, labelRes) ->
                FilterChip(
                    selected = selectedColorFilter == key,
                    onClick = { selectedColorFilter = key },
                    label = { Text(text = stringResource(labelRes)) }
                )
            }
        }

        if (permanentBookmarks.isEmpty()) {
            MishkatCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.library_bookmarks_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            permanentBookmarks.forEach { bookmark ->
                val sName = surahMap[bookmark.surahId]?.arabicName.orEmpty()
                MishkatCard(
                    onClick = { onJumpToAyah(bookmark.surahId, sName, bookmark.ayahNumber, bookmark.pageNumber) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.ayah_sheet_title_format, sName, bookmark.ayahNumber),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = stringResource(R.string.search_page_result_format, bookmark.pageNumber, sName),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteBookmark(bookmark) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.library_delete_note)
                            )
                        }
                    }
                }
            }
        }

        // دفتر التدبر
        Text(
            text = stringResource(R.string.library_tadabbur_section),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (tadabburNotes.isEmpty()) {
            MishkatCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.library_tadabbur_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            tadabburNotes.forEach { note ->
                val sName = surahMap[note.surahId]?.arabicName.orEmpty()
                val startPage = surahMap[note.surahId]?.startPage ?: 1
                MishkatCard(
                    onClick = { onJumpToAyah(note.surahId, sName, note.ayahNumber, startPage) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.ayah_sheet_title_format, sName, note.ayahNumber),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = note.noteText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = {
                                editingNote = note
                                editBuffer = note.noteText
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.library_edit_note)
                            )
                        }
                        IconButton(onClick = { onDeleteNote(note) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = stringResource(R.string.library_delete_note)
                            )
                        }
                    }
                }
            }
        }
    }

    editingNote?.let { target ->
        AlertDialog(
            onDismissRequest = { editingNote = null },
            title = { Text(text = stringResource(R.string.tadabbur_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = editBuffer,
                    onValueChange = { editBuffer = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateNote(target, editBuffer)
                        editingNote = null
                    }
                ) {
                    Text(text = stringResource(R.string.tadabbur_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNote = null }) {
                    Text(text = stringResource(R.string.tadabbur_cancel))
                }
            }
        )
    }
}
