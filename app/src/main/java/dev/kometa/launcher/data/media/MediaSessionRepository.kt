package dev.kometa.launcher.data.media

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import dev.kometa.launcher.domain.model.MediaSnapshot
import dev.kometa.launcher.domain.repository.MediaControls
import dev.kometa.launcher.domain.repository.MediaRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicReference

class KometaNotificationListener : android.service.notification.NotificationListenerService()

class MediaSessionRepository(context: Context) : MediaRepository, MediaControls {
    private val appContext = context.applicationContext
    private val component = ComponentName(appContext, KometaNotificationListener::class.java)
    private val current = AtomicReference<MediaController?>(null)

    override fun observe(): Flow<MediaSnapshot?> = callbackFlow {
        val manager = appContext.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        if (manager == null) {
            trySend(null)
            awaitClose { }
            return@callbackFlow
        }
        var listener: MediaSessionManager.OnActiveSessionsChangedListener? = null
        val handler = Handler(Looper.getMainLooper())

        fun publish() {
            trySend(current.get()?.toSnapshot())
        }

        fun attach(): Boolean {
            if (listener != null) return true
            return try {
                val created = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
                    current.set(controllers.orEmpty().firstOrNull())
                    publish()
                }
                manager.addOnActiveSessionsChangedListener(created, component, handler)
                listener = created
                current.set(manager.getActiveSessions(component).firstOrNull())
                publish()
                true
            } catch (error: SecurityException) {
                trySend(null)
                false
            }
        }

        val retry = launch {
            while (isActive && !attach()) {
                delay(2_000)
            }
        }
        val ticker = launch {
            while (isActive) {
                delay(1_000)
                if (current.get() != null) publish()
            }
        }
        awaitClose {
            retry.cancel()
            ticker.cancel()
            listener?.let { active ->
                runCatching { manager.removeOnActiveSessionsChangedListener(active) }
            }
            current.set(null)
        }
    }

    override fun toggle() {
        val controller = current.get() ?: return
        val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        if (playing) controller.transportControls.pause() else controller.transportControls.play()
    }

    override fun next() {
        current.get()?.transportControls?.skipToNext()
    }

    override fun previous() {
        current.get()?.transportControls?.skipToPrevious()
    }

    private fun MediaController.toSnapshot(): MediaSnapshot {
        val meta = metadata
        val state = playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)?.takeIf { it.isNotBlank() } ?: "Без названия"
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty()
        return MediaSnapshot(
            title = title,
            artist = artist.ifBlank { "Неизвестный исполнитель" },
            playing = state?.state == PlaybackState.STATE_PLAYING,
            positionMs = state?.position?.coerceAtLeast(0L) ?: 0L,
            durationMs = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L,
        )
    }
}
