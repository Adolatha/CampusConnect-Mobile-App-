package be.howest.ti.mobilesecurity.campusconnect.presentation

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.howest.ti.mobilesecurity.campusconnect.domain.repository.AuthRepository
import be.howest.ti.mobilesecurity.campusconnect.security.InsecureCredentialStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Login screen
 * Handles authentication with the CampusConnect API
 *
 * Uses AuthRepository interface (injected by Hilt as AuthRepositoryNetworkImpl)
 * to make real API calls to http://10.0.2.2:5000/api/v1/auth/login
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val app: Application
) : AndroidViewModel(app) {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(name = name, error = null)
    }

    fun onUserIdChanged(userId: String) {
        _uiState.value = _uiState.value.copy(userId = userId, error = null)
    }

    fun login() {
        val name = _uiState.value.name.trim()
        val userIdStr = _uiState.value.userId.trim()

        // Validation
        if (name.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Name is required")
            return
        }

        val userId = userIdStr.toIntOrNull()
        if (userId == null || userId <= 0) {
            _uiState.value = _uiState.value.copy(error = "Valid user ID is required")
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                android.util.Log.d("LoginViewModel", "Attempting login with name=$name, userId=$userId")
                val result = authRepository.login(name, userId)

                if (result.isSuccess) {
                    android.util.Log.d("LoginViewModel", "Login successful!")
                    saveLoggedInUser(name, userId)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        error = null
                    )
                } else {
                    val exception = result.exceptionOrNull()
                    val errorMsg = when (exception) {
                        is java.net.UnknownHostException -> "Cannot reach server. Make sure the API is running at http://10.0.2.2:5000"
                        is java.net.SocketTimeoutException -> "Connection timeout. Check if API is running."
                        is java.net.ConnectException -> "Connection refused. Is the API server running?"
                        else -> exception?.message ?: "Login failed"
                    }
                    android.util.Log.e("LoginViewModel", "Login failed: $errorMsg", exception)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = errorMsg
                    )
                }
            } catch (e: Exception) {
                val errorMsg = when (e) {
                    is java.net.UnknownHostException -> "Cannot reach server. Make sure the API is running at http://10.0.2.2:5000"
                    is java.net.SocketTimeoutException -> "Connection timeout. Check if API is running."
                    is java.net.ConnectException -> "Connection refused. Is the API server running?"
                    else -> e.message ?: "An error occurred"
                }
                android.util.Log.e("LoginViewModel", "Login error: $errorMsg", e)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = errorMsg
                )
            }
        }
    }
    private fun saveLoggedInUser(name: String, userId: Int) {
        val prefs = app.getSharedPreferences("auth", Context.MODE_PRIVATE)

        prefs.edit()
            .putString("auth_username", name)
            .putInt("auth_userId", userId)
            .apply()
        // ❌ Intentionally insecure credential storage
        val insecureStore = InsecureCredentialStore(app)
        insecureStore.saveCredentials(
            userId = userId.toString(),
            token = "session_token_$userId"
        )
        android.util.Log.d("INSECURE_PREFS", "saveLoggedInUser() EXECUTED")


        android.util.Log.d("LoginViewModel", "Saved logged in user: $name ($userId)")
    }

}

/**
 * UI state for Login screen
 */
data class LoginUiState(
    val name: String = "",
    val userId: String = "",
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val error: String? = null
)

