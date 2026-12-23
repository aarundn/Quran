package com.example.quran.common.navigation

import kotlinx.serialization.Serializable


const val LAST_READ_PAGE = 0

sealed interface Destination {


    @Serializable
    data object GetStarted:Destination
    @Serializable
    data object Home:Destination
    @Serializable
    data class Details(val surahId: Int, val ayah: Int = 1):Destination
    @Serializable
    data class Mushaf(val page: Int = LAST_READ_PAGE):Destination
    @Serializable
    data class MushafIndex(val page: Int):Destination
    @Serializable
    data object Language:Destination
    @Serializable
    data object Riwaya:Destination
    @Serializable
    data object Reciters:Destination
    @Serializable
    data object Theme:Destination
    @Serializable
    data object Player:Destination
    @Serializable
    data object Bookmarks:Destination
    @Serializable
    data object Search:Destination
    @Serializable
    data object About:Destination
    @Serializable
    data object Privacy:Destination
    @Serializable
    data object Sources:Destination

}