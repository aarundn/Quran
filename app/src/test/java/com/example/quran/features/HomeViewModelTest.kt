package com.example.quran.features

import com.example.quran.contextWithPreferences
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.Riwaya
import com.example.quran.features.surah.presentation.home.HomeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
    private val preferences = SettingsPreferences(contextWithPreferences())

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun showsTheSurahsWithoutLoadingTheText() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = HomeViewModel(repository, preferences)
        backgroundScope.launch { viewModel.state.collect {} }
        assertEquals(1, viewModel.state.value.surahs.size)
        assertEquals(emptyList<Riwaya>(), repository.loaded)
    }

    @Test
    fun showsTheSurahsOfTheChosenRiwaya() = runTest(UnconfinedTestDispatcher()) {
        val viewModel = HomeViewModel(repository, preferences)
        backgroundScope.launch { viewModel.state.collect {} }
        preferences.save(AppSettings(riwaya = Riwaya.Warsh))
        assertEquals(listOf(Riwaya.Hafs, Riwaya.Warsh), repository.shown)
    }
}
