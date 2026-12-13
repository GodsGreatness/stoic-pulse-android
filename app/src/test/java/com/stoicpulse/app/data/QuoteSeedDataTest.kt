package com.stoicpulse.app.data

import com.stoicpulse.app.data.local.QuoteSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuoteSeedDataTest {

    @Test
    fun `seed catalog contains 45 deduplicated quotes across valid categories`() {
        val quotes = QuoteSeedData.initialQuotes()
        assertEquals(45, quotes.size)

        val uniqueTexts = quotes.map { it.text.trim().lowercase() }.toSet()
        assertEquals(quotes.size, uniqueTexts.size)

        val allowedCategories = QuoteSeedData.CATEGORIES.filter { it != QuoteSeedData.CATEGORY_ALL }.toSet()
        assertTrue(quotes.all { it.category in allowedCategories })
        assertTrue(quotes.all { it.author.isNotBlank() && it.text.isNotBlank() })
    }
}
