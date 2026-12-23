package com.example.quran.features

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.quran.core.ui.theme.QuranTheme
import com.example.quran.features.about.presentation.AboutContent
import com.example.quran.features.about.presentation.PrivacyScreen
import com.example.quran.features.about.presentation.SourcesScreen

@Preview(name = "About", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun AboutPreview() = QuranTheme { AboutContent("1.0", {}, {}, {}, {}, {}) }

@Preview(name = "Privacy", locale = "ar", widthDp = 390, heightDp = 844)
@Composable
fun PrivacyPreview() = QuranTheme { PrivacyScreen {} }

@Preview(name = "Sources", locale = "ar", widthDp = 390, heightDp = 1200)
@Composable
fun SourcesPreview() = QuranTheme { SourcesScreen {} }
