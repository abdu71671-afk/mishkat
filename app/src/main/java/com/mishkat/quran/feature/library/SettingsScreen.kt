package com.mishkat.quran.feature.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import com.mishkat.quran.R
import com.mishkat.quran.core.backup.LocalJsonBackupManager
import com.mishkat.quran.core.components.IntegrityStatusDialog
import com.mishkat.quran.core.components.MishkatCard
import com.mishkat.quran.core.components.MishkatPrimaryButton
import com.mishkat.quran.core.components.MishkatSecondaryButton
import com.mishkat.quran.core.integrity.QuranIntegrityValidator
import com.mishkat.quran.core.theme.MishkatThemeTokens
import com.mishkat.quran.data.reminder.MishkatDailyNotificationWorker
import com.mishkat.quran.domain.model.MishkatThemeMode
import com.mishkat.quran.domain.model.ReadingMode
import com.mishkat.quran.domain.model.UserPreferences
import com.mishkat.quran.domain.model.VerifiedReciters
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    integrityReport: QuranIntegrityValidator.IntegrityReport,
    backupManager: LocalJsonBackupManager,
    onSelectTheme: (MishkatThemeMode) -> Unit,
    onToggleCircadian: (Boolean) -> Unit,
    onChangeFontSize: (Float) -> Unit,
    onChangeReadingMode: (ReadingMode) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onOpenTajweedGuide: () -> Unit,
    onSelectDefaultReciter: (String) -> Unit,
    onOpenDownloads: () -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onToggleMercyStreak: (Boolean) -> Unit,
    onToggleExcusedToday: (Boolean) -> Unit,
    onOpenKhatmah: () -> Unit,
    onChangeDefaultHifzMask: (Boolean) -> Unit,
    onToggleHifzReminders: (Boolean) -> Unit,
    onOpenHifz: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val spacing = MishkatThemeTokens.spacing
    val extended = MishkatThemeTokens.colors

    var showIntegrityDialog by rememberSaveable { mutableStateOf(false) }
    var backupStatusRes by remember { mutableStateOf<Int?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = backupManager.exportBackupJson()
            result.onSuccess { json ->
                try {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    backupStatusRes = R.string.settings_backup_export_success
                } catch (_: Exception) {
                    backupStatusRes = R.string.settings_backup_error
                }
            }.onFailure {
                backupStatusRes = R.string.settings_backup_error
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (json.isNullOrBlank()) {
                    backupStatusRes = R.string.settings_backup_error
                } else {
                    val res = backupManager.importBackupJson(json)
                    if (res.isSuccess) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        backupStatusRes = R.string.settings_backup_import_success
                    } else {
                        backupStatusRes = R.string.settings_backup_error
                    }
                }
            } catch (_: Exception) {
                backupStatusRes = R.string.settings_backup_error
            }
        }
    }

    val timeOptions = listOf(
        5 to R.string.time_fajr,
        8 to R.string.time_morning,
        16 to R.string.time_afternoon,
        20 to R.string.time_evening,
        22 to R.string.time_qiyam
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenHorizontal, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.md)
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
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 1. المظهر والقراءة
        Text(text = stringResource(R.string.settings_section_display), style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            MishkatThemeMode.entries.forEach { mode ->
                val selected = mode == preferences.themeMode
                MishkatCard(
                    onClick = { onSelectTheme(mode) },
                    containerColor = if (selected) extended.goldContainer.copy(alpha = 0.45f) else extended.cardSurface,
                    borderColor = if (selected) extended.goldAccent else extended.cardBorder,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = stringResource(mode.labelRes), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(mode.descriptionRes),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (selected) {
                            Icon(imageVector = Icons.Rounded.CheckCircle, contentDescription = null, tint = extended.goldAccent)
                        }
                    }
                }
            }
        }
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.display_circadian_title), style = MaterialTheme.typography.titleMedium)
                Switch(checked = preferences.circadianPaperMode, onCheckedChange = onToggleCircadian)
            }
            Spacer(modifier = Modifier.height(spacing.sm))
            Text(
                text = stringResource(R.string.display_font_size_format, preferences.quranFontSizeSp.roundToInt()),
                style = MaterialTheme.typography.bodyMedium
            )
            Slider(
                value = preferences.quranFontSizeSp,
                onValueChange = onChangeFontSize,
                valueRange = UserPreferences.MIN_FONT_SIZE_SP..UserPreferences.MAX_FONT_SIZE_SP
            )
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                FilterChip(
                    selected = preferences.readingMode == ReadingMode.PAGES,
                    onClick = { onChangeReadingMode(ReadingMode.PAGES) },
                    label = { Text(text = stringResource(R.string.display_mode_pages)) }
                )
                FilterChip(
                    selected = preferences.readingMode == ReadingMode.FLOW,
                    onClick = { onChangeReadingMode(ReadingMode.FLOW) },
                    label = { Text(text = stringResource(R.string.display_mode_flow)) }
                )
            }
        }

        // 2. الصوتيات والتحميل بدون إنترنت
        Text(text = stringResource(R.string.settings_section_audio), style = MaterialTheme.typography.titleMedium)
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.settings_default_reciter_title), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(spacing.xs))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                VerifiedReciters.all.forEach { reciter ->
                    FilterChip(
                        selected = preferences.defaultReciterId == reciter.id,
                        onClick = { onSelectDefaultReciter(reciter.id) },
                        label = { Text(text = reciter.nameArabic) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(spacing.sm))
            MishkatSecondaryButton(
                text = stringResource(R.string.audio_open_downloads),
                leadingIcon = Icons.Rounded.Download,
                onClick = onOpenDownloads,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 3. الختمة والتذكيرات الهادئة
        Text(text = stringResource(R.string.settings_section_khatmah), style = MaterialTheme.typography.titleMedium)
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.khatmah_reminder_title), style = MaterialTheme.typography.titleMedium)
                Switch(
                    checked = preferences.quietReminderEnabled,
                    onCheckedChange = { enabled -> onUpdateReminder(enabled, preferences.reminderHour, 0) }
                )
            }
            if (preferences.quietReminderEnabled) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    timeOptions.forEach { (hour, labelRes) ->
                        FilterChip(
                            selected = preferences.reminderHour == hour,
                            onClick = { onUpdateReminder(true, hour, 0) },
                            label = { Text(text = stringResource(labelRes)) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(spacing.xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.khatmah_mercy_title), style = MaterialTheme.typography.bodyMedium)
                Switch(checked = preferences.mercyStreakEnabled, onCheckedChange = onToggleMercyStreak)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.khatmah_excused_today_title), style = MaterialTheme.typography.bodyMedium)
                Switch(checked = preferences.excusedToday, onCheckedChange = onToggleExcusedToday)
            }
            Spacer(modifier = Modifier.height(spacing.xs))
            MishkatSecondaryButton(
                text = stringResource(R.string.settings_open_khatmah),
                onClick = onOpenKhatmah,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 4. الحفظ والمراجعة
        Text(text = stringResource(R.string.settings_section_hifz), style = MaterialTheme.typography.titleMedium)
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.settings_hifz_mask_title), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(spacing.xs))
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                FilterChip(
                    selected = preferences.defaultHifzFullMask,
                    onClick = { onChangeDefaultHifzMask(true) },
                    label = { Text(text = stringResource(R.string.hifz_mask_full)) }
                )
                FilterChip(
                    selected = !preferences.defaultHifzFullMask,
                    onClick = { onChangeDefaultHifzMask(false) },
                    label = { Text(text = stringResource(R.string.hifz_mask_first_word)) }
                )
            }
            Spacer(modifier = Modifier.height(spacing.xs))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = stringResource(R.string.settings_hifz_reminders_title), style = MaterialTheme.typography.bodyMedium)
                Switch(checked = preferences.hifzRemindersEnabled, onCheckedChange = onToggleHifzReminders)
            }
            Spacer(modifier = Modifier.height(spacing.xs))
            MishkatSecondaryButton(
                text = stringResource(R.string.settings_open_hifz),
                onClick = onOpenHifz,
                modifier = Modifier.fillMaxWidth()
            )
        }


        MishkatSecondaryButton(
            text = stringResource(R.string.notif_test_button),
            onClick = {
                MishkatDailyNotificationWorker.scheduleAll(context, MishkatDailyNotificationWorker.KIND_DAILY_AYAH, true, 24L)
                MishkatDailyNotificationWorker.scheduleAll(context, MishkatDailyNotificationWorker.KIND_DAILY_HADITH, true, 24L)
                MishkatDailyNotificationWorker.scheduleAll(context, MishkatDailyNotificationWorker.KIND_ADHKAR, true, 12L)
                MishkatDailyNotificationWorker.scheduleAll(context, MishkatDailyNotificationWorker.KIND_FRIDAY_KAHF, true, 24L)
                MishkatDailyNotificationWorker.sendTestNotificationNow(context)
            },
            modifier = Modifier.fillMaxWidth()
        )

        // 5. النسخ الاحتياطي والاستعادة المحلية (SAF JSON)
        Text(text = stringResource(R.string.settings_section_backup), style = MaterialTheme.typography.titleMedium)
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.settings_backup_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
            ) {
                MishkatPrimaryButton(
                    text = stringResource(R.string.settings_backup_export),
                    leadingIcon = Icons.Rounded.FileDownload,
                    onClick = { exportLauncher.launch("mishkat_backup.json") },
                    modifier = Modifier.weight(1f)
                )
                MishkatSecondaryButton(
                    text = stringResource(R.string.settings_backup_import),
                    leadingIcon = Icons.Rounded.FileUpload,
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.weight(1f)
                )
            }
            backupStatusRes?.let { resId ->
                Spacer(modifier = Modifier.height(spacing.xs))
                Text(
                    text = stringResource(resId),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // 6. عن مِشْكاة والمصادر المعتمدة
        Text(text = stringResource(R.string.settings_section_about), style = MaterialTheme.typography.titleMedium)
        MishkatCard(modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.settings_about_sources_title), style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = stringResource(R.string.settings_about_sources_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            Text(
                text = stringResource(R.string.settings_about_pledge),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(spacing.sm))
            MishkatSecondaryButton(
                text = stringResource(R.string.home_verify_integrity),
                leadingIcon = Icons.Rounded.Shield,
                onClick = { showIntegrityDialog = true },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(spacing.xs))
            MishkatSecondaryButton(
                text = stringResource(R.string.library_replay_onboarding),
                leadingIcon = Icons.Rounded.Replay,
                onClick = onReplayOnboarding,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showIntegrityDialog) {
        IntegrityStatusDialog(
            report = integrityReport,
            onDismiss = { showIntegrityDialog = false }
        )
    }
}
