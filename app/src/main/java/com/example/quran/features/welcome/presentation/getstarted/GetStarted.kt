package com.example.quran.features.welcome.presentation.getstarted

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.CircleIcon
import com.example.quran.common.components.QuranIcon
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.BlueCard
import com.example.quran.core.ui.theme.LightColors
import com.example.quran.core.ui.theme.OnBlueCard
import com.example.quran.core.ui.theme.QuranSpacing
import kotlinx.coroutines.launch

enum class WelcomePage(@StringRes val title: Int, @StringRes val message: Int, @DrawableRes val image: Int) {
    Read(R.string.welcome_read, R.string.welcome_read_message, R.drawable.onboarding_mushaf),
    Listen(R.string.welcome_listen, R.string.welcome_listen_message, R.drawable.onboarding_listen),
    Prayer(R.string.welcome_prayer, R.string.welcome_prayer_message, R.drawable.onboarding_hearts),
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
            .background(BlueCard)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(pagerState, Modifier.weight(1f)) { WelcomePageContent(WelcomePage.entries[it]) }
        Row(
            modifier = Modifier.padding(QuranSpacing.xl),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(WelcomePage.entries.size) {
                val shown = it == page
                Box(Modifier.size(if (shown) 20.dp else 6.dp, 6.dp).background(OnBlueCard.copy(alpha = if (shown) 1f else 0.4f), CircleShape))
            }
        }
        ArrowButton(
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
            Column(
                modifier = Modifier.padding(start = QuranSpacing.xl, top = QuranSpacing.xl, end = QuranSpacing.xl),
                verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
            ) {
                QuranIcon(QuranIcons.Logo, tint = OnBlueCard, size = 48.dp)
                Text(
                    text = stringResource(page.title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = OnBlueCard,
                    modifier = Modifier.semantics { heading() },
                )
                Text(stringResource(page.message), style = MaterialTheme.typography.bodyLarge, color = OnBlueCard)
            }
            Image(
                painter = painterResource(page.image),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(maxOf(this@BoxWithConstraints.maxHeight * 0.6f, 200.dp))
                    .drawBehind {
                        drawCircle(OnBlueCard.copy(alpha = 0.07f), size.minDimension * 0.46f)
                        drawCircle(OnBlueCard.copy(alpha = 0.07f), size.minDimension * 0.33f)
                    },
            )
        }
    }
}

@Composable
private fun ArrowButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = CircleShape,
        color = LightColors.secondaryContainer,
        contentColor = LightColors.onSecondaryContainer,
    ) {
        Row(
            modifier = Modifier.padding(start = QuranSpacing.xl, top = 6.dp, end = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            // The icon points back in both directions of reading.
            CircleIcon(QuranIcons.Back, Modifier.rotate(180f), size = 44.dp, container = BlueCard, tint = OnBlueCard)
        }
    }
}
