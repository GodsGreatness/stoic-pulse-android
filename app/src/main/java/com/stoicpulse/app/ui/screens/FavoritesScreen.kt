package com.stoicpulse.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.stoicpulse.app.data.local.QuoteSeedData
import com.stoicpulse.app.data.local.entity.QuoteEntity
import com.stoicpulse.app.data.local.entity.QuoteWithState
import com.stoicpulse.app.ui.components.QuoteCard
import com.stoicpulse.app.ui.components.ReflectionDialog
import com.stoicpulse.app.ui.theme.StoicPulseTheme
import com.stoicpulse.app.ui.viewmodel.FavoritesUiState

@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    onRemoveFavorite: (QuoteWithState) -> Unit,
    onEditReflection: (QuoteWithState) -> Unit,
    onSaveReflection: (Long, String) -> Unit,
    onDismissReflection: () -> Unit,
    onDeleteCustomQuote: (Long) -> Unit,
    onShareQuote: (QuoteWithState) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = "Personal Vault",
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            text = "${uiState.favorites.size} saved quotes & personal reflections",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (uiState.favorites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.BookmarkBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Your Vault is empty",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Bookmark quotes or add a reflection from the Daily Feed.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.favorites, key = { it.quote.id }) { item ->
                    QuoteCard(
                        item = item,
                        onToggleFavorite = { onRemoveFavorite(item) },
                        onEditReflection = { onEditReflection(item) },
                        onShare = { onShareQuote(item) },
                        onDeleteCustom = if (item.quote.isCustom) {
                            { onDeleteCustomQuote(item.quote.id) }
                        } else null,
                    )
                }
            }
        }
    }

    uiState.editingQuote?.let { target ->
        ReflectionDialog(
            quote = target,
            onDismiss = onDismissReflection,
            onSave = { note -> onSaveReflection(target.quote.id, note) },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenPreview() {
    val saved = QuoteWithState(
        quote = QuoteEntity(
            id = 2L,
            text = "Luck is what happens when preparation meets opportunity.",
            author = "Seneca",
            category = QuoteSeedData.CATEGORY_STOICISM,
        ),
        isFavorite = true,
        personalNote = "Keep preparing every day.",
    )
    StoicPulseTheme(darkTheme = true) {
        FavoritesScreen(
            uiState = FavoritesUiState(favorites = listOf(saved)),
            onRemoveFavorite = {},
            onEditReflection = {},
            onSaveReflection = { _, _ -> },
            onDismissReflection = {},
            onDeleteCustomQuote = {},
            onShareQuote = {},
        )
    }
}
