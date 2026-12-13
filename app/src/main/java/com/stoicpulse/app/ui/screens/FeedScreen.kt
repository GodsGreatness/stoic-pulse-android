package com.stoicpulse.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.stoicpulse.app.data.local.QuoteSeedData
import com.stoicpulse.app.data.local.entity.QuoteEntity
import com.stoicpulse.app.data.local.entity.QuoteWithState
import com.stoicpulse.app.ui.components.AddQuoteDialog
import com.stoicpulse.app.ui.components.QuoteCard
import com.stoicpulse.app.ui.components.ReflectionDialog
import com.stoicpulse.app.ui.theme.StoicPulseTheme
import com.stoicpulse.app.ui.viewmodel.FeedUiState

@Composable
fun FeedScreen(
    uiState: FeedUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onShuffleClick: () -> Unit,
    onResetOrderClick: () -> Unit,
    onToggleFavorite: (QuoteWithState) -> Unit,
    onEditReflection: (QuoteWithState) -> Unit,
    onSaveReflection: (Long, String) -> Unit,
    onDismissReflection: () -> Unit,
    onOpenAddQuote: () -> Unit,
    onDismissAddQuote: () -> Unit,
    onAddCustomQuote: (String, String, String) -> Unit,
    onDeleteCustomQuote: (Long) -> Unit,
    onShareQuote: (QuoteWithState) -> Unit,
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onOpenAddQuote,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(imageVector = Icons.Outlined.Add, contentDescription = "Add custom quote")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Daily Wisdom",
                            style = MaterialTheme.typography.headlineLarge,
                        )
                        Text(
                            text = "${uiState.quotes.size} reflections in current view",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row {
                        if (uiState.isShuffled) {
                            TextButton(onClick = onResetOrderClick) {
                                Text("Reset")
                            }
                        }
                        IconButton(onClick = onShuffleClick) {
                            Icon(
                                imageVector = Icons.Outlined.Shuffle,
                                contentDescription = "Shuffle quotes",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            uiState.dailyQuote?.let { daily ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "DAILY SPOTLIGHT • ${daily.quote.category.uppercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "“${daily.quote.text}”",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "— ${daily.quote.author}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search quote, philosopher, or theme...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QuoteSeedData.CATEGORIES) { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = { onCategorySelect(category) },
                            label = { Text(category) },
                        )
                    }
                }
            }

            items(uiState.quotes, key = { it.quote.id }) { item ->
                QuoteCard(
                    item = item,
                    onToggleFavorite = { onToggleFavorite(item) },
                    onEditReflection = { onEditReflection(item) },
                    onShare = { onShareQuote(item) },
                    onDeleteCustom = if (item.quote.isCustom) {
                        { onDeleteCustomQuote(item.quote.id) }
                    } else null,
                )
            }
        }
    }

    uiState.editingReflectionQuote?.let { target ->
        ReflectionDialog(
            quote = target,
            onDismiss = onDismissReflection,
            onSave = { note -> onSaveReflection(target.quote.id, note) },
        )
    }

    if (uiState.showAddQuoteDialog) {
        AddQuoteDialog(
            errorMessage = uiState.actionError,
            onDismiss = onDismissAddQuote,
            onSubmit = onAddCustomQuote,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun FeedScreenPreview() {
    val sample = QuoteWithState(
        quote = QuoteEntity(
            id = 1L,
            text = "You have power over your mind - not outside events.",
            author = "Marcus Aurelius",
            category = QuoteSeedData.CATEGORY_STOICISM,
        ),
        isFavorite = true,
        personalNote = "Focus only on my own judgment.",
    )
    StoicPulseTheme(darkTheme = true) {
        FeedScreen(
            uiState = FeedUiState(dailyQuote = sample, quotes = listOf(sample)),
            onSearchChange = {},
            onCategorySelect = {},
            onShuffleClick = {},
            onResetOrderClick = {},
            onToggleFavorite = {},
            onEditReflection = {},
            onSaveReflection = { _, _ -> },
            onDismissReflection = {},
            onOpenAddQuote = {},
            onDismissAddQuote = {},
            onAddCustomQuote = { _, _, _ -> },
            onDeleteCustomQuote = {},
            onShareQuote = {},
        )
    }
}
