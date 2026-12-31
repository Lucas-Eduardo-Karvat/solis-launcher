package com.lucas.solis.core.data

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.lucas.solis.core.model.ActiveMediaSessionInfo
import com.lucas.solis.core.model.AppNotificationBadge
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.lang.ref.WeakReference

/**
 * Process-local reactive bus connecting [SolisNotificationListener] to the launcher UI
 * with 100% on-device privacy (zero data leaves the device).
 */
object NotificationRepositoryBus {
    private val _badges = MutableStateFlow<Map<String, AppNotificationBadge>>(emptyMap())
    val badges: StateFlow<Map<String, AppNotificationBadge>> = _badges.asStateFlow()

    private val _activeMedia = MutableStateFlow<ActiveMediaSessionInfo?>(null)
    val activeMedia: StateFlow<ActiveMediaSessionInfo?> = _activeMedia.asStateFlow()

    @Volatile
    private var activeControllerRef: WeakReference<MediaController>? = null

    internal fun updateBadges(map: Map<String, AppNotificationBadge>) {
        _badges.value = map
    }

    internal fun updateActiveMedia(info: ActiveMediaSessionInfo?, controller: MediaController?) {
        activeControllerRef = controller?.let { WeakReference(it) }
        _activeMedia.value = info
    }

    fun toggleMediaPlayPause(): Boolean {
        val ctrl = activeControllerRef?.get() ?: return false
        val state = ctrl.playbackState?.state
        return runCatching {
            if (state == PlaybackState.STATE_PLAYING) {
                ctrl.transportControls.pause()
            } else {
                ctrl.transportControls.play()
            }
            true
        }.getOrDefault(false)
    }

    fun skipMediaNext(): Boolean {
        val ctrl = activeControllerRef?.get() ?: return false
        return runCatching {
            ctrl.transportControls.skipToNext()
            true
        }.getOrDefault(false)
    }

    fun hasNotificationAccess(context: Context): Boolean = runCatching {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners",
        ).orEmpty()
        enabled.contains(context.packageName)
    }.getOrDefault(false)

    fun openNotificationAccessSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}

/**
 * Opt-in local Android NotificationListenerService powering:
 * 1) Discreet inline notification count & 1-line preview badges on favorite apps.
 * 2) Compact media mini-player controls under the Home clock via [MediaSessionManager].
 */
class SolisNotificationListener : NotificationListenerService() {

    private var observedController: MediaController? = null

    private val mediaControllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            refreshMediaSession()
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            refreshMediaSession()
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener {
            refreshMediaSession()
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        refreshAllNotifications()
        registerMediaListener()
        refreshMediaSession()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        unregisterMediaListener()
        NotificationRepositoryBus.updateBadges(emptyMap())
        NotificationRepositoryBus.updateActiveMedia(null, null)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshAllNotifications()
        refreshMediaSession()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshAllNotifications()
        refreshMediaSession()
    }

    private fun refreshAllNotifications() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val counts = LinkedHashMap<String, Int>()
        val previews = LinkedHashMap<String, String>()

        for (sbn in active) {
            val pkg = sbn.packageName ?: continue
            if (pkg == packageName) continue
            val notif = sbn.notification ?: continue
            val flags = notif.flags
            if ((flags and Notification.FLAG_ONGOING_EVENT) != 0) continue
            if ((flags and Notification.FLAG_GROUP_SUMMARY) != 0) continue

            counts[pkg] = (counts[pkg] ?: 0) + 1
            if (!previews.containsKey(pkg)) {
                val extras = notif.extras
                val text = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
                val title = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val snippet = when {
                    text.isNotEmpty() -> text
                    title.isNotEmpty() -> title
                    else -> ""
                }.replace("\n", " ").take(48)
                if (snippet.isNotEmpty()) {
                    previews[pkg] = snippet
                }
            }
        }

        val badges = counts.mapValues { (pkg, count) ->
            AppNotificationBadge(
                count = count,
                previewText = previews[pkg],
            )
        }
        NotificationRepositoryBus.updateBadges(badges)
    }

    private fun registerMediaListener() {
        runCatching {
            val msm = getSystemService(MediaSessionManager::class.java) ?: return
            val comp = ComponentName(this, SolisNotificationListener::class.java)
            msm.addOnActiveSessionsChangedListener(sessionsChangedListener, comp)
        }
    }

    private fun unregisterMediaListener() {
        runCatching {
            observedController?.unregisterCallback(mediaControllerCallback)
            observedController = null
            val msm = getSystemService(MediaSessionManager::class.java) ?: return
            msm.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        }
    }

    private fun refreshMediaSession() {
        val msm = getSystemService(MediaSessionManager::class.java) ?: return
        val comp = ComponentName(this, SolisNotificationListener::class.java)
        val controllers = runCatching { msm.getActiveSessions(comp) }.getOrNull().orEmpty()
        val chosen = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PAUSED
        }

        if (observedController?.sessionToken != chosen?.sessionToken) {
            runCatching { observedController?.unregisterCallback(mediaControllerCallback) }
            observedController = chosen
            runCatching { chosen?.registerCallback(mediaControllerCallback) }
        }

        if (chosen == null) {
            NotificationRepositoryBus.updateActiveMedia(null, null)
            return
        }

        val meta = chosen.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)?.trim().orEmpty()
        val artist = (meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST))?.trim().orEmpty()
        if (title.isEmpty() && artist.isEmpty()) {
            NotificationRepositoryBus.updateActiveMedia(null, null)
            return
        }
        val isPlaying = chosen.playbackState?.state == PlaybackState.STATE_PLAYING
        NotificationRepositoryBus.updateActiveMedia(
            info = ActiveMediaSessionInfo(
                title = title.ifEmpty { artist },
                artist = if (title.isNotEmpty()) artist else "",
                packageName = chosen.packageName.orEmpty(),
                isPlaying = isPlaying,
            ),
            controller = chosen,
        )
    }
}
