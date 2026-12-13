package com.stoicpulse.app.data.repository

import com.stoicpulse.app.data.local.dao.QuoteDao
import com.stoicpulse.app.data.local.entity.QuoteEntity
import com.stoicpulse.app.data.local.entity.QuoteWithState
import com.stoicpulse.app.data.local.entity.UserFavoriteEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

interface QuoteRepository {
    fun observeFeed(userId: Long): Flow<List<QuoteWithState>>
    fun observeFavorites(userId: Long): Flow<List<QuoteWithState>>
    fun observeFavoriteCount(userId: Long): Flow<Int>
    fun observeCustomQuoteCount(userId: Long): Flow<Int>
    fun observeNoteCount(userId: Long): Flow<Int>

    suspend fun toggleFavorite(userId: Long, quoteId: Long, currentlyFavorite: Boolean)
    suspend fun saveReflection(userId: Long, quoteId: Long, note: String)
    suspend fun addCustomQuote(userId: Long, text: String, author: String, category: String): Result<Long>
    suspend fun deleteCustomQuote(userId: Long, quoteId: Long): Boolean
    fun getDailyQuote(
        quotes: List<QuoteWithState>,
        dayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR),
    ): QuoteWithState?
}

class RoomQuoteRepository(
    private val quoteDao: QuoteDao,
) : QuoteRepository {

    override fun observeFeed(userId: Long): Flow<List<QuoteWithState>> =
        quoteDao.observeQuotesForUser(userId)

    override fun observeFavorites(userId: Long): Flow<List<QuoteWithState>> =
        quoteDao.observeFavoritesForUser(userId)

    override fun observeFavoriteCount(userId: Long): Flow<Int> =
        quoteDao.countFavoritesForUser(userId)

    override fun observeCustomQuoteCount(userId: Long): Flow<Int> =
        quoteDao.countCustomQuotesForUser(userId)

    override fun observeNoteCount(userId: Long): Flow<Int> =
        quoteDao.countNotesForUser(userId)

    override suspend fun toggleFavorite(userId: Long, quoteId: Long, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            quoteDao.removeFavorite(userId, quoteId)
        } else {
            val existing = quoteDao.getFavorite(userId, quoteId)
            if (existing == null) {
                quoteDao.upsertFavorite(UserFavoriteEntity(userId = userId, quoteId = quoteId))
            }
        }
    }

    override suspend fun saveReflection(userId: Long, quoteId: Long, note: String) {
        val cleanNote = note.trim()
        val existing = quoteDao.getFavorite(userId, quoteId)
        if (existing != null) {
            quoteDao.updateNote(userId, quoteId, cleanNote)
        } else {
            quoteDao.upsertFavorite(
                UserFavoriteEntity(
                    userId = userId,
                    quoteId = quoteId,
                    personalNote = cleanNote,
                ),
            )
        }
    }

    override suspend fun addCustomQuote(
        userId: Long,
        text: String,
        author: String,
        category: String,
    ): Result<Long> {
        val cleanText = text.trim()
        val cleanAuthor = author.trim()
        if (cleanText.length < 5) {
            return Result.failure(IllegalArgumentException("Quote must be at least 5 characters"))
        }
        if (cleanAuthor.isEmpty()) {
            return Result.failure(IllegalArgumentException("Author name is required"))
        }
        val quoteId = quoteDao.insert(
            QuoteEntity(
                text = cleanText,
                author = cleanAuthor,
                category = category,
                isCustom = true,
                createdByUserId = userId,
            ),
        )
        // Automatically save newly authored user quotes into their Vault
        quoteDao.upsertFavorite(UserFavoriteEntity(userId = userId, quoteId = quoteId))
        return Result.success(quoteId)
    }

    override suspend fun deleteCustomQuote(userId: Long, quoteId: Long): Boolean {
        return quoteDao.deleteCustomQuote(userId, quoteId) > 0
    }

    override fun getDailyQuote(quotes: List<QuoteWithState>, dayOfYear: Int): QuoteWithState? {
        if (quotes.isEmpty()) return null
        val index = Math.floorMod(dayOfYear, quotes.size)
        return quotes[index]
    }
}
