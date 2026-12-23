package com.example.quran.features

import com.example.quran.contextWithPreferences
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.AyahTiming
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.repository.RecitationRepository
import com.example.quran.features.surah.presentation.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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

    private val repository = FakeQuranRepository()
    private val recitations = FakeRecitationRepository()
    private val preferences = SettingsPreferences(contextWithPreferences())

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun showsTheSurahsWithoutLoadingTheText() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = HomeViewModel(repository, recitations, preferences)
        backgroundScope.launch { viewModel.state.collect {} }
        assertEquals(1, viewModel.state.value.surahs.size)
        assertEquals(emptyList<Riwaya>(), repository.loaded)
    }

    @Test
    fun showsTheSurahsOfTheChosenRiwaya() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = HomeViewModel(repository, recitations, preferences)
        backgroundScope.launch { viewModel.state.collect {} }
        preferences.save(AppSettings(riwaya = Riwaya.Warsh))
        assertEquals(listOf(Riwaya.Hafs, Riwaya.Warsh), repository.shown)
    }

    @Test
    fun showsTheReciterOnceTheListIsDownloaded() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = HomeViewModel(repository, recitations, preferences)
        backgroundScope.launch { viewModel.state.collect {} }
        assertEquals("Reciter 123", viewModel.state.value.recitation?.reciter)
        preferences.save(AppSettings(hafsRecitation = 5))
        assertEquals("Reciter 5", viewModel.state.value.recitation?.reciter)
    }

    private class FakeRecitationRepository : RecitationRepository {
        private val saved = MutableStateFlow(emptyList<Recitation>())

        override fun recitations(riwaya: Riwaya) = saved

        override suspend fun recitation(riwaya: Riwaya, id: Int): DataResult<Recitation> {
            saved.value = listOf(123, 5).map { Recitation(it, "Reciter $it", "", "", "", setOf(1), "") }
            return DataResult.Success(saved.value.first { it.id == id })
        }

        override suspend fun refresh() = DataResult.Success(Unit)

        override suspend fun timings(recitationId: Int, surah: Int) = DataResult.Success(emptyList<AyahTiming>())
    }
}
