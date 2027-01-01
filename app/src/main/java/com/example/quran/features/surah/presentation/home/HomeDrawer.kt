package com.example.quran.features.surah.presentation.home

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.QuranLogo
import com.example.quran.common.components.glassBarColor
import com.example.quran.common.components.quran.QuranMenuItem
import com.example.quran.core.settings.AppLanguage
import com.example.quran.core.settings.AppSettings
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.domain.model.Recitation
import com.example.quran.features.settings.presentation.label

enum class DrawerItem(@DrawableRes val icon: Int, @StringRes val label: Int) {
    Home(QuranIcons.Home, R.string.menu_home),
    Mushaf(QuranIcons.Mushaf, R.string.menu_mushaf),
    Bookmarks(QuranIcons.Bookmarks, R.string.menu_bookmarks),
    Language(QuranIcons.Language, R.string.language_and_numbers),
    Reciter(QuranIcons.Reciter, R.string.menu_reciter),
    Riwaya(QuranIcons.Riwaya, R.string.menu_riwaya),
    TextSize(QuranIcons.TextSize, R.string.text_size),
    Theme(QuranIcons.Theme, R.string.theme),
    About(QuranIcons.Info, R.string.menu_about),
}

@Composable
fun HomeDrawer(settings: AppSettings, recitation: Recitation?, onClick: (DrawerItem) -> Unit) {
    ModalDrawerSheet(
        modifier = Modifier.width(312.dp),
        drawerContainerColor = glassBarColor(),
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(QuranSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
        ) {
            Row(
                modifier = Modifier.padding(bottom = QuranSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuranLogo(48.dp)
                Text(
                    stringResource(R.string.holy_quran),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            DrawerItem.entries.forEach { item ->
                QuranMenuItem(
                    icon = item.icon,
                    label = stringResource(item.label),
                    onClick = { onClick(item) },
                    value = when (item) {
                        DrawerItem.Language -> settings.language.label
                        DrawerItem.Reciter -> recitation?.let { if (settings.language == AppLanguage.Arabic) it.reciter else it.englishReciter }
                        DrawerItem.Riwaya -> stringResource(settings.riwaya.label)
                        DrawerItem.Theme -> stringResource(settings.theme.label)
                        else -> null
                    },
                )
            }
        }
    }
}
