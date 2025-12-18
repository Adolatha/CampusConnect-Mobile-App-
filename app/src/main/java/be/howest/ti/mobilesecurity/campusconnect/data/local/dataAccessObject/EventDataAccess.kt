package be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.EventEntity
import androidx.room.Insert
import androidx.room.OnConflictStrategy

@Dao
interface EventDataAccess{
    @Query("SELECT * FROM events")
    fun getAllEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :eventId")
    suspend fun getEventById(eventId: Int): EventEntity?

    @Query("SELECT * FROM events WHERE isJoined = 1")
    fun getJoinedEvents(): Flow<List<EventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<EventEntity>)

    //    @Query("UPDATE events SET isJoined = 1, currentParticipants = currentParticipants + 1 WHERE id = :eventId")
//    suspend fun markEventAsJoined(eventId: Int)
//    @Query("""UPDATE events SET isJoined = 1, availableSeats = CASE WHEN availableSeats > 0 THEN availableSeats - 1 ELSE 0 END WHERE id = :eventId """)
//    suspend fun markEventAsJoined(eventId: Int)

    @Query("DELETE FROM events")
    suspend fun deleteAll()

    @Query("SELECT * FROM events ORDER BY date")
    fun observeEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id")
    fun observeEvent(id: Int): Flow<EventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(events: List<EventEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: EventEntity)
}