package com.example.quran.common.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing

/**
 * Top bar of every screen. Pass [QuranIcons.Menu] on the home screen and keep the default back
 * arrow elsewhere. Search and text size go into [actions], for example with [TopBarAction].
 */
@Composable
fun QuranTopBar(
    title: String,
    onNavigationClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes navigationIcon: Int = QuranIcons.Back,
    navigationDescription: String = stringResource(R.string.action_back),
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .heightIn(min = 56.dp)
            .padding(horizontal = QuranSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuranIconButton(navigationIcon, navigationDescription, onNavigationClick)
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = QuranSpacing.xs)
                .semantics { heading() },
        )
        actions()
    }
}

@Composable
fun TopBarAction(@DrawableRes icon: Int, contentDescription: String, onClick: () -> Unit) {
    QuranIconButton(icon, contentDescription, onClick)
}
