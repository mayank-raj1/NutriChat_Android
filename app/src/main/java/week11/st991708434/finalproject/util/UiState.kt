package week11.st991708434.finalproject.util

sealed class UiState {
    object Loading : UiState()
    object AuthRequired : UiState()
    object Authenticated : UiState()
    object OnboardingRequired : UiState()
}
