package be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.UserEntity


@Dao
interface UserDataAccess {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("SELECT * FROM user WHERE userId = :userId LIMIT 1")
    suspend fun getUser(userId: Int): UserEntity?

    @Query("SELECT * FROM user LIMIT 1")
    suspend fun getCurrent(): UserEntity?

    @Query("DELETE FROM user")
    suspend fun clearAll()
}
