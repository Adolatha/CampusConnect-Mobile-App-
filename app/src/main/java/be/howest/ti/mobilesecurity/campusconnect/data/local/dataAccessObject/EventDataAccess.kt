package be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.EventEntity
import androidx.room.Insert
import androidx.room.OnConflictStrategy

@Dao
interface EventDataAccess{
    @Query("SELECT * FROM events ORDER BY date, time")
    fun observeEvents(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :id")
    fun observeEvent(id: Int): Flow<EventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(events: List<EventEntity>)
}