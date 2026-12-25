package com.mishkat.quran.domain.usecase

import kotlin.math.ceil

data class KhatmahDailyPlan(
    val dailyPages: Int,
    val startPage: Int,
    val endPage: Int,
    val progressFraction: Float
)

class CalculateKhatmahUseCase {
    operator fun invoke(
        targetDays: Int,
        customDailyPages: Int?,
        currentPage: Int
    ): KhatmahDailyPlan {
        val totalPages = 604
        val dailyPages = (customDailyPages ?: ceil(totalPages.toDouble() / targetDays.coerceAtLeast(1)).toInt())
            .coerceIn(1, 40)
        val safeStart = currentPage.coerceIn(1, totalPages)
        val safeEnd = (safeStart + dailyPages - 1).coerceAtMost(totalPages)
        val progress = ((safeStart - 1).toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
        return KhatmahDailyPlan(
            dailyPages = dailyPages,
            startPage = safeStart,
            endPage = safeEnd,
            progressFraction = progress
        )
    }
}

class ScheduleSpacedReviewUseCase {
    /**
     * جدول التكرار المتباعد المعتمد: 1 -> 2 -> 4 -> 7 أيام.
     */
    fun nextStageDays(currentStageDays: Int, wasMastered: Boolean): Int {
        if (!wasMastered) return 1
        return when (currentStageDays) {
            1 -> 2
            2 -> 4
            4 -> 7
            else -> 7
        }
    }

    fun nextReviewTimestampMillis(nowMillis: Long, stageDays: Int): Long {
        val dayMillis = 24L * 60L * 60L * 1000L
        return nowMillis + stageDays.coerceAtLeast(1) * dayMillis
    }
}
