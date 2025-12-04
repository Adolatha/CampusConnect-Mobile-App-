package be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.EventEntity
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.JoinedEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JoinedEventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(joined: JoinedEventEntity)

    @Query("DELETE FROM joined_events WHERE userId = :userID AND eventId = :eventID")
    suspend fun delete(userID: Int, eventID: Int)

    @Query("SELECT eventId FROM joined_events WHERE userId = :userID")
    suspend fun getJoinedEventIds(userID: Int): List<Int>

    @Query("SELECT COUNT(*) FROM joined_events WHERE eventId = :eventID")
    suspend fun getJoinCount(eventID: Int): Int

    @Query("DELETE FROM joined_events WHERE userId = :userID")
    suspend fun deleteForUser(userID: Int)

    @Query("SELECT COUNT(*) FROM joined_events WHERE userId = :userId AND eventId = :eventId")
    suspend fun isAlreadyJoined(userId: Int, eventId: Int): Int
}