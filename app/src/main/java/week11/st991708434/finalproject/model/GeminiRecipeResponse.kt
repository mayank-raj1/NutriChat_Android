package week11.st991708434.finalproject.model

import com.google.gson.annotations.SerializedName

// Response wrapper for Gemini's batch recipe generation
data class GeminiRecipeResponse(
    @SerializedName("recipes")
    val recipes: List<GeminiRecipe> = emptyList()
)

// Gemini-specific Recipe DTO
data class GeminiRecipe(
    @SerializedName("title")
    val title: String = "",

    @SerializedName("description")
    val description: String = "",

    @SerializedName("ingredients")
    val ingredients: List<GeminiIngredient> = emptyList(),

    @SerializedName("instructions")
    val instructions: List<String> = emptyList(),

    @SerializedName("nutritionalInfo")
    val nutritionalInfo: GeminiNutrition = GeminiNutrition(),

    @SerializedName("prepTimeMinutes")
    val prepTimeMinutes: Int = 0,

    @SerializedName("cookTimeMinutes")
    val cookTimeMinutes: Int = 0,

    @SerializedName("servings")
    val servings: Int = 2,

    @SerializedName("difficulty")
    val difficulty: String = "Medium",

    @SerializedName("tags")
    val tags: List<String> = emptyList()
)

data class GeminiIngredient(
    @SerializedName("name")
    val name: String = "",

    @SerializedName("quantity")
    val quantity: String = "",

    @SerializedName("unit")
    val unit: String = ""
)

data class GeminiNutrition(
    @SerializedName("calories")
    val calories: Double = 0.0,

    @SerializedName("proteinGrams")
    val proteinGrams: Double = 0.0,

    @SerializedName("carbsGrams")
    val carbsGrams: Double = 0.0,

    @SerializedName("fatGrams")
    val fatGrams: Double = 0.0,

    @SerializedName("sugarGrams")
    val sugarGrams: Double = 0.0,

    @SerializedName("fiberGrams")
    val fiberGrams: Double = 0.0
)

// Extension functions to convert Gemini DTOs to domain models
fun GeminiRecipe.toRecipe(id: String = ""): Recipe {
    return Recipe(
        id = id,
        title = this.title,
        description = this.description,
        imageUrl = null, // Gemini doesn't generate images
        ingredients = this.ingredients.map { it.toIngredient() },
        instructions = this.instructions,
        nutritionalInfo = this.nutritionalInfo.toNutrition(),
        prepTimeMinutes = this.prepTimeMinutes,
        cookTimeMinutes = this.cookTimeMinutes,
        servings = this.servings,
        difficulty = this.difficulty,
        tags = this.tags,
        source = "AI Generated",
        isFavorite = false
    )
}

fun GeminiIngredient.toIngredient(): Ingredient {
    return Ingredient(
        name = this.name,
        quantity = this.quantity,
        unit = this.unit
    )
}

fun GeminiNutrition.toNutrition(): Nutrition {
    return Nutrition(
        calories = this.calories,
        proteinGrams = this.proteinGrams,
        carbsGrams = this.carbsGrams,
        fatGrams = this.fatGrams,
        sugarGrams = this.sugarGrams,
        fiberGrams = this.fiberGrams
    )
}
