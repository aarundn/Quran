package com.example.quran.features

import com.example.quran.core.network.NetworkMonitor
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.features.surah.presentation.home.HomeError
import com.example.quran.features.surah.presentation.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val network = MutableStateFlow(false)
    private val repository = FakeRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsAgainWhenTheConnectionReturns() = runTest(UnconfinedTestDispatcher()) {
        repository.failure = IOException()
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.state.collect {} }
        assertEquals(HomeError.Offline, viewModel.state.value.error)

        repository.failure = null
        network.value = true

        assertEquals(null, viewModel.state.value.error)
        assertEquals(1, viewModel.state.value.surahs.size)
    }

    @Test
    fun doesNotRetryOtherErrors() = runTest(UnconfinedTestDispatcher()) {
        repository.failure = IllegalStateException()
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.state.collect {} }

        network.value = true

        assertEquals(HomeError.Other, viewModel.state.value.error)
        assertEquals(1, repository.attempts)
    }

    private fun viewModel() = HomeViewModel(repository, object : NetworkMonitor {
        override val isOnline = network
    })

    private class FakeRepository : QuranRepository {
        var failure: Exception? = null
        var attempts = 0
        private val surahs = MutableStateFlow(emptyList<SurahInfo>())

        override fun surahs(riwaya: Riwaya) = surahs
        override fun ayahs(riwaya: Riwaya, surahNumber: Int): Flow<List<Ayah>> = flowOf(emptyList())
        override fun lastRead(riwaya: Riwaya): Flow<LastRead?> = flowOf(null)
        override suspend fun saveLastRead(riwaya: Riwaya, surahNumber: Int, ayahNumber: Int) = Unit
        override suspend fun ensureText(riwaya: Riwaya) {
            attempts++
            failure?.let { throw it }
            surahs.value = listOf(SurahInfo(1, "الفَاتِحة", "Al-Fātiḥah", 7, medinan = false))
        }
    }
}
