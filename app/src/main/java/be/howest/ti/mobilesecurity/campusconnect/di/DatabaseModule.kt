package be.howest.ti.mobilesecurity.campusconnect.di

import android.content.Context
import be.howest.ti.mobilesecurity.campusconnect.data.local.CampusDatabase
import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.EventDataAccess
import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.JoinedEventDao
import be.howest.ti.mobilesecurity.campusconnect.data.local.dataAccessObject.UserDataAccess
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Provides singleton instance of CampusDatabase.
     *
     * Uses the factory method from CampusDatabase which:
     * - Enables fallbackToDestructiveMigration for easier development
     * - Sets up database callbacks for initialization
     */
    @Provides
    @Singleton
    fun provideCampusDatabase(
        @ApplicationContext context: Context
    ): CampusDatabase {
        return CampusDatabase.create(context)
    }

    /**
     * Provides EventDao from CampusDatabase.
     * Used by EventsRepository for local event caching.
     */
    @Provides
    fun provideEventDao(database: CampusDatabase): EventDataAccess {
        return database.eventDao()
    }

    /**
     * Provides UserDao from CampusDatabase.
     * Used by AuthRepository for user information storage.
     */
    @Provides
    fun provideUserDao(database: CampusDatabase): UserDataAccess {
        return database.userDao()
    }

    /**
     * Provides JoinedEventDao from CampusDatabase.
     * Used to track which events a user has joined.
     */
    @Provides
    fun provideJoinedEventDao(database: CampusDatabase): JoinedEventDao {
        return database.joinedEventDao()
    }

    /**
     * Provides EventDataAccess from CampusDatabase.
     * Legacy DAO interface - can be removed if not used.
     */
    @Provides
    fun provideEventDataAccess(database: CampusDatabase): EventDataAccess {
        return database.eventDataAccess()
    }
}

