package com.example.quran.features

import android.content.ContextWrapper
import com.example.quran.contextWithPreferences
import com.example.quran.core.network.NetworkMonitor
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.AyahBookmark
import com.example.quran.domain.model.AyahMatch
import com.example.quran.domain.model.AyahRef
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.repository.QuranRepository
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

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val network = MutableStateFlow(false)
    private val repository = FakeRepository()
    private val preferences = SettingsPreferences(contextWithPreferences())

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsAgainWhenTheConnectionReturns() = runTest(UnconfinedTestDispatcher()) {
        repository.failure = DataError.Offline
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.state.collect {} }
        assertEquals(DataError.Offline, viewModel.state.value.error)

        repository.failure = null
        network.value = true

        assertEquals(null, viewModel.state.value.error)
        assertEquals(1, viewModel.state.value.surahs.size)
    }

    @Test
    fun doesNotRetryOtherErrors() = runTest(UnconfinedTestDispatcher()) {
        repository.failure = DataError.Other
        val viewModel = viewModel()
        backgroundScope.launch { viewModel.state.collect {} }

        network.value = true

        assertEquals(DataError.Other, viewModel.state.value.error)
        assertEquals(1, repository.loaded.size)
    }

    @Test
    fun loadsTheTextOfTheChosenRiwaya() = runTest(UnconfinedTestDispatcher()) {
        viewModel()
        preferences.save(AppSettings(riwaya = Riwaya.Warsh))
        assertEquals(listOf(Riwaya.Hafs, Riwaya.Warsh), repository.loaded)
    }

    private fun viewModel() = HomeViewModel(
        repository,
        object : NetworkMonitor(ContextWrapper(null)) {
            override val isOnline = network
        },
        preferences,
    )

    private class FakeRepository : QuranRepository {
        var failure: DataError? = null
        val loaded = mutableListOf<Riwaya>()
        private val surahs = MutableStateFlow(emptyList<SurahInfo>())

        override fun surahs(riwaya: Riwaya) = surahs
        override fun ayahs(riwaya: Riwaya, surahNumber: Int): Flow<List<Ayah>> = flowOf(emptyList())
        override fun lastRead(riwaya: Riwaya): Flow<LastRead?> = flowOf(null)
        override suspend fun saveLastRead(riwaya: Riwaya, surahNumber: Int, ayahNumber: Int) = Unit
        override fun bookmarks(riwaya: Riwaya): Flow<List<AyahBookmark>> = flowOf(emptyList())
        override suspend fun setBookmark(riwaya: Riwaya, ayah: AyahRef, marked: Boolean) = Unit
        override suspend fun search(riwaya: Riwaya, query: String): List<AyahMatch> = emptyList()
        override suspend fun ensureText(riwaya: Riwaya): DataResult<Unit> {
            loaded += riwaya
            failure?.let { return DataResult.Failure(it) }
            surahs.value = listOf(SurahInfo(1, "الفَاتِحة", "Al-Fātiḥah", 7, medinan = false))
            return DataResult.Success(Unit)
        }
    }
}
