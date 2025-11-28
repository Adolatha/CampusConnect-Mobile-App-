package be.howest.ti.mobilesecurity.campusconnect.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "joined_events")
data class JoinedEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val eventId: Int
)