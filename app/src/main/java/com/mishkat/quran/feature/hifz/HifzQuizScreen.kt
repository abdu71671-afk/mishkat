package com.mishkat.quran.feature.hifz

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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatPrimaryButton
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.format.toEasternArabicDigits
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.core.theme.QuranVerseTextStyle
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.repository.QuranRepository
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class QuizMode(val labelRes: Int) {
    COMPLETE_AYAH(R.string.quiz_mode_complete),
    IDENTIFY_SURAH(R.string.quiz_mode_surah),
    MUTASHABIHAT(R.string.quiz_mode_mutashabihat)
}

private data class QuizQuestion(
    val promptAyah: Ayah,
    val promptSurahName: String,
    val options: List<String>,
    val correctIndex: Int
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HifzQuizScreen(
    surahs: List<Surah>,
    quranRepository: QuranRepository,
    onBack: () -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var mode by remember { mutableStateOf(QuizMode.COMPLETE_AYAH) }
    var selectedJuz by remember { mutableIntStateOf(30) }
    var pool by remember { mutableStateOf<List<Ayah>>(emptyList()) }
    var question by remember { mutableStateOf<QuizQuestion?>(null) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var answeredCount by remember { mutableIntStateOf(0) }
    var loggedMissed by remember { mutableStateOf(false) }

    val surahMap = remember(surahs) { surahs.associateBy { it.id } }

    fun buildNextQuestion(ayahPool: List<Ayah>, activeMode: QuizMode): QuizQuestion? {
        if (ayahPool.size < 6 || surahs.size < 4) return null
        val rng = Random(System.currentTimeMillis() + answeredCount * 31L)
        return when (activeMode) {
            QuizMode.COMPLETE_AYAH -> {
                val idx = rng.nextInt(0, ayahPool.size - 1)
                val prompt = ayahPool[idx]
                val next = ayahPool[idx + 1]
                val distractors = ayahPool
                    .filter { it.id != next.id && it.id != prompt.id }
                    .shuffled(rng)
                    .take(3)
                    .map { it.textUthmani }
                val rawChoices = (listOf(next.textUthmani) + distractors).shuffled(rng)
                QuizQuestion(
                    promptAyah = prompt,
                    promptSurahName = surahMap[prompt.surahId]?.arabicName.orEmpty(),
                    options = rawChoices,
                    correctIndex = rawChoices.indexOf(next.textUthmani)
                )
            }
            QuizMode.IDENTIFY_SURAH -> {
                val prompt = ayahPool[rng.nextInt(ayahPool.size)]
                val correctName = surahMap[prompt.surahId]?.arabicName.orEmpty()
                val distractors = surahs
                    .filter { it.id != prompt.surahId }
                    .shuffled(rng)
                    .take(3)
                    .map { it.arabicName }
                val rawChoices = (listOf(correctName) + distractors).shuffled(rng)
                QuizQuestion(
                    promptAyah = prompt,
                    promptSurahName = correctName,
                    options = rawChoices,
                    correctIndex = rawChoices.indexOf(correctName)
                )
            }
            QuizMode.MUTASHABIHAT -> {
                val withEnoughWords = ayahPool.filter { it.textUthmani.split(Regex("""\s+""")).size >= 5 }
                val source = if (withEnoughWords.size >= 4) withEnoughWords else ayahPool
                val prompt = source[rng.nextInt(source.size)]
                val correctWords = prompt.textUthmani.split(Regex("""\s+"""))
                val correctEnding = correctWords.takeLast(minOf(3, correctWords.size)).joinToString(" ")
                val distractors = source
                    .filter { it.id != prompt.id }
                    .shuffled(rng)
                    .take(3)
                    .map { ayah ->
                        val w = ayah.textUthmani.split(Regex("""\s+"""))
                        w.takeLast(minOf(3, w.size)).joinToString(" ")
                    }
                    .distinct()
                    .filter { it != correctEnding }
                    .take(3)
                val filledDistractors = distractors.ifEmpty {
                    ayahPool.filter { it.id != prompt.id }.take(3).map { it.textUthmani }
                }
                val rawChoices = (listOf(correctEnding) + filledDistractors).distinct().shuffled(rng)
                QuizQuestion(
                    promptAyah = prompt,
                    promptSurahName = surahMap[prompt.surahId]?.arabicName.orEmpty(),
                    options = rawChoices,
                    correctIndex = rawChoices.indexOf(correctEnding).coerceAtLeast(0)
                )
            }
        }
    }

    LaunchedEffect(selectedJuz, mode) {
        pool = quranRepository.getAyahsByJuz(selectedJuz)
        selectedOption = null
        loggedMissed = false
        question = buildNextQuestion(pool, mode)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.search_back_cd)
                    )
                }
                Text(
                    text = stringResource(R.string.quiz_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = stringResource(
                    R.string.quiz_score_format,
                    score.toEasternArabicDigits(),
                    answeredCount.toEasternArabicDigits()
                ),
                style = MaterialTheme.typography.labelLarge,
                color = extended.goldAccent
            )
        }

        // أوضاع الاختبار الثلاثة
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            QuizMode.entries.forEach { m ->
                FilterChip(
                    selected = mode == m,
                    onClick = { mode = m },
                    label = { Text(text = stringResource(m.labelRes)) }
                )
            }
        }

        // اختيار الجزء
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            listOf(1, 2, 15, 29, 30).forEach { juz ->
                FilterChip(
                    selected = selectedJuz == juz,
                    onClick = { selectedJuz = juz },
                    label = {
                        Text(text = stringResource(R.string.quiz_juz_chip_format, juz.toEasternArabicDigits()))
                    }
                )
            }
        }

        val current = question
        if (current != null) {
            val promptText = if (mode == QuizMode.MUTASHABIHAT) {
                val words = current.promptAyah.textUthmani.split(Regex("""\s+"""))
                words.dropLast(minOf(3, (words.size - 1).coerceAtLeast(1))).joinToString(" ") + " ..."
            } else {
                current.promptAyah.textUthmani
            }

            MishkatCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(
                        when (mode) {
                            QuizMode.COMPLETE_AYAH -> R.string.quiz_prompt_complete
                            QuizMode.IDENTIFY_SURAH -> R.string.quiz_prompt_surah
                            QuizMode.MUTASHABIHAT -> R.string.quiz_prompt_mutashabihat
                        }
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = promptText,
                    style = QuranVerseTextStyle,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            current.options.forEachIndexed { index, option ->
                val isSelected = selectedOption == index
                val isCorrect = index == current.correctIndex
                val cardBorder = when {
                    selectedOption == null -> extended.cardBorder
                    isCorrect -> MaterialTheme.colorScheme.primary
                    isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                    else -> extended.cardBorder
                }
                MishkatCard(
                    borderColor = cardBorder,
                    onClick = {
                        if (selectedOption == null) {
                            selectedOption = index
                            answeredCount += 1
                            if (index == current.correctIndex) {
                                score += 1
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            } else {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = option,
                        style = if (mode == QuizMode.IDENTIFY_SURAH) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            QuranVerseTextStyle
                        },
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (selectedOption != null) {
                val gotIt = selectedOption == current.correctIndex
                MishkatCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (gotIt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = stringResource(
                                if (gotIt) R.string.quiz_feedback_correct
                                else R.string.quiz_feedback_wrong
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (gotIt) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                    if (!gotIt && !loggedMissed) {
                        Spacer(modifier = Modifier.height(spacing.xs))
                        MishkatSecondaryButton(
                            text = stringResource(R.string.quiz_log_missed_action),
                            leadingIcon = Icons.Rounded.BookmarkAdd,
                            onClick = {
                                loggedMissed = true
                                scope.launch {
                                    quranRepository.logHifzReviewTarget(
                                        current.promptAyah.surahId,
                                        current.promptAyah.ayahNumber
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                MishkatPrimaryButton(
                    text = stringResource(R.string.quiz_next_question),
                    leadingIcon = Icons.Rounded.Refresh,
                    onClick = {
                        selectedOption = null
                        loggedMissed = false
                        question = buildNextQuestion(pool, mode)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(spacing.md))
    }
}
