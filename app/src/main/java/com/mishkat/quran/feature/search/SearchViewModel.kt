package com.mishkat.quran.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mishkat.quran.domain.model.SearchFilter
import com.mishkat.quran.domain.model.SearchResults
import com.mishkat.quran.domain.repository.QuranRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val selectedFilter: SearchFilter = SearchFilter.ALL,
    val isLoading: Boolean = false,
    val results: SearchResults = SearchResults(),
    val hasSearched: Boolean = false
)

class SearchViewModel(
    private val quranRepository: QuranRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchJob?.cancel()
        if (newQuery.isBlank()) {
            _uiState.update {
                it.copy(isLoading = false, results = SearchResults(), hasSearched = false)
            }
            return
        }
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(180L)
            val found = quranRepository.searchOffline(newQuery)
            _uiState.update {
                it.copy(isLoading = false, results = found, hasSearched = true)
            }
        }
    }

    fun onFilterChange(filter: SearchFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun clearQuery() {
        searchJob?.cancel()
        _uiState.update {
            SearchUiState(selectedFilter = it.selectedFilter)
        }
    }

    class Factory(private val quranRepository: QuranRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SearchViewModel(quranRepository) as T
        }
    }
}
