package com.example.quran.features

import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.repository.RecitationRepository
import com.example.quran.features.settings.presentation.RecitersViewModel
import com.example.quran.features.settings.presentation.matches
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecitersViewModelTest {

    private val abdulBasit = Recitation(52, "عبدالباسط عبدالصمد", "Abdulbasit Abdulsamad", "مرتل", "Murattal", setOf(1), "")
    private val ibrahim = abdulBasit.copy(id = 1, reciter = "إبراهيم الأخضر", englishReciter = "Ibrahim Al-Akdar")

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun keepsTheSavedRecitersWhenOffline() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = RecitersViewModel(OfflineRepository())
        backgroundScope.launch { viewModel.state.collect {} }
        assertEquals(listOf(abdulBasit), viewModel.state.value.recitations(Riwaya.Warsh))
        assertEquals(DataError.Offline, viewModel.state.value.error)
    }

    @Test
    fun findsANameHoweverItIsTyped() {
        listOf("", "عبد الباسط", "abdul basit").forEach { assertTrue(it, abdulBasit.matches(it)) }
        listOf("ابراهيم", "الاخضر", "al akdar").forEach { assertTrue(it, ibrahim.matches(it)) }
        assertFalse(ibrahim.matches("عبد"))
    }

    private inner class OfflineRepository : RecitationRepository {
        override fun recitations(riwaya: Riwaya) = flowOf(if (riwaya == Riwaya.Warsh) listOf(abdulBasit) else emptyList())
        override suspend fun recitation(riwaya: Riwaya, id: Int) = DataResult.Failure(DataError.Offline)
        override suspend fun refresh() = DataResult.Failure(DataError.Offline)
        override suspend fun timings(recitationId: Int, surah: Int) = DataResult.Failure(DataError.Offline)
    }
}
