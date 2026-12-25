package com.mishkat.quran.feature.hifz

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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.core.theme.QuranVerseTextStyle
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.model.AyahWithSurah
import com.mishkat.quran.domain.model.HifzReview
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.repository.QuranRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HifzSessionScreen(
    surahs: List<Surah>,
    dueReviews: List<HifzReview>,
    hifzNewPortion: String,
    hifzNearReview: String,
    hifzFarReview: String,
    onSaveHifzPlan: (String, String, String) -> Unit,
    onOpenQuiz: () -> Unit,
    quranRepository: QuranRepository,
    onBack: () -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var selectedSurahId by remember { mutableIntStateOf(67) } // الملك افتراضيًا
    var ayahs by remember { mutableStateOf<List<Ayah>>(emptyList()) }
    var fullMaskMode by remember { mutableStateOf(true) }
    var revealedAyahIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var mutashabihatTarget by remember { mutableStateOf<Ayah?>(null) }
    var mutashabihatMatches by remember { mutableStateOf<List<AyahWithSurah>>(emptyList()) }
    var newPortionDraft by remember(hifzNewPortion) { mutableStateOf(hifzNewPortion) }
    var nearReviewDraft by remember(hifzNearReview) { mutableStateOf(hifzNearReview) }
    var farReviewDraft by remember(hifzFarReview) { mutableStateOf(hifzFarReview) }

    val quickSurahs = remember(surahs) { surahs.filter { it.id in listOf(1, 36, 55, 67, 78, 112) } }

    LaunchedEffect(selectedSurahId) {
        ayahs = quranRepository.getAyahsBySurah(selectedSurahId)
        revealedAyahIds = emptySet()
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
                text = stringResource(R.string.hifz_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // بطاقة المراجعات المستحقة اليوم
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.hifz_due_section_title, dueReviews.size),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            if (dueReviews.isEmpty()) {
                Text(
                    text = stringResource(R.string.hifz_no_due),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                dueReviews.take(3).forEach { review ->
                    val sName = surahs.firstOrNull { it.id == review.surahId }?.arabicName.orEmpty()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.ayah_sheet_title_format, sName, review.ayahNumber),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = stringResource(R.string.hifz_stage_format, review.stageDays),
                            style = MaterialTheme.typography.labelSmall,
                            color = extended.goldAccent
                        )
                    }
                }
            }
        }


        // خطة الحفظ المنهجية: جديد (سبق) / قريب (سبقي) / بعيد (منزل)
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.hifz_plan_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                OutlinedTextField(
                    value = newPortionDraft,
                    onValueChange = { newPortionDraft = it },
                    label = { Text(text = stringResource(R.string.hifz_plan_new_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = nearReviewDraft,
                    onValueChange = { nearReviewDraft = it },
                    label = { Text(text = stringResource(R.string.hifz_plan_near_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = farReviewDraft,
                    onValueChange = { farReviewDraft = it },
                    label = { Text(text = stringResource(R.string.hifz_plan_far_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(spacing.xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                MishkatSecondaryButton(
                    text = stringResource(R.string.hifz_plan_save),
                    leadingIcon = Icons.Rounded.CheckCircle,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSaveHifzPlan(newPortionDraft.trim(), nearReviewDraft.trim(), farReviewDraft.trim())
                    },
                    modifier = Modifier.weight(1f)
                )
                MishkatSecondaryButton(
                    text = stringResource(R.string.hifz_open_quiz),
                    leadingIcon = Icons.Rounded.Quiz,
                    onClick = onOpenQuiz,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // اختيار السورة ووضع الإخفاء
        if (quickSurahs.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                quickSurahs.forEach { surah ->
                    FilterChip(
                        selected = surah.id == selectedSurahId,
                        onClick = { selectedSurahId = surah.id },
                        label = { Text(text = surah.arabicName) }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = fullMaskMode,
                onClick = { fullMaskMode = true },
                label = { Text(text = stringResource(R.string.hifz_mask_full)) }
            )
            FilterChip(
                selected = !fullMaskMode,
                onClick = { fullMaskMode = false },
                label = { Text(text = stringResource(R.string.hifz_mask_first_word)) }
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(
                onClick = {
                    revealedAyahIds = if (revealedAyahIds.size == ayahs.size) emptySet()
                    else ayahs.map { it.id }.toSet()
                }
            ) {
                Icon(
                    imageVector = if (revealedAyahIds.size == ayahs.size) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = null
                )
                Text(
                    text = stringResource(
                        if (revealedAyahIds.size == ayahs.size) R.string.hifz_hide_all
                        else R.string.hifz_reveal_all
                    )
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            items(ayahs, key = { it.id }) { ayah ->
                val isRevealed = revealedAyahIds.contains(ayah.id)
                val maskedText = remember(ayah.textUthmani, fullMaskMode) {
                    val words = ayah.textUthmani.split(Regex("""\s+"""))
                    if (fullMaskMode) "••• ••• •••"
                    else "${words.firstOrNull().orEmpty()} ••• •••"
                }

                MishkatCard(
                    onClick = {
                        revealedAyahIds = if (isRevealed) revealedAyahIds - ayah.id
                        else revealedAyahIds + ayah.id
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isRevealed) "${ayah.textUthmani} ﴿${ayah.ayahNumber}﴾"
                        else "$maskedText ﴿${ayah.ayahNumber}﴾",
                        style = QuranVerseTextStyle,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!isRevealed) {
                        Text(
                            text = stringResource(R.string.hifz_tap_to_reveal),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        MishkatSecondaryButton(
                            text = stringResource(R.string.hifz_missed_action),
                            leadingIcon = Icons.Rounded.ErrorOutline,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                scope.launch { quranRepository.logHifzReviewTarget(ayah.surahId, ayah.ayahNumber) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        MishkatSecondaryButton(
                            text = stringResource(R.string.hifz_mastered_action),
                            leadingIcon = Icons.Rounded.CheckCircle,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch { quranRepository.markHifzMastered(ayah.surahId, ayah.ayahNumber) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                mutashabihatTarget = ayah
                                scope.launch {
                                    mutashabihatMatches = quranRepository.findMutashabihatOffline(ayah)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CompareArrows,
                                contentDescription = stringResource(R.string.hifz_mutashabihat_action),
                                tint = extended.goldAccent
                            )
                        }
                    }
                }
            }
        }
    }

    mutashabihatTarget?.let { refAyah ->
        ModalBottomSheet(
            onDismissRequest = {
                mutashabihatTarget = null
                mutashabihatMatches = emptyList()
            },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.screenHorizontal)
                    .padding(bottom = spacing.xl),
                verticalArrangement = Arrangement.spacedBy(spacing.sm)
            ) {
                Text(
                    text = stringResource(R.string.mutashabihat_title),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(R.string.mutashabihat_reference_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                MishkatCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = refAyah.textUthmani,
                        style = QuranVerseTextStyle
                    )
                }
                Text(
                    text = stringResource(R.string.mutashabihat_matches_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = extended.goldAccent
                )
                if (mutashabihatMatches.isEmpty()) {
                    Text(
                        text = stringResource(R.string.mutashabihat_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    mutashabihatMatches.forEach { match ->
                        MishkatCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = match.ayah.textUthmani,
                                style = QuranVerseTextStyle
                            )
                            Text(
                                text = stringResource(
                                    R.string.search_ayah_meta_format,
                                    match.surahNameArabic,
                                    match.ayah.ayahNumber,
                                    match.ayah.pageNumber
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
