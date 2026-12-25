package com.mishkat.quran.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val MishkatCardRadius = 20.dp

val MishkatShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(MishkatCardRadius),
    extraLarge = RoundedCornerShape(28.dp)
)
