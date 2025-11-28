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
}