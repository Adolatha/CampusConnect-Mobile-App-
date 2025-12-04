package be.howest.ti.mobilesecurity.campusconnect.di

import be.howest.ti.mobilesecurity.campusconnect.data.repository.AuthRepository
import be.howest.ti.mobilesecurity.campusconnect.data.repository.EventsRepository
import be.howest.ti.mobilesecurity.campusconnect.data.repository.implementation.AuthRepositoryNetworkImpl
import be.howest.ti.mobilesecurity.campusconnect.data.repository.implementation.EventsRepositoryNetworkImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module binding repository interfaces to network implementations.
 *
 * Dependency Injection Pattern:
 * 1. Domain layer defines interfaces (AuthRepository, EventsRepository)
 * 2. Data layer provides concrete implementations (Network versions)
 * 3. Hilt binds implementations to interfaces
 * 4. ViewModels depend on interfaces, not implementations
 * 5. Easy to swap implementations (mock, network, hybrid) for testing
 *
 * Current bindings:
 * - AuthRepository → AuthRepositoryNetworkImpl (real API calls)
 * - EventsRepository → EventsRepositoryNetworkImpl (real API calls)
 *
 * These implementations connect to http://10.0.2.2:5000/api/v1/
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    /**
     * Binds AuthRepository interface to network implementation.
     *
     * All ViewModels requesting AuthRepository will receive AuthRepositoryNetworkImpl.
     * This implementation makes real API calls to the CampusConnect backend.
     */
    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryNetworkImpl: AuthRepositoryNetworkImpl
    ): AuthRepository

    /**
     * Binds EventsRepository interface to network implementation.
     *
     * All ViewModels requesting EventsRepository will receive EventsRepositoryNetworkImpl.
     * This implementation makes real API calls and caches data in Room database.
     */
    @Binds
    @Singleton
    abstract fun bindEventsRepository(
        eventsRepositoryNetworkImpl: EventsRepositoryNetworkImpl
    ): EventsRepository
}

