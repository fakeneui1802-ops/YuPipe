/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.playback.together

import com.neui.yupipe.playback.MusicService

import android.content.Intent
import android.os.SystemClock
import android.widget.Toast
import androidx.datastore.preferences.core.edit
import androidx.media3.common.Player
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.neui.yupipe.MainActivity
import com.neui.yupipe.R
import com.neui.yupipe.extensions.SilentHandler
import com.neui.yupipe.extensions.mediaItems
import com.neui.yupipe.extensions.metadata
import com.neui.yupipe.extensions.toMediaItem
import com.neui.yupipe.together.TogetherPlaybackSync
import com.neui.yupipe.utils.dataStore
import com.neui.yupipe.utils.get
import com.neui.yupipe.utils.getAsync
import com.neui.yupipe.utils.reportException
import timber.log.Timber
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap

internal data class TogetherPendingGuestControl(
    val desiredIsPlaying: Boolean? = null,
    val desiredIndex: Int? = null,
    val desiredTrackId: String? = null,
    val requestedAtElapsedMs: Long,
    val expiresAtElapsedMs: Long,
)

@Volatile
internal var togetherPendingGuestControl: TogetherPendingGuestControl? = null
internal val togetherParticipantNames = ConcurrentHashMap<String, String>()
private var lastTogetherNoticeAtElapsedMs: Long = 0L
private var lastTogetherNoticeKey: String? = null

internal fun MusicService.showTogetherNotice(
    message: String,
    key: String? = null,
) {
    val now = android.os.SystemClock.elapsedRealtime()
    val normalizedKey = key ?: message
    if (normalizedKey == lastTogetherNoticeKey && now - lastTogetherNoticeAtElapsedMs < 1200L) return
    lastTogetherNoticeKey = normalizedKey
    lastTogetherNoticeAtElapsedMs = now
    scope.launch(SilentHandler) {
        Toast.makeText(this@showTogetherNotice, message, Toast.LENGTH_SHORT).show()
    }
}

internal fun MusicService.startTogetherHost(
    port: Int,
    displayName: String,
    settings: com.neui.yupipe.together.TogetherRoomSettings,
) {
    ensureScopesActive()
    scope.launch(SilentHandler) {
        togetherSessionState.value = com.neui.yupipe.together.TogetherSessionState.Idle
    }

    ioScope.launch(SilentHandler) {
        stopTogetherInternal()
        togetherIsOnlineSession = false

        val localIp = getLocalIpv4Address()
        val sessionId =
            java.util.UUID
                .randomUUID()
                .toString()
        val sessionKey =
            java.util.UUID
                .randomUUID()
                .toString()
        val joinInfo =
            com.neui.yupipe.together.TogetherJoinInfo(
                host = localIp ?: "127.0.0.1",
                port = port,
                sessionId = sessionId,
                sessionKey = sessionKey,
            )
        val joinLink =
            com.neui.yupipe.together.TogetherLink
                .encode(joinInfo)

        val server =
            com.neui.yupipe.together.TogetherServer(
                scope = ioScope,
                sessionId = sessionId,
                sessionKey = sessionKey,
                hostDisplayName = displayName.trim().ifBlank { getString(R.string.app_name) },
                initialSettings = settings,
                hostParticipantId = togetherHostId,
            )

        server.onEvent = { event ->
            ioScope.launch(SilentHandler) {
                handleTogetherHostEvent(event) { server.currentSettings() }
            }
        }

        server.start(port)
        togetherServer = server

        scope.launch(SilentHandler) {
            togetherSessionState.value =
                com.neui.yupipe.together.TogetherSessionState.Hosting(
                    sessionId = sessionId,
                    joinLink = joinLink,
                    localAddressHint = localIp,
                    port = port,
                    settings = settings,
                    roomState = null,
                )
        }

        togetherBroadcastJob =
            ioScope.launch(SilentHandler) {
                while (togetherServer === server) {
                    if (togetherAuthorityParticipantId == null || togetherAuthorityParticipantId == togetherHostId) {
                        val state = buildTogetherRoomState(sessionId = sessionId, hostId = togetherHostId)
                        server.broadcastRoomState(state)
                        scope.launch(SilentHandler) {
                            val hosting = togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Hosting
                            if (hosting?.sessionId == sessionId) {
                                togetherSessionState.value =
                                    hosting.copy(
                                        settings = server.currentSettings(),
                                        roomState =
                                            state.copy(
                                                participants = server.currentParticipants(),
                                                settings = server.currentSettings(),
                                            ),
                                    )
                            }
                        }
                    }
                    kotlinx.coroutines.delay(TogetherPlaybackSync.BroadcastIntervalMs)
                }
            }
    }
}

internal fun MusicService.togetherOnlineErrorMessage(t: Throwable): String {
    if (t is com.neui.yupipe.together.TogetherOnlineApiException) {
        val code = t.statusCode
        return when {
            code == 404 -> getString(R.string.together_session_not_found)
            code != null && code in 500..599 -> getString(R.string.together_server_error)
            else -> t.message ?: getString(R.string.network_unavailable)
        }
    }
    val root = generateSequence(t) { it.cause }.lastOrNull() ?: t
    return when (root) {
        is UnknownHostException -> getString(R.string.together_server_unreachable)
        is ConnectException -> getString(R.string.together_server_unreachable)
        is SocketTimeoutException -> getString(R.string.together_connection_timed_out)
        is javax.net.ssl.SSLHandshakeException -> getString(R.string.together_server_unreachable)
        else -> getString(R.string.network_unavailable)
    }
}

internal fun MusicService.startTogetherOnlineHost(
    displayName: String,
    settings: com.neui.yupipe.together.TogetherRoomSettings,
) {
    ensureScopesActive()
    scope.launch(SilentHandler) {
        togetherSessionState.value = com.neui.yupipe.together.TogetherSessionState.Idle
    }

    ioScope.launch(SilentHandler) {
        stopTogetherInternal()
        togetherIsOnlineSession = true

        val baseUrl =
            com.neui.yupipe.together.TogetherOnlineEndpoint
                .baseUrlOrNull(dataStore)
        if (baseUrl == null) {
            scope.launch(SilentHandler) {
                togetherSessionState.value =
                    com.neui.yupipe.together.TogetherSessionState.Error(
                        message = getString(R.string.together_online_not_configured),
                        recoverable = true,
                    )
            }
            return@launch
        }

        val togetherToken =
            com.neui.yupipe.BuildConfig.TOGETHER_BEARER_TOKEN
                .trim()
                .takeIf { it.isNotBlank() }
        if (togetherToken == null) {
            scope.launch(SilentHandler) {
                togetherSessionState.value =
                    com.neui.yupipe.together.TogetherSessionState.Error(
                        message = getString(R.string.together_token_missing),
                        recoverable = true,
                    )
            }
            return@launch
        }

        val api =
            com.neui.yupipe.together
                .TogetherOnlineApi(baseUrl = baseUrl, bearerToken = togetherToken)
        val hostName = displayName.trim().ifBlank { getString(R.string.app_name) }

        val created =
            runCatching {
                api.createSession(
                    hostDisplayName = hostName,
                    settings = settings,
                )
            }.getOrElse { t ->
                scope.launch(SilentHandler) {
                    togetherSessionState.value =
                        com.neui.yupipe.together.TogetherSessionState.Error(
                            message = togetherOnlineErrorMessage(t),
                            recoverable = true,
                        )
                }
                reportException(t)
                return@launch
            }

        val onlineHost =
            com.neui.yupipe.together.TogetherOnlineHost(
                externalScope = ioScope,
                sessionId = created.sessionId,
                sessionKey = created.hostKey,
                hostId = togetherHostId,
                hostDisplayName = hostName,
                initialSettings = created.settings,
                clientId = getOrCreateTogetherClientId(),
                bearerToken = togetherToken,
            )

        onlineHost.onEvent = { event ->
            ioScope.launch(SilentHandler) {
                handleTogetherHostEvent(event) { onlineHost.currentSettings() }
            }
        }

        togetherOnlineHost = onlineHost

        scope.launch(SilentHandler) {
            togetherSessionState.value =
                com.neui.yupipe.together.TogetherSessionState.HostingOnline(
                    sessionId = created.sessionId,
                    code = created.code,
                    settings = created.settings,
                    roomState = null,
                )
        }

        val wsUrl =
            com.neui.yupipe.together.TogetherOnlineEndpoint.onlineWebSocketUrlOrNull(
                rawWsUrl = created.wsUrl,
                baseUrl = baseUrl,
            )
        if (wsUrl == null) {
            scope.launch(SilentHandler) {
                togetherSessionState.value =
                    com.neui.yupipe.together.TogetherSessionState.Error(
                        message = getString(R.string.together_invalid_server_url),
                        recoverable = true,
                    )
            }
            ioScope.launch(SilentHandler) { stopTogetherInternal() }
            return@launch
        }

        togetherOnlineConnectJob?.cancel()
        togetherOnlineConnectJob =
            ioScope.launch(SilentHandler) {
                onlineHost.connect(wsUrl)
            }

        togetherBroadcastJob =
            ioScope.launch(SilentHandler) {
                while (togetherOnlineHost === onlineHost) {
                    val state =
                        if (togetherAuthorityParticipantId == null || togetherAuthorityParticipantId == togetherHostId) {
                            buildTogetherRoomState(
                                sessionId = created.sessionId,
                                hostId = togetherHostId,
                            )
                        } else {
                            null
                        }
                    if (state != null) {
                        onlineHost.broadcastRoomState(state)
                        scope.launch(SilentHandler) {
                            val hosting =
                                togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.HostingOnline
                            if (hosting?.sessionId == created.sessionId) {
                                val currentSettings = onlineHost.currentSettings()
                                togetherSessionState.value =
                                    hosting.copy(
                                        settings = currentSettings,
                                        roomState =
                                            state.copy(
                                                participants = onlineHost.currentParticipants(),
                                                settings = currentSettings,
                                            ),
                                    )
                            }
                        }
                    }
                    kotlinx.coroutines.delay(TogetherPlaybackSync.BroadcastIntervalMs)
                }
            }
    }
}

internal fun MusicService.joinTogether(
    rawLink: String,
    displayName: String,
) {
    ensureScopesActive()
    val joinInfo =
        com.neui.yupipe.together.TogetherLink
            .decode(rawLink)
    if (joinInfo == null) {
        scope.launch(SilentHandler) {
            togetherSessionState.value =
                com.neui.yupipe.together.TogetherSessionState.Error(
                    message = getString(R.string.invalid_link),
                    recoverable = true,
                )
        }
        return
    }

    scope.launch(SilentHandler) {
        togetherSessionState.value =
            com.neui.yupipe.together.TogetherSessionState
                .Joining(joinInfo.toDeepLink())
    }

    ioScope.launch(SilentHandler) {
        stopTogetherInternal()
        togetherIsOnlineSession = false
        val client =
            com.neui.yupipe.together.TogetherClient(
                ioScope,
                clientId = getOrCreateTogetherClientId(),
            )
        togetherClient = client
        togetherClock =
            com.neui.yupipe.together
                .TogetherClock()
        togetherSelfParticipantId = null
        togetherLastAppliedQueueHash = null

        togetherClientEventsJob?.cancel()
        togetherClientEventsJob =
            ioScope.launch(SilentHandler) {
                client.events.collect { event ->
                    when (event) {
                        is com.neui.yupipe.together.TogetherClientEvent.Welcome -> {
                            togetherSelfParticipantId = event.welcome.participantId
                            scope.launch(SilentHandler) {
                                val state = togetherSessionState.value
                                if (state is com.neui.yupipe.together.TogetherSessionState.Joining) {
                                    val selfName = displayName.trim().ifBlank { getString(R.string.together_role_guest) }
                                    val initial =
                                        com.neui.yupipe.together.TogetherRoomState(
                                            sessionId = joinInfo.sessionId,
                                            hostId = togetherHostId,
                                            participants =
                                                listOf(
                                                    com.neui.yupipe.together.TogetherParticipant(
                                                        id = event.welcome.participantId,
                                                        name = selfName,
                                                        isHost = false,
                                                        isPending = event.welcome.isPending,
                                                        isConnected = true,
                                                    ),
                                                ),
                                            settings = event.welcome.settings,
                                            queue = emptyList(),
                                            queueHash = "",
                                            currentIndex = 0,
                                            isPlaying = false,
                                            positionMs = 0L,
                                            repeatMode = 0,
                                            shuffleEnabled = false,
                                            sentAtElapsedRealtimeMs = android.os.SystemClock.elapsedRealtime(),
                                        )
                                    togetherSessionState.value =
                                        com.neui.yupipe.together.TogetherSessionState.Joined(
                                            role = com.neui.yupipe.together.TogetherRole.Guest,
                                            sessionId = joinInfo.sessionId,
                                            selfParticipantId = event.welcome.participantId,
                                            roomState = initial,
                                        )
                                }
                            }
                            startTogetherHeartbeat(joinInfo.sessionId, client)
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.RoomState -> {
                            applyRemoteRoomState(event.state)
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.HostTransferred -> {
                            handleTogetherClientHostTransferred(event.transfer)
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.ControlRequested -> {
                            val joined =
                                togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Joined
                            if (togetherAuthorityParticipantId == togetherSelfParticipantId &&
                                joined?.roomState?.settings?.allowGuestsToControlPlayback == true
                            ) {
                                applyHostControl(event.request.action)
                            }
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.AddTrackRequested -> {
                            val joined =
                                togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Joined
                            if (togetherAuthorityParticipantId == togetherSelfParticipantId &&
                                joined?.roomState?.settings?.allowGuestsToAddTracks == true
                            ) {
                                applyHostAddTrack(event.request.track, event.request.mode)
                            }
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.JoinDecision -> {
                            if (!event.decision.approved) {
                                scope.launch(SilentHandler) {
                                    togetherSessionState.value =
                                        com.neui.yupipe.together.TogetherSessionState.Error(
                                            message = getString(R.string.not_allowed),
                                            recoverable = true,
                                        )
                                }
                                ioScope.launch(SilentHandler) { stopTogetherInternal() }
                            }
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.ServerIssue -> {
                            Timber.tag("Together").w("server issue (lan) code=${event.code.orEmpty()} message=${event.message}")
                            when (event.code) {
                                "GUEST_CONTROL_DISABLED" -> {
                                    showTogetherNotice(event.message, key = "GUEST_CONTROL_DISABLED")
                                    val joined =
                                        togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Joined
                                    if (joined?.role is com.neui.yupipe.together.TogetherRole.Guest) {
                                        togetherPendingGuestControl = null
                                        togetherLastSentControlAction = null
                                        scope.launch(SilentHandler) { applyRemoteRoomState(joined.roomState, force = true) }
                                    }
                                }

                                "GUEST_ADD_DISABLED" -> {
                                    showTogetherNotice(event.message, key = "GUEST_ADD_DISABLED")
                                }

                                "HOST_OFFLINE" -> {
                                    showTogetherNotice(event.message, key = "HOST_OFFLINE")
                                }

                                else -> {
                                    scope.launch(SilentHandler) {
                                        togetherSessionState.value =
                                            com.neui.yupipe.together.TogetherSessionState.Error(
                                                message = event.message,
                                                recoverable = true,
                                            )
                                    }
                                    ioScope.launch(SilentHandler) { stopTogetherInternal() }
                                }
                            }
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.HeartbeatPong -> {
                            val clock = togetherClock ?: return@collect
                            clock.onPong(
                                sentAtElapsedMs = event.pong.clientElapsedRealtimeMs,
                                receivedAtElapsedMs = event.receivedAtElapsedRealtimeMs,
                                serverElapsedMs = event.pong.serverElapsedRealtimeMs,
                            )
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.Error -> {
                            scope.launch(SilentHandler) {
                                togetherSessionState.value =
                                    com.neui.yupipe.together.TogetherSessionState.Error(
                                        message = event.message,
                                        recoverable = true,
                                    )
                            }
                            ioScope.launch(SilentHandler) { stopTogetherInternal() }
                        }

                        com.neui.yupipe.together.TogetherClientEvent.Disconnected -> {
                            val current = togetherSessionState.value
                            if (current is com.neui.yupipe.together.TogetherSessionState.Idle) return@collect
                            scope.launch(SilentHandler) {
                                val currentState = togetherSessionState.value
                                togetherSessionState.value =
                                    com.neui.yupipe.together.TogetherSessionState.Error(
                                        message =
                                            if (currentState is com.neui.yupipe.together.TogetherSessionState.Joined &&
                                                currentState.role is com.neui.yupipe.together.TogetherRole.Guest
                                            ) {
                                                getString(R.string.together_host_left_session)
                                            } else {
                                                getString(R.string.network_unavailable)
                                            },
                                        recoverable = true,
                                    )
                            }
                            ioScope.launch(SilentHandler) { stopTogetherInternal() }
                        }
                    }
                }
            }

        client.connect(joinInfo, displayName.trim().ifBlank { getString(R.string.together_role_guest) })
    }
}

internal fun MusicService.joinTogetherOnline(
    code: String,
    displayName: String,
) {
    ensureScopesActive()
    val trimmedCode = code.trim()
    if (trimmedCode.isBlank()) {
        scope.launch(SilentHandler) {
            togetherSessionState.value =
                com.neui.yupipe.together.TogetherSessionState.Error(
                    message = getString(R.string.invalid_code),
                    recoverable = true,
                )
        }
        return
    }

    scope.launch(SilentHandler) {
        togetherSessionState.value =
            com.neui.yupipe.together.TogetherSessionState
                .JoiningOnline(trimmedCode)
    }

    ioScope.launch(SilentHandler) {
        stopTogetherInternal()
        togetherIsOnlineSession = true

        val baseUrl =
            com.neui.yupipe.together.TogetherOnlineEndpoint
                .baseUrlOrNull(dataStore)
        if (baseUrl == null) {
            scope.launch(SilentHandler) {
                togetherSessionState.value =
                    com.neui.yupipe.together.TogetherSessionState.Error(
                        message = getString(R.string.together_online_not_configured),
                        recoverable = true,
                    )
            }
            return@launch
        }

        val togetherToken =
            com.neui.yupipe.BuildConfig.TOGETHER_BEARER_TOKEN
                .trim()
                .takeIf { it.isNotBlank() }
        if (togetherToken == null) {
            scope.launch(SilentHandler) {
                togetherSessionState.value =
                    com.neui.yupipe.together.TogetherSessionState.Error(
                        message = getString(R.string.together_token_missing),
                        recoverable = true,
                    )
            }
            return@launch
        }

        val api =
            com.neui.yupipe.together
                .TogetherOnlineApi(baseUrl = baseUrl, bearerToken = togetherToken)
        val resolved =
            runCatching { api.resolveCode(trimmedCode) }
                .getOrElse { t ->
                    scope.launch(SilentHandler) {
                        togetherSessionState.value =
                            com.neui.yupipe.together.TogetherSessionState.Error(
                                message = togetherOnlineErrorMessage(t),
                                recoverable = true,
                            )
                    }
                    reportException(t)
                    return@launch
                }

        val client =
            com.neui.yupipe.together.TogetherClient(
                ioScope,
                clientId = getOrCreateTogetherClientId(),
                bearerToken = togetherToken,
            )
        togetherClient = client
        togetherClock =
            com.neui.yupipe.together
                .TogetherClock()
        togetherSelfParticipantId = null
        togetherLastAppliedQueueHash = null

        togetherClientEventsJob?.cancel()
        togetherClientEventsJob =
            ioScope.launch(SilentHandler) {
                client.events.collect { event ->
                    when (event) {
                        is com.neui.yupipe.together.TogetherClientEvent.Welcome -> {
                            togetherSelfParticipantId = event.welcome.participantId
                            scope.launch(SilentHandler) {
                                val state = togetherSessionState.value
                                if (state is com.neui.yupipe.together.TogetherSessionState.JoiningOnline) {
                                    val selfName = displayName.trim().ifBlank { getString(R.string.together_role_guest) }
                                    val initial =
                                        com.neui.yupipe.together.TogetherRoomState(
                                            sessionId = resolved.sessionId,
                                            hostId = togetherHostId,
                                            participants =
                                                listOf(
                                                    com.neui.yupipe.together.TogetherParticipant(
                                                        id = event.welcome.participantId,
                                                        name = selfName,
                                                        isHost = false,
                                                        isPending = event.welcome.isPending,
                                                        isConnected = true,
                                                    ),
                                                ),
                                            settings = event.welcome.settings,
                                            queue = emptyList(),
                                            queueHash = "",
                                            currentIndex = 0,
                                            isPlaying = false,
                                            positionMs = 0L,
                                            repeatMode = 0,
                                            shuffleEnabled = false,
                                            sentAtElapsedRealtimeMs = android.os.SystemClock.elapsedRealtime(),
                                        )
                                    togetherSessionState.value =
                                        com.neui.yupipe.together.TogetherSessionState.Joined(
                                            role = com.neui.yupipe.together.TogetherRole.Guest,
                                            sessionId = resolved.sessionId,
                                            selfParticipantId = event.welcome.participantId,
                                            roomState = initial,
                                        )
                                }
                            }
                            startTogetherHeartbeat(resolved.sessionId, client)
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.RoomState -> {
                            applyRemoteRoomState(event.state)
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.HostTransferred -> {
                            handleTogetherClientHostTransferred(event.transfer)
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.ControlRequested -> {
                            val joined =
                                togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Joined
                            if (togetherAuthorityParticipantId == togetherSelfParticipantId &&
                                joined?.roomState?.settings?.allowGuestsToControlPlayback == true
                            ) {
                                applyHostControl(event.request.action)
                            }
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.AddTrackRequested -> {
                            val joined =
                                togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Joined
                            if (togetherAuthorityParticipantId == togetherSelfParticipantId &&
                                joined?.roomState?.settings?.allowGuestsToAddTracks == true
                            ) {
                                applyHostAddTrack(event.request.track, event.request.mode)
                            }
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.JoinDecision -> {
                            if (!event.decision.approved) {
                                scope.launch(SilentHandler) {
                                    togetherSessionState.value =
                                        com.neui.yupipe.together.TogetherSessionState.Error(
                                            message = getString(R.string.not_allowed),
                                            recoverable = true,
                                        )
                                }
                                ioScope.launch(SilentHandler) { stopTogetherInternal() }
                            }
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.ServerIssue -> {
                            Timber.tag("Together").w("server issue (online) code=${event.code.orEmpty()} message=${event.message}")
                            when (event.code) {
                                "GUEST_CONTROL_DISABLED" -> {
                                    showTogetherNotice(event.message, key = "GUEST_CONTROL_DISABLED")
                                    val joined =
                                        togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Joined
                                    if (joined?.role is com.neui.yupipe.together.TogetherRole.Guest) {
                                        togetherPendingGuestControl = null
                                        togetherLastSentControlAction = null
                                        scope.launch(SilentHandler) { applyRemoteRoomState(joined.roomState, force = true) }
                                    }
                                }

                                "GUEST_ADD_DISABLED" -> {
                                    showTogetherNotice(event.message, key = "GUEST_ADD_DISABLED")
                                }

                                "HOST_OFFLINE" -> {
                                    showTogetherNotice(event.message, key = "HOST_OFFLINE")
                                }

                                else -> {
                                    scope.launch(SilentHandler) {
                                        togetherSessionState.value =
                                            com.neui.yupipe.together.TogetherSessionState.Error(
                                                message = event.message,
                                                recoverable = true,
                                            )
                                    }
                                    ioScope.launch(SilentHandler) { stopTogetherInternal() }
                                }
                            }
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.HeartbeatPong -> {
                            val clock = togetherClock ?: return@collect
                            clock.onPong(
                                sentAtElapsedMs = event.pong.clientElapsedRealtimeMs,
                                receivedAtElapsedMs = event.receivedAtElapsedRealtimeMs,
                                serverElapsedMs = event.pong.serverElapsedRealtimeMs,
                            )
                        }

                        is com.neui.yupipe.together.TogetherClientEvent.Error -> {
                            scope.launch(SilentHandler) {
                                togetherSessionState.value =
                                    com.neui.yupipe.together.TogetherSessionState.Error(
                                        message = event.message,
                                        recoverable = true,
                                    )
                            }
                            ioScope.launch(SilentHandler) { stopTogetherInternal() }
                        }

                        com.neui.yupipe.together.TogetherClientEvent.Disconnected -> {
                            val current = togetherSessionState.value
                            if (current is com.neui.yupipe.together.TogetherSessionState.Idle) return@collect
                            scope.launch(SilentHandler) {
                                val currentState = togetherSessionState.value
                                togetherSessionState.value =
                                    com.neui.yupipe.together.TogetherSessionState.Error(
                                        message =
                                            if (currentState is com.neui.yupipe.together.TogetherSessionState.Joined &&
                                                currentState.role is com.neui.yupipe.together.TogetherRole.Guest
                                            ) {
                                                getString(R.string.together_host_left_session)
                                            } else {
                                                getString(R.string.network_unavailable)
                                            },
                                        recoverable = true,
                                    )
                            }
                            ioScope.launch(SilentHandler) { stopTogetherInternal() }
                        }
                    }
                }
            }

        val wsUrl =
            com.neui.yupipe.together.TogetherOnlineEndpoint.onlineWebSocketUrlOrNull(
                rawWsUrl = resolved.wsUrl,
                baseUrl = baseUrl,
            )
        if (wsUrl == null) {
            scope.launch(SilentHandler) {
                togetherSessionState.value =
                    com.neui.yupipe.together.TogetherSessionState.Error(
                        message = getString(R.string.together_invalid_server_url),
                        recoverable = true,
                    )
            }
            ioScope.launch(SilentHandler) { stopTogetherInternal() }
            return@launch
        }

        client.connect(
            wsUrl = wsUrl,
            sessionId = resolved.sessionId,
            sessionKey = resolved.guestKey,
            displayName = displayName.trim().ifBlank { getString(R.string.together_role_guest) },
        )
    }
}

internal fun MusicService.leaveTogether() {
    ensureScopesActive()
    scope.launch(SilentHandler) {
        togetherSessionState.value = com.neui.yupipe.together.TogetherSessionState.Idle
    }
    ioScope.launch(SilentHandler) { stopTogetherInternal() }
}

internal fun MusicService.updateTogetherSettings(settings: com.neui.yupipe.together.TogetherRoomSettings) {
    val server = togetherServer
    val onlineHost = togetherOnlineHost
    if (server == null && onlineHost == null) return
    ioScope.launch(SilentHandler) {
        server?.updateSettings(settings)
        onlineHost?.updateSettings(settings)
    }
}

internal fun MusicService.approveTogetherParticipant(
    participantId: String,
    approved: Boolean,
) {
    val server = togetherServer
    val onlineHost = togetherOnlineHost
    if (server == null && onlineHost == null) return
    ioScope.launch(SilentHandler) {
        server?.approveParticipant(participantId, approved)
        onlineHost?.approveParticipant(participantId, approved)
    }
}

internal fun MusicService.kickTogetherParticipant(
    participantId: String,
    reason: String? = null,
) {
    val onlineHost = togetherOnlineHost ?: return
    ioScope.launch(SilentHandler) {
        onlineHost.kickParticipant(participantId, reason)
    }
}

internal fun MusicService.banTogetherParticipant(
    participantId: String,
    reason: String? = null,
) {
    val onlineHost = togetherOnlineHost ?: return
    ioScope.launch(SilentHandler) {
        onlineHost.banParticipant(participantId, reason)
    }
}

internal fun MusicService.transferTogetherHostOwnership(participantId: String) {
    val targetId = participantId.trim()
    if (targetId.isBlank() || targetId == togetherHostId || targetId == togetherSelfParticipantId) return
    val server = togetherServer
    val onlineHost = togetherOnlineHost
    val client = togetherClient
    val joined = togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Joined
    ioScope.launch(SilentHandler) {
        when {
            server != null -> {
                server.transferHostOwnership(targetId)
            }

            onlineHost != null -> {
                onlineHost.transferHostOwnership(targetId)
            }

            joined?.role is com.neui.yupipe.together.TogetherRole.Host && client != null -> {
                client.transferHostOwnership(joined.sessionId, targetId)
            }
        }
    }
}

internal fun MusicService.requestTogetherControl(action: com.neui.yupipe.together.ControlAction) {
    val client =
        togetherClient ?: run {
            showTogetherNotice(getString(R.string.network_unavailable), key = "TOGETHER_CLIENT_MISSING")
            return
        }
    val state = togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Joined ?: return
    if (state.role !is com.neui.yupipe.together.TogetherRole.Guest) return
    if (!state.roomState.settings.allowGuestsToControlPlayback) {
        Timber.tag("Together").i("control blocked locally (disabled) action=${action::class.java.simpleName}")
        showTogetherNotice(getString(R.string.not_allowed), key = "GUEST_CONTROL_DISABLED_LOCAL")
        return
    }
    val now = android.os.SystemClock.elapsedRealtime()
    val lastAction = togetherLastSentControlAction
    val lastAt = togetherLastSentControlAtElapsedMs
    if (lastAction == action && now - lastAt < 350L) return
    togetherLastSentControlAction = action
    togetherLastSentControlAtElapsedMs = now

    val timeout = if (togetherIsOnlineSession) 5000L else 2000L
    togetherPendingGuestControl =
        when (action) {
            com.neui.yupipe.together.ControlAction.Play -> {
                TogetherPendingGuestControl(desiredIsPlaying = true, requestedAtElapsedMs = now, expiresAtElapsedMs = now + timeout)
            }

            com.neui.yupipe.together.ControlAction.Pause -> {
                TogetherPendingGuestControl(desiredIsPlaying = false, requestedAtElapsedMs = now, expiresAtElapsedMs = now + timeout)
            }

            is com.neui.yupipe.together.ControlAction.SeekToIndex -> {
                TogetherPendingGuestControl(
                    desiredIndex = action.index.coerceAtLeast(0),
                    requestedAtElapsedMs = now,
                    expiresAtElapsedMs =
                        now + timeout,
                )
            }

            is com.neui.yupipe.together.ControlAction.SeekToTrack -> {
                TogetherPendingGuestControl(
                    desiredTrackId = action.trackId.trim().ifBlank { null },
                    requestedAtElapsedMs = now,
                    expiresAtElapsedMs = now + timeout,
                )
            }

            else -> {
                togetherPendingGuestControl
            }
        }
    client.requestControl(state.sessionId, action)
}

internal fun MusicService.requestTogetherAddTrack(
    track: com.neui.yupipe.together.TogetherTrack,
    mode: com.neui.yupipe.together.AddTrackMode,
) {
    val client = togetherClient ?: return
    val state = togetherSessionState.value as? com.neui.yupipe.together.TogetherSessionState.Joined ?: return
    if (state.role !is com.neui.yupipe.together.TogetherRole.Guest) return
    if (!state.roomState.settings.allowGuestsToAddTracks) {
        Timber.tag("Together").i("add blocked locally (disabled) mode=$mode trackId=${track.id}")
        showTogetherNotice(getString(R.string.not_allowed), key = "GUEST_ADD_DISABLED_LOCAL")
        return
    }
    client.requestAddTrack(state.sessionId, track, mode)
}

internal suspend fun MusicService.handleTogetherHostEvent(
    event: com.neui.yupipe.together.TogetherServerEvent,
    currentSettings: suspend () -> com.neui.yupipe.together.TogetherRoomSettings,
) {
    when (event) {
        is com.neui.yupipe.together.TogetherServerEvent.ControlRequested -> {
            val settings = currentSettings()
            if (!settings.allowGuestsToControlPlayback) return
            applyHostControl(event.request.action)
        }

        is com.neui.yupipe.together.TogetherServerEvent.AddTrackRequested -> {
            val settings = currentSettings()
            if (!settings.allowGuestsToAddTracks) return
            applyHostAddTrack(event.request.track, event.request.mode)
        }

        is com.neui.yupipe.together.TogetherServerEvent.ParticipantJoined -> {
            val participant = event.participant
            if (!participant.isHost && !participant.isPending) {
                togetherParticipantNames[participant.id] = participant.name
                showTogetherParticipantNotification(participant.name, joined = true)
            }
        }

        is com.neui.yupipe.together.TogetherServerEvent.ParticipantLeft -> {
            val participantName =
                togetherParticipantNames.remove(event.participantId)
                    ?: return
            showTogetherParticipantNotification(participantName, joined = false)
        }

        is com.neui.yupipe.together.TogetherServerEvent.HostTransferred -> {
            handleTogetherHostTransferred(event.participantId)
        }

        is com.neui.yupipe.together.TogetherServerEvent.RoomStateReceived -> {
            if (event.state.hostId != togetherHostId) {
                togetherSelfParticipantId = togetherHostId
                applyRemoteRoomState(event.state, force = true)
            }
        }

        is com.neui.yupipe.together.TogetherServerEvent.Error -> {
            val current = togetherSessionState.value
            if (current is com.neui.yupipe.together.TogetherSessionState.Idle) return
            togetherSessionState.value =
                com.neui.yupipe.together.TogetherSessionState.Error(
                    message = event.message,
                    recoverable = true,
                )
            ioScope.launch(SilentHandler) { stopTogetherInternal() }
        }

        else -> {
            Unit
        }
    }
}

internal fun MusicService.markTogetherHostParticipant(
    state: com.neui.yupipe.together.TogetherRoomState,
    hostId: String,
): com.neui.yupipe.together.TogetherRoomState =
    state.copy(
        hostId = hostId,
        participants =
            state.participants.map { participant ->
                participant.copy(isHost = participant.id == hostId)
            },
    )

internal fun MusicService.handleTogetherHostTransferred(participantId: String) {
    togetherAuthorityParticipantId = participantId
    if (participantId != togetherHostId) {
        togetherSelfParticipantId = togetherHostId
    }
    scope.launch(SilentHandler) {
        when (val current = togetherSessionState.value) {
            is com.neui.yupipe.together.TogetherSessionState.Hosting -> {
                val roomState = current.roomState?.let { markTogetherHostParticipant(it, participantId) }
                togetherSessionState.value =
                    com.neui.yupipe.together.TogetherSessionState.Joined(
                        role =
                            if (participantId == togetherHostId) {
                                com.neui.yupipe.together.TogetherRole.Host
                            } else {
                                com.neui.yupipe.together.TogetherRole.Guest
                            },
                        sessionId = current.sessionId,
                        selfParticipantId = togetherHostId,
                        roomState =
                            roomState
                                ?: com.neui.yupipe.together.TogetherRoomState(
                                    sessionId = current.sessionId,
                                    hostId = participantId,
                                ),
                    )
            }

            is com.neui.yupipe.together.TogetherSessionState.HostingOnline -> {
                val roomState = current.roomState?.let { markTogetherHostParticipant(it, participantId) }
                togetherSessionState.value =
                    com.neui.yupipe.together.TogetherSessionState.Joined(
                        role =
                            if (participantId == togetherHostId) {
                                com.neui.yupipe.together.TogetherRole.Host
                            } else {
                                com.neui.yupipe.together.TogetherRole.Guest
                            },
                        sessionId = current.sessionId,
                        selfParticipantId = togetherHostId,
                        roomState =
                            roomState
                                ?: com.neui.yupipe.together.TogetherRoomState(
                                    sessionId = current.sessionId,
                                    hostId = participantId,
                                ),
                    )
            }

            is com.neui.yupipe.together.TogetherSessionState.Joined -> {
                togetherSessionState.value =
                    current.copy(
                        role =
                            if (current.selfParticipantId == participantId) {
                                com.neui.yupipe.together.TogetherRole.Host
                            } else {
                                com.neui.yupipe.together.TogetherRole.Guest
                            },
                        roomState = markTogetherHostParticipant(current.roomState, participantId),
                    )
            }

            else -> {
                Unit
            }
        }
    }
}

internal fun MusicService.handleTogetherClientHostTransferred(transfer: com.neui.yupipe.together.HostTransferred) {
    val participantId = transfer.participantId
    handleTogetherHostTransferred(participantId)
    val client = togetherClient ?: return
    if (participantId != togetherSelfParticipantId) return
    startTogetherAuthorityBroadcast(transfer.sessionId, participantId, client)
}

internal fun MusicService.startTogetherAuthorityBroadcast(
    sessionId: String,
    participantId: String,
    client: com.neui.yupipe.together.TogetherClient,
) {
    togetherBroadcastJob?.cancel()
    togetherBroadcastJob =
        ioScope.launch(SilentHandler) {
            while (togetherClient === client && togetherAuthorityParticipantId == participantId) {
                val state = buildTogetherRoomState(sessionId = sessionId, hostId = participantId)
                client.sendRoomState(state)
                kotlinx.coroutines.delay(TogetherPlaybackSync.BroadcastIntervalMs)
            }
        }
}

internal fun MusicService.startTogetherHeartbeat(
    sessionId: String,
    client: com.neui.yupipe.together.TogetherClient,
) {
    togetherHeartbeatJob?.cancel()
    togetherHeartbeatJob =
        ioScope.launch(SilentHandler) {
            var pingId = 0L
            while (togetherClient === client) {
                val now = android.os.SystemClock.elapsedRealtime()
                client.sendHeartbeat(sessionId = sessionId, pingId = pingId++, clientElapsedRealtimeMs = now)
                kotlinx.coroutines.delay(2000)
            }
        }
}

internal suspend fun MusicService.stopTogetherInternal() {
    togetherBroadcastJob?.cancel()
    togetherBroadcastJob = null

    togetherOnlineConnectJob?.cancel()
    togetherOnlineConnectJob = null

    togetherClientEventsJob?.cancel()
    togetherClientEventsJob = null

    togetherHeartbeatJob?.cancel()
    togetherHeartbeatJob = null

    togetherClock = null
    togetherSelfParticipantId = null
    togetherAuthorityParticipantId = null
    togetherParticipantNames.clear()
    togetherLastAppliedQueueHash = null
    togetherIsOnlineSession = false
    togetherApplyingRemote = false
    togetherSuppressEchoUntilElapsedMs = 0L
    togetherLastAppliedRoomStateSentAtElapsedMs = 0L
    togetherLastRemoteAppliedPlayWhenReady = null
    togetherLastRemoteAppliedIndex = -1
    togetherLastSentControlAtElapsedMs = 0L
    togetherLastSentControlAction = null
    togetherPendingGuestControl = null

    try {
        togetherClient?.disconnect()
    } catch (_: Exception) {
    }
    togetherClient = null

    try {
        togetherOnlineHost?.disconnect()
    } catch (_: Exception) {
    }
    togetherOnlineHost = null

    try {
        togetherServer?.stop()
    } catch (_: Exception) {
    }
    togetherServer = null
}

internal fun com.neui.yupipe.together.TogetherTrack.toMediaMetadata(): com.neui.yupipe.models.MediaMetadata =
    com.neui.yupipe.models.MediaMetadata(
        id = id,
        title = title,
        artists =
            artists.map { name ->
                com.neui.yupipe.models.MediaMetadata
                    .Artist(id = null, name = name)
            },
        duration = durationSec,
        thumbnailUrl = thumbnailUrl,
        album = null,
        setVideoId = null,
        explicit = false,
        liked = false,
        likedDate = null,
        inLibrary = null,
    )

internal fun MusicService.getLocalIpv4Address(): String? =
    runCatching {
        java.net.NetworkInterface
            .getNetworkInterfaces()
            .toList()
            .asSequence()
            .filter { it.isUp && !it.isLoopback }
            .flatMap { it.inetAddresses.toList().asSequence() }
            .filterIsInstance<java.net.Inet4Address>()
            .map { it.hostAddress }
            .firstOrNull { it?.isNotBlank() == true && it != "127.0.0.1" }
    }.getOrNull()
