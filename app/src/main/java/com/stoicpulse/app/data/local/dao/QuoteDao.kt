package com.stoicpulse.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.stoicpulse.app.data.local.entity.QuoteEntity
import com.stoicpulse.app.data.local.entity.QuoteWithState
import com.stoicpulse.app.data.local.entity.UserFavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quotes: List<QuoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quote: QuoteEntity): Long

    @Query("DELETE FROM quotes WHERE id = :quoteId AND isCustom = 1 AND createdByUserId = :userId")
    suspend fun deleteCustomQuote(userId: Long, quoteId: Long): Int

    @Query(
        """
        SELECT q.*,
               CASE WHEN uf.quoteId IS NOT NULL THEN 1 ELSE 0 END AS isFavorite,
               COALESCE(uf.personalNote, '') AS personalNote
        FROM quotes q
        LEFT JOIN user_favorites uf
               ON q.id = uf.quoteId AND uf.userId = :userId
        WHERE q.createdByUserId IS NULL OR q.createdByUserId = :userId
        ORDER BY q.isCustom DESC, q.id ASC
        """
    )
    fun observeQuotesForUser(userId: Long): Flow<List<QuoteWithState>>

    @Query(
        """
        SELECT q.*,
               1 AS isFavorite,
               uf.personalNote AS personalNote
        FROM quotes q
        INNER JOIN user_favorites uf
                ON q.id = uf.quoteId AND uf.userId = :userId
        ORDER BY uf.savedAt DESC
        """
    )
    fun observeFavoritesForUser(userId: Long): Flow<List<QuoteWithState>>

    @Query("SELECT * FROM quotes ORDER BY id ASC")
    suspend fun getAllQuotesSnapshot(): List<QuoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(favorite: UserFavoriteEntity)

    @Query("DELETE FROM user_favorites WHERE userId = :userId AND quoteId = :quoteId")
    suspend fun removeFavorite(userId: Long, quoteId: Long)

    @Query("SELECT * FROM user_favorites WHERE userId = :userId AND quoteId = :quoteId LIMIT 1")
    suspend fun getFavorite(userId: Long, quoteId: Long): UserFavoriteEntity?

    @Query("UPDATE user_favorites SET personalNote = :note WHERE userId = :userId AND quoteId = :quoteId")
    suspend fun updateNote(userId: Long, quoteId: Long, note: String): Int

    @Query("SELECT COUNT(*) FROM user_favorites WHERE userId = :userId")
    fun countFavoritesForUser(userId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM quotes WHERE isCustom = 1 AND createdByUserId = :userId")
    fun countCustomQuotesForUser(userId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_favorites WHERE userId = :userId AND LENGTH(TRIM(personalNote)) > 0")
    fun countNotesForUser(userId: Long): Flow<Int>
}
