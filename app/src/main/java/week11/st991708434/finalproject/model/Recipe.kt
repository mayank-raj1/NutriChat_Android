package week11.st991708434.finalproject.model

data class Recipe(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val imageUrl: String? = null,
    val ingredients: List<Ingredient> = emptyList(),
    val instructions: List<String> = emptyList(),
    val nutritionalInfo: Nutrition = Nutrition(),
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val servings: Int = 2,
    val difficulty: String = "Medium",
    val tags: List<String> = emptyList(),
    val source: String = "AI Generated",
    val isFavorite: Boolean = false
)

data class Ingredient(
    val name: String = "",
    val quantity: String = "",
    val unit: String = ""
)

data class Nutrition(
    val calories: Int = 0,
    val proteinGrams: Int = 0,
    val carbsGrams: Int = 0,
    val fatGrams: Int = 0,
    val sugarGrams: Int = 0,
    val fiberGrams: Int = 0
)
