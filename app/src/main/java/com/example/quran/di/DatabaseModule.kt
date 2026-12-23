package com.example.quran.di

import android.content.Context
import androidx.room.Room
import com.example.quran.data.local.AppDatabase
import com.example.quran.data.local.QuranDao
import com.example.quran.data.local.RecitationDao
import com.example.quran.data.local.addAyahBookmarks
import com.example.quran.data.local.addAyahTimings
import com.example.quran.data.local.addPageBookmarks
import com.example.quran.data.local.addRecitations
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
            .addMigrations(addPageBookmarks, addRecitations, addAyahTimings, addAyahBookmarks)
            // TODO: remove before the first release, so that a missing migration can never erase the reader's marks
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideQuranDao(database: AppDatabase): QuranDao = database.quranDao()

    @Provides
    @Singleton
    fun provideRecitationDao(database: AppDatabase): RecitationDao = database.recitationDao()
}
