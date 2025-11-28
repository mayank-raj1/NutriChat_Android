package week11.st991708434.finalproject.ui.screens.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import week11.st991708434.finalproject.ui.components.BottomNavBar
import week11.st991708434.finalproject.ui.components.BottomNavItem
import week11.st991708434.finalproject.viewmodel.MainViewModel

@Composable
fun MainScreen(
    onLogout: () -> Unit,
    mainViewModel: MainViewModel = viewModel()
) {
    var currentRoute by remember { mutableStateOf(BottomNavItem.Home.route) }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentRoute = currentRoute,
                onItemClick = { item ->
                    currentRoute = item.route
                }
            )
        }
    ) { paddingValues ->
        when (currentRoute) {
            BottomNavItem.Home.route -> HomeScreen(
                modifier = Modifier.padding(paddingValues)
            )
            BottomNavItem.Chat.route -> ChatScreen(
                modifier = Modifier.padding(paddingValues)
            )
            BottomNavItem.Favorites.route -> FavoritesScreen(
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
