package be.howest.ti.mobilesecurity.campusconnect.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Local database entity for events
 */
@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val location: String,
    val date: String,
    val time: String?,
    val description: String,
    val imageUrl: String?,
    val availableSeats: Int,
    val isJoined: Boolean = false  // For local tracking
)