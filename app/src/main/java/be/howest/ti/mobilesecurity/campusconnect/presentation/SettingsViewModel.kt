package be.howest.ti.mobilesecurity.campusconnect.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.howest.ti.mobilesecurity.campusconnect.core.security.InsecureCredentialStore
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.LoginResponse
import be.howest.ti.mobilesecurity.campusconnect.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Settings screen
 * Manages user settings and logout
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val insecureCredentialStore: InsecureCredentialStore
) : ViewModel() {

    private val _uiState = MutableStateFlow<SettingsUiState>(SettingsUiState.Loading)
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _developerOptionsEnabled = MutableStateFlow(false)
    val developerOptionsEnabled: StateFlow<Boolean> = _developerOptionsEnabled.asStateFlow()

    init {
        loadUserInfo()
    }

    /**
     * Load current user information
     */
    private fun loadUserInfo() {
        viewModelScope.launch {
            authRepository.getCurrentUser().collect { user ->
                _uiState.value = if (user != null) {
                    SettingsUiState.Success(
                        userId = user.userId,
                        userName = user.name
                    )
                } else {
                    SettingsUiState.Error("User not found")
                }
            }
        }
    }

    /**
     * Logout user and clear all data
     */
    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            try {
                authRepository.logout()
                insecureCredentialStore.clear()
                onLoggedOut()

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    /**
     * Toggle developer options
     */
    fun toggleDeveloperOptions() {
        _developerOptionsEnabled.value = !_developerOptionsEnabled.value
    }
}

/**
 * UI state for settings screen
 */
sealed class SettingsUiState {
    object Loading : SettingsUiState()
    data class Success(val userId: Int, val userName: String) : SettingsUiState()
    data class Error(val message: String) : SettingsUiState()
}
