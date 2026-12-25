package com.mishkat.quran.feature.tools

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.format.toEasternArabicDigits
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.data.verified.VerifiedContentLoader
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdhkarTasbihScreen(
    onOpenHadith: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors
    val haptic = LocalHapticFeedback.current
    val prefs = remember { context.getSharedPreferences("mishkat_tasbih_prefs", Context.MODE_PRIVATE) }

    val todayKey = remember {
        val c = Calendar.getInstance()
        "${c.get(Calendar.YEAR)}-${c.get(Calendar.DAY_OF_YEAR)}"
    }
    if (prefs.getString("last_day", "") != todayKey) {
        prefs.edit().putString("last_day", todayKey).putInt("today_tasbih", 0).apply()
    }

    val allAdhkar = remember { VerifiedContentLoader.loadAdhkar(context) }
    val categories = remember {
        listOf(
            "tasbih" to R.string.adhkar_tab_tasbih,
            "morning" to R.string.adhkar_tab_morning,
            "evening" to R.string.adhkar_tab_evening,
            "after_prayer" to R.string.adhkar_tab_after_prayer,
            "sleep" to R.string.adhkar_tab_sleep,
            "quran_dua" to R.string.adhkar_tab_quran_dua
        )
    }

    var activeCategory by remember { mutableStateOf("tasbih") }
    var counter by remember { mutableIntStateOf(0) }
    var lifetimeCounter by remember { mutableLongStateOf(prefs.getLong("lifetime_tasbih", 0L)) }
    var target by remember { mutableIntStateOf(33) } // 0 = مفتوح
    var phraseIdx by remember { mutableIntStateOf(0) }
    var customDhikr by remember { mutableStateOf("") }
    var itemProgress by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }

    val presets = remember {
        listOf(
            R.string.dhikr_subhanallah,
            R.string.dhikr_alhamdulillah,
            R.string.dhikr_allahuakbar,
            R.string.dhikr_astaghfirullah,
            R.string.dhikr_la_ilaha_illallah
        )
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
                    text = stringResource(R.string.adhkar_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(onClick = onOpenHadith) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = stringResource(R.string.hadith_title),
                    tint = extended.goldAccent
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalArrangement = Arrangement.spacedBy(spacing.xs)
        ) {
            categories.forEach { (key, labelRes) ->
                FilterChip(
                    selected = activeCategory == key,
                    onClick = { activeCategory = key },
                    label = { Text(text = stringResource(labelRes)) }
                )
            }
        }

        if (activeCategory == "tasbih") {
            // السبحة الحرة بملء الشاشة — النقر في أي مكان يزيد العداد
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                listOf(33, 99, 100, 0).forEach { t ->
                    FilterChip(
                        selected = target == t,
                        onClick = { target = t },
                        label = {
                            Text(
                                text = if (t == 0) stringResource(R.string.tasbih_target_open)
                                else t.toEasternArabicDigits()
                            )
                        }
                    )
                }
                FilterChip(
                    selected = false,
                    onClick = { phraseIdx = (phraseIdx + 1) % presets.size },
                    label = { Text(text = stringResource(R.string.adhkar_next_phrase)) }
                )
            }

            OutlinedTextField(
                value = customDhikr,
                onValueChange = { customDhikr = it },
                label = { Text(text = stringResource(R.string.tasbih_custom_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            val activeLabel = customDhikr.trim().ifEmpty { stringResource(presets[phraseIdx]) }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable {
                        counter += 1
                        lifetimeCounter += 1L
                        prefs.edit().putLong("lifetime_tasbih", lifetimeCounter).apply()
                        if (counter == 33 || counter == 100 || (target > 0 && counter == target)) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        } else {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.md)
                ) {
                    Text(
                        text = activeLabel,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        shape = CircleShape,
                        color = extended.heroEmerald,
                        shadowElevation = 8.dp,
                        modifier = Modifier.size(220.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = counter.toEasternArabicDigits(),
                                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                color = extended.onHeroEmerald
                            )
                            Text(
                                text = if (target == 0) {
                                    stringResource(R.string.tasbih_target_open)
                                } else {
                                    stringResource(R.string.adhkar_target_format, target.toEasternArabicDigits())
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = extended.goldAccent
                            )
                        }
                    }
                    Text(
                        text = stringResource(
                            R.string.tasbih_lifetime_format,
                            lifetimeCounter.toString().let { s ->
                                val e = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
                                s.map { ch -> if (ch in '0'..'9') e[ch - '0'] else ch }.joinToString("")
                            }
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            MishkatSecondaryButton(
                text = stringResource(R.string.adhkar_reset),
                leadingIcon = Icons.Rounded.Refresh,
                onClick = {
                    counter = 0
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            val list = remember(allAdhkar, activeCategory) {
                allAdhkar.filter { it.category == activeCategory }
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                items(list, key = { it.id }) { item ->
                    val doneCount = itemProgress[item.id] ?: 0
                    val completed = doneCount >= item.count
                    val frac = (doneCount.toFloat() / item.count.toFloat()).coerceIn(0f, 1f)
                    val trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                    val arcColor = extended.goldAccent

                    MishkatCard(
                        onClick = {
                            if (!completed) {
                                val next = doneCount + 1
                                itemProgress = itemProgress + (item.id to next)
                                if (next >= item.count) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        },
                        borderColor = if (completed) MaterialTheme.colorScheme.primary else extended.cardBorder,
                        modifier = Modifier.fillMaxWidth()
                    ) {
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
                            Box(
                                modifier = Modifier.size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 4.dp.toPx()
                                    drawArc(trackColor, -90f, 360f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                                    drawArc(arcColor, -90f, 360f * frac, false, style = Stroke(stroke, cap = StrokeCap.Round))
                                }
                                if (completed) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${doneCount.toEasternArabicDigits()}/${item.count.toEasternArabicDigits()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
