package com.example.quran.di

import com.example.quran.data.remote.ApiClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TextApi

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AudioApi

// Fixed to one version, so the text cannot change without an update of the app.
private const val TEXT_BASE_URL =
    "https://cdn.jsdelivr.net/gh/thetruetruth/quran-data-kfgqpc@281dbbe8eed1370daa5a023b6cd81655cbfd6473/"
private const val AUDIO_BASE_URL = "https://www.mp3quran.net/api/v3/"

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    @TextApi
    fun provideTextClient(): ApiClient = ApiClient(TEXT_BASE_URL)

    @Provides
    @Singleton
    @AudioApi
    fun provideAudioClient(): ApiClient = ApiClient(AUDIO_BASE_URL)
}
