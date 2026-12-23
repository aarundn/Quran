package com.example.quran.domain.model

sealed interface DownloadState {
    data object NotDownloaded : DownloadState

    /** [percent] is null until the download starts, such as while there is no connection. */
    data class Downloading(val percent: Int?) : DownloadState
    data object Downloaded : DownloadState
    data object Failed : DownloadState
}
