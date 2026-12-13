package com.stoicpulse.app.data.local.entity

import androidx.room.Embedded

data class QuoteWithState(
    @Embedded val quote: QuoteEntity,
    val isFavorite: Boolean,
    val personalNote: String,
)
