package week11.st991708434.finalproject.repo

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import week11.st991708434.finalproject.model.*
import week11.st991708434.finalproject.service.GeminiService

class RecipeRepository {

    private val TAG = "RecipeRepository"
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val geminiService = GeminiService()

    private val usersCollection = "users"
    private val recipesSubcollection = "recipes"

    /**
     * Generate new recipes using Gemini AI and save to Firestore
     * @param preferences User preferences for personalization
     * @param count Number of recipes to generate (default: 5)
     * @return Result with generated recipes or error
     */
    suspend fun generateAndSaveRecipes(
        preferences: UserPreferences,
        count: Int = 5
    ): Result<List<Recipe>> {
        val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))

        return try {
            // Step 1: Generate recipes with Gemini
            val result = geminiService.generateRecipes(preferences, count)

            result.fold(
                onSuccess = { recipes ->
                    // Step 2: Save each recipe to Firestore subcollection
                    recipes.forEach { recipe ->
                        saveRecipeToFirestore(user.uid, recipe)
                    }
                    Result.success(recipes)
                },
                onFailure = { error ->
                    Result.failure(error)
                }
            )

        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate and save recipes", e)
            Result.failure(e)
        }
    }

    /**
     * Save a single recipe to Firestore (public for ChatViewModel)
     * Path: users/{userId}/recipes/{recipeId}
     */
    suspend fun saveRecipe(recipe: Recipe): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))

        return try {
            saveRecipeToFirestore(user.uid, recipe)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to save recipe", e)
            Result.failure(e)
        }
    }

    /**
     * Internal helper to save recipe to Firestore subcollection
     * Path: users/{userId}/recipes/{recipeId}
     */
    private suspend fun saveRecipeToFirestore(userId: String, recipe: Recipe) {
        try {
            val recipeData = hashMapOf(
                "title" to recipe.title,
                "description" to recipe.description,
                "imageUrl" to recipe.imageUrl,
                "ingredients" to recipe.ingredients.map { ingredient ->
                    hashMapOf(
                        "name" to ingredient.name,
                        "quantity" to ingredient.quantity,
                        "unit" to ingredient.unit
                    )
                },
                "instructions" to recipe.instructions,
                "nutritionalInfo" to hashMapOf(
                    "calories" to recipe.nutritionalInfo.calories,
                    "proteinGrams" to recipe.nutritionalInfo.proteinGrams,
                    "carbsGrams" to recipe.nutritionalInfo.carbsGrams,
                    "fatGrams" to recipe.nutritionalInfo.fatGrams,
                    "sugarGrams" to recipe.nutritionalInfo.sugarGrams,
                    "fiberGrams" to recipe.nutritionalInfo.fiberGrams
                ),
                "prepTimeMinutes" to recipe.prepTimeMinutes,
                "cookTimeMinutes" to recipe.cookTimeMinutes,
                "servings" to recipe.servings,
                "difficulty" to recipe.difficulty,
                "tags" to recipe.tags,
                "source" to recipe.source,
                "isFavorite" to recipe.isFavorite,
                "createdAt" to System.currentTimeMillis()
            )

            db.collection(usersCollection)
                .document(userId)
                .collection(recipesSubcollection)
                .document(recipe.id)
                .set(recipeData)
                .await()

            Log.d(TAG, "Recipe saved: ${recipe.title}")

        } catch (e: Exception) {
            Log.e(TAG, "Failed to save recipe: ${recipe.title}", e)
            throw e
        }
    }

    /**
     * Observe all recipes in real-time
     * Returns Flow that emits updates whenever recipes change
     */
    fun observeRecipes(): Flow<List<Recipe>> = callbackFlow {
        val user = auth.currentUser
        if (user == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }

        val listener = db.collection(usersCollection)
            .document(user.uid)
            .collection(recipesSubcollection)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "Error observing recipes", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val recipes = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        parseRecipeFromDocument(doc.data ?: return@mapNotNull null, doc.id)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing recipe: ${doc.id}", e)
                        null
                    }
                } ?: emptyList()

                trySend(recipes)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Get all recipes (one-time fetch)
     */
    suspend fun getRecipes(): Result<List<Recipe>> {
        val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))

        return try {
            val snapshot = db.collection(usersCollection)
                .document(user.uid)
                .collection(recipesSubcollection)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val recipes = snapshot.documents.mapNotNull { doc ->
                try {
                    parseRecipeFromDocument(doc.data ?: return@mapNotNull null, doc.id)
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing recipe: ${doc.id}", e)
                    null
                }
            }

            Result.success(recipes)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to fetch recipes", e)
            Result.failure(e)
        }
    }

    /**
     * Toggle favorite status of a recipe
     */
    suspend fun toggleFavorite(recipeId: String, isFavorite: Boolean): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))

        return try {
            db.collection(usersCollection)
                .document(user.uid)
                .collection(recipesSubcollection)
                .document(recipeId)
                .update("isFavorite", isFavorite)
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to toggle favorite", e)
            Result.failure(e)
        }
    }

    /**
     * Delete a recipe
     */
    suspend fun deleteRecipe(recipeId: String): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))

        return try {
            db.collection(usersCollection)
                .document(user.uid)
                .collection(recipesSubcollection)
                .document(recipeId)
                .delete()
                .await()

            Result.success(Unit)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete recipe", e)
            Result.failure(e)
        }
    }

    /**
     * Parse Firestore document into Recipe object
     */
    private fun parseRecipeFromDocument(data: Map<String, Any>, id: String): Recipe {
        @Suppress("UNCHECKED_CAST")
        val ingredientsList = (data["ingredients"] as? List<Map<String, Any>>)
            ?.map { ingredientMap ->
                Ingredient(
                    name = ingredientMap["name"] as? String ?: "",
                    quantity = ingredientMap["quantity"] as? String ?: "",
                    unit = ingredientMap["unit"] as? String ?: ""
                )
            } ?: emptyList()

        @Suppress("UNCHECKED_CAST")
        val nutritionMap = data["nutritionalInfo"] as? Map<String, Any>
        val nutrition = Nutrition(
            calories = (nutritionMap?.get("calories") as? Number)?.toDouble() ?: 0.0,
            proteinGrams = (nutritionMap?.get("proteinGrams") as? Number)?.toDouble() ?: 0.0,
            carbsGrams = (nutritionMap?.get("carbsGrams") as? Number)?.toDouble() ?: 0.0,
            fatGrams = (nutritionMap?.get("fatGrams") as? Number)?.toDouble() ?: 0.0,
            sugarGrams = (nutritionMap?.get("sugarGrams") as? Number)?.toDouble() ?: 0.0,
            fiberGrams = (nutritionMap?.get("fiberGrams") as? Number)?.toDouble() ?: 0.0
        )

        @Suppress("UNCHECKED_CAST")
        return Recipe(
            id = id,
            title = data["title"] as? String ?: "",
            description = data["description"] as? String ?: "",
            imageUrl = data["imageUrl"] as? String,
            ingredients = ingredientsList,
            instructions = (data["instructions"] as? List<String>) ?: emptyList(),
            nutritionalInfo = nutrition,
            prepTimeMinutes = (data["prepTimeMinutes"] as? Long)?.toInt() ?: 0,
            cookTimeMinutes = (data["cookTimeMinutes"] as? Long)?.toInt() ?: 0,
            servings = (data["servings"] as? Long)?.toInt() ?: 2,
            difficulty = data["difficulty"] as? String ?: "Medium",
            tags = (data["tags"] as? List<String>) ?: emptyList(),
            source = data["source"] as? String ?: "AI Generated",
            isFavorite = data["isFavorite"] as? Boolean ?: false
        )
    }
}
