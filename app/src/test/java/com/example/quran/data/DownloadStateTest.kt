package com.example.quran.data

import android.app.DownloadManager
import com.example.quran.data.repository.DownloadEntry
import com.example.quran.data.repository.downloadState
import com.example.quran.domain.model.DownloadState
import org.junit.Assert.assertEquals
import org.junit.Test

class DownloadStateTest {

    @Test
    fun aFileIsNotCompleteWhileItDownloads() {
        assertEquals(DownloadState.Downloading(40), downloadState(entry(DownloadManager.STATUS_RUNNING, 40, 100), fileExists = true))
        assertEquals(DownloadState.Downloading(null), downloadState(entry(DownloadManager.STATUS_PENDING, 0, -1), fileExists = false))
    }

    @Test
    fun aFinishedFileStaysDownloadedWhenTheManagerForgetsIt() {
        assertEquals(DownloadState.Downloaded, downloadState(entry(DownloadManager.STATUS_SUCCESSFUL, 100, 100), fileExists = true))
        assertEquals(DownloadState.Downloaded, downloadState(null, fileExists = true))
    }

    @Test
    fun aDeletedFileCanBeDownloadedAgain() {
        assertEquals(DownloadState.NotDownloaded, downloadState(entry(DownloadManager.STATUS_SUCCESSFUL, 100, 100), fileExists = false))
        assertEquals(DownloadState.Failed, downloadState(entry(DownloadManager.STATUS_FAILED, 0, 100), fileExists = false))
    }

    private fun entry(status: Int, done: Long, total: Long) = DownloadEntry(1, status, done, total)
}
