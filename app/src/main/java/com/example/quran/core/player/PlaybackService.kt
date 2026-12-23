package com.example.quran.core.player

import android.app.PendingIntent
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.example.quran.R
import com.example.quran.core.ui.icons.QuranIcons
import com.example.quran.core.ui.theme.BlueCard
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

private val repeatCommand = SessionCommand("com.example.quran.REPEAT_AYAH", Bundle.EMPTY)
private val closeCommand = SessionCommand("com.example.quran.CLOSE", Bundle.EMPTY)

/** Plays while the app is in the background, with controls in the notification and on the lock screen. */
@OptIn(UnstableApi::class)
@AndroidEntryPoint
class PlaybackService : MediaSessionService() {

    @Inject lateinit var backgroundPlayer: BackgroundPlayer
    private val scope = MainScope()
    private var session: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        setMediaNotificationProvider(NotificationProvider(this))
        val builder = MediaSession.Builder(this, recitationExoPlayer(this))
            .setCallback(SessionCallback())
            .setCustomLayout(buttons(repeating = false))
        packageManager.getLaunchIntentForPackage(packageName)?.let {
            builder.setSessionActivity(PendingIntent.getActivity(this, 0, it, PendingIntent.FLAG_IMMUTABLE))
        }
        session = builder.build()
        scope.launch {
            backgroundPlayer.repeating.collect { session?.setCustomLayout(buttons(it)) }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = session

    override fun onDestroy() {
        scope.cancel()
        session?.run {
            player.release()
            release()
        }
        session = null
        super.onDestroy()
    }

    // Android adds previous, play and next itself.
    private fun buttons(repeating: Boolean): List<CommandButton> = listOf(
        CommandButton.Builder(CommandButton.ICON_UNDEFINED)
            .setCustomIconResId(if (repeating) R.drawable.ic_repeat_on else QuranIcons.Repeat)
            .setDisplayName(getString(if (repeating) R.string.stop_repeating else R.string.repeat_ayah))
            .setSessionCommand(repeatCommand)
            .build(),
        CommandButton.Builder(CommandButton.ICON_UNDEFINED)
            .setCustomIconResId(QuranIcons.Close)
            .setDisplayName(getString(R.string.action_close))
            .setSessionCommand(closeCommand)
            .build(),
    )

    private inner class SessionCallback : MediaSession.Callback {
        override fun onConnect(session: MediaSession, controller: MediaSession.ControllerInfo): MediaSession.ConnectionResult =
            MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(
                    MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon().add(repeatCommand).add(closeCommand).build()
                )
                .build()

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            when (customCommand) {
                repeatCommand -> scope.launch {
                    backgroundPlayer.toggleRepeat()?.let { Toast.makeText(this@PlaybackService, it, Toast.LENGTH_SHORT).show() }
                }
                closeCommand -> backgroundPlayer.stop()
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }
    }

    /** Colors the small icon. The rest takes its colors from the artwork of the recitation. */
    private class NotificationProvider(context: Context) : DefaultMediaNotificationProvider(context) {
        override fun addNotificationActions(
            mediaSession: MediaSession,
            mediaButtons: ImmutableList<CommandButton>,
            builder: NotificationCompat.Builder,
            actionFactory: MediaNotification.ActionFactory,
        ): IntArray {
            builder.setColor(BlueCard.toArgb())
            return super.addNotificationActions(mediaSession, mediaButtons, builder, actionFactory)
        }
    }
}
