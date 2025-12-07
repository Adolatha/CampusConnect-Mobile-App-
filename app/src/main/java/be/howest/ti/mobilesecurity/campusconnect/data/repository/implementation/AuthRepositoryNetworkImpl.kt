package be.howest.ti.mobilesecurity.campusconnect.data.repository.implementation


import be.howest.ti.mobilesecurity.campusconnect.core.network.AuthTokenProvider
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.LoginResponse
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.LoginRequest
import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.UserDataAccess
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.UserEntity
import be.howest.ti.mobilesecurity.campusconnect.data.remote.CampusConnectApi
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.User
import be.howest.ti.mobilesecurity.campusconnect.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Network-enabled implementation of AuthRepository.
 * Communicates with CampusConnect API at http://10.0.2.2:5000/api/v1/
 *
 * Responsibilities:
 * - Authenticate users via API login/register endpoints
 * - Manage JWT token lifecycle (save, retrieve, clear)
 * - Cache user data locally in Room database
 * - Provide user information to UI layer
 *
 * Architecture pattern: Repository pattern
 * - Domain layer defines interface (AuthRepository)
 * - Data layer provides implementation (this class)
 * - UI layer depends only on interface, not implementation
 */
class AuthRepositoryNetworkImpl @Inject constructor(
    private val api: CampusConnectApi,
    private val userDao: UserDataAccess,
    private val authTokenProvider: AuthTokenProvider
) : AuthRepository {

    /**U
     * Authenticates user with CampusConnect API.
     *
     * API Flow:
     * 1. Create LoginRequest with name and userId
     * 2. Send POST to http://10.0.2.2:5000/api/v1/auth/login
     * 3. API validates and returns { "token": "jwt...", "userId": 123, "name": "..." }
     * 4. Save JWT token to AuthTokenProvider (SharedPreferences)
     * 5. Cache user info in Room database
     * 6. Return success with LoginResponse
     *
     * Error Handling:
     * - Network error: UnknownHostException, SocketTimeoutException
     * - 401 Unauthorized: Invalid credentials
     * - 500 Server Error: Backend issue
     * - JSON parsing error: Unexpected response format
     *
     * @param name Username for authentication
     * @param userId User ID for authentication
     * @return Result.success(LoginResponse) on success, Result.failure(Exception) on error
     */
    override suspend fun login(name: String, userId: Int): Result<LoginResponse> {
        return try {
            // Step 1: Create request body
            val request = LoginRequest(name, userId)
            android.util.Log.d("AuthRepo", " Starting login: name=$name, userId=$userId")

            // Step 2: Make API call (Retrofit handles JSON conversion)
            // POST http://10.0.2.2:5000/api/v1/auth/login
            // Body: {"name":"...", "userId":123}
            android.util.Log.d("AuthRepo", " Calling API login endpoint...")
            val response = api.login(request)
            android.util.Log.d("AuthRepo", " API response received: token=${response.token.take(20)}..., userId=${response.userId}, name=${response.name}")

            // Step 3: Save JWT token for future authenticated requests
            // This token will be automatically added to all subsequent API calls
            authTokenProvider.saveToken(response.token)
            android.util.Log.d("AuthRepo", " Token saved to storage")

            // Step 4: Cache user in local Room database for offline access
            userDao.upsert(
                UserEntity(
                    userId = response.userId,
                    name = response.name,
                    token = response.token
                )
            )
            android.util.Log.d("AuthRepo", " User saved to Room database")

            // Step 5: Return success result
            Result.success(response)
        } catch (e: Exception) {
            // Handle any errors (network, parsing, server errors)
            // UI layer will display error message to user
            android.util.Log.e("AuthRepo", " Login failed", e)
            android.util.Log.e("AuthRepo", " Error type: ${e.javaClass.simpleName}")
            android.util.Log.e("AuthRepo", " Error message: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Retrieves current user from local database.
     * Returns Flow for reactive updates in UI.
     *
     * Note: userDao.getCurrent() is a suspend function, not a Flow.
     * We wrap it in a flow for consistency with the interface.
     *
     * @return Flow emitting LoginResponse when user is logged in, null otherwise
     */
    override fun getCurrentUser(): Flow<LoginResponse?> {
        return kotlinx.coroutines.flow.flow {
            val entity = userDao.getCurrent()
            emit(entity?.let {
                LoginResponse(
                    token = it.token,
                    userId = it.userId,
                    name = it.name
                )
            })
        }
    }

    /**
     * Logs out current user.
     *
     * Cleanup steps:
     * 1. Clear JWT token from AuthTokenProvider
     * 2. Delete user from Room database
     * 3. Future API calls will no longer include Authorization header
     */
    override suspend fun logout() {
        authTokenProvider.clearToken()
        userDao.clearAll()
    }

    /**
     * Gets stored JWT token.
     * Used by OkHttp interceptor to add Authorization header to requests.
     *
     * @return JWT token string or null if not authenticated
     */
    override suspend fun getToken(): String? {
        return authTokenProvider.getToken()
    }
}

