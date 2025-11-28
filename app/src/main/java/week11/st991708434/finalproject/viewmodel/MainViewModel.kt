package week11.st991708434.finalproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import week11.st991708434.finalproject.model.UserPreferences
import week11.st991708434.finalproject.repo.AuthRepository
import week11.st991708434.finalproject.repo.UserRepository

data class MainUiState(
    val userEmail: String = "",
    val userName: String = "",
    val userPreferences: UserPreferences? = null,
    val isLoading: Boolean = false,
    val isLoggedOut: Boolean = false
)

class MainViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val userRepository = UserRepository()

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        loadUserData()
    }

    private fun loadUserData() {
        val email = authRepository.getCurrentUserEmail() ?: ""
        _uiState.value = _uiState.value.copy(
            userEmail = email,
            userName = email.substringBefore("@"),
            isLoading = true
        )

        viewModelScope.launch {
            val result = userRepository.getUserPreferences()
            result.fold(
                onSuccess = { preferences ->
                    _uiState.value = _uiState.value.copy(
                        userPreferences = preferences,
                        isLoading = false
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
            )
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = _uiState.value.copy(isLoggedOut = true)
    }

    fun refreshUserData() {
        loadUserData()
    }
}
