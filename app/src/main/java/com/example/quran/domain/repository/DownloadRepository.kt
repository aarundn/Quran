package com.example.quran.domain.repository

import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.DownloadState
import com.example.quran.domain.model.Recitation
import kotlinx.coroutines.flow.Flow
import java.io.File

interface DownloadRepository {
    fun state(recitation: Recitation, surah: Int): Flow<DownloadState>

    suspend fun download(recitation: Recitation, surah: Int, title: String): DataResult<Unit>

    /** Also stops a download that is still running. */
    suspend fun delete(recitation: Recitation, surah: Int): DataResult<Unit>

    suspend fun downloadedFiles(recitation: Recitation): Map<Int, File>
}
