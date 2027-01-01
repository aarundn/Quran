package com.example.quran.features.search.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.EmptyState
import com.example.quran.common.components.QuranButton
import com.example.quran.common.components.QuranButtonSize
import com.example.quran.common.components.QuranButtonType
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.QuranScaffold
import com.example.quran.common.components.QuranSearchField
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.SectionHeader
import com.example.quran.common.components.glass
import com.example.quran.common.components.glassRow
import com.example.quran.common.components.message
import com.example.quran.common.components.quran.AyahText
import com.example.quran.common.components.quran.SurahRow
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.common.components.title
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.AyahTextSize
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.AyahMatch
import com.example.quran.domain.model.DataError
import com.example.quran.features.surah.presentation.components.surahDetails
import com.example.quran.features.surah.presentation.components.surahTitle

@Composable
fun SearchScreen(
    textSize: AyahTextSize,
    onOpenAyah: (surah: Int, ayah: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val results by viewModel.results.collectAsStateWithLifecycle()
    val recent by viewModel.recent.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(query) { viewModel.search(query) }
    SearchContent(
        query = query,
        onQueryChange = { query = it },
        results = results,
        recent = recent,
        textSize = textSize,
        onSearch = viewModel::saveSearch,
        onClearRecent = viewModel::clearRecent,
        onOpenAyah = { surah, ayah ->
            viewModel.saveSearch()
            onOpenAyah(surah, ayah)
        },
        onBack = onBack,
        onRetry = viewModel::load,
    )
}

@Composable
fun SearchContent(
    query: String,
    onQueryChange: (String) -> Unit,
    results: SearchResults?,
    recent: List<String>,
    textSize: AyahTextSize,
    onSearch: () -> Unit,
    onClearRecent: () -> Unit,
    onOpenAyah: (surah: Int, ayah: Int) -> Unit,
    onBack: () -> Unit,
    onRetry: () -> Unit = {},
) {
    val focus = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    LaunchedEffect(Unit) { if (query.isEmpty()) focus.requestFocus() }
    QuranScaffold(
        topBar = {
            Column {
                QuranTopBar(stringResource(R.string.action_search), onBack)
                QuranSearchField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = stringResource(R.string.search_quran),
                    modifier = Modifier.padding(horizontal = QuranSpacing.lg, vertical = QuranSpacing.sm).focusRequester(focus),
                    onSearch = {
                        focusManager.clearFocus()
                        onSearch()
                    },
                )
            }
        },
    ) { innerPadding ->
        val modifier = Modifier.fillMaxSize().padding(innerPadding).imePadding()
        when {
            query.isBlank() -> if (recent.isNotEmpty()) RecentList(recent, onQueryChange, onClearRecent, modifier)
            results == null -> Unit
            results.isEmpty -> EmptyState(
                icon = QuranIcons.Search,
                title = stringResource(R.string.no_results_title),
                message = stringResource(R.string.no_results_message),
                actionText = stringResource(R.string.clear_search),
                onAction = {
                    onQueryChange("")
                    focus.requestFocus()
                },
                modifier = modifier,
                actionType = QuranButtonType.Secondary,
            )
            else -> ResultList(results, textSize, onOpenAyah, onRetry, modifier)
        }
    }
}

@Composable
private fun RecentList(recent: List<String>, onSelect: (String) -> Unit, onClear: () -> Unit, modifier: Modifier) {
    LazyColumn(modifier, contentPadding = PaddingValues(QuranSpacing.lg)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionHeader(stringResource(R.string.recent_searches), Modifier.weight(1f))
                QuranButton(stringResource(R.string.action_clear), onClear, type = QuranButtonType.Text, size = QuranButtonSize.Medium)
            }
        }
        itemsIndexed(recent, key = { _, search -> search }) { index, search ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassRow(first = index == 0, last = index == recent.lastIndex)
                    .clickable(role = Role.Button) { onSelect(search) }
                    .heightIn(min = 48.dp)
                    .padding(horizontal = QuranSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuranIcon(QuranIcons.History, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
                Text(search, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun ResultList(
    results: SearchResults,
    textSize: AyahTextSize,
    onOpen: (surah: Int, ayah: Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier,
) {
    LazyColumn(modifier, contentPadding = PaddingValues(QuranSpacing.lg)) {
        if (results.surahs.isNotEmpty()) {
            item { SectionHeader(stringResource(R.string.surahs), Modifier.padding(bottom = QuranSpacing.md), note = resultCount(results.surahs.size)) }
            itemsIndexed(results.surahs, key = { _, surah -> surah.number }) { index, surah ->
                SurahRow(
                    number = surah.number,
                    name = surahTitle(surah.name, surah.englishName),
                    details = surahDetails(surah),
                    onClick = { onOpen(surah.number, 1) },
                    first = index == 0,
                    last = index == results.surahs.lastIndex,
                )
            }
        }
        if (results.loading) {
            item {
                Box(Modifier.fillMaxWidth().padding(QuranSpacing.lg), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
        }
        if (results.error != null) {
            item {
                EmptyState(
                    icon = if (results.error == DataError.Offline) QuranIcons.Offline else QuranIcons.Info,
                    title = stringResource(results.error.title),
                    message = stringResource(results.error.message),
                    actionText = stringResource(R.string.action_retry),
                    onAction = onRetry,
                )
            }
        }
        if (results.ayahs.isNotEmpty()) {
            item {
                SectionHeader(stringResource(R.string.ayahs), Modifier.padding(vertical = QuranSpacing.md), note = resultCount(results.ayahs.size))
            }
            items(results.ayahs, key = { "${it.surah.number}:${it.ayah.number}" }) { match ->
                AyahResult(match, textSize, onClick = { onOpen(match.surah.number, match.ayah.number) })
            }
        }
    }
}

@Composable
private fun AyahResult(match: AyahMatch, textSize: AyahTextSize, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(bottom = QuranSpacing.md)
            .fillMaxWidth()
            .glass()
            .clickable(onClick = onClick)
            .padding(QuranSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
    ) {
        Text(
            stringResource(
                R.string.ayah_reference,
                surahTitle(match.surah.name, match.surah.englishName),
                localizedDigits(match.ayah.number),
            ),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        AyahText(match.ayah.text, textSize, highlighted = match.words)
    }
}

@Composable
private fun resultCount(count: Int) = pluralStringResource(R.plurals.result_count, count, localizedDigits(count))
