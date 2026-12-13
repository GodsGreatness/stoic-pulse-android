package com.stoicpulse.app.ui

import com.stoicpulse.app.data.local.QuoteSeedData
import com.stoicpulse.app.data.local.entity.QuoteEntity
import com.stoicpulse.app.data.local.entity.QuoteWithState
import com.stoicpulse.app.data.repository.QuoteRepository
import com.stoicpulse.app.ui.viewmodel.FeedViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `filters quotes by category and search query and toggles favorite`() = runTest {
        val repo = FakeQuoteRepository()
        val vm = FeedViewModel(userId = 1L, quoteRepository = repo)

        val collectJob = backgroundScope.launch(testDispatcher) {
            vm.uiState.collect()
        }

        // Initially shows all 3 sample quotes
        assertEquals(3, vm.uiState.value.quotes.size)

        // Filter by Stoicism
        vm.onCategorySelected(QuoteSeedData.CATEGORY_STOICISM)
        assertEquals(2, vm.uiState.value.quotes.size)

        // Search by author Seneca
        vm.onSearchQueryChange("Seneca")
        assertEquals(1, vm.uiState.value.quotes.size)
        assertEquals("Seneca", vm.uiState.value.quotes.first().quote.author)

        // Toggle favorite
        val senecaQuote = vm.uiState.value.quotes.first()
        vm.toggleFavorite(senecaQuote)
        assertTrue(vm.uiState.value.quotes.first().isFavorite)

        collectJob.cancel()
    }

    private class FakeQuoteRepository : QuoteRepository {
        private val items = MutableStateFlow(
            listOf(
                QuoteWithState(
                    QuoteEntity(1L, "You have power over your mind.", "Marcus Aurelius", QuoteSeedData.CATEGORY_STOICISM),
                    isFavorite = false,
                    personalNote = "",
                ),
                QuoteWithState(
                    QuoteEntity(2L, "Luck is what happens when preparation meets opportunity.", "Seneca", QuoteSeedData.CATEGORY_STOICISM),
                    isFavorite = false,
                    personalNote = "",
                ),
                QuoteWithState(
                    QuoteEntity(3L, "Wisdom begins in wonder.", "Socrates", QuoteSeedData.CATEGORY_CLASSICAL_GREEK),
                    isFavorite = false,
                    personalNote = "",
                ),
            ),
        )

        override fun observeFeed(userId: Long): Flow<List<QuoteWithState>> = items
        override fun observeFavorites(userId: Long): Flow<List<QuoteWithState>> =
            items.map { list -> list.filter { it.isFavorite } }
        override fun observeFavoriteCount(userId: Long): Flow<Int> =
            items.map { list -> list.count { it.isFavorite } }
        override fun observeCustomQuoteCount(userId: Long): Flow<Int> = MutableStateFlow(0)
        override fun observeNoteCount(userId: Long): Flow<Int> = MutableStateFlow(0)

        override suspend fun toggleFavorite(userId: Long, quoteId: Long, currentlyFavorite: Boolean) {
            items.value = items.value.map {
                if (it.quote.id == quoteId) it.copy(isFavorite = !currentlyFavorite) else it
            }
        }

        override suspend fun saveReflection(userId: Long, quoteId: Long, note: String) = Unit
        override suspend fun addCustomQuote(userId: Long, text: String, author: String, category: String): Result<Long> =
            Result.success(99L)
        override suspend fun deleteCustomQuote(userId: Long, quoteId: Long): Boolean = true
        override fun getDailyQuote(quotes: List<QuoteWithState>, dayOfYear: Int): QuoteWithState? = quotes.firstOrNull()
    }
}
