package be.howest.ti.mobilesecurity.campusconnect.domain

import be.howest.ti.mobilesecurity.campusconnect.data.remote.dataTransferObject.EventDto
import kotlinx.coroutines.flow.Flow

interface EventsRepository {
    /**
     * Fetch events from remote API and cache locally
     */
    suspend fun fetchEvents(): Result<Unit>

    /**
     * Get all events from local database
     */
    fun getAllEvents(): Flow<List<EventDto>>

    /**
     * Get events that user has joined
     */
    suspend fun getMyJoinedEvents(): Result<List<EventDto>>

    /**
     * Get single event by ID
     */
    suspend fun getEventById(eventId: Int): EventDto?

    /**
     * Join an event (remote call + local update)
     */
    suspend fun joinEvent(eventId: Int, userId: Int): Result<String>
}