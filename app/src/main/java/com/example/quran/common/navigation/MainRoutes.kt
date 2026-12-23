package com.example.quran.common.navigation

import kotlinx.serialization.Serializable


sealed interface Destination {


    @Serializable
    data object GetStarted:Destination
    @Serializable
    data object Home:Destination
    @Serializable
    data class Details(val surahId: Int, val ayah: Int = 1):Destination
    @Serializable
    data object Mushaf:Destination
    @Serializable
    data object Language:Destination
    @Serializable
    data object Riwaya:Destination
    @Serializable
    data object Theme:Destination

}