package com.mishkat.quran.core.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mishkat.quran.core.theme.MishkatThemeTokens

@Composable
fun WarmSkeletonLoader(
    modifier: Modifier = Modifier,
    height: Dp = 20.dp,
    cornerRadius: Dp = 12.dp
) {
    val extended = MishkatThemeTokens.colors
    val transition = rememberInfiniteTransition(label = "warm_skeleton")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "warm_skeleton_offset"
    )

    val brush = Brush.linearGradient(
        colors = listOf(
            extended.skeletonBase,
            extended.skeletonHighlight,
            extended.skeletonBase
        ),
        start = Offset(x = translateAnim - 200f, y = 0f),
        end = Offset(x = translateAnim + 200f, y = 0f)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
    )
}

@Composable
fun WarmSkeletonCardGroup(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        WarmSkeletonLoader(height = 18.dp, modifier = Modifier.fillMaxWidth(0.55f))
        Spacer(modifier = Modifier.height(8.dp))
        WarmSkeletonLoader(height = 14.dp, modifier = Modifier.fillMaxWidth(0.9f))
        Spacer(modifier = Modifier.height(8.dp))
        WarmSkeletonLoader(height = 14.dp, modifier = Modifier.fillMaxWidth(0.75f))
    }
}
