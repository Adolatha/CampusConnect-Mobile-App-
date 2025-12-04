package be.howest.ti.mobilesecurity.campusconnect.data.remote


import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.EventDto
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.JoinRequest
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.JoinResponse
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.LoginRequest
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.LoginResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Retrofit API service interface for CampusConnect backend.
 *
 * Base URL: http://10.0.2.2:5000/api/v1/
 *
 * API Call Flow:
 * 1. Retrofit converts interface methods to HTTP requests
 * 2. OkHttp adds JWT token via interceptor (if available)
 * 3. Request is sent to API server
 * 4. Response JSON is parsed by Moshi into data classes
 * 5. Result is returned as Kotlin object
 *
 * Authentication:
 * - Login/Register endpoints do NOT require JWT token
 * - All other endpoints require "Authorization: Bearer {token}" header
 * - Token is automatically added by AuthInterceptor in NetworkModule
 *
 * Note: When running on physical device, replace 10.0.2.2 with your computer's IP address.
 */
interface CampusConnectApi {

    // ============================================
    // AUTHENTICATION ENDPOINTS
    // ============================================

    /**
     * Login endpoint - authenticates user and returns JWT token.
     *
     * Request body: { "name": "username", "userId": 123 }
     * Response: { "token": "jwt_token_here", "userId": 123, "name": "username" }
     *
     * No authentication required for this endpoint.
     */

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    /**
     * Register new user endpoint - creates account and returns user info.
     *
     * POST /auth/register
     * Request body: { "email": "user@example.com", "name": "John Doe" }
     * Response 201: { "id": 1, "name": "John Doe", "email": "user@example.com" }
     * Response 400: Missing fields
     */
    @POST("auth/register")
    suspend fun register(@Body request: be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.RegisterRequest): be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.RegisterResponse

    /**
     * Get authenticated user information
     *
     * GET /auth/user
     * Requires: JWT token in Authorization header
     * Response 200: { "id": 1, "name": "John Doe", "email": "user@example.com" }
     * Response 401: Invalid or missing token
     */
    @GET("auth/user")
    suspend fun getAuthenticatedUser(): be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.User

    /**
     * Get user details by ID
     *
     * GET /user/{user_id}
     * Response 200: User object with joined events
     * Response 404: User not found
     */
    @GET("user/{user_id}")
    suspend fun getUserById(@Path("user_id") userId: Int): be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.User

    // ============================================
    // EVENTS ENDPOINTS
    // ============================================

    /**
     * Get all events
     *
     * GET /events
     * Returns list of all events with full details including:
     * - id, title, date (ISO 8601), time, location
     * - description, imageUrl, availableSeats, capacity
     * Response 200: Array of event objects
     */
    @GET("events")
    suspend fun getEvents(): List<EventDto>

    /**
     * Get event by ID
     *
     * GET /events/{event_id}
     * Response 200: Event object with full details
     * Response 404: Event not found
     */
    @GET("events/{event_id}")
    suspend fun getEventById(@Path("event_id") eventId: Int): EventDto

    /**
     * Join an event
     *
     * POST /events/join
     * Request body: { "eventId": 123, "userId": 456 }
     * Response 200: { "message": "Successfully joined", "success": true }
     * Response 400: Missing fields or validation error
     * Response 404: Event or user not found
     *
     * ⚠️ SECURITY VULNERABILITY: IDOR (Insecure Direct Object Reference)
     * This endpoint is intentionally vulnerable to IDOR attacks.
     * An attacker can manipulate the userId parameter to join events
     * on behalf of other users. This is a common vulnerability in APIs
     * that don't properly validate authorization for resource access.
     *
     * Proper fix: Validate that the authenticated user (from JWT token)
     * matches the userId in the request body, or remove userId from request
     * and derive it from the JWT token on the server side.
     */
    @POST("events/join")
    suspend fun joinEvent(@Body request: JoinRequest): JoinResponse
}

