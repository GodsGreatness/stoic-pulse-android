package com.stoicpulse.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stoicpulse.app.data.local.entity.QuoteWithState
import com.stoicpulse.app.data.repository.QuoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val favorites: List<QuoteWithState> = emptyList(),
    val editingQuote: QuoteWithState? = null,
)

class FavoritesViewModel(
    private val userId: Long,
    private val quoteRepository: QuoteRepository,
) : ViewModel() {

    private val editingQuote = MutableStateFlow<QuoteWithState?>(null)

    val uiState: StateFlow<FavoritesUiState> = combine(
        quoteRepository.observeFavorites(userId),
        editingQuote,
    ) { favorites, editing ->
        FavoritesUiState(favorites = favorites, editingQuote = editing)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FavoritesUiState(),
    )

    fun removeFavorite(item: QuoteWithState) {
        viewModelScope.launch {
            quoteRepository.toggleFavorite(userId, item.quote.id, currentlyFavorite = true)
        }
    }

    fun openReflectionEditor(item: QuoteWithState) {
        editingQuote.value = item
    }

    fun dismissReflectionEditor() {
        editingQuote.value = null
    }

    fun saveReflection(quoteId: Long, note: String) {
        viewModelScope.launch {
            quoteRepository.saveReflection(userId, quoteId, note)
            editingQuote.value = null
        }
    }

    fun deleteCustomQuote(quoteId: Long) {
        viewModelScope.launch {
            quoteRepository.deleteCustomQuote(userId, quoteId)
        }
    }

    class Factory(
        private val userId: Long,
        private val quoteRepository: QuoteRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FavoritesViewModel(userId, quoteRepository) as T
        }
    }
}
