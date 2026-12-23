package com.example.quran.common.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.quran.R
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.domain.model.DataError

@get:StringRes
val DataError.title: Int
    get() = when (this) {
        DataError.Offline -> R.string.offline_title
        DataError.Server -> R.string.server_error_title
        DataError.Other -> R.string.other_error_title
    }

@get:StringRes
val DataError.message: Int
    get() = when (this) {
        DataError.Offline -> R.string.offline_message
        DataError.Server -> R.string.server_error_message
        DataError.Other -> R.string.other_error_message
    }

@Composable
fun ErrorState(error: DataError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        EmptyState(
            icon = if (error == DataError.Offline) QuranIcons.Offline else QuranIcons.Info,
            title = stringResource(error.title),
            message = stringResource(error.message),
            actionText = stringResource(R.string.action_retry),
            onAction = onRetry,
            modifier = Modifier.verticalScroll(rememberScrollState()),
        )
    }
}
