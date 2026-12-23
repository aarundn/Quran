package com.example.quran.domain.repository

import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.MushafIndex
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.Riwaya

interface MushafRepository {
    suspend fun page(riwaya: Riwaya, number: Int): DataResult<MushafPage>

    suspend fun index(riwaya: Riwaya): DataResult<MushafIndex>
}
