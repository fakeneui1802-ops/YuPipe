/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.innertube.account

import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import kotlinx.serialization.Serializable
import com.neui.yupipe.innertube.models.Context
import com.neui.yupipe.innertube.models.YouTubeClient
import com.neui.yupipe.innertube.models.YouTubeLocale
import com.neui.yupipe.innertube.models.body.AccountMenuBody
import com.neui.yupipe.innertube.models.body.AccountsListBody
import com.neui.yupipe.innertube.models.body.BrowseBody
import com.neui.yupipe.innertube.network.InnerTubeHttp
import com.neui.yupipe.innertube.network.PlaybackAuthState

@Serializable
private data class ResolveUrlBody(
    val context: Context,
    val url: String,
)

internal class InnerTubeAccount(private val http: InnerTubeHttp) {
    suspend fun accountMenu(
        client: YouTubeClient,
        authState: PlaybackAuthState,
        locale: YouTubeLocale,
    ): HttpResponse = http.withRetry {
        http.client.post("account/account_menu") {
            with(http) {
                ytClient(client, setLogin = true, authState = authState)
            }
            setBody(AccountMenuBody(client.toContext(locale, authState.visitorData, authState.dataSyncId)))
        }
    }

    suspend fun accountChannels(
        client: YouTubeClient,
        authState: PlaybackAuthState,
        locale: YouTubeLocale,
    ): HttpResponse = http.withRetry {
        val delegatedId = authState.delegatedSessionId
        val requestUrl = client.requestApiUrl("account/accounts_list")
        http.client.post(requestUrl) {
            with(http) {
                ytClient(client, setLogin = true, authState = authState)
            }
            headers {
                append("X-Goog-AuthUser", "0")
                if (!delegatedId.isNullOrBlank()) {
                    append("X-Goog-PageId", delegatedId)
                }
            }
            setBody(AccountsListBody(client.toContext(locale, authState.visitorData, authState.dataSyncId)))
        }
    }

    suspend fun resolveUrl(
        client: YouTubeClient,
        url: String,
        authState: PlaybackAuthState,
        locale: YouTubeLocale,
    ): HttpResponse = http.withRetry {
        http.client.post(client.requestApiUrl("navigation/resolve_url")) {
            with(http) {
                ytClient(client, setLogin = false, authState = authState)
            }
            setBody(ResolveUrlBody(client.toContext(locale, authState.visitorData, null), url))
        }
    }

    suspend fun browseChannel(
        client: YouTubeClient,
        browseId: String,
        authState: PlaybackAuthState,
        locale: YouTubeLocale,
    ): HttpResponse = http.withRetry {
        http.client.post(client.requestApiUrl("browse")) {
            with(http) {
                ytClient(client, setLogin = false, authState = authState)
            }
            setBody(
                BrowseBody(
                    context = client.toContext(locale, authState.visitorData, null),
                    browseId = browseId,
                    params = null,
                    continuation = null,
                ),
            )
        }
    }
}
