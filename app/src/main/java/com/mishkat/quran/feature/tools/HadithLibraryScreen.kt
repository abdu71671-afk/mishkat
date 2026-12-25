package com.mishkat.quran.feature.tools

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.share.MonthlyHarvestExporter
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.data.verified.VerifiedContentLoader

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HadithLibraryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val prefs = remember { context.getSharedPreferences("mishkat_hadith_bookmarks", Context.MODE_PRIVATE) }

    val allHadiths = remember { VerifiedContentLoader.loadHadiths(context) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }
    var bookmarkedIds by remember {
        mutableStateOf(prefs.getStringSet("saved_ids", emptySet())?.toSet().orEmpty())
    }

    val filtered = remember(allHadiths, searchQuery, selectedFilter, bookmarkedIds) {
        allHadiths.filter { item ->
            val matchFilter = when (selectedFilter) {
                "nawawi" -> item.collection == "nawawi"
                "qudsi" -> item.collection == "qudsi"
                "saved" -> item.id in bookmarkedIds
                else -> true
            }
            val q = searchQuery.trim()
            val matchQuery = q.isEmpty() || item.text.contains(q) || item.source.contains(q)
            matchFilter && matchQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.xs)
    ) {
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
                text = stringResource(R.string.hadith_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            label = { Text(text = stringResource(R.string.hadith_search_hint)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            FilterChip(
                selected = selectedFilter == "all",
                onClick = { selectedFilter = "all" },
                label = { Text(text = stringResource(R.string.hadith_filter_all)) }
            )
            FilterChip(
                selected = selectedFilter == "nawawi",
                onClick = { selectedFilter = "nawawi" },
                label = { Text(text = stringResource(R.string.hadith_filter_nawawi)) }
            )
            FilterChip(
                selected = selectedFilter == "qudsi",
                onClick = { selectedFilter = "qudsi" },
                label = { Text(text = stringResource(R.string.hadith_filter_qudsi)) }
            )
            FilterChip(
                selected = selectedFilter == "saved",
                onClick = { selectedFilter = "saved" },
                label = { Text(text = stringResource(R.string.hadith_filter_saved)) }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            items(filtered, key = { it.id }) { item ->
                val isSaved = item.id in bookmarkedIds
                MishkatCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = item.collectionAr,
                        style = MaterialTheme.typography.labelMedium,
                        color = extended.goldAccent
                    )
                    Spacer(modifier = Modifier.height(spacing.xxs))
                    Text(
                        text = item.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.source,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val updated = if (isSaved) bookmarkedIds - item.id else bookmarkedIds + item.id
                                    bookmarkedIds = updated
                                    prefs.edit().putStringSet("saved_ids", updated).apply()
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = stringResource(R.string.ayah_action_bookmark),
                                    tint = if (isSaved) extended.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = {
                                    MonthlyHarvestExporter.shareHadithCard(
                                        context = context,
                                        hadithText = item.text,
                                        source = item.source
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.ayah_action_share_card),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
