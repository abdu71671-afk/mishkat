package com.mishkat.quran.core.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mishkat.quran.core.theme.MishkatThemeTokens

@Composable
fun MishkatArchEmblem(
    modifier: Modifier = Modifier,
    color: Color = MishkatThemeTokens.colors.goldAccent
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.06f

        val archPath = Path().apply {
            moveTo(w * 0.22f, h * 0.86f)
            lineTo(w * 0.22f, h * 0.46f)
            cubicTo(w * 0.22f, h * 0.24f, w * 0.38f, h * 0.14f, w * 0.50f, h * 0.10f)
            cubicTo(w * 0.62f, h * 0.14f, w * 0.78f, h * 0.24f, w * 0.78f, h * 0.46f)
            lineTo(w * 0.78f, h * 0.86f)
            close()
        }
        drawPath(
            path = archPath,
            color = color,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )

        val starPath = Path().apply {
            val cx = w * 0.50f
            val cy = h * 0.48f
            val rOuter = w * 0.15f
            val rInner = w * 0.055f
            moveTo(cx, cy - rOuter)
            lineTo(cx + rInner, cy - rInner)
            lineTo(cx + rOuter, cy)
            lineTo(cx + rInner, cy + rInner)
            lineTo(cx, cy + rOuter)
            lineTo(cx - rInner, cy + rInner)
            lineTo(cx - rOuter, cy)
            lineTo(cx - rInner, cy - rInner)
            close()
        }
        drawPath(path = starPath, color = color)
    }
}

@Composable
fun MishkatEmptyState(
    title: String,
    description: String,
    primaryActionLabel: String,
    onPrimaryAction: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MishkatThemeTokens.spacing.xl, vertical = MishkatThemeTokens.spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        MishkatArchEmblem(modifier = Modifier.size(84.dp))
        Spacer(modifier = Modifier.height(MishkatThemeTokens.spacing.md))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(MishkatThemeTokens.spacing.xs))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(MishkatThemeTokens.spacing.xl))
        MishkatPrimaryButton(
            text = primaryActionLabel,
            onClick = onPrimaryAction,
            modifier = Modifier.fillMaxWidth()
        )
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(MishkatThemeTokens.spacing.xs))
            MishkatSecondaryButton(
                text = secondaryActionLabel,
                onClick = onSecondaryAction,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
