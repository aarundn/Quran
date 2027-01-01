package com.example.quran.features.about.presentation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.quran.R
import com.example.quran.common.components.AppName
import com.example.quran.common.components.QuranIcon
import com.example.quran.common.components.QuranLogo
import com.example.quran.common.components.openLink
import com.example.quran.common.components.glass
import com.example.quran.common.components.quran.localizedDigits
import com.example.quran.common.components.shareText
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.QuranSpacing
import com.example.quran.features.settings.presentation.SettingsPage

@Composable
fun AboutScreen(goToPrivacy: () -> Unit, goToSources: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val version = remember(context) { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
    val storePage = "https://play.google.com/store/apps/details?id=${context.packageName}"
    val shareMessage = stringResource(R.string.share_app_message, storePage)
    AboutContent(
        version = version,
        onRate = { if (!context.openLink("market://details?id=${context.packageName}")) context.openLink(storePage) },
        onShare = { context.shareText(shareMessage) },
        onPrivacy = goToPrivacy,
        onSources = goToSources,
        onBack = onBack,
    )
}

@Composable
fun AboutContent(
    version: String,
    onRate: () -> Unit,
    onShare: () -> Unit,
    onPrivacy: () -> Unit,
    onSources: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography
    SettingsPage(stringResource(R.string.menu_about), onBack) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = QuranSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(QuranSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            QuranLogo(96.dp)
            AppName(64.dp)
            Text(stringResource(R.string.app_version, localizedDigits(version)), style = type.bodyMedium, color = colors.onSurfaceVariant)
            Text(stringResource(R.string.about_app), style = type.bodyLarge, color = colors.onSurface, textAlign = TextAlign.Center)
            Text(stringResource(R.string.dedication), style = type.titleMedium, color = colors.primary, textAlign = TextAlign.Center)
        }
        // TODO: add a contact entry once there is an address for it
        Column(Modifier.glass()) {
            AboutRow(QuranIcons.StarFrame, stringResource(R.string.rate_app), onRate)
            AboutRow(QuranIcons.Share, stringResource(R.string.share_app), onShare)
        }
        Column(Modifier.glass()) {
            AboutRow(QuranIcons.Privacy, stringResource(R.string.privacy), onPrivacy)
            AboutRow(QuranIcons.Book, stringResource(R.string.sources), onSources)
        }
    }
}

@Composable
private fun AboutRow(@DrawableRes icon: Int, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = QuranSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(QuranSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        QuranIcon(icon)
        Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        QuranIcon(QuranIcons.Forward, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
    }
}
