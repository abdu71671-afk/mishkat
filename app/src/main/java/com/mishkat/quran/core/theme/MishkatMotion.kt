package com.mishkat.quran.core.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring

/**
 * ثوابت الحركة الموحدة لتطبيق مِشْكاة (نابض هادئ بنسبة تخميد 0.82).
 */
object MishkatMotion {
    const val DEFAULT_DAMPING_RATIO = 0.82f

    fun <T> calmSpring() = spring<T>(
        dampingRatio = DEFAULT_DAMPING_RATIO,
        stiffness = Spring.StiffnessMediumLow
    )
}
