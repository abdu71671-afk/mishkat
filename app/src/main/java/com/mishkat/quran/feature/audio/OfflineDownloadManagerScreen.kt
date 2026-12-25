package com.mishkat.quran.feature.audio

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.data.audio.OfflineAudioCacheManager
import com.mishkat.quran.domain.model.DownloadProgressState
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.model.VerifiedReciters

@Composable
fun OfflineDownloadManagerScreen(
    reciterId: String,
    downloadState: DownloadProgressState,
    surahs: List<Surah>,
    onRefresh: () -> Unit,
    onDownloadSurah: (Surah) -> Unit,
    onDownloadJuz: (Int) -> Unit,
    onDeleteSurah: (Surah) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val reciter = VerifiedReciters.byId(reciterId)

    LaunchedEffect(reciterId, surahs.size) {
        onRefresh()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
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
                text = stringResource(R.string.download_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = reciter.nameArabic,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(spacing.xxs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.download_storage_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = OfflineAudioCacheManager.formatBytesArabic(downloadState.totalCacheBytes),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            if (downloadState.isDownloading && downloadState.totalCount > 0) {
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = stringResource(
                        R.string.download_progress_format,
                        downloadState.targetLabelArabic,
                        downloadState.completedCount,
                        downloadState.totalCount
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = extended.goldAccent
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                LinearProgressIndicator(
                    progress = {
                        downloadState.completedCount.toFloat() / downloadState.totalCount.toFloat()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            downloadState.statusMessageRes?.let { resId ->
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = stringResource(resId),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(spacing.xs))
            MishkatSecondaryButton(
                text = stringResource(R.string.download_clear_all),
                leadingIcon = Icons.Rounded.Delete,
                onClick = onClearAll,
                enabled = !downloadState.isDownloading && downloadState.totalCacheBytes > 0L,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text(
            text = stringResource(R.string.download_juz_section_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            items((1..30).toList(), key = { "juz_$it" }) { juz ->
                FilterChip(
                    selected = false,
                    enabled = !downloadState.isDownloading,
                    onClick = { onDownloadJuz(juz) },
                    label = { Text(text = stringResource(R.string.index_juz_item_format, juz)) }
                )
            }
        }

        Text(
            text = stringResource(R.string.download_surah_section_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            items(surahs, key = { it.id }) { surah ->
                val isCached = downloadState.cachedSurahIds.contains(surah.id)
                MishkatCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${surah.id}. ${stringResource(R.string.home_resume_surah_format, surah.arabicName)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isCached) {
                                    stringResource(R.string.download_cached_label)
                                } else {
                                    stringResource(
                                        R.string.home_surah_meta_format,
                                        surah.revelationType,
                                        surah.ayahCount,
                                        surah.startPage
                                    )
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isCached) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isCached) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = extended.goldAccent
                                )
                                IconButton(
                                    onClick = { onDeleteSurah(surah) },
                                    enabled = !downloadState.isDownloading
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = stringResource(R.string.download_delete_cd)
                                    )
                                }
                            }
                        } else {
                            IconButton(
                                onClick = { onDownloadSurah(surah) },
                                enabled = !downloadState.isDownloading
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = stringResource(R.string.download_surah_action)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
