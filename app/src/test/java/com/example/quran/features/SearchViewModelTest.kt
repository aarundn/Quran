package com.example.quran.features

import com.example.quran.contextWithPreferences
import com.example.quran.core.settings.RecentSearches
import com.example.quran.core.settings.SettingsPreferences
import com.example.quran.domain.model.DataError
import com.example.quran.features.search.presentation.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val repository = FakeQuranRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun findsSurahsOfflineAndAyahsAfterRetrying() = runTest(UnconfinedTestDispatcher()) {
        repository.failure = DataError.Offline
        val viewModel = SearchViewModel(
            repository,
            RecentSearches(contextWithPreferences()),
            SettingsPreferences(contextWithPreferences()),
        )
        backgroundScope.launch { viewModel.results.collect {} }
        viewModel.search("الفاتحة")
        advanceUntilIdle()
        assertEquals(1, viewModel.results.value?.surahs?.size)
        assertEquals(DataError.Offline, viewModel.results.value?.error)

        repository.failure = null
        viewModel.load()
        advanceUntilIdle()
        assertEquals(null, viewModel.results.value?.error)
        assertEquals(1, viewModel.results.value?.ayahs?.size)
    }
}
