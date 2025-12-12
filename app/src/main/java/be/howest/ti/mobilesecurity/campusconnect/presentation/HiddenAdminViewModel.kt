package be.howest.ti.mobilesecurity.campusconnect.presentation

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * ViewModel for Hidden Admin screen
 * This screen is intentionally hidden and demonstrates security through obscurity
 *
 * SECURITY VULNERABILITY: Hardcoded admin password (IDOR vulnerability example)
 * In a real app, never hardcode credentials!
 */
@HiltViewModel
class HiddenAdminViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow<AdminUiState>(AdminUiState.Locked)
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    // VULNERABILITY: Hardcoded admin password - easily found via reverse engineering
    private val ADMIN_PASSWORD = "admin123"

    // VULNERABILITY: Hardcoded secret key - demonstrates IDOR and improper access control
    private val SECRET_API_KEY = "sk_live_campusconnect_2025_secret_admin_key"

    /**
     * Attempt to unlock admin panel with password
     */
    fun unlock(password: String) {
        if (password == ADMIN_PASSWORD) {
            _uiState.value = AdminUiState.Unlocked(
                secretKey = SECRET_API_KEY,
                adminData = "Admin access granted. This screen demonstrates security vulnerabilities."
            )
        } else {
            _uiState.value = AdminUiState.Error("Invalid admin password")
        }
    }

    /**
     * Lock the admin panel
     */
    fun lock() {
        _uiState.value = AdminUiState.Locked
    }
}

/**
 * UI state for admin screen
 */
sealed class AdminUiState {
    object Locked : AdminUiState()
    data class Unlocked(val secretKey: String, val adminData: String) : AdminUiState()
    data class Error(val message: String) : AdminUiState()
}

