package com.stoicpulse.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "user_favorites",
    primaryKeys = ["userId", "quoteId"],
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = QuoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["quoteId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["quoteId"]),
    ],
)
data class UserFavoriteEntity(
    val userId: Long,
    val quoteId: Long,
    val personalNote: String = "",
    val savedAt: Long = System.currentTimeMillis(),
)
