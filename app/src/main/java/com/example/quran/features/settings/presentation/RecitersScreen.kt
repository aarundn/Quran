package com.example.quran.features.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.components.ErrorState
import com.example.quran.common.components.QuranSearchField
import com.example.quran.common.components.QuranTabs
import com.example.quran.common.components.QuranTopBar
import com.example.quran.common.components.SkeletonBlock
import com.example.quran.common.components.quran.ReciterRow
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.model.Riwaya
import com.example.quran.domain.model.SURAH_COUNT

@Composable
fun RecitersScreen(
    settings: AppSettings,
    onSelect: (Riwaya, id: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: RecitersViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    RecitersContent(state, settings, onSelect, viewModel::load, onBack)
}

@Composable
fun RecitersContent(
    state: RecitersState,
    settings: AppSettings,
    onSelect: (Riwaya, id: Int) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
) {
    var riwaya by rememberSaveable { mutableStateOf(settings.riwaya) }
    var query by rememberSaveable { mutableStateOf("") }
    val recitations = state.recitations(riwaya)
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface).imePadding()) {
        QuranTopBar(stringResource(R.string.choose_reciter), onBack)
        QuranTabs(Riwaya.entries.map { stringResource(it.label) }, riwaya.ordinal, { riwaya = Riwaya.entries[it] })
        when {
            recitations.isNotEmpty() -> {
                QuranSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = stringResource(R.string.search_reciter),
                    modifier = Modifier.padding(start = QuranSpacing.lg, end = QuranSpacing.lg, top = QuranSpacing.lg),
                )
                key(riwaya) {
                    ReciterList(recitations, query, settings.recitation(riwaya), onSelect = { onSelect(riwaya, it) })
                }
            }
            state.error != null -> ErrorState(state.error, onRetry)
            else -> Column(Modifier.padding(QuranSpacing.lg), verticalArrangement = Arrangement.spacedBy(QuranSpacing.md)) {
                repeat(6) { SkeletonBlock(0.dp, 72.dp, Modifier.fillMaxWidth().height(72.dp), MaterialTheme.shapes.large) }
            }
        }
    }
}

@Composable
private fun ReciterList(recitations: List<Recitation>, query: String, selectedId: Int, onSelect: (Int) -> Unit) {
    val found = remember(recitations, query) { recitations.filter { it.matches(query) } }
    val listState = rememberLazyListState(recitations.indexOfFirst { it.id == selectedId }.coerceAtLeast(0))
    LaunchedEffect(query) {
        if (query.isNotEmpty()) listState.scrollToItem(0)
    }
    if (found.isEmpty()) {
        Text(
            stringResource(R.string.no_reciter_found),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(QuranSpacing.xl),
        )
    }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = QuranSpacing.lg,
            end = QuranSpacing.lg,
            top = QuranSpacing.lg,
            bottom = QuranSpacing.lg + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        ),
        verticalArrangement = Arrangement.spacedBy(QuranSpacing.md),
    ) {
        items(found, key = { it.id }) { recitation ->
            val arabic = stringResource(R.string.language_code) == "ar"
            ReciterRow(
                name = if (arabic) recitation.reciter else recitation.englishReciter,
                details = recitationDetails(recitation, arabic),
                selected = recitation.id == selectedId,
                onSelect = { onSelect(recitation.id) },
            )
        }
    }
}

@Composable
private fun recitationDetails(recitation: Recitation, arabic: Boolean): String {
    val style = if (arabic) recitation.style else recitation.englishStyle
    val count = recitation.surahs.size
    if (count == SURAH_COUNT) return style
    return stringResource(
        R.string.surah_details,
        style,
        stringResource(R.string.part_of_surahs, localizedDigits(count), localizedDigits(SURAH_COUNT)),
    )
}
