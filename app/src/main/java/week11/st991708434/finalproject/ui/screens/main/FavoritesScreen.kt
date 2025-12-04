package week11.st991708434.finalproject.ui.screens.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import week11.st991708434.finalproject.ui.components.GreenHeader
import week11.st991708434.finalproject.ui.components.RecipeCard
import week11.st991708434.finalproject.viewmodel.MainViewModel

@Composable
fun FavoritesScreen(
    mainViewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by mainViewModel.uiState.collectAsState()
    val favoriteRecipes = uiState.favoriteRecipes

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Green header
        GreenHeader(
            title = "Favorites",
            subtitle = if (favoriteRecipes.isEmpty())
                "No saved recipes yet"
            else
                "${favoriteRecipes.size} saved recipe${if (favoriteRecipes.size == 1) "" else "s"}"
        )

        // Content
        if (favoriteRecipes.isEmpty()) {
            // Empty state
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = "No favorites",
                    modifier = Modifier.size(80.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "No saved recipes yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "When you find recipes you love, tap the heart icon to save them here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            // Recipe list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(
                    items = favoriteRecipes,
                    key = { it.id }
                ) { recipe ->
                    RecipeCard(
                        recipe = recipe,
                        onFavoriteClick = { isFavorite ->
                            mainViewModel.toggleFavorite(recipe.id, isFavorite)
                        },
                        onClick = {
                            // TODO: Navigate to recipe detail screen
                        }
                    )
                }

                // Bottom spacing
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
