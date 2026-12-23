package com.example.quran.core

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.quran.R
import com.example.quran.common.navigation.MainNavHost

@Composable
fun QuranAppContent(appState: QuranAppState, mainViewModel: MainViewModel) {
    val isOffline by appState.isOffline.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val offlineMessage = stringResource(R.string.offline_title)

    LaunchedEffect(isOffline) {
        if (isOffline) snackbar.showSnackbar(offlineMessage, duration = SnackbarDuration.Long)
    }
    Box(Modifier.fillMaxSize()) {
        MainNavHost(appState, mainViewModel)
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding())
    }
}
