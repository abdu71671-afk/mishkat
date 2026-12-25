package com.mishkat.quran.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.integrity.QuranIntegrityValidator
import com.mishkat.quran.core.theme.MishkatThemeTokens

@Composable
fun IntegrityStatusDialog(
    report: QuranIntegrityValidator.IntegrityReport,
    onDismiss: () -> Unit
) {
    val extended = MishkatThemeTokens.colors
    val statusText = when (report.status) {
        QuranIntegrityValidator.Status.VALID -> stringResource(R.string.integrity_status_valid)
        QuranIntegrityValidator.Status.DATABASE_NOT_FOUND -> stringResource(R.string.integrity_status_pending)
        else -> stringResource(R.string.integrity_status_invalid)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = extended.goldAccent
            )
        },
        title = {
            Text(
                text = stringResource(R.string.integrity_dialog_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(
                        R.string.integrity_observed_counts_format,
                        report.observedSurahCount,
                        report.observedAyahCount
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.integrity_expected_surahs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.integrity_expected_ayahs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val shortSha = report.observedSha256?.take(12)
                if (!shortSha.isNullOrBlank()) {
                    Text(
                        text = stringResource(R.string.integrity_checksum_short_format, shortSha),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = stringResource(R.string.integrity_expected_checksum),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.integrity_close))
            }
        }
    )
}
