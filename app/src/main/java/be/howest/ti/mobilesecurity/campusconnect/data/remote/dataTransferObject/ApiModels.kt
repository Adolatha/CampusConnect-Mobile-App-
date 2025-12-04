package be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val name: String,
    val userId: Int
)

/**
 * Login response from API
 */
data class LoginResponse(
    val token: String,
    val userId: Int,
    val name: String
)

/**
 * Join event request body
 */
//data class JoinRequest(
//    val eventId: Int
//)
data class JoinRequest(
    @SerializedName("eventID") val eventId: Int,
    @SerializedName("userID") val userId: Int
)
/**
 * Join event response from API
 * Note: This endpoint is intentionally vulnerable to IDOR (Insecure Direct Object Reference)
 * An attacker can manipulate userId to join events on behalf of other users
 */
data class JoinResponse(
    val message: String,
    val success: Boolean
)

/**
 * Register request body
 */
data class RegisterRequest(
    val email: String,
    val name: String
)

/**
 * Register response from API (201 Created)
 */
data class RegisterResponse(
    val id: Int,
    val name: String,
    val email: String
)

/**
 * Sealed class for API result handling
 * Differentiates between success and various error types
 */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val errorType: ErrorType, val message: String? = null) : ApiResult<Nothing>()
}

/**
 * API error types based on HTTP status codes
 */
enum class ErrorType {
    MissingFields,    // 400 Bad Request - Missing required fields
    Unauthorized,     // 401 Unauthorized - Invalid or missing token
    NotFound,         // 404 Not Found - Resource doesn't exist
    Unknown           // Other errors
}

