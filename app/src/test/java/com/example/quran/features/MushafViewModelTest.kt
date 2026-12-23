package com.example.quran.features

import com.example.quran.domain.model.Ayah
import com.example.quran.domain.model.DataError
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.LastRead
import com.example.quran.domain.model.MushafLine
import com.example.quran.domain.model.MushafPage
import com.example.quran.domain.model.MushafWord
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SurahInfo
import com.example.quran.domain.repository.MushafRepository
import com.example.quran.domain.repository.QuranRepository
import com.example.quran.features.surah.presentation.mushaf.MushafViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MushafViewModelTest {

    private var textResult: DataResult<Unit> = DataResult.Success(Unit)
    private var lastRead: LastRead? = null
    private val saved = mutableListOf<Pair<Int, Int>>()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun opensAtTheLastReadPage() {
        assertEquals(1, viewModel().state.value.startPage)
        lastRead = lastReadOn(page = 42)
        assertEquals(42, viewModel().state.value.startPage)
    }

    @Test
    fun showsTheErrorWhenThereIsNoText() {
        textResult = DataResult.Failure(DataError.Offline)
        val state = viewModel().state.value
        assertEquals(DataError.Offline, state.error)
        assertEquals(null, state.startPage)
    }

    @Test
    fun savesTheFirstAyahOfANewPageOnly() {
        lastRead = lastReadOn(page = 42)
        val viewModel = viewModel()
        viewModel.saveLastRead(42)
        viewModel.saveLastRead(43)
        assertEquals(listOf(2 to 257), saved)
    }

    private fun viewModel() = MushafViewModel(quranRepository, mushafRepository)

    private fun lastReadOn(page: Int) = LastRead(surahNumber = 2, surahName = "", surahEnglishName = "", ayahNumber = 255, ayahCount = 286, page = page)

    private val quranRepository = object : QuranRepository {
        override fun surahs(riwaya: Riwaya): Flow<List<SurahInfo>> = flowOf(emptyList())
        override fun ayahs(riwaya: Riwaya, surahNumber: Int): Flow<List<Ayah>> = flowOf(emptyList())
        override fun lastRead(riwaya: Riwaya): Flow<LastRead?> = flowOf(lastRead)
        override suspend fun saveLastRead(riwaya: Riwaya, surahNumber: Int, ayahNumber: Int) {
            saved += surahNumber to ayahNumber
        }
        override suspend fun ensureText(riwaya: Riwaya) = textResult
    }

    private val mushafRepository = object : MushafRepository {
        override suspend fun page(number: Int): DataResult<MushafPage> {
            val words = MushafLine.Words(listOf(MushafWord("", surah = 2, ayah = 257)), centered = false)
            return DataResult.Success(MushafPage(number, SurahInfo(2, "", "", 286, medinan = true), 3, listOf(words)))
        }
    }
}
