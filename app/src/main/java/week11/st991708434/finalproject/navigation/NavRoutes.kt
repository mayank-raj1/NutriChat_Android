package week11.st991708434.finalproject.navigation

sealed class NavRoutes(val route: String) {
    // Auth routes
    object Login : NavRoutes("login")
    object SignUp : NavRoutes("signup")

    // Onboarding
    object Onboarding : NavRoutes("onboarding")

    // Main app routes
    object Main : NavRoutes("main")
    object Home : NavRoutes("home")
    object Chat : NavRoutes("chat")
    object Favorites : NavRoutes("favorites")
    object Profile : NavRoutes("profile")
}
