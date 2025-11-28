package week11.st991708434.finalproject.repo

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import week11.st991708434.finalproject.model.*

class UserRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val usersCollection = "users"

    suspend fun saveUserPreferences(preferences: UserPreferences): Result<Unit> {
        val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))

        return try {
            val preferencesMap = mapOf(
                "dietaryPreferences" to preferences.dietaryPreferences.map { it.name },
                "allergies" to preferences.allergies.map { it.name },
                "medicalConditions" to preferences.medicalConditions.map { it.name },
                "healthGoals" to preferences.healthGoals.map { it.name },
                "favoriteCuisines" to preferences.favoriteCuisines.map { it.name },
                "cookingTimePreference" to preferences.cookingTimePreference.name,
                "skillLevel" to preferences.skillLevel.name,
                "servingSizePreference" to preferences.servingSizePreference.name,
                "excludedIngredients" to preferences.excludedIngredients
            )

            db.collection(usersCollection)
                .document(user.uid)
                .set(
                    mapOf(
                        "email" to user.email,
                        "displayName" to (user.displayName ?: ""),
                        "preferences" to preferencesMap,
                        "hasCompletedOnboarding" to true
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserPreferences(): Result<UserPreferences?> {
        val user = auth.currentUser ?: return Result.failure(Exception("User not logged in"))

        return try {
            val document = db.collection(usersCollection)
                .document(user.uid)
                .get()
                .await()

            if (!document.exists()) {
                return Result.success(null)
            }

            @Suppress("UNCHECKED_CAST")
            val prefsMap = document.get("preferences") as? Map<String, Any> ?: return Result.success(null)

            val preferences = UserPreferences(
                dietaryPreferences = (prefsMap["dietaryPreferences"] as? List<String>)
                    ?.mapNotNull { runCatching { DietaryType.valueOf(it) }.getOrNull() }
                    ?: emptyList(),
                allergies = (prefsMap["allergies"] as? List<String>)
                    ?.mapNotNull { runCatching { Allergen.valueOf(it) }.getOrNull() }
                    ?: emptyList(),
                medicalConditions = (prefsMap["medicalConditions"] as? List<String>)
                    ?.mapNotNull { runCatching { MedicalCondition.valueOf(it) }.getOrNull() }
                    ?: emptyList(),
                healthGoals = (prefsMap["healthGoals"] as? List<String>)
                    ?.mapNotNull { runCatching { HealthGoal.valueOf(it) }.getOrNull() }
                    ?: emptyList(),
                favoriteCuisines = (prefsMap["favoriteCuisines"] as? List<String>)
                    ?.mapNotNull { runCatching { CuisineType.valueOf(it) }.getOrNull() }
                    ?: emptyList(),
                cookingTimePreference = (prefsMap["cookingTimePreference"] as? String)
                    ?.let { runCatching { CookingTime.valueOf(it) }.getOrNull() }
                    ?: CookingTime.THIRTY_TO_SIXTY,
                skillLevel = (prefsMap["skillLevel"] as? String)
                    ?.let { runCatching { SkillLevel.valueOf(it) }.getOrNull() }
                    ?: SkillLevel.INTERMEDIATE,
                servingSizePreference = (prefsMap["servingSizePreference"] as? String)
                    ?.let { runCatching { ServingSize.valueOf(it) }.getOrNull() }
                    ?: ServingSize.TWO_PEOPLE,
                excludedIngredients = (prefsMap["excludedIngredients"] as? List<String>) ?: emptyList()
            )

            Result.success(preferences)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun hasCompletedOnboarding(): Boolean {
        val user = auth.currentUser ?: return false

        return try {
            val document = db.collection(usersCollection)
                .document(user.uid)
                .get()
                .await()

            document.getBoolean("hasCompletedOnboarding") ?: false
        } catch (e: Exception) {
            false
        }
    }

    fun observeUserPreferences(): Flow<UserPreferences?> = callbackFlow {
        val user = auth.currentUser
        if (user == null) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val listener = db.collection(usersCollection)
            .document(user.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }

                if (snapshot == null || !snapshot.exists()) {
                    trySend(null)
                    return@addSnapshotListener
                }

                @Suppress("UNCHECKED_CAST")
                val prefsMap = snapshot.get("preferences") as? Map<String, Any>
                if (prefsMap == null) {
                    trySend(null)
                    return@addSnapshotListener
                }

                val preferences = UserPreferences(
                    dietaryPreferences = (prefsMap["dietaryPreferences"] as? List<String>)
                        ?.mapNotNull { runCatching { DietaryType.valueOf(it) }.getOrNull() }
                        ?: emptyList(),
                    allergies = (prefsMap["allergies"] as? List<String>)
                        ?.mapNotNull { runCatching { Allergen.valueOf(it) }.getOrNull() }
                        ?: emptyList(),
                    medicalConditions = (prefsMap["medicalConditions"] as? List<String>)
                        ?.mapNotNull { runCatching { MedicalCondition.valueOf(it) }.getOrNull() }
                        ?: emptyList(),
                    healthGoals = (prefsMap["healthGoals"] as? List<String>)
                        ?.mapNotNull { runCatching { HealthGoal.valueOf(it) }.getOrNull() }
                        ?: emptyList(),
                    favoriteCuisines = (prefsMap["favoriteCuisines"] as? List<String>)
                        ?.mapNotNull { runCatching { CuisineType.valueOf(it) }.getOrNull() }
                        ?: emptyList(),
                    cookingTimePreference = (prefsMap["cookingTimePreference"] as? String)
                        ?.let { runCatching { CookingTime.valueOf(it) }.getOrNull() }
                        ?: CookingTime.THIRTY_TO_SIXTY,
                    skillLevel = (prefsMap["skillLevel"] as? String)
                        ?.let { runCatching { SkillLevel.valueOf(it) }.getOrNull() }
                        ?: SkillLevel.INTERMEDIATE,
                    servingSizePreference = (prefsMap["servingSizePreference"] as? String)
                        ?.let { runCatching { ServingSize.valueOf(it) }.getOrNull() }
                        ?: ServingSize.TWO_PEOPLE,
                    excludedIngredients = (prefsMap["excludedIngredients"] as? List<String>) ?: emptyList()
                )

                trySend(preferences)
            }

        awaitClose { listener.remove() }
    }
}
