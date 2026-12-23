package com.example.quran.data.utils

import android.util.Log
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import kotlinx.coroutines.CancellationException
import java.io.IOException

suspend fun <T> resultOf(block: suspend () -> T): DataResult<T> = try {
    DataResult.Success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Log.e("DataResult", "Request failed", e)
    DataResult.Failure(if (e is IOException) DataError.Offline else DataError.Other)
}
