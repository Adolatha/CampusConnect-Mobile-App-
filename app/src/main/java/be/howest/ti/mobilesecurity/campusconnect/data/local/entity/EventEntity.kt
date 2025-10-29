package be.howest.ti.mobilesecurity.campusconnect.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Int,
    val title: String,
    val location: String,
    val date: String,
    val time: String,
    val description: String,
    val imageUrl: String?,
    val availableSeats: Int
)