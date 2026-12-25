package com.mishkat.quran.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.repository.QuranRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val favoriteSurahs: List<Surah> = emptyList(),
    val dueHifzReviewCount: Int = 0
)

class HomeViewModel(
    quranRepository: QuranRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        quranRepository.observeFavoriteSurahs(FAVORITE_SURAH_IDS),
        quranRepository.observeDueHifzReviewCount(System.currentTimeMillis())
    ) { favorites, dueCount ->
        val orderMap = FAVORITE_SURAH_IDS.withIndex().associate { it.value to it.index }
        HomeUiState(
            favoriteSurahs = favorites.sortedBy { orderMap[it.id] ?: Int.MAX_VALUE },
            dueHifzReviewCount = dueCount
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    companion object {
        val FAVORITE_SURAH_IDS = listOf(18, 36, 67, 55) // الكهف، يس، الملك، الرحمن
    }

    class Factory(private val quranRepository: QuranRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(quranRepository) as T
        }
    }
}
