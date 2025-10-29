package be.howest.ti.mobilesecurity.campusconnect.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.Provides
import javax.inject.Singleton
import android.content.Context
import be.howest.ti.mobilesecurity.campusconnect.data.local.CampusDatabase
import androidx.room.Room

@Module
@InstallIn(SingletonComponent::class)
object AppModules {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CampusDatabase {
        return Room.databaseBuilder(
            context,
            CampusDatabase::class.java,
            "campus-database.db" // It's good practice to name the file with an extension
        ).build()
    }
    @Provides
    fun provideEventDao(db: CampusDatabase) = db.eventDataAccess()
}