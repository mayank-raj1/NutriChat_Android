package week11.st991708434.finalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import week11.st991708434.finalproject.model.*
import week11.st991708434.finalproject.repo.UserRepository

data class OnboardingUiState(
    val currentStep: Int = 1,
    val totalSteps: Int = 5,
    val dietaryPreferences: Set<DietaryType> = emptySet(),
    val allergies: Set<Allergen> = emptySet(),
    val medicalConditions: Set<MedicalCondition> = emptySet(),
    val healthGoals: Set<HealthGoal> = emptySet(),
    val favoriteCuisines: Set<CuisineType> = emptySet(),
    val cookingTime: CookingTime = CookingTime.THIRTY_TO_SIXTY,
    val skillLevel: SkillLevel = SkillLevel.INTERMEDIATE,
    val servingSize: ServingSize = ServingSize.TWO_PEOPLE,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

class OnboardingViewModel : ViewModel() {

    private val userRepository = UserRepository()

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    val progress: Float
        get() = _uiState.value.currentStep.toFloat() / _uiState.value.totalSteps

    fun nextStep() {
        val current = _uiState.value.currentStep
        if (current < _uiState.value.totalSteps) {
            _uiState.value = _uiState.value.copy(currentStep = current + 1)
        }
    }

    fun previousStep() {
        val current = _uiState.value.currentStep
        if (current > 1) {
            _uiState.value = _uiState.value.copy(currentStep = current - 1)
        }
    }

    fun goToStep(step: Int) {
        if (step in 1.._uiState.value.totalSteps) {
            _uiState.value = _uiState.value.copy(currentStep = step)
        }
    }

    // Step 1: Dietary Preferences
    fun toggleDietaryPreference(preference: DietaryType) {
        val current = _uiState.value.dietaryPreferences
        val updated = if (preference in current) {
            current - preference
        } else {
            current + preference
        }
        _uiState.value = _uiState.value.copy(dietaryPreferences = updated)
    }

    // Step 2: Allergies
    fun toggleAllergen(allergen: Allergen) {
        val current = _uiState.value.allergies
        val updated = if (allergen in current) {
            current - allergen
        } else {
            current + allergen
        }
        _uiState.value = _uiState.value.copy(allergies = updated)
    }

    // Step 3: Medical Conditions
    fun toggleMedicalCondition(condition: MedicalCondition) {
        val current = _uiState.value.medicalConditions
        val updated = if (condition == MedicalCondition.NONE) {
            setOf(MedicalCondition.NONE)
        } else {
            val withoutNone = current - MedicalCondition.NONE
            if (condition in withoutNone) {
                withoutNone - condition
            } else {
                withoutNone + condition
            }
        }
        _uiState.value = _uiState.value.copy(medicalConditions = updated)
    }

    // Step 4: Health Goals
    fun selectHealthGoal(goal: HealthGoal) {
        _uiState.value = _uiState.value.copy(healthGoals = setOf(goal))
    }

    // Step 5: Meal Preferences
    fun toggleCuisine(cuisine: CuisineType) {
        val current = _uiState.value.favoriteCuisines
        val updated = if (cuisine in current) {
            current - cuisine
        } else {
            current + cuisine
        }
        _uiState.value = _uiState.value.copy(favoriteCuisines = updated)
    }

    fun selectCookingTime(time: CookingTime) {
        _uiState.value = _uiState.value.copy(cookingTime = time)
    }

    fun selectSkillLevel(level: SkillLevel) {
        _uiState.value = _uiState.value.copy(skillLevel = level)
    }

    fun selectServingSize(size: ServingSize) {
        _uiState.value = _uiState.value.copy(servingSize = size)
    }

    fun savePreferences() {
        val state = _uiState.value

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val preferences = UserPreferences(
                dietaryPreferences = state.dietaryPreferences.toList(),
                allergies = state.allergies.toList(),
                medicalConditions = state.medicalConditions.toList(),
                healthGoals = state.healthGoals.toList(),
                favoriteCuisines = state.favoriteCuisines.toList(),
                cookingTimePreference = state.cookingTime,
                skillLevel = state.skillLevel,
                servingSizePreference = state.servingSize
            )

            val result = userRepository.saveUserPreferences(preferences)

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSaved = true
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message ?: "Failed to save preferences"
                    )
                }
            )
        }
    }

    fun skipOnboarding() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val defaultPreferences = UserPreferences()
            val result = userRepository.saveUserPreferences(defaultPreferences)

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSaved = true
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isSaved = true
                    )
                }
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Initialize with existing preferences for edit mode
     * Resets isSaved to false so user can save changes
     */
    fun initializeWithPreferences(preferences: UserPreferences) {
        _uiState.value = OnboardingUiState(
            currentStep = 1,
            dietaryPreferences = preferences.dietaryPreferences.toSet(),
            allergies = preferences.allergies.toSet(),
            medicalConditions = preferences.medicalConditions.toSet(),
            healthGoals = preferences.healthGoals.toSet(),
            favoriteCuisines = preferences.favoriteCuisines.toSet(),
            cookingTime = preferences.cookingTimePreference,
            skillLevel = preferences.skillLevel,
            servingSize = preferences.servingSizePreference,
            isLoading = false,
            isSaved = false,
            error = null
        )
    }

    /**
     * Reset the view model state (for fresh onboarding)
     */
    fun reset() {
        _uiState.value = OnboardingUiState()
    }
}
