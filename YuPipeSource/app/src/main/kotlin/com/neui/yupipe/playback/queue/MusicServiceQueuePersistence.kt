/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.playback.queue

import com.neui.yupipe.playback.MusicService
import com.neui.yupipe.playback.audio.abandonAudioFocus

import androidx.media3.common.MediaItem
import com.neui.yupipe.extensions.currentMetadata
import com.neui.yupipe.extensions.mediaItems
import com.neui.yupipe.models.MediaMetadata
import com.neui.yupipe.models.PersistPlayerState
import com.neui.yupipe.models.PersistQueue
import com.neui.yupipe.playback.queues.Queue
import com.neui.yupipe.utils.dataStore
import java.io.Serializable

internal fun MusicService.createQueuePersistenceStore(): QueuePersistenceStore {
    val service = this
    return QueuePersistenceStore(
        filesDir = filesDir,
        dataStore = dataStore,
        scope = scope,
        database = database,
        delegate = object : QueuePersistenceStore.Delegate {
            override fun isRestoringPersistentState(): Boolean =
                service.isRestoringPersistentState

            override fun getSaveSnapshot(): QueueSaveSnapshot? {
                if (service.isRestoringPersistentState || service.player.mediaItemCount == 0) return null
                return QueueSaveSnapshot(
                    currentQueue = service.currentQueue,
                    queueTitle = service.queueTitle,
                    mediaItems = service.player.mediaItems,
                    currentMediaItemIndex = service.player.currentMediaItemIndex,
                    currentPosition = service.player.currentPosition,
                    playWhenReady = service.player.playWhenReady,
                    repeatMode = service.player.repeatMode,
                    shuffleModeEnabled = service.player.shuffleModeEnabled,
                    volume = service.playerVolume.value,
                    playbackState = service.player.playbackState,
                )
            }

            override fun applyInitialQueue(
                continuationQueue: Queue,
                title: String?,
                items: List<MediaItem>,
                startIndex: Int,
                positionMs: Long,
            ) {
                service.currentQueue = continuationQueue
                service.queueTitle = title
                service.player.setMediaItems(items, startIndex, positionMs)
                service.player.prepare()
                service.player.playWhenReady = false
                service.currentMediaMetadata.value = service.player.currentMetadata
                service.updateNotification()
            }

            override fun applyBackfillItems(
                leadingItems: List<MediaItem>,
                trailingItems: List<MediaItem>,
            ) {
                if (leadingItems.isNotEmpty()) {
                    service.player.addMediaItems(0, leadingItems)
                }
                if (trailingItems.isNotEmpty()) {
                    service.player.addMediaItems(trailingItems)
                }
            }

            override fun getMediaItemCount(): Int =
                service.player.mediaItemCount

            override fun applyPlayerState(
                playerState: PersistPlayerState,
                restoredQueue: Boolean,
            ) {
                service.player.repeatMode = playerState.repeatMode
                service.player.shuffleModeEnabled = playerState.shuffleModeEnabled
                service.playerVolume.value = playerState.volume.coerceIn(0f, 1f)

                if (service.player.mediaItemCount > 0) {
                    val index =
                        when {
                            restoredQueue -> {
                                service.player.currentMediaItemIndex.coerceIn(0, service.player.mediaItemCount - 1)
                            }
                            playerState.currentMediaItemIndex in 0 until service.player.mediaItemCount -> {
                                playerState.currentMediaItemIndex
                            }
                            else -> {
                                service.player.currentMediaItemIndex.coerceIn(0, service.player.mediaItemCount - 1)
                            }
                        }
                    service.player.seekTo(index, playerState.currentPosition.coerceAtLeast(0L))
                }

                service.player.playWhenReady = false
                service.abandonAudioFocus()
                service.currentMediaMetadata.value =
                    service.player.currentMetadata.takeIf { service.player.mediaItemCount > 0 }
                service.updateNotification()
            }
        },
    )
}

internal inline fun <reified T> MusicService.readPersistentObject(fileName: String): T? =
    queuePersistenceStore.readPersistentObject(fileName)

internal fun MusicService.clearPersistedQueueFiles() {
    queuePersistenceStore.clearPersistedQueueFiles()
}

internal fun MusicService.writePersistentObject(
    fileName: String,
    payload: Serializable,
) {
    queuePersistenceStore.writePersistentObject(fileName, payload)
}

internal fun MediaItem.toPersistableMetadata(): MediaMetadata? =
    QueuePersistenceStore.toPersistableMetadata(this)

internal suspend fun MusicService.saveQueueToDisk(immediate: Boolean = false) {
    queuePersistenceStore.saveQueueToDisk(immediate = immediate)
}

internal suspend fun MusicService.restorePersistentQueue(persistedQueue: PersistQueue) {
    queuePersistenceStore.restorePersistentQueue(persistedQueue)
}

internal suspend fun MusicService.restorePersistentPlayerState(
    playerState: PersistPlayerState,
    restoredQueue: Boolean,
) {
    queuePersistenceStore.restorePersistentPlayerState(playerState, restoredQueue)
}
