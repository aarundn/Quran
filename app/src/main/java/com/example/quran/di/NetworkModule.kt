package com.example.quran.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import javax.inject.Qualifier
import javax.inject.Singleton

/** Client for the Quran text in Hafs and Warsh, from the King Fahd Complex. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class TextApi

/** Client for reciters, recitations and ayah timings, from mp3quran.net. */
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
    fun provideTextClient(): HttpClient = client(TEXT_BASE_URL)

    @Provides
    @Singleton
    @AudioApi
    fun provideAudioClient(): HttpClient = client(AUDIO_BASE_URL)

    /** Request paths are relative to [baseUrl], so they must not start with a slash. */
    private fun client(baseUrl: String) = HttpClient(OkHttp) {
        expectSuccess = true
        defaultRequest { url(baseUrl) }
        install(Logging) { logger = Logger.SIMPLE }
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }
}
