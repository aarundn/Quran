package com.example.quran.data.remote

import com.example.quran.data.utils.resultOf
import com.example.quran.domain.model.DataResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.engine.okhttp.OkHttpConfig
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.logging.SIMPLE
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.serialization.kotlinx.json.json
import io.ktor.util.reflect.TypeInfo
import io.ktor.util.reflect.typeInfo
import kotlinx.serialization.json.Json

/** The only way to call an API: the HttpClient stays private, so every call returns a [DataResult]. */
class ApiClient(baseUrl: String, engineConfig: OkHttpConfig.() -> Unit = {}) {

    private val client = HttpClient(OkHttp) {
        expectSuccess = true
        engine(engineConfig)
        defaultRequest { url(baseUrl) }
        install(Logging) { logger = Logger.SIMPLE }
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    /** [path] is relative to the base URL, so it must not start with a slash. */
    suspend inline fun <reified T : Any> get(path: String, vararg parameters: Pair<String, Any>): DataResult<T> =
        get(path, parameters.toMap(), typeInfo<T>())

    @PublishedApi
    internal suspend fun <T : Any> get(path: String, parameters: Map<String, Any>, type: TypeInfo): DataResult<T> =
        resultOf {
            client.get(path) { parameters.forEach { (name, value) -> parameter(name, value) } }.body(type)
        }
}
