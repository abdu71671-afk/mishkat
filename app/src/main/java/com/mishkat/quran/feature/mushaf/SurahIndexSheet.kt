package com.mishkat.quran.feature.mushaf

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatPrimaryButton
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.domain.model.Surah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahIndexSheet(
    surahs: List<Surah>,
    onDismiss: () -> Unit,
    onSelectSurah: (Surah) -> Unit,
    onSelectJuz: (Int) -> Unit,
    onJumpToPage: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var pageInput by remember { mutableStateOf("") }
    var showPageError by remember { mutableStateOf(false) }
    val spacing = MishkatThemeTokens.spacing

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp)
                .padding(horizontal = spacing.screenHorizontal)
        ) {
            Text(
                text = stringResource(R.string.index_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(spacing.xs))

            TabRow(selectedTabIndex = selectedTab) {
                listOf(
                    R.string.index_tab_surahs,
                    R.string.index_tab_juz,
                    R.string.index_tab_pages
                ).forEachIndexed { index, titleRes ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(text = stringResource(titleRes)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.sm))

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        items(surahs, key = { it.id }) { surah ->
                            MishkatCard(
                                onClick = {
                                    onSelectSurah(surah)
                                    onDismiss()
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${surah.id}. ${stringResource(R.string.home_resume_surah_format, surah.arabicName)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.home_surah_meta_format,
                                            surah.revelationType,
                                            surah.ayahCount,
                                            surah.startPage
                                        ),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val juzList = remember { (1..30).toList() }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(spacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        items(juzList, key = { it }) { juz ->
                            MishkatCard(
                                onClick = {
                                    onSelectJuz(juz)
                                    onDismiss()
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.index_juz_item_format, juz),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        OutlinedTextField(
                            value = pageInput,
                            onValueChange = {
                                pageInput = it
                                showPageError = false
                            },
                            label = { Text(text = stringResource(R.string.index_page_jump_label)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            isError = showPageError,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (showPageError) {
                            Text(
                                text = stringResource(R.string.index_page_jump_error),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        MishkatPrimaryButton(
                            text = stringResource(R.string.index_page_jump_button),
                            onClick = {
                                val parsed = pageInput.trim().toIntOrNull()
                                if (parsed != null && parsed in 1..604) {
                                    onJumpToPage(parsed)
                                    onDismiss()
                                } else {
                                    showPageError = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
