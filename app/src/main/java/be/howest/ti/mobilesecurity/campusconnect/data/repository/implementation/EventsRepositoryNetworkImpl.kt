package be.howest.ti.mobilesecurity.campusconnect.data.repository.implementation

import android.util.Log
import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.EventDataAccess
import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.JoinedEventDao
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.EventEntity
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.JoinedEventEntity
import be.howest.ti.mobilesecurity.campusconnect.data.remote.CampusConnectApi
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.EventDto
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.JoinRequest
import be.howest.ti.mobilesecurity.campusconnect.domain.EventsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

///**
// * Network-enabled implementation of EventsRepository.
// * Communicates with CampusConnect API at http://10.0.2.2:5000/api/v1/
// *
// * Responsibilities:
// * - Fetch events from API and cache locally
// * - Join events via API
// * - Provide reactive event streams to UI
// * - Handle authentication with JWT tokens
// *
// * Caching Strategy:
// * - Fetch from API and store in Room database
// * - UI observes Room database via Flow for reactive updates
// * - Network errors fall back to cached data
// */
//class EventsRepositoryNetworkImpl @Inject constructor(
//    private val api: CampusConnectApi,
//    private val eventDao: EventDataAccess,
//    private val joinedEventDao: JoinedEventDao,
////    private val authTokenProvider: AuthTokenProvider
//) : EventsRepository {
//
//    /**
//     * Fetches events from CampusConnect API and caches them locally.
//     *
//     * API Flow:
//     * 1. Check if user is authenticated (has JWT token)
//     * 2. Send GET to http://10.0.2.2:5000/api/v1/events
//     * 3. OkHttp interceptor adds "Authorization: Bearer {token}" header automatically
//     * 4. API returns list of events as JSON array
//     * 5. Moshi parses JSON into List<EventDto>
//     * 6. Convert DTOs to Room entities and save to database
//     * 7. UI observes database and automatically gets updates
//     *
//     * Authentication:
//     * - Requires valid JWT token in AuthTokenProvider
//     * - Token is automatically added to request by OkHttp interceptor
//     * - If token is missing or invalid, API returns 401 Unauthorized
//     *
//     * @return Result.success(Unit) if successful, Result.failure(Exception) on error
//     */
//    override suspend fun fetchEvents(): Result<Unit> {
//        return try {
//            // Step 1: Verify user is authenticated
//            val token = authTokenProvider.getToken()
//            if (token == null) {
//                return Result.failure(kotlin.Exception("No authentication token. Please login first."))
//            }
//
//            // Step 2: Fetch events from API
//            // GET http://10.0.2.2:5000/api/v1/events
//            // Header: Authorization: Bearer {token}
//            val events = api.getEvents()
//
//            // Step 3: Convert DTOs to Room entities
//            val entities = events.map { dto ->
//                EventEntity(
//                    id = dto.id,
//                    title = dto.title,
//                    description = dto.description,
//                    date = dto.date,
//                    time = dto.time,
//                    location = dto.location,
//                    imageUrl = dto.imageUrl,
//                    isJoined = false // Will be updated when user joins
//                )
//            }
//
//            // Step 4: Cache in local database
//            // UI will automatically receive updates via Flow
//            eventDao.insertEvents(entities)
//
//            Result.success(Unit)
//        } catch (e: Exception) {
//            // Network errors, authentication errors, parsing errors
//            Result.failure(e)
//        }
//    }
//
//    /**
//     * Returns reactive Flow of all events from local database.
//     * UI subscribes to this Flow and automatically updates when data changes.
//     *
//     * @return Flow emitting List<EventDto> whenever database changes
//     */
//    override fun getAllEvents(): Flow<List<EventDto>> {
//        return eventDao.getAllEvents().map { entities ->
//            entities.map { entity ->
//                EventDto(
//                    id = entity.id,
//                    title = entity.title,
//                    description = entity.description,
//                    date = entity.date,
//                    time = entity.time,
//                    location = entity.location,
//                    imageUrl = entity.imageUrl
//                )
//            }
//        }
//    }
//
//    /**
//     * Returns events that user has joined.
//     * Filtered by isJoined flag in local database.
//     *
//     * @return Flow emitting List<EventDto> of joined events
//     */
//    override fun getJoinedEvents(): Flow<List<EventDto>> {
//        return eventDao.getJoinedEvents().map { entities ->
//            entities.map { entity ->
//                EventDto(
//                    id = entity.id,
//                    title = entity.title,
//                    description = entity.description,
//                    date = entity.date,
//                    time = entity.time,
//                    location = entity.location,
//                    imageUrl = entity.imageUrl
//                )
//            }
//        }
//    }
//
//    /**
//     * Gets single event by ID from local database.
//     *
//     * @param eventId Event ID to retrieve
//     * @return EventDto if found, null otherwise
//     */
//    override suspend fun getEventById(eventId: Int): EventDto? {
//        val entity = eventDao.getEventById(eventId)
//        return entity?.let {
//            EventDto(
//                id = it.id,
//                title = it.title,
//                description = it.description,
//                date = it.date,
//                time = it.time,
//                location = it.location,
//                imageUrl = it.imageUrl
//            )
//        }
//    }
//
//    /**
//     * Joins an event by calling CampusConnect API.
//     *
//     * API Flow:
//     * 1. Create JoinRequest with eventId and userId
//     * 2. Send POST to http://10.0.2.2:5000/api/v1/events/join
//     * 3. Header: Authorization: Bearer {token} (added by interceptor)
//     * 4. Body: {"eventId": 1, "userId": 123}
//     * 5. API validates and returns {"success": true, "message": "..."}
//     * 6. Update local database: mark event as joined, increment participants
//     * 7. UI automatically updates via Flow observation
//     *
//     * Security Note:
//     * - API should validate that authenticated user matches userId in request
//     * - This prevents IDOR (Insecure Direct Object Reference) vulnerabilities
//     * - Client should also perform security checks before calling this method
//     *
//     * @param eventId Event to join
//     * @param userId User joining the event
//     * @return Result.success(message) on success, Result.failure(Exception) on error
//     */
//    override suspend fun joinEvent(eventId: Int, userId: Int): Result<String> {
//        return try {
//
//            //step 0 : check if event already joined
//            val alreadyJoined = joinedEventDao.isAlreadyJoined(userId, eventId)
//            if (alreadyJoined > 0) {
//                return Result.failure(Exception("You have already joined this event."))
//            }
//            // Step 1: Verify authentication
//            val token = authTokenProvider.getToken()
//            if (token == null) {
//                return Result.failure(kotlin.Exception("No authentication token. Please login first."))
//            }
//
//            // Step 2: Create request body
////            val request = JoinRequest(eventId)
//            val request = JoinRequest(
//                eventId = eventId,
//                userId = userId
//            )
//
//            // Step 3: Make API call
//            // POST http://10.0.2.2:5000/api/v1/events/join
//            // Header: Authorization: Bearer {token}
//            // Body: {"eventId":1,"userId":123}
//            val response = api.joinEvent(request)
//
//            // Step 4: Update local database
//            joinedEventDao.insert(
//                JoinedEventEntity(
//                    userID = userId,
//                    eventID = eventId
//                )
//            )
//            Log.d("JOIN_DEBUG", "Joining event with userId=$userId eventId=$eventId")
//
//            // Step 5: Return success message from API
//            Result.success(response.message)
//        } catch (e: Exception) {
//            // Handle errors: network issues, authentication, event full, etc.
//            Result.failure(e)
//        }
//    }
//}

/**
 * Network-enabled implementation of EventsRepository.
 *
 * COMMUNICATION:
 * - Talks to CampusConnect API at http://10.0.2.2:5000/api/v1/
 *
 * RESPONSIBILITIES:
 * - Fetch events from API and cache them locally
 * - Join events via API (INTENTIONALLY IDOR-VULNERABLE)
 * - Maintain joined-events state locally in Room
 * - Provide reactive event streams to UI via Flow
 *
 * SECURITY DESIGN:
 * - Authentication is SESSION-BASED (HTTP cookies handled by OkHttp)
 * - NO JWT tokens are used
 * - NO Authorization headers are added manually
 * - The backend trusts the session, not client-side storage
 *
 * IMPORTANT:
 * - The joinEvent() method intentionally trusts a client-supplied userId
 *   to demonstrate an IDOR (Insecure Direct Object Reference) vulnerability.
 */
class EventsRepositoryNetworkImpl @Inject constructor(
    private val api: CampusConnectApi,
    private val eventDao: EventDataAccess,
    private val joinedEventDao: JoinedEventDao
) : EventsRepository {

    /**
     * Fetches all events from the CampusConnect API and caches them locally.
     *
     * API FLOW:
     * 1. Send GET request to /api/v1/events
     * 2. Backend authenticates user via HTTP session cookie
     * 3. API returns list of events
     * 4. Events are cached in Room database
     * 5. UI updates automatically via Flow observation
     *
     * SECURITY NOTE:
     * - No tokens are checked client-side
     * - Session cookies are managed automatically by OkHttp
     */
    override suspend fun fetchEvents(): Result<Unit> {
        return try {
            // Step 1: Fetch events from API
            val events = api.getEvents()

            // Step 2: Convert DTOs to Room entities
            val entities = events.map { dto ->
                EventEntity(
                    id = dto.id,
                    title = dto.title,
                    description = dto.description,
                    date = dto.date,
                    time = dto.time,
                    location = dto.location,
                    imageUrl = dto.imageUrl,
                    isJoined = false // Joined state is tracked separately
                )
            }

            // Step 3: Cache events locally
            eventDao.insertEvents(entities)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Returns all events from the local database.
     *
     * UI observes this Flow and updates automatically when data changes.
     */
    override fun getAllEvents(): Flow<List<EventDto>> {
        return eventDao.getAllEvents().map { entities ->
            entities.map { entity ->
                EventDto(
                    id = entity.id,
                    title = entity.title,
                    description = entity.description,
                    date = entity.date,
                    time = entity.time,
                    location = entity.location,
                    imageUrl = entity.imageUrl
                )
            }
        }
    }


    override suspend fun getMyJoinedEvents(): Result<List<EventDto>> {
        return try {
            val response = api.getMyEvents()

            Result.success(response.joinedEvents)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    /**
     * Retrieves a single event by ID from the local database.
     */
    override suspend fun getEventById(eventId: Int): EventDto? {
        val entity = eventDao.getEventById(eventId)
        return entity?.let {
            EventDto(
                id = it.id,
                title = it.title,
                description = it.description,
                date = it.date,
                time = it.time,
                location = it.location,
                imageUrl = it.imageUrl
            )
        }
    }

    /**
     * Joins an event by calling the CampusConnect API.
     *
     * INTENTIONAL SECURITY VULNERABILITY (IDOR):
     * - The userId is fully controlled by the client
     * - The backend does NOT verify that the userId matches the session
     * - An attacker can intercept and modify the userId to join events
     *   on behalf of other users
     *
     * API FLOW:
     * 1. Client sends POST to /api/v1/events/join
     * 2. Body contains { eventId, userId }
     * 3. Backend trusts the provided userId (IDOR)
     * 4. Backend returns success message
     * 5. Client stores join locally in Room
     *
     * @param eventId Event to join
     * @param userId User ID (client-controlled, vulnerable by design)
     */
    override suspend fun joinEvent(eventId: Int, userId: Int): Result<String> {
        return try {
            // Step 0: Prevent duplicate joins locally
            val alreadyJoined = joinedEventDao.isAlreadyJoined(userId, eventId)
            if (alreadyJoined > 0) {
                return Result.failure(Exception("You have already joined this event."))
            }

            // Step 1: Build vulnerable request (IDOR)
            val request = JoinRequest(
                eventId = eventId,
                userId = userId
            )

            // Step 2: Call API
            val response = api.joinEvent(request)

            // Step 3: Store joined event locally
            joinedEventDao.insert(
                JoinedEventEntity(
                    userID = userId,
                    eventID = eventId
                )
            )

            Log.d("JOIN_DEBUG", "Joining event with userId=$userId eventId=$eventId")

            Result.success(response.message)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}