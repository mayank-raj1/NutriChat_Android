package week11.st991708434.finalproject.ui.screens.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import week11.st991708434.finalproject.model.Recipe
import week11.st991708434.finalproject.ui.components.BottomNavBar
import week11.st991708434.finalproject.ui.components.BottomNavItem
import week11.st991708434.finalproject.viewmodel.ChatViewModel
import week11.st991708434.finalproject.viewmodel.MainViewModel

@Composable
fun MainScreen(
    onLogout: () -> Unit,
    mainViewModel: MainViewModel = viewModel()
) {
    val chatViewModel: ChatViewModel = viewModel()
    var currentRoute by remember { mutableStateOf(BottomNavItem.Home.route) }
    var selectedRecipe by remember { mutableStateOf<Recipe?>(null) }

    Scaffold(
        bottomBar = {
            if (selectedRecipe == null) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onItemClick = { item ->
                        currentRoute = item.route
                    }
                )
            }
        }
    ) { paddingValues ->
        if (selectedRecipe != null) {
            RecipeDetailScreen(
                recipe = selectedRecipe!!,
                onBack = { selectedRecipe = null },
                onFavoriteClick = { isFavorite ->
                    mainViewModel.toggleFavorite(selectedRecipe!!.id, isFavorite)
                },
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            when (currentRoute) {
                BottomNavItem.Home.route -> HomeScreen(
                    mainViewModel = mainViewModel,
                    onRecipeClick = { recipe ->
                        selectedRecipe = recipe
                    },
                    modifier = Modifier.padding(paddingValues)
                )
                BottomNavItem.Chat.route -> ChatScreen(
                    chatViewModel = chatViewModel,
                    userPreferences = mainViewModel.uiState.value.userPreferences,
                    modifier = Modifier.padding(paddingValues)
                )
                BottomNavItem.Favorites.route -> FavoritesScreen(
                    mainViewModel = mainViewModel,
                    modifier = Modifier.padding(paddingValues)
                )
                BottomNavItem.Profile.route -> ProfileScreen(
                    mainViewModel = mainViewModel,
                    onLogout = onLogout,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}
