package be.howest.ti.mobilesecurity.campusconnect.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user")
data class UserEntity(
    @PrimaryKey val userId: Int,
    val name: String,
    val token: String
)