package be.howest.ti.mobilesecurity.campusconnect.data.repository.implementation


import be.howest.ti.mobilesecurity.campusconnect.core.security.InsecureCredentialStore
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
/**
 * Network-enabled implementation of AuthRepository.
 * Communicates with CampusConnect API at http://10.0.2.2:5000/api/v1/
 *
 * RESPONSIBILITIES:
 * - Authenticate users via API login endpoint
 * - Store credentials locally using INSECURE encryption (assignment requirement)
 * - Cache logged-in user data in Room database
 * - Provide user information to UI layer
 *
 * SECURITY DESIGN NOTES:
 * - Backend authentication is SESSION-BASED (no JWT, no Bearer token)
 * - The API does NOT return an authentication token
 * - A fake/local token is stored only on the client to demonstrate insecure storage
 * - The backend does NOT trust any locally stored credentials
 *
 * ARCHITECTURE:
 * - Domain layer defines AuthRepository interface
 * - Data layer provides this implementation
 * - UI layer depends only on the interface
 */
class AuthRepositoryNetworkImpl @Inject constructor(
    private val api: CampusConnectApi,
    private val userDao: UserDataAccess,
    private val insecureCredentialStore: InsecureCredentialStore
) : AuthRepository {

    /**
     * Authenticates a user with the CampusConnect API.
     *
     * API FLOW:
     * 1. Create LoginRequest with student name and student ID
     * 2. Send POST request to /api/v1/auth/login
     * 3. Backend creates a session and returns user information
     * 4. Store credentials locally using weak, reversible encryption
     * 5. Cache user information in Room database
     * 6. Return LoginResponse to UI layer
     *
     * IMPORTANT:
     * - No authentication token is returned by the backend
     * - Stored credentials are NOT used for authorization
     * - Session cookie is automatically handled by OkHttp
     *
     * @param name Student name
     * @param userId Student ID
     * @return Result.success(LoginResponse) on success, Result.failure(Exception) on error
     */
    override suspend fun login(name: String, userId: Int): Result<LoginResponse> {
        return try {
            // Step 1: Create login request body
            val request = LoginRequest(name, userId)

            // Step 2: Call login endpoint (Retrofit handles JSON serialization)
            val response = api.login(request)

            // Step 3: Store credentials locally using INSECURE encryption
            // This token is CLIENT-SIDE ONLY and NOT trusted by the backend
            insecureCredentialStore.saveCredentials(
                userId = response.userId.toString(),
                token = "${response.userId}:${response.name}"
            )

            // Step 4: Cache user in local Room database for offline access
            userDao.upsert(
                UserEntity(
                    userId = response.userId,
                    name = response.name
                )
            )

            // Step 5: Return successful login result
            Result.success(response)

        } catch (e: Exception) {
            // Error handling:
            // - Network issues
            // - Server errors
            // - JSON parsing issues
            Result.failure(e)
        }
    }

    /**
     * Retrieves the currently logged-in user from the local database.
     *
     * NOTE:
     * - This does NOT perform authentication
     * - It simply returns cached user data
     * - Authentication state is managed by the backend session
     *
     * @return Flow emitting LoginResponse if a user is cached, null otherwise
     */
    override fun getCurrentUser(): Flow<LoginResponse?> {
        return kotlinx.coroutines.flow.flow {
            val entity = userDao.getCurrent()
            emit(
                entity?.let {
                    LoginResponse(
                        success = true,
                        userId = it.userId,
                        name = it.name
                    )
                }
            )
        }
    }

    /**
     * Logs out the current user.
     *
     * CLEANUP STEPS:
     * 1. Clear insecurely stored local credentials
     * 2. Remove cached user data from Room database
     *
     * NOTE:
     * - Backend session will naturally expire
     * - No token invalidation is required
     */
    override suspend fun logout() {
        api.logout()
        insecureCredentialStore.clear()
        userDao.clearAll()
    }
}



