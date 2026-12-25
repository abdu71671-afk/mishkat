package com.mishkat.quran.feature.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatEmptyState
import com.mishkat.quran.core.components.WarmSkeletonCardGroup
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.core.theme.QuranVerseTextStyle
import com.mishkat.quran.domain.model.AyahWithSurah
import com.mishkat.quran.domain.model.SearchFilter
import com.mishkat.quran.domain.model.Surah

@Composable
fun PersistentSearchScreen(
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (SearchFilter) -> Unit,
    onClearQuery: () -> Unit,
    onBack: () -> Unit,
    onSelectSurah: (Surah) -> Unit,
    onSelectAyah: (AyahWithSurah) -> Unit,
    onSelectPage: (surahId: Int, surahName: String, ayahNumber: Int, pageNumber: Int) -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val listState = rememberLazyListState()

    val showSurahs = uiState.selectedFilter == SearchFilter.ALL || uiState.selectedFilter == SearchFilter.SURAHS
    val showAyahs = uiState.selectedFilter == SearchFilter.ALL || uiState.selectedFilter == SearchFilter.AYAHS
    val showPages = uiState.selectedFilter == SearchFilter.ALL || uiState.selectedFilter == SearchFilter.PAGES

    val visibleSurahs = if (showSurahs) uiState.results.surahs else emptyList()
    val visibleAyahs = if (showAyahs) uiState.results.ayahs else emptyList()
    val visiblePage = if (showPages) uiState.results.pageMatch else null
    val hasVisibleResults = visibleSurahs.isNotEmpty() || visibleAyahs.isNotEmpty() || visiblePage != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm)
    ) {
        // شريط علوي مع زر رجوع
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
                text = stringResource(R.string.search_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(spacing.xs))

        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.large,
            placeholder = { Text(text = stringResource(R.string.search_placeholder)) },
            leadingIcon = {
                Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
            },
            trailingIcon = {
                if (uiState.query.isNotEmpty()) {
                    IconButton(onClick = onClearQuery) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.search_clear_cd)
                        )
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(spacing.xs))

        // مرشحات البحث (الكل، السور، الآيات، الصفحات)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            val filters = listOf(
                SearchFilter.ALL to R.string.search_filter_all,
                SearchFilter.SURAHS to R.string.search_filter_surahs,
                SearchFilter.AYAHS to R.string.search_filter_ayahs,
                SearchFilter.PAGES to R.string.search_filter_pages
            )
            items(filters, key = { it.first.name }) { (filter, labelRes) ->
                FilterChip(
                    selected = uiState.selectedFilter == filter,
                    onClick = { onFilterChange(filter) },
                    label = { Text(text = stringResource(labelRes)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.sm))

        when {
            uiState.isLoading -> {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    repeat(3) {
                        MishkatCard(modifier = Modifier.fillMaxWidth()) {
                            WarmSkeletonCardGroup()
                        }
                    }
                }
            }

            !uiState.hasSearched -> {
                MishkatEmptyState(
                    title = stringResource(R.string.search_idle_title),
                    description = stringResource(R.string.search_idle_desc),
                    primaryActionLabel = stringResource(R.string.mushaf_action_back_home),
                    onPrimaryAction = onBack
                )
            }

            !hasVisibleResults -> {
                MishkatEmptyState(
                    title = stringResource(R.string.search_no_results_title),
                    description = stringResource(R.string.search_no_results_desc),
                    primaryActionLabel = stringResource(R.string.search_action_reset),
                    onPrimaryAction = onClearQuery
                )
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    if (visiblePage != null) {
                        item(key = "header_page") {
                            Text(
                                text = stringResource(R.string.search_section_pages),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        item(key = "page_${visiblePage.pageNumber}") {
                            MishkatCard(
                                onClick = {
                                    onSelectPage(
                                        visiblePage.surahId,
                                        visiblePage.surahNameArabic,
                                        visiblePage.firstAyahNumber,
                                        visiblePage.pageNumber
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.search_page_result_format,
                                        visiblePage.pageNumber,
                                        visiblePage.surahNameArabic
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    if (visibleSurahs.isNotEmpty()) {
                        item(key = "header_surahs") {
                            Text(
                                text = stringResource(R.string.search_section_surahs, visibleSurahs.size),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        items(visibleSurahs, key = { "surah_${it.id}" }) { surah ->
                            MishkatCard(
                                onClick = { onSelectSurah(surah) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.home_resume_surah_format, surah.arabicName),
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
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (visibleAyahs.isNotEmpty()) {
                        item(key = "header_ayahs") {
                            Text(
                                text = stringResource(R.string.search_section_ayahs, visibleAyahs.size),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        items(visibleAyahs, key = { "ayah_${it.ayah.id}" }) { match ->
                            MishkatCard(
                                onClick = { onSelectAyah(match) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = match.ayah.textUthmani,
                                    style = QuranVerseTextStyle.copy(
                                        fontSize = MaterialTheme.typography.titleLarge.fontSize,
                                        lineHeight = MaterialTheme.typography.headlineMedium.lineHeight
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(spacing.xxs))
                                Text(
                                    text = stringResource(
                                        R.string.search_ayah_meta_format,
                                        match.surahNameArabic,
                                        match.ayah.ayahNumber,
                                        match.ayah.pageNumber
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
