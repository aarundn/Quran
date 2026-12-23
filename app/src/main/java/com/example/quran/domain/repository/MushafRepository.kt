package com.example.quran.domain.repository

import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.MushafIndex
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.Riwaya
import kotlinx.coroutines.flow.Flow

interface MushafRepository {
    suspend fun page(riwaya: Riwaya, number: Int): DataResult<MushafPage>

    suspend fun index(riwaya: Riwaya): DataResult<MushafIndex>

    fun bookmarks(riwaya: Riwaya): Flow<List<Int>>

    suspend fun setBookmark(riwaya: Riwaya, page: Int, marked: Boolean)
}
