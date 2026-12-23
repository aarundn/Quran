package com.example.quran.features.surah.presentation.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.quran.R
import com.example.quran.common.components.EmptyState
import com.example.quran.common.components.QuranButton
import com.example.quran.common.components.QuranButtonSize
import com.example.quran.common.components.QuranButtonType
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.SectionHeader
import com.example.quran.common.components.SkeletonBlock
import com.example.quran.common.components.SurahRowSkeleton
import com.example.quran.common.components.TopBarAction
import com.example.quran.common.components.quran.LastReadCard
import com.example.quran.common.components.quran.MushafEntryCard
import com.example.quran.common.components.quran.SurahRow
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.Surah
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.features.surah.presentation.components.surahDetails
import com.example.quran.features.surah.presentation.components.surahTitle
import kotlinx.coroutines.launch
import java.io.IOException

private const val SURAH_COUNT = 114

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    goToDetails: (Int) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val surahs = viewModel.pagedSurahs.collectAsLazyPagingItems()
    HomeContent(state = state, surahs = surahs, goToDetails = goToDetails, modifier = modifier)
}

@Composable
fun HomeContent(
    state: HomeState,
    surahs: LazyPagingItems<Surah>,
    goToDetails: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val comingSoonText = stringResource(R.string.coming_soon)
    // TODO: open the menu, search and Mushaf once those screens are built
    val comingSoon: () -> Unit = {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(comingSoonText)
        }
    }
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            QuranTopBar(
                title = stringResource(R.string.holy_quran),
                onNavigationClick = comingSoon,
                navigationIcon = QuranIcons.Menu,
                navigationDescription = stringResource(R.string.action_menu),
            ) {
                TopBarAction(QuranIcons.Search, stringResource(R.string.action_search), comingSoon)
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { innerPadding ->
        val refresh = surahs.loadState.refresh
        when {
            surahs.itemCount > 0 -> SurahList(state, surahs, innerPadding, goToDetails, onOpenMushaf = comingSoon)
            refresh is LoadState.Error -> LoadError(refresh.error is IOException, surahs::retry, innerPadding)
            else -> HomeSkeleton(innerPadding)
        }
    }
}

@Composable
private fun SurahList(
    state: HomeState,
    surahs: LazyPagingItems<Surah>,
    innerPadding: PaddingValues,
    goToDetails: (Int) -> Unit,
    onOpenMushaf: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentPadding = PaddingValues(QuranSpacing.lg),
    ) {
        item {
            Column(
                modifier = Modifier.padding(bottom = QuranSpacing.xs),
                verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
            ) {
                Greeting(hasLastRead = state.lastRead != null)
                state.lastRead?.let { lastRead ->
                    LastReadCard(
                        surahNumber = lastRead.surahNumber,
                        surahName = lastRead.surahName,
                        position = stringResource(R.string.ayah_of, localizedDigits(lastRead.ayahNumber), localizedDigits(lastRead.ayahCount)),
                        progress = lastRead.ayahNumber.toFloat() / lastRead.ayahCount,
                        onContinue = { goToDetails(lastRead.surahNumber) },
                    )
                }
                MushafEntryCard(
                    title = stringResource(R.string.full_mushaf),
                    details = stringResource(R.string.full_mushaf_details),
                    action = state.lastRead?.let { stringResource(R.string.continue_from_page, localizedDigits(it.page)) }
                        ?: stringResource(R.string.open_mushaf),
                    onClick = onOpenMushaf,
                )
                SectionHeader(
                    title = stringResource(R.string.surahs),
                    note = stringResource(R.string.surah_count, localizedDigits(SURAH_COUNT)),
                )
            }
        }
        items(surahs.itemCount) { index ->
            val surah = surahs[index] ?: return@items
            SurahRow(
                number = surah.number ?: 0,
                name = surahTitle(surah),
                details = surahDetails(surah),
                onClick = { surah.number?.let(goToDetails) },
            )
        }
        when (surahs.loadState.append) {
            is LoadState.Loading -> item { SurahRowSkeleton() }
            is LoadState.Error -> item {
                Box(Modifier.fillMaxWidth().padding(QuranSpacing.lg), contentAlignment = Alignment.Center) {
                    QuranButton(
                        text = stringResource(R.string.action_retry),
                        onClick = surahs::retry,
                        type = QuranButtonType.Secondary,
                        size = QuranButtonSize.Medium,
                    )
                }
            }
            else -> {}
        }
    }
}

@Composable
private fun Greeting(hasLastRead: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(QuranSpacing.xs)) {
        Text(
            text = stringResource(R.string.asslamualaikum),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(if (hasLastRead) R.string.continue_where_you_stopped else R.string.choose_surah),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LoadError(offline: Boolean, onRetry: () -> Unit, innerPadding: PaddingValues) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        contentAlignment = Alignment.Center,
    ) {
        EmptyState(
            icon = if (offline) QuranIcons.Offline else QuranIcons.Info,
            title = stringResource(if (offline) R.string.offline_title else R.string.load_error_title),
            message = stringResource(if (offline) R.string.offline_message else R.string.load_error_message),
            actionText = stringResource(R.string.action_retry),
            onAction = onRetry,
            modifier = Modifier.verticalScroll(rememberScrollState()),
        )
    }
}

@Composable
private fun HomeSkeleton(innerPadding: PaddingValues) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState(), enabled = false)
            .padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.lg),
    ) {
        SkeletonBlock(180.dp, 32.dp)
        SkeletonBlock(0.dp, 160.dp, Modifier.fillMaxWidth().height(160.dp), MaterialTheme.shapes.large)
        SkeletonBlock(80.dp, 24.dp)
        Column { repeat(6) { SurahRowSkeleton() } }
    }
}
