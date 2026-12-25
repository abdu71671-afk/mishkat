package com.mishkat.quran.feature.mushaf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.mishkat.quran.domain.model.Ayah
import com.mishkat.quran.domain.model.Bookmark
import com.mishkat.quran.domain.model.Surah
import com.mishkat.quran.domain.model.TadabburNote
import com.mishkat.quran.domain.model.TafsirEntry
import com.mishkat.quran.domain.repository.QuranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AyahSheetState(
    val ayah: Ayah,
    val surahNameArabic: String,
    val tafsir: TafsirEntry? = null,
    val permanentBookmark: Bookmark? = null,
    val notes: List<TadabburNote> = emptyList(),
    val isLoading: Boolean = false
)

class MushafViewModel(
    private val quranRepository: QuranRepository
) : ViewModel() {

    val allSurahs: StateFlow<List<Surah>> = quranRepository.observeAllSurahs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val khatmahMarker: StateFlow<Bookmark?> = quranRepository.observeKhatmahMarker()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _pageCache = MutableStateFlow<Map<Int, List<Ayah>>>(emptyMap())
    val pageCache: StateFlow<Map<Int, List<Ayah>>> = _pageCache.asStateFlow()

    private val _surahAyahsCache = MutableStateFlow<Map<Int, List<Ayah>>>(emptyMap())
    val surahAyahsCache: StateFlow<Map<Int, List<Ayah>>> = _surahAyahsCache.asStateFlow()

    private val _selectedAyahState = MutableStateFlow<AyahSheetState?>(null)
    val selectedAyahState: StateFlow<AyahSheetState?> = _selectedAyahState.asStateFlow()

    fun loadPageIfNeeded(pageNumber: Int) {
        val safePage = pageNumber.coerceIn(1, 604)
        if (_pageCache.value.containsKey(safePage)) return
        viewModelScope.launch {
            val ayahs = quranRepository.getAyahsByPage(safePage)
            _pageCache.update { it + (safePage to ayahs) }
        }
    }

    fun loadSurahAyahsIfNeeded(surahId: Int) {
        val safeSurah = surahId.coerceIn(1, 114)
        if (_surahAyahsCache.value.containsKey(safeSurah)) return
        viewModelScope.launch {
            val ayahs = quranRepository.getAyahsBySurah(safeSurah)
            _surahAyahsCache.update { it + (safeSurah to ayahs) }
        }
    }

    fun openAyahSheet(ayah: Ayah, surahNameArabic: String) {
        _selectedAyahState.value = AyahSheetState(
            ayah = ayah,
            surahNameArabic = surahNameArabic,
            isLoading = true
        )
        viewModelScope.launch {
            val tafsir = quranRepository.getTafsirForAyah(ayah.id)
            val bookmark = quranRepository.getPermanentBookmark(ayah.surahId, ayah.ayahNumber)
            val notes = quranRepository.getTadabburNotesForAyah(ayah.surahId, ayah.ayahNumber)
            _selectedAyahState.value = AyahSheetState(
                ayah = ayah,
                surahNameArabic = surahNameArabic,
                tafsir = tafsir,
                permanentBookmark = bookmark,
                notes = notes,
                isLoading = false
            )
        }
    }

    fun dismissAyahSheet() {
        _selectedAyahState.value = null
    }

    fun savePermanentBookmark(ayah: Ayah, colorTag: String) {
        viewModelScope.launch {
            quranRepository.savePermanentBookmark(
                surahId = ayah.surahId,
                ayahNumber = ayah.ayahNumber,
                pageNumber = ayah.pageNumber,
                colorTag = colorTag
            )
            val updated = quranRepository.getPermanentBookmark(ayah.surahId, ayah.ayahNumber)
            _selectedAyahState.update { it?.copy(permanentBookmark = updated) }
        }
    }

    fun removePermanentBookmark(bookmark: Bookmark) {
        viewModelScope.launch {
            quranRepository.removeBookmark(bookmark)
            _selectedAyahState.update { it?.copy(permanentBookmark = null) }
        }
    }

    fun toggleKhatmahMarker(ayah: Ayah, isCurrentlyMarked: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyMarked) {
                quranRepository.clearKhatmahMarker()
            } else {
                quranRepository.setKhatmahMarker(
                    surahId = ayah.surahId,
                    ayahNumber = ayah.ayahNumber,
                    pageNumber = ayah.pageNumber
                )
            }
        }
    }

    fun saveTadabburNote(ayah: Ayah, noteText: String) {
        viewModelScope.launch {
            quranRepository.saveTadabburNote(ayah.surahId, ayah.ayahNumber, noteText)
            val notes = quranRepository.getTadabburNotesForAyah(ayah.surahId, ayah.ayahNumber)
            _selectedAyahState.update { it?.copy(notes = notes) }
        }
    }

    fun logHifzReviewTarget(ayah: Ayah) {
        viewModelScope.launch {
            quranRepository.logHifzReviewTarget(ayah.surahId, ayah.ayahNumber)
        }
    }

    suspend fun getStartPageForJuz(juzNumber: Int): Int? =
        quranRepository.getFirstPageForJuz(juzNumber)

    class Factory(private val quranRepository: QuranRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MushafViewModel(quranRepository) as T
        }
    }
}
