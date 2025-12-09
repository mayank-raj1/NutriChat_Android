package week11.st991708434.finalproject.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import week11.st991708434.finalproject.model.Recipe
import week11.st991708434.finalproject.model.UserPreferences
import week11.st991708434.finalproject.repo.AuthRepository
import week11.st991708434.finalproject.repo.RecipeRepository
import week11.st991708434.finalproject.repo.UserRepository

data class MainUiState(
    val userEmail: String = "",
    val userName: String = "",
    val userPreferences: UserPreferences? = null,
    val recipes: List<Recipe> = emptyList(),
    val favoriteRecipes: List<Recipe> = emptyList(),
    val isLoading: Boolean = false,
    val isGeneratingRecipes: Boolean = false,
    val recipeGenerationError: String? = null,
    val isLoggedOut: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()
    private val recipeRepository = RecipeRepository()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
        observeRecipes()
    }

    private fun loadUserData() {
        val email = authRepository.getCurrentUserEmail() ?: ""
        _uiState.value = _uiState.value.copy(
            userEmail = email,
            userName = email.substringBefore("@"),
            isLoading = true
        )

        viewModelScope.launch {
            val result = userRepository.getUserPreferences()
            result.fold(
                onSuccess = { preferences ->
                    _uiState.value = _uiState.value.copy(
                        userPreferences = preferences,
                        isLoading = false
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            )
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = _uiState.value.copy(isLoggedOut = true)
    }

    fun refreshUserData() {
        loadUserData()
    }

    // NEW: Observe recipes in real-time
    private fun observeRecipes() {
        viewModelScope.launch {
            recipeRepository.observeRecipes().collect { recipes ->
                _uiState.value = _uiState.value.copy(
                    recipes = recipes,
                    favoriteRecipes = recipes.filter { it.isFavorite }
                )
            }
        }
    }

    // Generate recipes with Gemini
    fun generateRecipes(count: Int = 5) {
        val preferences = _uiState.value.userPreferences
        if (preferences == null) {
            _uiState.value = _uiState.value.copy(
                recipeGenerationError = "Please complete onboarding to generate recipes"
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            isGeneratingRecipes = true,
            recipeGenerationError = null
        )

        viewModelScope.launch {
            val result = recipeRepository.generateAndSaveRecipes(preferences, count)
            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isGeneratingRecipes = false,
                        recipeGenerationError = null
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isGeneratingRecipes = false,
                        recipeGenerationError = error.message ?: "Failed to generate recipes"
                    )
                }
            )
        }
    }

    // NEW: Toggle favorite status
    fun toggleFavorite(recipeId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            recipeRepository.toggleFavorite(recipeId, isFavorite)
        }
    }

    // NEW: Delete recipe
    fun deleteRecipe(recipeId: String) {
        viewModelScope.launch {
            recipeRepository.deleteRecipe(recipeId)
        }
    }

    // NEW: Clear error message
    fun clearRecipeError() {
        _uiState.value = _uiState.value.copy(recipeGenerationError = null)
    }
}
