package com.example.quran.features.surah.presentation.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.ErrorState
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.SectionHeader
import com.example.quran.common.components.SkeletonBlock
import com.example.quran.common.components.SurahRowSkeleton
import com.example.quran.common.components.TopBarAction
import com.example.quran.common.components.quran.LastReadCard
import com.example.quran.common.components.quran.MushafEntryCard
import com.example.quran.common.components.quran.SurahRow
import com.example.quran.common.components.quran.TextSizeBottomSheet
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.features.player.presentation.PlayerBar
import com.example.quran.features.surah.presentation.components.surahDetails
import com.example.quran.features.surah.presentation.components.surahTitle
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    settings: AppSettings,
    onTextSizeChange: (AyahTextSize) -> Unit,
    goToDetails: (surah: Int, ayah: Int) -> Unit,
    goToMushaf: () -> Unit,
    goToLanguage: () -> Unit,
    goToRiwaya: () -> Unit,
    goToReciters: () -> Unit,
    goToTheme: () -> Unit,
    goToPlayer: () -> Unit,
    goToBookmarks: () -> Unit,
    goToAbout: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HomeContent(
        state, settings, viewModel::load, onTextSizeChange, goToDetails, goToMushaf, goToLanguage, goToRiwaya, goToReciters, goToTheme,
        bottomBar = { PlayerBar(onOpen = goToPlayer) },
        goToBookmarks = goToBookmarks,
        goToAbout = goToAbout,
    )
}

@Composable
fun HomeContent(
    state: HomeState,
    settings: AppSettings,
    onRetry: () -> Unit,
    onTextSizeChange: (AyahTextSize) -> Unit,
    goToDetails: (surah: Int, ayah: Int) -> Unit,
    goToMushaf: () -> Unit,
    goToLanguage: () -> Unit,
    goToRiwaya: () -> Unit,
    goToReciters: () -> Unit,
    goToTheme: () -> Unit,
    drawerState: DrawerState = rememberDrawerState(DrawerValue.Closed),
    bottomBar: @Composable () -> Unit = {},
    goToBookmarks: () -> Unit = {},
    goToAbout: () -> Unit = {},
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val comingSoonText = stringResource(R.string.coming_soon)
    var showTextSize by rememberSaveable { mutableStateOf(false) }
    // TODO: open search once its screen is built
    val comingSoon: () -> Unit = {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(comingSoonText)
        }
    }
    BackHandler(drawerState.isOpen) { scope.launch { drawerState.close() } }
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HomeDrawer(settings) { item ->
                scope.launch { drawerState.close() }
                when (item) {
                    DrawerItem.Home -> Unit
                    DrawerItem.Mushaf -> goToMushaf()
                    DrawerItem.Bookmarks -> goToBookmarks()
                    DrawerItem.Language -> goToLanguage()
                    DrawerItem.Riwaya -> goToRiwaya()
                    DrawerItem.Reciter -> goToReciters()
                    DrawerItem.TextSize -> showTextSize = true
                    DrawerItem.Theme -> goToTheme()
                    DrawerItem.About -> goToAbout()
                }
            }
        },
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.surface,
            topBar = {
                QuranTopBar(
                    title = stringResource(R.string.holy_quran),
                    onNavigationClick = { scope.launch { drawerState.open() } },
                    navigationIcon = QuranIcons.Menu,
                    navigationDescription = stringResource(R.string.action_menu),
                ) {
                    TopBarAction(QuranIcons.Search, stringResource(R.string.action_search), comingSoon)
                }
            },
            bottomBar = bottomBar,
            snackbarHost = { SnackbarHost(snackbar) },
        ) { innerPadding ->
            when {
                state.surahs.isNotEmpty() -> SurahList(state, innerPadding, goToDetails, onOpenMushaf = goToMushaf)
                state.error != null -> ErrorState(state.error, onRetry, Modifier.padding(innerPadding))
                else -> HomeSkeleton(innerPadding)
            }
        }
    }
    if (showTextSize) TextSizeBottomSheet(settings.textSize, onTextSizeChange, onDismiss = { showTextSize = false })
}

@Composable
private fun SurahList(
    state: HomeState,
    innerPadding: PaddingValues,
    goToDetails: (surah: Int, ayah: Int) -> Unit,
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
                        surahName = surahTitle(lastRead.surahName, lastRead.surahEnglishName),
                        position = stringResource(R.string.ayah_of, localizedDigits(lastRead.ayahNumber), localizedDigits(lastRead.ayahCount)),
                        progress = lastRead.ayahNumber.toFloat() / lastRead.ayahCount,
                        onContinue = { goToDetails(lastRead.surahNumber, lastRead.ayahNumber) },
                    )
                }
                MushafEntryCard(
                    title = stringResource(R.string.full_mushaf),
                    details = localizedDigits(stringResource(R.string.full_mushaf_details)),
                    action = state.lastRead?.let { stringResource(R.string.continue_from_page, localizedDigits(it.page)) }
                        ?: stringResource(R.string.open_mushaf),
                    onClick = onOpenMushaf,
                )
                SectionHeader(
                    title = stringResource(R.string.surahs),
                    note = stringResource(R.string.surah_count, localizedDigits(state.surahs.size)),
                )
            }
        }
        items(state.surahs, key = { it.number }) { surah ->
            SurahRow(
                number = surah.number,
                name = surahTitle(surah.name, surah.englishName),
                details = surahDetails(surah),
                onClick = { goToDetails(surah.number, 1) },
            )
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
