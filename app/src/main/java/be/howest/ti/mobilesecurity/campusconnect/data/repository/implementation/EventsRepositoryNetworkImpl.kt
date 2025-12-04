package be.howest.ti.mobilesecurity.campusconnect.data.repository.implementation

import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.EventDataAccess
import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.JoinedEventDao
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.EventEntity
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.JoinedEventEntity
import be.howest.ti.mobilesecurity.campusconnect.data.remote.CampusConnectApi
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.EventDto
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.JoinRequest
import be.howest.ti.mobilesecurity.campusconnect.data.repository.EventsRepository
import be.howest.ti.mobilesecurity.campusconnect.core.network.AuthTokenProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/**
 * Network-enabled implementation of EventsRepository.
 * Communicates with CampusConnect API at http://10.0.2.2:5000/api/v1/
 *
 * Responsibilities:
 * - Fetch events from API and cache locally
 * - Join events via API
 * - Provide reactive event streams to UI
 * - Handle authentication with JWT tokens
 *
 * Caching Strategy:
 * - Fetch from API and store in Room database
 * - UI observes Room database via Flow for reactive updates
 * - Network errors fall back to cached data
 */
class EventsRepositoryNetworkImpl @Inject constructor(
    private val api: CampusConnectApi,
    private val eventDao: EventDataAccess,
    private val joinedEventDao: JoinedEventDao,
    private val authTokenProvider: AuthTokenProvider
) : EventsRepository {

    /**
     * Fetches events from CampusConnect API and caches them locally.
     *
     * API Flow:
     * 1. Check if user is authenticated (has JWT token)
     * 2. Send GET to http://10.0.2.2:5000/api/v1/events
     * 3. OkHttp interceptor adds "Authorization: Bearer {token}" header automatically
     * 4. API returns list of events as JSON array
     * 5. Moshi parses JSON into List<EventDto>
     * 6. Convert DTOs to Room entities and save to database
     * 7. UI observes database and automatically gets updates
     *
     * Authentication:
     * - Requires valid JWT token in AuthTokenProvider
     * - Token is automatically added to request by OkHttp interceptor
     * - If token is missing or invalid, API returns 401 Unauthorized
     *
     * @return Result.success(Unit) if successful, Result.failure(Exception) on error
     */
    override suspend fun fetchEvents(): Result<Unit> {
        return try {
            // Step 1: Verify user is authenticated
            val token = authTokenProvider.getToken()
            if (token == null) {
                return Result.failure(kotlin.Exception("No authentication token. Please login first."))
            }

            // Step 2: Fetch events from API
            // GET http://10.0.2.2:5000/api/v1/events
            // Header: Authorization: Bearer {token}
            val events = api.getEvents()

            // Step 3: Convert DTOs to Room entities
            val entities = events.map { dto ->
                EventEntity(
                    id = dto.id,
                    title = dto.title,
                    description = dto.description,
                    date = dto.date,
                    time = dto.time,
                    location = dto.location,
                    imageUrl = dto.imageUrl,
                    availableSeats = dto.availableSeats,
                    isJoined = false // Will be updated when user joins
                )
            }

            // Step 4: Cache in local database
            // UI will automatically receive updates via Flow
            eventDao.insertEvents(entities)

            Result.success(Unit)
        } catch (e: Exception) {
            // Network errors, authentication errors, parsing errors
            Result.failure(e)
        }
    }

    /**
     * Returns reactive Flow of all events from local database.
     * UI subscribes to this Flow and automatically updates when data changes.
     *
     * @return Flow emitting List<EventDto> whenever database changes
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
                    imageUrl = entity.imageUrl,
                    availableSeats = entity.availableSeats
                )
            }
        }
    }

    /**
     * Returns events that user has joined.
     * Filtered by isJoined flag in local database.
     *
     * @return Flow emitting List<EventDto> of joined events
     */
    override fun getJoinedEvents(): Flow<List<EventDto>> {
        return eventDao.getJoinedEvents().map { entities ->
            entities.map { entity ->
                EventDto(
                    id = entity.id,
                    title = entity.title,
                    description = entity.description,
                    date = entity.date,
                    time = entity.time,
                    location = entity.location,
                    imageUrl = entity.imageUrl,
                    availableSeats = entity.availableSeats
                )
            }
        }
    }

    /**
     * Gets single event by ID from local database.
     *
     * @param eventId Event ID to retrieve
     * @return EventDto if found, null otherwise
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
                imageUrl = it.imageUrl,
                availableSeats = it.availableSeats
            )
        }
    }

    /**
     * Joins an event by calling CampusConnect API.
     *
     * API Flow:
     * 1. Create JoinRequest with eventId and userId
     * 2. Send POST to http://10.0.2.2:5000/api/v1/events/join
     * 3. Header: Authorization: Bearer {token} (added by interceptor)
     * 4. Body: {"eventId": 1, "userId": 123}
     * 5. API validates and returns {"success": true, "message": "..."}
     * 6. Update local database: mark event as joined, increment participants
     * 7. UI automatically updates via Flow observation
     *
     * Security Note:
     * - API should validate that authenticated user matches userId in request
     * - This prevents IDOR (Insecure Direct Object Reference) vulnerabilities
     * - Client should also perform security checks before calling this method
     *
     * @param eventId Event to join
     * @param userId User joining the event
     * @return Result.success(message) on success, Result.failure(Exception) on error
     */
    override suspend fun joinEvent(eventId: Int, userId: Int): Result<String> {
        return try {

            //step 0 : check if event already joined
            val alreadyJoined = joinedEventDao.isAlreadyJoined(userId, eventId)
            if (alreadyJoined > 0) {
                return Result.failure(Exception("You have already joined this event."))
            }
            // Step 1: Verify authentication
            val token = authTokenProvider.getToken()
            if (token == null) {
                return Result.failure(kotlin.Exception("No authentication token. Please login first."))
            }

            // Step 2: Create request body
//            val request = JoinRequest(eventId)
            val request = JoinRequest(
                eventId = eventId,
                userId = userId
            )

            // Step 3: Make API call
            // POST http://10.0.2.2:5000/api/v1/events/join
            // Header: Authorization: Bearer {token}
            // Body: {"eventId":1,"userId":123}
            val response = api.joinEvent(request)

            // Step 4: Update local database
            joinedEventDao.insert(
                JoinedEventEntity(
                    userID = userId,
                    eventID = eventId
                )
            )

            // Step 5: Return success message from API
            Result.success(response.message)
        } catch (e: Exception) {
            // Handle errors: network issues, authentication, event full, etc.
            Result.failure(e)
        }
    }
}