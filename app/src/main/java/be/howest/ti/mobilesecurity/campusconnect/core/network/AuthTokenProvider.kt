package be.howest.ti.mobilesecurity.campusconnect.core.network

import android.content.Context
import android.content.SharedPreferences

/**
 * Manages JWT authentication token storage and retrieval.
 *
 * Responsibilities:
 * - Store JWT token received from login/register endpoints
 * - Provide token to OkHttp interceptor for authenticated requests
 * - Clear token on logout
 *
 * Uses SharedPreferences for simple token storage.
 * For production apps, consider using EncryptedSharedPreferences for better security.
 */
class AuthTokenProvider(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    /**
     * Retrieves the stored JWT token.
     * @return JWT token string or null if not authenticated
     */
    fun getToken(): String? {
        return prefs.getString(KEY_AUTH_TOKEN, null)
    }

    /**
     * Saves a new JWT token after successful authentication.
     * This token will be automatically added to all subsequent API requests.
     *
     * @param token JWT token from login/register response
     */
    fun saveToken(token: String) {
        prefs.edit()
            .putString(KEY_AUTH_TOKEN, token)
            .apply()
    }

    /**
     * Removes the stored token (used during logout).
     * After calling this, API requests will no longer include Authorization header.
     */
    fun clearToken() {
        prefs.edit()
            .remove(KEY_AUTH_TOKEN)
            .apply()
    }

    /**
     * Checks if user is currently authenticated.
     * @return true if a token exists, false otherwise
     */
    fun hasToken(): Boolean {
        return getToken() != null
    }

    companion object {
        private const val PREFS_NAME = "campus_connect_auth"
        private const val KEY_AUTH_TOKEN = "jwt_token"
    }
}

