/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.media3.database.DatabaseProvider
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheSpan
import androidx.media3.datasource.cache.ContentMetadata
import androidx.media3.datasource.cache.ContentMetadataMutations
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.NoOpCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import com.neui.yupipe.constants.MaxCanvasCacheSizeKey
import com.neui.yupipe.constants.MaxSongCacheSizeKey
import com.neui.yupipe.data.repository.UpdateRepositoryImpl
import com.neui.yupipe.db.InternalDatabase
import com.neui.yupipe.db.MusicDatabase
import com.neui.yupipe.domain.repository.UpdateRepository
import com.neui.yupipe.storage.StorageFolderKind
import com.neui.yupipe.storage.StorageLocationRepository
import com.neui.yupipe.ui.player.CanvasArtworkPlaybackCache
import com.neui.yupipe.utils.dataStore
import com.neui.yupipe.utils.get
import java.io.File
import java.util.NavigableSet
import java.util.TreeSet
import javax.inject.Qualifier
import javax.inject.Singleton

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class PlayerCache

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class DownloadCache

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class CanvasCache

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class QobuzHttpClient

private class LazyCache(
    private val create: () -> SimpleCache,
) : Cache {
    private val lock = Any()

    @Volatile private var cache: SimpleCache? = null

    private fun delegateLocked(): SimpleCache = cache ?: create().also { cache = it }

    private inline fun <T> withDelegate(block: (SimpleCache) -> T): T =
        synchronized(lock) {
            block(delegateLocked())
        }

    override fun addListener(
        key: String,
        listener: Cache.Listener,
    ) = withDelegate { cache -> cache.addListener(key, listener) }

    override fun removeListener(
        key: String,
        listener: Cache.Listener,
    ) = withDelegate { cache -> cache.removeListener(key, listener) }

    override fun getCachedSpans(key: String): NavigableSet<CacheSpan> = withDelegate { cache -> cache.getCachedSpans(key) }

    override fun getKeys(): NavigableSet<String> = withDelegate { cache -> TreeSet(cache.keys) }

    override fun getCacheSpace(): Long = withDelegate { cache -> cache.cacheSpace }

    override fun getUid(): Long = withDelegate { cache -> cache.uid }

    override fun getCachedLength(
        key: String,
        position: Long,
        length: Long,
    ): Long = withDelegate { cache -> cache.getCachedLength(key, position, length) }

    override fun getCachedBytes(
        key: String,
        position: Long,
        length: Long,
    ): Long = withDelegate { cache -> cache.getCachedBytes(key, position, length) }

    override fun applyContentMetadataMutations(
        key: String,
        mutations: ContentMetadataMutations,
    ) = withDelegate { cache -> cache.applyContentMetadataMutations(key, mutations) }

    override fun getContentMetadata(key: String): ContentMetadata = withDelegate { cache -> cache.getContentMetadata(key) }

    override fun startReadWrite(
        key: String,
        position: Long,
        length: Long,
    ): CacheSpan = withDelegate { cache -> cache.startReadWrite(key, position, length) }

    override fun startReadWriteNonBlocking(
        key: String,
        position: Long,
        length: Long,
    ): CacheSpan? = withDelegate { cache -> cache.startReadWriteNonBlocking(key, position, length) }

    override fun startFile(
        key: String,
        position: Long,
        maxLength: Long,
    ): File = withDelegate { cache -> cache.startFile(key, position, maxLength) }

    override fun commitFile(
        file: File,
        length: Long,
    ) = withDelegate { cache -> cache.commitFile(file, length) }

    override fun releaseHoleSpan(holeSpan: CacheSpan) = withDelegate { cache -> cache.releaseHoleSpan(holeSpan) }

    override fun removeSpan(span: CacheSpan) = withDelegate { cache -> cache.removeSpan(span) }

    override fun removeResource(key: String) = withDelegate { cache -> cache.removeResource(key) }

    override fun isCached(
        key: String,
        position: Long,
        length: Long,
    ): Boolean = withDelegate { cache -> cache.isCached(key, position, length) }

    override fun release() {
        synchronized(lock) {
            cache?.release()
            cache = null
        }
    }
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Singleton
    @Provides
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.dataStore

    @Singleton
    @Provides
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): MusicDatabase = InternalDatabase.newInstance(context)

    @Singleton
    @Provides
    fun provideDatabaseProvider(
        @ApplicationContext context: Context,
    ): DatabaseProvider = StandaloneDatabaseProvider(context)

    @Singleton
    @Provides
    @PlayerCache
    fun providePlayerCache(
        @ApplicationContext context: Context,
        databaseProvider: DatabaseProvider,
    ): Cache =
        LazyCache {
            val cacheSize = context.dataStore.get(MaxSongCacheSizeKey, 1024)
            val evictor =
                when (cacheSize) {
                    -1 -> NoOpCacheEvictor()
                    else -> LeastRecentlyUsedCacheEvictor(cacheSizeMegabytesToBytes(cacheSize))
                }
            SimpleCache(
                StorageLocationRepository.cacheDirectory(context, StorageFolderKind.SONG_CACHE),
                evictor,
                databaseProvider,
            )
        }

    @Singleton
    @Provides
    @DownloadCache
    fun provideDownloadCache(
        @ApplicationContext context: Context,
        databaseProvider: DatabaseProvider,
    ): Cache =
        LazyCache {
            SimpleCache(
                StorageLocationRepository.cacheDirectory(context, StorageFolderKind.DOWNLOADS),
                NoOpCacheEvictor(),
                databaseProvider,
            )
        }

    @Singleton
    @Provides
    @CanvasCache
    fun provideCanvasCache(
        @ApplicationContext context: Context,
        databaseProvider: DatabaseProvider,
    ): Cache =
        LazyCache {
            val cacheSize = context.dataStore.get(MaxCanvasCacheSizeKey, CanvasArtworkPlaybackCache.DEFAULT_MAX_SIZE_MEGABYTES)
            val evictor =
                when (cacheSize) {
                    -1 -> NoOpCacheEvictor()
                    else -> LeastRecentlyUsedCacheEvictor(cacheSizeMegabytesToBytes(cacheSize))
                }
            SimpleCache(
                StorageLocationRepository.cacheDirectory(context, StorageFolderKind.CANVAS_CACHE),
                evictor,
                databaseProvider,
            )
        }

    @Singleton
    @Provides
    fun provideUpdateRepository(
        impl: UpdateRepositoryImpl
    ): UpdateRepository = impl

    @Singleton
    @Provides
    fun provideFlacConfig(@ApplicationContext context: Context): com.neui.yupipe.flaccore.FlacConfig {
        return com.neui.yupipe.lossless.FlacConfigImpl(context)
    }

    @Singleton
    @Provides
    fun provideFlacKvStore(@ApplicationContext context: Context): com.neui.yupipe.flaccore.FlacKvStore {
        return com.neui.yupipe.lossless.FlacKvStoreImpl(context)
    }

    @Singleton
    @Provides
    fun provideQbdlxSigner(): com.neui.yupipe.flaccore.qbdlx.QbdlxSigner {
        return com.neui.yupipe.flaccore.qbdlx.QbdlxSigner()
    }

    @Singleton
    @Provides
    @QobuzHttpClient
    fun provideQobuzHttpClient(): okhttp3.OkHttpClient {
        return okhttp3.OkHttpClient.Builder()
            .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
            .build()
    }

    @Singleton
    @Provides
    fun provideQobuzWebCredentialsClient(
        @QobuzHttpClient sharedClient: okhttp3.OkHttpClient,
    ): com.neui.yupipe.flaccore.qbdlx.QobuzWebCredentialsClient {
        return com.neui.yupipe.flaccore.qbdlx.QobuzWebCredentialsClient(sharedClient = sharedClient)
    }

    @Singleton
    @Provides
    fun provideQobuzWebCredentials(
        impl: com.neui.yupipe.flaccore.qbdlx.QobuzWebCredentialsClient,
    ): com.neui.yupipe.flaccore.qbdlx.QobuzWebCredentials = impl

    @Singleton
    @Provides
    fun provideQobuzLoginClient(
        @QobuzHttpClient sharedClient: okhttp3.OkHttpClient,
        webCredentials: com.neui.yupipe.flaccore.qbdlx.QobuzWebCredentials,
    ): com.neui.yupipe.flaccore.qbdlx.QobuzLoginClient {
        return com.neui.yupipe.flaccore.qbdlx.QobuzLoginClient(
            sharedClient = sharedClient,
            webCredentials = webCredentials,
        )
    }

    @Singleton
    @Provides
    fun provideQbdlxCredentialStore(
        config: com.neui.yupipe.flaccore.FlacConfig,
        kvStore: com.neui.yupipe.flaccore.FlacKvStore,
        webCreds: com.neui.yupipe.flaccore.qbdlx.QobuzWebCredentials,
    ): com.neui.yupipe.flaccore.qbdlx.QbdlxCredentialStore {
        return com.neui.yupipe.flaccore.qbdlx.QbdlxCredentialStore(
            config = config,
            kvStore = kvStore,
            poolProvider = com.neui.yupipe.flaccore.qbdlx.QbdlxPoolProvider { config.qbdlxTokenPool() },
            webCreds = webCreds,
        )
    }

    @Singleton
    @Provides
    fun provideQobuzAccountConnector(
        loginClient: com.neui.yupipe.flaccore.qbdlx.QobuzLoginClient,
        credentialStore: com.neui.yupipe.flaccore.qbdlx.QbdlxCredentialStore,
    ): com.neui.yupipe.flaccore.qbdlx.QobuzAccountConnector {
        return com.neui.yupipe.flaccore.qbdlx.QobuzAccountConnector(
            loginClient = loginClient,
            credentialStore = credentialStore,
        )
    }

    @Singleton
    @Provides
    fun provideQbdlxApiClient(
        config: com.neui.yupipe.flaccore.FlacConfig,
        @QobuzHttpClient sharedClient: okhttp3.OkHttpClient,
        signer: com.neui.yupipe.flaccore.qbdlx.QbdlxSigner,
        credentialStore: com.neui.yupipe.flaccore.qbdlx.QbdlxCredentialStore
    ): com.neui.yupipe.flaccore.qbdlx.QbdlxApiClient {
        return com.neui.yupipe.flaccore.qbdlx.QbdlxApiClient(
            config = config,
            sharedClient = sharedClient,
            signer = signer,
            signingResolver = credentialStore
        )
    }

    @Singleton
    @Provides
    fun provideAggregatorRateLimiter(): com.neui.yupipe.flaccore.ratelimit.AggregatorRateLimiter {
        return com.neui.yupipe.flaccore.ratelimit.AggregatorRateLimiter()
    }

    @Singleton
    @Provides
    fun provideQbdlxQobuzSource(
        apiClient: com.neui.yupipe.flaccore.qbdlx.QbdlxApiClient,
        credentialStore: com.neui.yupipe.flaccore.qbdlx.QbdlxCredentialStore,
        rateLimiter: com.neui.yupipe.flaccore.ratelimit.AggregatorRateLimiter,
        config: com.neui.yupipe.flaccore.FlacConfig
    ): com.neui.yupipe.flaccore.qbdlx.QbdlxQobuzSource {
        return com.neui.yupipe.flaccore.qbdlx.QbdlxQobuzSource(
            apiClient = apiClient,
            credentialStore = credentialStore,
            rateLimiter = rateLimiter,
            config = config
        )
    }

    @Singleton
    @Provides
    fun provideQbdlxStreamResolver(source: com.neui.yupipe.flaccore.qbdlx.QbdlxQobuzSource): com.neui.yupipe.flaccore.streaming.QbdlxStreamResolver {
        return com.neui.yupipe.flaccore.streaming.QbdlxStreamResolver(source)
    }

    @Singleton
    @Provides
    fun provideMonochromeConfig(@ApplicationContext context: Context): com.neui.yupipe.flaccore.monochrome.MonochromeConfig {
        return com.neui.yupipe.lossless.MonochromeConfigImpl(context)
    }

    @Singleton
    @Provides
    fun provideMonoHttpClient(): com.neui.yupipe.flaccore.monochrome.MonoHttpClient {
        val client = okhttp3.OkHttpClient.Builder()
            .connectTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        return com.neui.yupipe.lossless.MonoHttpClientImpl(client)
    }

    @Singleton
    @Provides
    fun provideMonochromeServers(
        kvStore: com.neui.yupipe.flaccore.FlacKvStore,
        config: com.neui.yupipe.flaccore.monochrome.MonochromeConfig,
    ): com.neui.yupipe.flaccore.monochrome.MonochromeServers {
        return com.neui.yupipe.flaccore.monochrome.MonochromeServers(
            kvStore = kvStore,
            config = config,
        )
    }

    @Singleton
    @Provides
    fun provideMonochromeWebCheck(
        @ApplicationContext context: Context,
    ): com.neui.yupipe.flaccore.monochrome.MonochromeWebCheck {
        return com.neui.yupipe.lossless.MonochromeWebCheckImpl(context.applicationContext)
    }

    @Singleton
    @Provides
    fun provideMonochromeSessionManager(
        kvStore: com.neui.yupipe.flaccore.FlacKvStore,
        httpClient: com.neui.yupipe.flaccore.monochrome.MonoHttpClient,
        webCheck: com.neui.yupipe.flaccore.monochrome.MonochromeWebCheck,
    ): com.neui.yupipe.flaccore.monochrome.MonochromeSessionManager {
        return com.neui.yupipe.flaccore.monochrome.MonochromeSessionManager(
            kvStore = kvStore,
            httpClient = httpClient,
            webCheck = webCheck,
        )
    }

    @Singleton
    @Provides
    fun provideMonochromeSource(
        servers: com.neui.yupipe.flaccore.monochrome.MonochromeServers,
        httpClient: com.neui.yupipe.flaccore.monochrome.MonoHttpClient,
        session: com.neui.yupipe.flaccore.monochrome.MonochromeSessionManager,
    ): com.neui.yupipe.flaccore.monochrome.MonochromeSource {
        return com.neui.yupipe.flaccore.monochrome.MonochromeSource(
            servers = servers,
            httpClient = httpClient,
            session = session,
        )
    }

    @Singleton
    @Provides
    fun provideMonochromeStreamResolver(
        source: com.neui.yupipe.flaccore.monochrome.MonochromeSource,
        config: com.neui.yupipe.flaccore.monochrome.MonochromeConfig,
    ): com.neui.yupipe.flaccore.streaming.MonochromeStreamResolver {
        return com.neui.yupipe.flaccore.streaming.MonochromeStreamResolver(
            source = source,
            config = config,
        )
    }

    @Singleton
    @Provides
    fun provideAddonConfigStore(
        impl: com.neui.yupipe.lossless.AddonConfigStoreImpl,
    ): com.neui.yupipe.addons.AddonConfigStore = impl

    @Singleton
    @Provides
    fun provideAddonManager(
        store: com.neui.yupipe.addons.AddonConfigStore,
    ): com.neui.yupipe.addons.AddonManager {
        return com.neui.yupipe.addons.AddonManager(configStore = store)
    }

    @Singleton
    @Provides
    fun provideFlacStreamRegistry(
        qbdlxResolver: com.neui.yupipe.flaccore.streaming.QbdlxStreamResolver,
        monochromeResolver: com.neui.yupipe.flaccore.streaming.MonochromeStreamResolver,
        monochromeConfig: com.neui.yupipe.flaccore.monochrome.MonochromeConfig,
        addonManager: com.neui.yupipe.addons.AddonManager,
    ): com.neui.yupipe.flaccore.streaming.FlacStreamRegistry {
        return com.neui.yupipe.flaccore.streaming.FlacStreamRegistry(
            qbdlx = { q, ql -> qbdlxResolver.resolve(q, ql) },
            monochrome = { q, ql -> monochromeResolver.resolve(q, ql) },
            providerOrder = { monochromeConfig.providerOrder() },
            dynamicResolvers = { addonManager.getResolvers() },
        )
    }

    @Singleton
    @Provides
    fun provideLosslessStreamResolver(
        registry: com.neui.yupipe.flaccore.streaming.FlacStreamRegistry
    ): com.neui.yupipe.playback.resolvers.LosslessStreamResolver {
        return com.neui.yupipe.lossless.FlacCoreLosslessStreamResolver(registry)
    }
}


private const val CacheSizeBytesPerMegabyte = 1024L * 1024L

private fun cacheSizeMegabytesToBytes(sizeMegabytes: Int): Long = sizeMegabytes.toLong().coerceAtLeast(0L) * CacheSizeBytesPerMegabyte
