package week11.st991708434.finalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import week11.st991708434.finalproject.repo.AuthRepository
import week11.st991708434.finalproject.repo.UserRepository
import week11.st991708434.finalproject.util.ValidationUtils

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isLoading: Boolean = false,
    val authError: String? = null,
    val isAuthenticated: Boolean = false,
    val needsOnboarding: Boolean = false
)

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        if (authRepository.isLoggedIn) {
            viewModelScope.launch {
                val hasOnboarded = userRepository.hasCompletedOnboarding()
                _uiState.value = _uiState.value.copy(
                    isAuthenticated = true,
                    needsOnboarding = !hasOnboarded
                )
            }
        }
    }

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(
            email = email,
            emailError = null,
            authError = null
        )
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(
            password = password,
            passwordError = null,
            authError = null
        )
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.value = _uiState.value.copy(
            confirmPassword = confirmPassword,
            confirmPasswordError = null,
            authError = null
        )
    }

    fun login() {
        val state = _uiState.value

        val emailError = ValidationUtils.getEmailError(state.email)
        val passwordError = ValidationUtils.getPasswordError(state.password)

        if (emailError != null || passwordError != null) {
            _uiState.value = state.copy(
                emailError = emailError,
                passwordError = passwordError
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, authError = null)

            val result = authRepository.login(state.email, state.password)

            result.fold(
                onSuccess = {
                    val hasOnboarded = userRepository.hasCompletedOnboarding()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        needsOnboarding = !hasOnboarded
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        authError = mapFirebaseError(exception)
                    )
                }
            )
        }
    }

    fun signUp() {
        val state = _uiState.value

        val emailError = ValidationUtils.getEmailError(state.email)
        val passwordError = ValidationUtils.getPasswordError(state.password)
        val confirmPasswordError = ValidationUtils.getConfirmPasswordError(state.password, state.confirmPassword)

        if (emailError != null || passwordError != null || confirmPasswordError != null) {
            _uiState.value = state.copy(
                emailError = emailError,
                passwordError = passwordError,
                confirmPasswordError = confirmPasswordError
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, authError = null)

            val result = authRepository.signUp(state.email, state.password)

            result.fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        needsOnboarding = true
                    )
                },
                onFailure = { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        authError = mapFirebaseError(exception)
                    )
                }
            )
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(authError = null)
    }

    fun resetForSignUp() {
        _uiState.value = _uiState.value.copy(
            password = "",
            confirmPassword = "",
            emailError = null,
            passwordError = null,
            confirmPasswordError = null,
            authError = null
        )
    }

    fun resetForLogin() {
        _uiState.value = _uiState.value.copy(
            password = "",
            confirmPassword = "",
            emailError = null,
            passwordError = null,
            confirmPasswordError = null,
            authError = null
        )
    }

    private fun mapFirebaseError(exception: Throwable): String {
        val message = exception.message ?: "An unknown error occurred"
        return when {
            message.contains("no user record", ignoreCase = true) -> "No account found with this email"
            message.contains("password is invalid", ignoreCase = true) -> "Incorrect password"
            message.contains("email address is badly formatted", ignoreCase = true) -> "Invalid email format"
            message.contains("email address is already in use", ignoreCase = true) -> "An account already exists with this email"
            message.contains("network error", ignoreCase = true) -> "Network error. Please check your connection"
            message.contains("too many requests", ignoreCase = true) -> "Too many attempts. Please try again later"
            else -> message
        }
    }
}
