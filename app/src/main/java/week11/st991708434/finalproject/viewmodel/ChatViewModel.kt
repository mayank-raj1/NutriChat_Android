package week11.st991708434.finalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import week11.st991708434.finalproject.model.ChatMessage
import week11.st991708434.finalproject.model.ChatRole
import week11.st991708434.finalproject.model.Recipe
import week11.st991708434.finalproject.model.UserPreferences
import week11.st991708434.finalproject.repo.RecipeRepository
import week11.st991708434.finalproject.service.GeminiService

data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),  // In-memory only, session-based
    val isGenerating: Boolean = false,
    val error: String? = null,
    val generatedRecipes: Map<String, Recipe> = emptyMap()  // Map message ID to recipe for displaying cards
)

class ChatViewModel : ViewModel() {

    private val geminiService = GeminiService()
    private val recipeRepository = RecipeRepository()

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    /**
     * Send a message and generate a recipe based on conversation history
     */
    fun sendMessage(messageText: String, preferences: UserPreferences?) {
        if (messageText.isBlank()) return

        if (preferences == null) {
            _uiState.value = _uiState.value.copy(
                error = "Please complete onboarding to generate recipes"
            )
            return
        }

        // Add user message to conversation
        val userMessage = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            content = messageText,
            role = ChatRole.USER
        )

        _uiState.value = _uiState.value.copy(
            messages = _uiState.value.messages + userMessage,
            isGenerating = true,
            error = null
        )

        // Generate recipe based on full conversation history
        viewModelScope.launch {
            val result = geminiService.generateRecipeFromChat(
                conversationHistory = _uiState.value.messages,
                preferences = preferences
            )

            result.fold(
                onSuccess = { recipe ->
                    // Save recipe to Firestore
                    recipeRepository.saveRecipe(recipe).fold(
                        onSuccess = {
                            // Add AI response to conversation with recipe title and ID
                            val aiMessageId = "msg_${System.currentTimeMillis()}"
                            val aiMessage = ChatMessage(
                                id = aiMessageId,
                                content = "Here's a recipe for you!",
                                role = ChatRole.MODEL,
                                recipeTitle = recipe.title,
                                attachedRecipeId = recipe.id
                            )

                            _uiState.value = _uiState.value.copy(
                                messages = _uiState.value.messages + aiMessage,
                                isGenerating = false,
                                generatedRecipes = _uiState.value.generatedRecipes + (aiMessageId to recipe)
                            )
                        },
                        onFailure = { saveError ->
                            _uiState.value = _uiState.value.copy(
                                isGenerating = false,
                                error = "Recipe generated but failed to save: ${saveError.message}"
                            )
                        }
                    )
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        error = error.message ?: "Failed to generate recipe. Please try again."
                    )
                }
            )
        }
    }

    /**
     * Clear the entire chat conversation
     */
    fun clearChat() {
        _uiState.value = ChatUiState()  // Reset to initial state (also clears generatedRecipes)
    }

    /**
     * Get a recipe by message ID (for displaying RecipeCard in chat)
     */
    fun getRecipeForMessage(messageId: String): Recipe? {
        return _uiState.value.generatedRecipes[messageId]
    }

    /**
     * Clear error message only
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
