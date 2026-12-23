package com.example.quran.data

import com.example.quran.data.remote.ApiClient
import com.example.quran.data.utils.resultOf
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class ApiClientTest {

    @Test
    fun returnsTheData() {
        var url = ""
        val result = call { url = it.request().url.toString(); it.answer(200, "[1,2]") }
        assertEquals(DataResult.Success(listOf(1, 2)), result)
        assertEquals("https://example.com/v3/numbers?read=5", url)
    }

    @Test
    fun noConnectionIsOffline() =
        assertEquals(DataResult.Failure(DataError.Offline), call { throw IOException("no connection") })

    @Test
    fun badStatusIsAServerError() {
        assertEquals(DataResult.Failure(DataError.Server), call { it.answer(500, "[]") })
        assertEquals(DataResult.Failure(DataError.Server), call { it.answer(404, "[]") })
    }

    @Test
    fun unexpectedAnswerIsAnotherError() =
        assertEquals(DataResult.Failure(DataError.Other), call { it.answer(200, "{\"a\":1}") })

    @Test
    fun cancellationIsNotAFailure() {
        assertThrows(CancellationException::class.java) {
            runBlocking { resultOf { throw CancellationException() } }
        }
    }

    private fun call(answer: (Interceptor.Chain) -> Response): DataResult<List<Int>> = runBlocking {
        ApiClient("https://example.com/v3/") { addInterceptor(answer) }.get("numbers", "read" to 5)
    }

    private fun Interceptor.Chain.answer(code: Int, json: String) = Response.Builder()
        .request(request())
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message("")
        .header("Content-Type", "application/json")
        .body(json.toResponseBody("application/json".toMediaType()))
        .build()
}
