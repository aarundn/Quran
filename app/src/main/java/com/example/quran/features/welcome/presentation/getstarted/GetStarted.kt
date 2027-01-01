package com.example.quran.features.welcome.presentation.getstarted

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.QuranButton
import com.example.quran.common.components.StretchedTitle
import com.example.quran.common.components.screenLight
import com.example.quran.core.ui.theme.QuranSpacing
import kotlinx.coroutines.launch

enum class WelcomePage(@StringRes val title: Int, @StringRes val message: Int) {
    Read(R.string.welcome_read, R.string.welcome_read_message),
    Listen(R.string.welcome_listen, R.string.welcome_listen_message),
    Prayer(R.string.welcome_prayer, R.string.welcome_prayer_message),
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GetStartedScreen(
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
    pagerState: PagerState = rememberPagerState { WelcomePage.entries.size },
) {
    val scope = rememberCoroutineScope()
    val page = pagerState.currentPage
    val isLast = page == WelcomePage.entries.lastIndex
    fun goTo(page: Int) {
        scope.launch { pagerState.animateScrollToPage(page) }
    }
    BackHandler(enabled = page > 0) { goTo(page - 1) }
    Column(
        modifier = modifier
            .fillMaxSize()
            .screenLight()
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(pagerState, Modifier.weight(1f)) { WelcomePageContent(WelcomePage.entries[it]) }
        Row(
            modifier = Modifier.padding(vertical = QuranSpacing.xl),
            horizontalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
        ) {
            repeat(WelcomePage.entries.size) {
                val shown = it == page
                Box(
                    Modifier
                        .size(if (shown) 24.dp else 8.dp, 8.dp)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = if (shown) 1f else 0.3f), CircleShape)
                )
            }
        }
        QuranButton(
            text = stringResource(if (isLast) R.string.start_reading else R.string.action_next),
            onClick = { if (isLast) onStart() else goTo(page + 1) },
            modifier = Modifier.fillMaxWidth().padding(start = QuranSpacing.xl, end = QuranSpacing.xl, bottom = QuranSpacing.xl),
        )
    }
}

@Composable
private fun WelcomePageContent(page: WelcomePage) {
    BoxWithConstraints {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            WelcomeArt(page, Modifier.fillMaxWidth().height(minOf(this@BoxWithConstraints.maxWidth * 1.08f, this@BoxWithConstraints.maxHeight * 0.64f)))
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = QuranSpacing.xl, top = QuranSpacing.xl, end = QuranSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StretchedTitle(stringResource(page.title), MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
                Text(
                    text = stringResource(page.message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (page == WelcomePage.Prayer) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                )
            }
            // Leaves the same space below the text as above it.
            Spacer(Modifier)
        }
    }
}
