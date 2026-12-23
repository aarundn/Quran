package com.example.quran.di

import com.example.quran.data.repository.DownloadRepositoryImpl
import com.example.quran.data.repository.MushafRepositoryImpl
import com.example.quran.data.repository.QuranRepositoryImpl
import com.example.quran.data.repository.RecitationRepositoryImpl
import com.example.quran.domain.repository.DownloadRepository
import com.example.quran.domain.repository.MushafRepository
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.domain.repository.RecitationRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Singleton
    @Binds
    abstract fun bindQuranRepository(quranRepositoryImpl: QuranRepositoryImpl): QuranRepository

    @Singleton
    @Binds
    abstract fun bindMushafRepository(mushafRepositoryImpl: MushafRepositoryImpl): MushafRepository

    @Singleton
    @Binds
    abstract fun bindRecitationRepository(recitationRepositoryImpl: RecitationRepositoryImpl): RecitationRepository

    @Singleton
    @Binds
    abstract fun bindDownloadRepository(downloadRepositoryImpl: DownloadRepositoryImpl): DownloadRepository
}
