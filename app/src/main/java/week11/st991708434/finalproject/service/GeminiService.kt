package week11.st991708434.finalproject.service

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import week11.st991708434.finalproject.model.*

class GeminiService {

    private val TAG = "GeminiService"

    private val gson = Gson()

    /**
     * Generate 5 personalized recipes based on user preferences
     * @param preferences User's dietary and meal preferences
     * @param count Number of recipes to generate (default: 5)
     * @return Result with list of generated recipes or error
     */
    suspend fun generateRecipes(
        preferences: UserPreferences,
        count: Int = 5
    ): Result<List<Recipe>> {
        return try {
            val prompt = buildRecipePrompt(preferences, count)
            Log.d(TAG, "Sending prompt to Gemini: ${prompt.take(200)}...")

            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash")

            val response = model.generateContent(prompt)
            val jsonText = response.text ?: throw Exception("Empty response from Gemini")

            Log.d(TAG, "Received JSON: ${jsonText.take(500)}...")

            parseRecipeResponse(jsonText)

        } catch (e: JsonSyntaxException) {
            Log.e(TAG, "JSON parsing error", e)
            Result.failure(Exception("Failed to parse AI response. Please try again."))
        } catch (e: Exception) {
            Log.e(TAG, "Recipe generation failed", e)
            Result.failure(e)
        }
    }

    /**
     * Build a comprehensive prompt for recipe generation
     * Uses chain-of-thought prompting for better structured output
     */
    private fun buildRecipePrompt(preferences: UserPreferences, count: Int): String {
        return buildString {
            appendLine("You are a professional nutritionist and chef. Generate $count unique, healthy recipes tailored to the user's preferences.")
            appendLine()

            // User Context
            appendLine("USER PROFILE:")

            // Dietary restrictions (critical for safety)
            if (preferences.dietaryPreferences.isNotEmpty()) {
                appendLine("- Dietary Type: ${preferences.dietaryPreferences.joinToString { it.displayName }}")
            }

            if (preferences.allergies.isNotEmpty()) {
                appendLine("- CRITICAL ALLERGIES (MUST AVOID): ${preferences.allergies.joinToString { it.displayName }}")
            }

            if (preferences.medicalConditions.isNotEmpty() &&
                !preferences.medicalConditions.contains(MedicalCondition.NONE)) {
                appendLine("- Medical Conditions: ${preferences.medicalConditions.joinToString { it.displayName }}")
            }

            if (preferences.healthGoals.isNotEmpty()) {
                appendLine("- Health Goals: ${preferences.healthGoals.joinToString { it.displayName }}")
            }

            if (preferences.favoriteCuisines.isNotEmpty()) {
                appendLine("- Preferred Cuisines: ${preferences.favoriteCuisines.joinToString { it.displayName }}")
            }

            appendLine("- Cooking Time Preference: ${preferences.cookingTimePreference.displayName}")
            appendLine("- Skill Level: ${preferences.skillLevel.displayName}")
            appendLine("- Serving Size: ${preferences.servingSizePreference.displayName}")

            if (preferences.excludedIngredients.isNotEmpty()) {
                appendLine("- Excluded Ingredients: ${preferences.excludedIngredients.joinToString()}")
            }

            appendLine()
            appendLine("REQUIREMENTS:")
            appendLine("1. Generate $count diverse recipes that strictly adhere to ALL dietary restrictions and allergies")
            appendLine("2. Each recipe must include accurate nutritional calculations")
            appendLine("3. Instructions must be clear and match the user's skill level")
            appendLine("4. Cooking times must align with user preference: ${preferences.cookingTimePreference.displayName}")
            appendLine("5. Serving sizes must match: ${preferences.servingSizePreference.displayName}")
            appendLine("6. Provide variety in ingredients, cuisines, and cooking methods")
            appendLine()

            // JSON Schema Definition
            appendLine("OUTPUT FORMAT:")
            appendLine("Return ONLY valid JSON matching this exact schema (no markdown, no code blocks):")
            appendLine("""
            {
              "recipes": [
                {
                  "title": "Recipe Name",
                  "description": "Brief 1-2 sentence description highlighting key flavors and benefits",
                  "ingredients": [
                    {
                      "name": "ingredient name",
                      "quantity": "numeric value",
                      "unit": "grams/cups/tbsp/etc"
                    }
                  ],
                  "instructions": [
                    "Step 1 instruction",
                    "Step 2 instruction"
                  ],
                  "nutritionalInfo": {
                    "calories": 0.0,
                    "proteinGrams": 0.0,
                    "carbsGrams": 0.0,
                    "fatGrams": 0.0,
                    "sugarGrams": 0.0,
                    "fiberGrams": 0.0
                  },
                  "prepTimeMinutes": 0,
                  "cookTimeMinutes": 0,
                  "servings": ${getServingCount(preferences.servingSizePreference)},
                  "difficulty": "Easy/Medium/Hard",
                  "tags": ["tag1", "tag2"]
                }
              ]
            }
            """.trimIndent())

            appendLine()
            appendLine("Generate the recipes now:")
        }
    }

    /**
     * Parse Gemini's JSON response into Recipe objects
     * Includes fallback for malformed JSON
     */
    private fun parseRecipeResponse(jsonText: String): Result<List<Recipe>> {
        return try {
            // Clean potential markdown code blocks
            val cleanedJson = jsonText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val geminiResponse = gson.fromJson(cleanedJson, GeminiRecipeResponse::class.java)

            if (geminiResponse.recipes.isEmpty()) {
                return Result.failure(Exception("No recipes generated"))
            }

            // Convert DTOs to domain models with generated IDs
            val recipes = geminiResponse.recipes.mapIndexed { index, geminiRecipe ->
                geminiRecipe.toRecipe(id = "recipe_${System.currentTimeMillis()}_$index")
            }

            Result.success(recipes)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse recipe JSON", e)
            Result.failure(Exception("Invalid recipe format received"))
        }
    }

    /**
     * Generate a single recipe based on conversational chat history
     * @param conversationHistory Full list of chat messages for context
     * @param preferences User's dietary and meal preferences
     * @return Result with single generated recipe or error
     */
    suspend fun generateRecipeFromChat(
        conversationHistory: List<ChatMessage>,
        preferences: UserPreferences
    ): Result<Recipe> {
        return try {
            val prompt = buildChatPrompt(conversationHistory, preferences)
            Log.d(TAG, "Sending chat prompt to Gemini: ${prompt.take(200)}...")

            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash")

            val response = model.generateContent(prompt)
            val jsonText = response.text ?: throw Exception("Empty response from Gemini")

            Log.d(TAG, "Received JSON from chat: ${jsonText.take(500)}...")

            parseSingleRecipeResponse(jsonText)

        } catch (e: JsonSyntaxException) {
            Log.e(TAG, "JSON parsing error in chat", e)
            Result.failure(Exception("Failed to parse AI response. Please try again."))
        } catch (e: Exception) {
            Log.e(TAG, "Chat recipe generation failed", e)
            Result.failure(e)
        }
    }

    /**
     * Build a conversational prompt with full chat history
     */
    private fun buildChatPrompt(conversationHistory: List<ChatMessage>, preferences: UserPreferences): String {
        return buildString {
            appendLine("You are a helpful recipe assistant having a conversation with a user.")
            appendLine()

            // Conversation history
            appendLine("CONVERSATION HISTORY:")
            conversationHistory.forEach { message ->
                when (message.role) {
                    ChatRole.USER -> appendLine("User: ${message.content}")
                    ChatRole.MODEL -> {
                        if (message.recipeTitle != null) {
                            appendLine("Assistant: Here's a recipe for ${message.recipeTitle}")
                        } else {
                            appendLine("Assistant: ${message.content}")
                        }
                    }
                    ChatRole.SYSTEM -> appendLine("System: ${message.content}")
                }
            }

            appendLine()

            // User preferences for context
            appendLine("USER PREFERENCES:")
            if (preferences.dietaryPreferences.isNotEmpty()) {
                appendLine("- Dietary Type: ${preferences.dietaryPreferences.joinToString { it.displayName }}")
            }

            if (preferences.allergies.isNotEmpty()) {
                appendLine("- CRITICAL ALLERGIES (MUST AVOID): ${preferences.allergies.joinToString { it.displayName }}")
            }

            if (preferences.medicalConditions.isNotEmpty() &&
                !preferences.medicalConditions.contains(MedicalCondition.NONE)) {
                appendLine("- Medical Conditions: ${preferences.medicalConditions.joinToString { it.displayName }}")
            }

            if (preferences.healthGoals.isNotEmpty()) {
                appendLine("- Health Goals: ${preferences.healthGoals.joinToString { it.displayName }}")
            }

            if (preferences.favoriteCuisines.isNotEmpty()) {
                appendLine("- Preferred Cuisines: ${preferences.favoriteCuisines.joinToString { it.displayName }}")
            }

            appendLine("- Cooking Time Preference: ${preferences.cookingTimePreference.displayName}")
            appendLine("- Skill Level: ${preferences.skillLevel.displayName}")
            appendLine("- Serving Size: ${preferences.servingSizePreference.displayName}")

            if (preferences.excludedIngredients.isNotEmpty()) {
                appendLine("- Excluded Ingredients: ${preferences.excludedIngredients.joinToString()}")
            }

            appendLine()
            appendLine("Based on the conversation and user preferences, generate ONE recipe that addresses their latest request.")
            appendLine()

            // JSON Schema
            appendLine("OUTPUT FORMAT:")
            appendLine("Return ONLY valid JSON (no markdown, no code blocks) with a single recipe:")
            appendLine("""
            {
              "title": "Recipe Name",
              "description": "Brief description",
              "ingredients": [
                {
                  "name": "ingredient name",
                  "quantity": "numeric value",
                  "unit": "grams/cups/tbsp/etc"
                }
              ],
              "instructions": [
                "Step 1 instruction",
                "Step 2 instruction"
              ],
              "nutritionalInfo": {
                "calories": 0.0,
                "proteinGrams": 0.0,
                "carbsGrams": 0.0,
                "fatGrams": 0.0,
                "sugarGrams": 0.0,
                "fiberGrams": 0.0
              },
              "prepTimeMinutes": 0,
              "cookTimeMinutes": 0,
              "servings": ${getServingCount(preferences.servingSizePreference)},
              "difficulty": "Easy/Medium/Hard",
              "tags": ["tag1", "tag2"]
            }
            """.trimIndent())

            appendLine()
            appendLine("Generate the recipe now:")
        }
    }

    /**
     * Parse Gemini's JSON response into a single Recipe object
     */
    private fun parseSingleRecipeResponse(jsonText: String): Result<Recipe> {
        return try {
            // Clean potential markdown code blocks
            val cleanedJson = jsonText
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val geminiRecipe = gson.fromJson(cleanedJson, GeminiRecipe::class.java)

            if (geminiRecipe.title.isEmpty()) {
                return Result.failure(Exception("No recipe generated"))
            }

            // Convert DTO to domain model with generated ID
            val recipe = geminiRecipe.toRecipe(id = "recipe_chat_${System.currentTimeMillis()}")

            Result.success(recipe)

        } catch (e: Exception) {
            Log.e(TAG, "Failed to parse single recipe JSON", e)
            Result.failure(Exception("Invalid recipe format received"))
        }
    }

    /**
     * Convert serving size enum to numeric count
     */
    private fun getServingCount(servingSize: ServingSize): Int {
        return when (servingSize) {
            ServingSize.ONE -> 1
            ServingSize.TWO_PEOPLE -> 2
            ServingSize.THREE_TO_FOUR -> 3
            ServingSize.FIVE_PLUS -> 5
        }
    }

}
