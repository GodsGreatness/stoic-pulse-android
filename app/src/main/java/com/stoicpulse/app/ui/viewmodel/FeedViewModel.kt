package com.stoicpulse.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.stoicpulse.app.data.local.QuoteSeedData
import com.stoicpulse.app.data.local.entity.QuoteWithState
import com.stoicpulse.app.data.repository.QuoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class FeedFilterState(
    val searchQuery: String = "",
    val selectedCategory: String = QuoteSeedData.CATEGORY_ALL,
    val shuffleSeed: Long = 0L,
    val editingReflectionQuote: QuoteWithState? = null,
    val showAddQuoteDialog: Boolean = false,
    val actionError: String? = null,
)

data class FeedUiState(
    val dailyQuote: QuoteWithState? = null,
    val quotes: List<QuoteWithState> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String = QuoteSeedData.CATEGORY_ALL,
    val isShuffled: Boolean = false,
    val editingReflectionQuote: QuoteWithState? = null,
    val showAddQuoteDialog: Boolean = false,
    val actionError: String? = null,
)

class FeedViewModel(
    private val userId: Long,
    private val quoteRepository: QuoteRepository,
) : ViewModel() {

    private val filterState = MutableStateFlow(FeedFilterState())

    val uiState: StateFlow<FeedUiState> = combine(
        quoteRepository.observeFeed(userId),
        filterState,
    ) { allQuotes, filter ->
        val daily = quoteRepository.getDailyQuote(allQuotes)
        val normalizedQuery = filter.searchQuery.trim().lowercase()

        val filtered = allQuotes.filter { item ->
            val matchesCategory = filter.selectedCategory == QuoteSeedData.CATEGORY_ALL ||
                item.quote.category.equals(filter.selectedCategory, ignoreCase = true)
            val matchesQuery = normalizedQuery.isEmpty() ||
                item.quote.text.lowercase().contains(normalizedQuery) ||
                item.quote.author.lowercase().contains(normalizedQuery) ||
                item.quote.category.lowercase().contains(normalizedQuery)
            matchesCategory && matchesQuery
        }.let { list ->
            if (filter.shuffleSeed == 0L) list else list.shuffled(Random(filter.shuffleSeed))
        }

        FeedUiState(
            dailyQuote = daily,
            quotes = filtered,
            searchQuery = filter.searchQuery,
            selectedCategory = filter.selectedCategory,
            isShuffled = filter.shuffleSeed != 0L,
            editingReflectionQuote = filter.editingReflectionQuote,
            showAddQuoteDialog = filter.showAddQuoteDialog,
            actionError = filter.actionError,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FeedUiState(),
    )

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelected(category: String) {
        filterState.update { it.copy(selectedCategory = category) }
    }

    fun shuffleFeed() {
        filterState.update { it.copy(shuffleSeed = System.nanoTime()) }
    }

    fun resetOrder() {
        filterState.update { it.copy(shuffleSeed = 0L) }
    }

    fun toggleFavorite(item: QuoteWithState) {
        viewModelScope.launch {
            quoteRepository.toggleFavorite(userId, item.quote.id, item.isFavorite)
        }
    }

    fun openReflectionEditor(item: QuoteWithState) {
        filterState.update { it.copy(editingReflectionQuote = item) }
    }

    fun dismissReflectionEditor() {
        filterState.update { it.copy(editingReflectionQuote = null) }
    }

    fun saveReflection(quoteId: Long, note: String) {
        viewModelScope.launch {
            quoteRepository.saveReflection(userId, quoteId, note)
            filterState.update { it.copy(editingReflectionQuote = null) }
        }
    }

    fun openAddQuoteDialog() {
        filterState.update { it.copy(showAddQuoteDialog = true, actionError = null) }
    }

    fun dismissAddQuoteDialog() {
        filterState.update { it.copy(showAddQuoteDialog = false, actionError = null) }
    }

    fun addCustomQuote(text: String, author: String, category: String) {
        viewModelScope.launch {
            val res = quoteRepository.addCustomQuote(userId, text, author, category)
            if (res.isSuccess) {
                filterState.update { it.copy(showAddQuoteDialog = false, actionError = null) }
            } else {
                filterState.update {
                    it.copy(actionError = res.exceptionOrNull()?.message ?: "Failed to add quote")
                }
            }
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
            return FeedViewModel(userId, quoteRepository) as T
        }
    }
}
