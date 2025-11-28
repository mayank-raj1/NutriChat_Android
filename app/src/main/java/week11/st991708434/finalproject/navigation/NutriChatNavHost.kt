package week11.st991708434.finalproject.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import week11.st991708434.finalproject.ui.screens.auth.LoginScreen
import week11.st991708434.finalproject.ui.screens.auth.SignUpScreen
import week11.st991708434.finalproject.ui.screens.main.MainScreen
import week11.st991708434.finalproject.ui.screens.onboarding.OnboardingScreen
import week11.st991708434.finalproject.viewmodel.AuthViewModel

@Composable
fun NutriChatNavHost(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()

    LaunchedEffect(authState.isAuthenticated, authState.needsOnboarding) {
        when {
            authState.isAuthenticated && authState.needsOnboarding -> {
                navController.navigate(NavRoutes.Onboarding.route) {
                    popUpTo(NavRoutes.Login.route) { inclusive = true }
                }
            }
            authState.isAuthenticated && !authState.needsOnboarding -> {
                navController.navigate(NavRoutes.Main.route) {
                    popUpTo(NavRoutes.Login.route) { inclusive = true }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = NavRoutes.Login.route
    ) {
        // Auth screens
        composable(NavRoutes.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToSignUp = {
                    authViewModel.resetForSignUp()
                    navController.navigate(NavRoutes.SignUp.route)
                }
            )
        }

        composable(NavRoutes.SignUp.route) {
            SignUpScreen(
                viewModel = authViewModel,
                onNavigateToLogin = {
                    authViewModel.resetForLogin()
                    navController.popBackStack()
                }
            )
        }

        // Onboarding
        composable(NavRoutes.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(NavRoutes.Main.route) {
                        popUpTo(NavRoutes.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Main app with bottom navigation
        composable(NavRoutes.Main.route) {
            MainScreen(
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(NavRoutes.Login.route) {
                        popUpTo(NavRoutes.Main.route) { inclusive = true }
                    }
                }
            )
        }
    }
}
