package com.example.quran.di

import android.content.Context
import androidx.room.Room
import com.example.quran.data.local.AppDatabase
import com.example.quran.data.local.QuranDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "quran_database")
            // TODO: write migrations before the first release, or an update would erase the reading place
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideQuranDao(database: AppDatabase): QuranDao = database.quranDao()
}
