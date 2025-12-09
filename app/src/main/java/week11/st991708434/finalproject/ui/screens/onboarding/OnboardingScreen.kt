package week11.st991708434.finalproject.ui.screens.onboarding

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import week11.st991708434.finalproject.viewmodel.OnboardingViewModel

@Composable
fun OnboardingScreen(
    onComplete: () -> Unit,
    viewModel: OnboardingViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onComplete()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Progress bar
        LinearProgressIndicator(
            progress = { viewModel.progress },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary
        )

        // Step indicator and skip button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Step ${uiState.currentStep} of ${uiState.totalSteps}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { viewModel.skipOnboarding() }) {
                Text("Skip")
            }
        }

        // Step content
        when (uiState.currentStep) {
            1 -> DietaryPreferencesStep(
                selectedPreferences = uiState.dietaryPreferences,
                onTogglePreference = { viewModel.toggleDietaryPreference(it) },
                modifier = Modifier.weight(1f)
            )
            2 -> AllergiesStep(
                selectedAllergies = uiState.allergies,
                onToggleAllergen = { viewModel.toggleAllergen(it) },
                modifier = Modifier.weight(1f)
            )
            3 -> MedicalConditionsStep(
                selectedConditions = uiState.medicalConditions,
                onToggleCondition = { viewModel.toggleMedicalCondition(it) },
                modifier = Modifier.weight(1f)
            )
            4 -> HealthGoalsStep(
                selectedGoals = uiState.healthGoals,
                onSelectGoal = { viewModel.selectHealthGoal(it) },
                modifier = Modifier.weight(1f)
            )
            5 -> MealPreferencesStep(
                selectedCuisines = uiState.favoriteCuisines,
                selectedCookingTime = uiState.cookingTime,
                selectedSkillLevel = uiState.skillLevel,
                selectedServingSize = uiState.servingSize,
                onToggleCuisine = { viewModel.toggleCuisine(it) },
                onSelectCookingTime = { viewModel.selectCookingTime(it) },
                onSelectSkillLevel = { viewModel.selectSkillLevel(it) },
                onSelectServingSize = { viewModel.selectServingSize(it) },
                modifier = Modifier.weight(1f)
            )
        }

        // Navigation buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            if (uiState.currentStep > 1) {
                OutlinedButton(
                    onClick = { viewModel.previousStep() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Back")
                }
                Spacer(modifier = Modifier.weight(0.1f))
            }

            Button(
                onClick = {
                    if (uiState.currentStep == uiState.totalSteps) {
                        viewModel.savePreferences()
                    } else {
                        viewModel.nextStep()
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = !uiState.isLoading
            ) {
                Text(
                    if (uiState.currentStep == uiState.totalSteps) "Complete" else "Next"
                )
            }
        }
    }
}
