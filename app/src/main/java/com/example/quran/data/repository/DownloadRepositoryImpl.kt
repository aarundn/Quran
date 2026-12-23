package com.example.quran.data.repository

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import com.example.quran.data.utils.resultOf
import com.example.quran.domain.model.DataResult
import com.example.quran.domain.model.DownloadState
import com.example.quran.domain.model.Recitation
import com.example.quran.domain.repository.DownloadRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

private const val PROGRESS_INTERVAL_MS = 500L

/** Uses the download manager of Android, which goes on when the app is closed and after a lost connection. */
class DownloadRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : DownloadRepository {

    private val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    private val changes = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun state(recitation: Recitation, surah: Int): Flow<DownloadState> = changes.transformLatest<Int, DownloadState> {
        while (true) {
            val state = downloadState(entries()[recitation.audioUrl(surah)], file(recitation, surah).exists())
            emit(state)
            if (state !is DownloadState.Downloading) break
            delay(PROGRESS_INTERVAL_MS)
        }
    }.distinctUntilChanged().flowOn(Dispatchers.IO)

    override suspend fun download(recitation: Recitation, surah: Int, title: String): DataResult<Unit> =
        withContext(Dispatchers.IO) {
            resultOf {
                // The manager would save the new file under another name next to an old one.
                remove(recitation, surah)
                manager.enqueue(
                    DownloadManager.Request(Uri.parse(recitation.audioUrl(surah)))
                        .setTitle(title)
                        .setDestinationInExternalFilesDir(context, folder(recitation), fileName(surah))
                )
                changes.update { it + 1 }
            }
        }

    override suspend fun delete(recitation: Recitation, surah: Int): DataResult<Unit> = withContext(Dispatchers.IO) {
        resultOf {
            remove(recitation, surah)
            changes.update { it + 1 }
        }
    }

    override suspend fun downloadedFiles(recitation: Recitation): Map<Int, File> = withContext(Dispatchers.IO) {
        val entries = entries()
        recitation.surahs.associateWith { file(recitation, it) }.filter { (surah, file) ->
            downloadState(entries[recitation.audioUrl(surah)], file.exists()) == DownloadState.Downloaded
        }
    }

    private fun remove(recitation: Recitation, surah: Int) {
        entries()[recitation.audioUrl(surah)]?.let { manager.remove(it.id) }
        file(recitation, surah).delete()
    }

    private fun entries(): Map<String, DownloadEntry> = buildMap {
        manager.query(DownloadManager.Query())?.use { cursor ->
            val id = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)
            val url = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_URI)
            val status = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
            val done = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
            val total = cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
            while (cursor.moveToNext()) {
                put(
                    cursor.getString(url),
                    DownloadEntry(cursor.getLong(id), cursor.getInt(status), cursor.getLong(done), cursor.getLong(total)),
                )
            }
        }
    }

    private fun folder(recitation: Recitation) = "recitations/${recitation.id}"

    private fun fileName(surah: Int) = "$surah.mp3"

    private fun file(recitation: Recitation, surah: Int) =
        File(context.getExternalFilesDir(folder(recitation)), fileName(surah))
}

internal data class DownloadEntry(val id: Long, val status: Int, val done: Long, val total: Long)

// The file exists from the start of the download, so it is complete only when the manager says so or has forgotten it.
internal fun downloadState(entry: DownloadEntry?, fileExists: Boolean): DownloadState = when {
    entry == null || entry.status == DownloadManager.STATUS_SUCCESSFUL ->
        if (fileExists) DownloadState.Downloaded else DownloadState.NotDownloaded
    entry.status == DownloadManager.STATUS_FAILED -> DownloadState.Failed
    else -> DownloadState.Downloading(if (entry.total > 0) (entry.done * 100 / entry.total).toInt() else null)
}
