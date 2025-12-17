package be.howest.ti.mobilesecurity.campusconnect.data.local

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.EventEntity
import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.EventDataAccess
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.UserEntity
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.JoinedEventEntity

@Database(
    entities = [EventEntity::class, UserEntity::class, JoinedEventEntity::class],
    version = 4,
    exportSchema = false
)
abstract class CampusDatabase : RoomDatabase(){
    //abstract fun eventDataAccess(): EventDataAccess
    abstract fun eventDao(): be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.EventDataAccess
    abstract fun userDao(): be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.UserDataAccess
    abstract fun joinedEventDao(): be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.JoinedEventDao

    companion object {

        fun create(context: Context): CampusDatabase {
            val db = Room.databaseBuilder(
                context,
                CampusDatabase::class.java,
                "campus.db"
            )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        Log.d("DATABASE", "Database created successfully!")
                    }

                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        Log.d("DATABASE", "Database opened successfully!")
                    }
                })
                .fallbackToDestructiveMigration()
                .build()

            // TODO: Add prepopulate logic after fixing data model compatibility
            Log.d("DATABASE", "Database initialized successfully")

            return db
        }
    }
}
