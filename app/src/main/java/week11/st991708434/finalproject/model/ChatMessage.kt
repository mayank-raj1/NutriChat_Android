package week11.st991708434.finalproject.model

data class ChatMessage(
    val id: String = "",
    val content: String = "",
    val role: ChatRole = ChatRole.USER,
    val recipeTitle: String? = null,  // For AI messages, show which recipe was generated
    val attachedRecipeId: String? = null,  // Reference to generated recipe for displaying card
    val timestamp: Long = System.currentTimeMillis()
)

enum class ChatRole {
    USER,
    MODEL,
    SYSTEM
}
