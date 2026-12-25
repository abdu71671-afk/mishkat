package com.mishkat.quran.feature.tajweed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.format.toEasternArabicDigits
import com.mishkat.quran.core.tajweed.TajweedHighlighter
import com.mishkat.quran.core.tajweed.TajweedRule
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.core.theme.QuranVerseTextStyle
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.repository.QuranRepository

private data class TajweedLesson(
    val titleRes: Int,
    val rule: TajweedRule,
    val definitionRes: Int,
    val lettersRes: Int,
    val tipRes: Int,
    val exampleSurahId: Int,
    val exampleAyahNum: Int,
    val exampleSurahNameArabic: String
)

@Composable
fun TajweedGuideScreen(
    isDark: Boolean,
    quranRepository: QuranRepository,
    onBack: () -> Unit
) {
    val spacing = MishkatThemeTokens.spacing
    val lessons = remember {
        listOf(
            TajweedLesson(
                titleRes = R.string.tajweed_rule_izhar,
                rule = TajweedRule.IZHAR,
                definitionRes = R.string.tajweed_izhar_def,
                lettersRes = R.string.tajweed_izhar_letters,
                tipRes = R.string.tajweed_izhar_tip,
                exampleSurahId = 1,
                exampleAyahNum = 7,
                exampleSurahNameArabic = "الفاتحة"
            ),
            TajweedLesson(
                titleRes = R.string.tajweed_rule_idgham_ghunnah,
                rule = TajweedRule.IDGHAM_GHUNNAH,
                definitionRes = R.string.tajweed_idgham_g_def,
                lettersRes = R.string.tajweed_idgham_g_letters,
                tipRes = R.string.tajweed_idgham_g_tip,
                exampleSurahId = 99,
                exampleAyahNum = 7,
                exampleSurahNameArabic = "الزلزلة"
            ),
            TajweedLesson(
                titleRes = R.string.tajweed_rule_idgham_no_ghunnah,
                rule = TajweedRule.IDGHAM_NO_GHUNNAH,
                definitionRes = R.string.tajweed_idgham_ng_def,
                lettersRes = R.string.tajweed_idgham_ng_letters,
                tipRes = R.string.tajweed_idgham_ng_tip,
                exampleSurahId = 2,
                exampleAyahNum = 2,
                exampleSurahNameArabic = "البقرة"
            ),
            TajweedLesson(
                titleRes = R.string.tajweed_rule_iqlab,
                rule = TajweedRule.IQLAB,
                definitionRes = R.string.tajweed_iqlab_def,
                lettersRes = R.string.tajweed_iqlab_letters,
                tipRes = R.string.tajweed_iqlab_tip,
                exampleSurahId = 104,
                exampleAyahNum = 4,
                exampleSurahNameArabic = "الهمزة"
            ),
            TajweedLesson(
                titleRes = R.string.tajweed_rule_ikhfa,
                rule = TajweedRule.IKHFA,
                definitionRes = R.string.tajweed_ikhfa_def,
                lettersRes = R.string.tajweed_ikhfa_letters,
                tipRes = R.string.tajweed_ikhfa_tip,
                exampleSurahId = 113,
                exampleAyahNum = 2,
                exampleSurahNameArabic = "الفلق"
            ),
            TajweedLesson(
                titleRes = R.string.tajweed_rule_ghunnah,
                rule = TajweedRule.GHUNNAH,
                definitionRes = R.string.tajweed_ghunnah_def,
                lettersRes = R.string.tajweed_ghunnah_letters,
                tipRes = R.string.tajweed_ghunnah_tip,
                exampleSurahId = 114,
                exampleAyahNum = 1,
                exampleSurahNameArabic = "الناس"
            ),
            TajweedLesson(
                titleRes = R.string.tajweed_rule_qalqalah,
                rule = TajweedRule.QALQALAH,
                definitionRes = R.string.tajweed_qalqalah_def,
                lettersRes = R.string.tajweed_qalqalah_letters,
                tipRes = R.string.tajweed_qalqalah_tip,
                exampleSurahId = 112,
                exampleAyahNum = 1,
                exampleSurahNameArabic = "الإخلاص"
            ),
            TajweedLesson(
                titleRes = R.string.tajweed_rule_madd,
                rule = TajweedRule.MADD,
                definitionRes = R.string.tajweed_madd_def,
                lettersRes = R.string.tajweed_madd_letters,
                tipRes = R.string.tajweed_madd_tip,
                exampleSurahId = 1,
                exampleAyahNum = 7,
                exampleSurahNameArabic = "الفاتحة"
            )
        )
    }

    var examples by remember { mutableStateOf<Map<String, Ayah>>(emptyMap()) }
    LaunchedEffect(Unit) {
        val loaded = mutableMapOf<String, Ayah>()
        lessons.forEach { lesson ->
            val key = "${lesson.exampleSurahId}:${lesson.exampleAyahNum}"
            if (key !in loaded) {
                quranRepository.getAyahBySurahAndNumber(lesson.exampleSurahId, lesson.exampleAyahNum)
                    ?.let { loaded[key] = it }
            }
        }
        examples = loaded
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
            horizontalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.search_back_cd)
                )
            }
            Text(
                text = stringResource(R.string.tajweed_guide_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Text(
            text = stringResource(R.string.tajweed_guide_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        lessons.forEach { lesson ->
            val color = lesson.rule.colorFor(isDark)
            val ayah = examples["${lesson.exampleSurahId}:${lesson.exampleAyahNum}"]

            MishkatCard(
                borderColor = color.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                    Text(
                        text = stringResource(lesson.titleRes),
                        style = MaterialTheme.typography.titleMedium,
                        color = color
                    )
                }
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = stringResource(lesson.definitionRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = stringResource(lesson.lettersRes),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = stringResource(lesson.tipRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (ayah != null) {
                    Spacer(modifier = Modifier.height(spacing.xs))
                    Text(
                        text = TajweedHighlighter.annotate(ayah.textUthmani, isDark),
                        style = QuranVerseTextStyle,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = stringResource(
                            R.string.tajweed_example_ref_format,
                            lesson.exampleSurahNameArabic,
                            ayah.ayahNumber.toEasternArabicDigits()
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(spacing.md))
    }
}
