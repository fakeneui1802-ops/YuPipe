/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.os.Build
import androidx.datastore.preferences.core.edit
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import dagger.hilt.android.HiltAndroidApp
import com.neui.yupipe.app.init.createAppImageLoader
import com.neui.yupipe.app.init.initializeDeferredAsync
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.neui.yupipe.canvas.YuPipeCanvas
import com.neui.yupipe.canvas.SpotifyCanvasProvider
import com.neui.yupipe.cipher.CipherBootstrap
import com.neui.yupipe.cipher.CipherEngineType
import com.neui.yupipe.constants.*
import com.neui.yupipe.innertube.YouTube
import com.neui.yupipe.innertube.models.YouTubeLocale
import com.neui.yupipe.kugou.KuGou
import com.neui.yupipe.lastfm.LastFM
import com.neui.yupipe.spotify.Spotify
import com.neui.yupipe.spotify.SpotifyGraphqlClient
import com.neui.yupipe.spotify.SpotifyHashDiscovery
import com.neui.yupipe.spotify.SpotifyHashRefresher
import com.neui.yupipe.spotify.sync.SpotifyTokenManager
import com.neui.yupipe.ui.player.CanvasArtworkPlaybackCache
import com.neui.yupipe.ui.screens.settings.graphics.DeviceGraphicsClassifier
import com.neui.yupipe.utils.PreferenceStore
import com.neui.yupipe.utils.ProxyAuth
import com.neui.yupipe.utils.SyncUtils
import com.neui.yupipe.utils.clearPlaybackAuthSession
import com.neui.yupipe.utils.clearPlaybackWebAuthSession
import com.neui.yupipe.utils.dataStore
import com.neui.yupipe.utils.potoken.BotGuardTokenGenerator
import timber.log.Timber
import java.io.File
import java.util.*
import java.util.concurrent.atomic.AtomicBoolean

@HiltAndroidApp
class App :
    Application(),
    SingletonImageLoader.Factory {
    @Inject internal lateinit var syncUtils: dagger.Lazy<SyncUtils>
    @Inject lateinit var deviceGraphicsClassifier: DeviceGraphicsClassifier

    internal val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    @Volatile internal var isInitialized = false
    internal val didRunImageCacheTrim = AtomicBoolean(false)

    private fun currentProcessName(): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getProcessName()
        } else {
            val pid = android.os.Process.myPid()
            val activityManager = getSystemService(ACTIVITY_SERVICE) as? ActivityManager
            activityManager?.runningAppProcesses?.firstOrNull { it.pid == pid }?.processName
        }

    @OptIn(DelicateCoroutinesApi::class)
    override fun onCreate() {
        super.onCreate()
        val t0 = if (BuildConfig.DEBUG) com.neui.yupipe.playback.PlaybackTiming.markProcessStart() else 0L
        if (BuildConfig.DEBUG) {
            com.neui.yupipe.innertube.InnerTube.TimingHook.onRetry = { attempt, delayMs ->
                Timber.tag(com.neui.yupipe.playback.PlaybackTiming.TAG).d(
                    "HTTP_RETRY attempt=$attempt delayMs=$delayMs tNs=${com.neui.yupipe.playback.PlaybackTiming.nowNanos()}"
                )
            }
        }
        instance = this
        if (currentProcessName()?.endsWith(":crash") == true) {
            if (BuildConfig.DEBUG) {
                Timber.plant(Timber.DebugTree())
            }
            return
        }
        BotGuardTokenGenerator.initialize(this)
        PreferenceStore.start(this)
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
            Timber.tag(com.neui.yupipe.playback.PlaybackTiming.TAG).d("PROCESS_START tNs=$t0")
        }
        try {
            Timber.plant(com.neui.yupipe.utils.GlobalLogTree())
        } catch (_: Exception) {
        }
        com.neui.yupipe.flaccore.FlacLogger.sink = { priority, tag, message ->
            com.neui.yupipe.utils.GlobalLog.append(priority, tag, message)
        }
        com.neui.yupipe.innertube.InnerTube.DiagnosticHook.onLog = { tag, message, isError ->
            if (isError) Timber.tag(tag).w(message) else Timber.tag(tag).d(message)
        }

        initializeCriticalSync()
        initializeDeferredAsync()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (currentProcessName()?.endsWith(":crash") == true) return
        val memoryCache = SingletonImageLoader.get(this).memoryCache ?: return
        when (level) {
            TRIM_MEMORY_BACKGROUND -> memoryCache.clear()
            TRIM_MEMORY_UI_HIDDEN -> memoryCache.trimToSize(memoryCache.maxSize / 4)
            TRIM_MEMORY_RUNNING_LOW -> memoryCache.trimToSize(memoryCache.maxSize / 2)
        }
    }

    private fun initializeCriticalSync() {
        ProxyAuth.init()
        CanvasArtworkPlaybackCache.init(this)
        CipherBootstrap.init(this, CipherEngineType.QUICKJS)
        YuPipeCanvas.initialize(
            bearerToken = BuildConfig.CANVAS_BEARER_TOKEN,
            tidalToken = BuildConfig.CANVAS_TIDAL_TOKEN,
        )
        SpotifyCanvasProvider.initialize(
            provider = {
                SpotifyTokenManager.ensureToken(this)
                Spotify.accessToken
            },
            logger = { Timber.tag("SpotifyCanvas").d(it) },
        )

        val locale = Locale.getDefault()
        val languageTag = locale.toLanguageTag().replace("-Hant", "")
        YouTube.locale = YouTubeLocale(
            gl = locale.country.takeIf { it in CountryCodeToName } ?: "US",
            hl = locale.language.takeIf { it in LanguageCodeToName }
                ?: languageTag.takeIf { it in LanguageCodeToName }
                ?: "en",
        )
        if (languageTag == "zh-TW") KuGou.useTraditionalChinese = true
        LastFM.initialize(apiKey = BuildConfig.LASTFM_API_KEY, secret = BuildConfig.LASTFM_SECRET)
        Spotify.logger = { level, message ->
            val (tag, msg) =
                if (message.startsWith("[SpotifySync] ")) {
                    "SpotifySync" to message.removePrefix("[SpotifySync] ")
                } else {
                    "SpotifyPipeline" to message
                }
            when (level) {
                "D" -> Timber.tag(tag).d(msg)
                "W" -> Timber.tag(tag).w(msg)
                "E" -> Timber.tag(tag).e(msg)
                else -> Timber.tag(tag).i(msg)
            }
        }
        installSpotifyHashRefresher()
        YouTube.traceLogger = { message ->
            Timber.tag("ArtistItemsTrace").d(message)
        }
    }

    private fun installSpotifyHashRefresher() {
        val refresher =
            SpotifyHashRefresher(
                discovery =
                    SpotifyHashDiscovery(
                        fetch = { url -> SpotifyGraphqlClient.gqlClient.get(url) { header(HttpHeaders.Accept, "*/*") }.bodyAsText() },
                    ),
                store = File(filesDir, "spotify_gql_hashes.json"),
            )
        Spotify.hashRefresher = refresher
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader = createAppImageLoader(context)

    companion object {
        lateinit var instance: App
            private set

        fun forgetAccount(
            context: Context,
            clearWebAuthSession: Boolean = true,
        ) {
            if (clearWebAuthSession) clearPlaybackWebAuthSession(context)
            CoroutineScope(Dispatchers.IO).launch {
                context.dataStore.edit { settings -> settings.clearPlaybackAuthSession() }
            }
        }
    }
}
