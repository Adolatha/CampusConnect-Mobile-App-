package be.howest.ti.mobilesecurity.campusconnect.data.local

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import be.howest.ti.mobilesecurity.campusconnect.data.local.entity.EventEntity
import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.EventDataAccess

@Database(
    entities = [EventEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CampusDatabase : RoomDatabase(){
   // abstract fun eventDataAccess(): EventDataAccess
    abstract fun eventDataAccess(): EventDataAccess

        companion object {

            fun create(context: Context): CampusDatabase {
                return Room.databaseBuilder(
                    context,
                    CampusDatabase::class.java,
                    "campus.db"
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            Log.d("DATABASE", "✅ Database created successfully!")
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            Log.d("DATABASE", "📂 Database opened successfully!")
                        }
                    })
                    .fallbackToDestructiveMigration()
                    .build()
            }
        }
}
