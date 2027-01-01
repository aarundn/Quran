package com.example.quran.common.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.example.quran.R

@Composable
fun AppName(height: Dp, modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(R.drawable.app_name),
        contentDescription = stringResource(R.string.app_name),
        tint = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.size(width = height * 1.75f, height = height),
    )
}
