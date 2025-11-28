package be.howest.ti.mobilesecurity.campusconnect.data.repository.implementation

import be.howest.ti.mobilesecurity.campusconnect.data.remote.CampusConnectApi
import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.EventDto
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for events operations
 * Connects to CampusConnect API at http://10.0.2.2:5000/api/v1/
 */
@Singleton
class EventsRepositoryImpl @Inject constructor(
    private val api: CampusConnectApi
) {
    /**
     * Get all events from API
     * Calls GET /events endpoint
     */
    suspend fun getEvents(): Result<List<EventDto>> {
        return try {
            val events = api.getEvents()
            Result.success(events)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get single event by ID
     * Calls GET /events/{id} endpoint
     */
    suspend fun getEventById(eventId: Int): Result<EventDto> {
        return try {
            val event = api.getEventById(eventId)
            Result.success(event)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Join an event
     * Calls POST /events/join endpoint
     */
}

