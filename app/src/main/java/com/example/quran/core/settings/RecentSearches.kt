package com.example.quran.core.settings

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

private const val RECENT = "recent"
private const val MAX_RECENT = 8

@Singleton
class RecentSearches @Inject constructor(@ApplicationContext context: Context) {

    private val preferences = context.getSharedPreferences("searches", Context.MODE_PRIVATE)
    private val _searches = MutableStateFlow(preferences.getString(RECENT, null).orEmpty().lines().filter { it.isNotBlank() })
    val searches = _searches.asStateFlow()

    fun add(query: String) {
        val search = query.trim()
        if (search.isNotEmpty()) save((listOf(search) + (_searches.value - search)).take(MAX_RECENT))
    }

    fun clear() = save(emptyList())

    private fun save(searches: List<String>) {
        _searches.value = searches
        preferences.edit { putString(RECENT, searches.joinToString("\n")) }
    }
}
