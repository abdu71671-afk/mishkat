package com.mishkat.quran.feature.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mishkat.quran.R
import com.mishkat.quran.core.components.MishkatArchEmblem
import com.mishkat.quran.core.theme.MishkatColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    isNightTheme: Boolean,
    onFinished: () -> Unit
) {
    val bgColor = if (isNightTheme) MishkatColors.AmoledBackground else MishkatColors.EmeraldPrimary
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.86f) }
    val logoCd = stringResource(R.string.cd_mishkat_logo)

    LaunchedEffect(Unit) {
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 180)
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium)
        )
        delay(170L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .alpha(alpha.value)
                .scale(scale.value)
        ) {
            MishkatArchEmblem(
                color = MishkatColors.GoldAccent,
                modifier = Modifier
                    .size(112.dp)
                    .semantics { contentDescription = logoCd }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = MishkatColors.OnEmerald
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MishkatColors.OnEmerald.copy(alpha = 0.82f)
            )
        }
    }
}
