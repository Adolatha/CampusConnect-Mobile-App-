package be.howest.ti.mobilesecurity.campusconnect.domain.repository

import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.LoginResponse
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for authentication operations
 * Implementations combine remote API and local database
 */
interface AuthRepository {
    /**
     * Login user with name and userId
     * @return LoginResponse with token
     */
    suspend fun login(name: String, userId: Int): Result<LoginResponse>

    /**
     * Get current logged in user from local database
     */
    fun getCurrentUser(): Flow<LoginResponse?>

    /**
     * Logout user by clearing local data
     */
    suspend fun logout()

    /**
     * Get stored auth token
     */
    suspend fun getToken(): String?
}

