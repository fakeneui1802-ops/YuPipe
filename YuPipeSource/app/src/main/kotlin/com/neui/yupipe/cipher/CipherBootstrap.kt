/*
 * YuPipe (2026)
 * © Rukamori — github.com/rukamori
 * GPL-3.0 License | Contributors: see git history
 * Do not remove or alter this notice. - Per GPL-3.0 Section 4 & Section 5
 */
package com.neui.yupipe.cipher

import android.content.Context
import android.util.Log
import com.neui.yupipe.BuildConfig
import com.neui.yupipe.innertube.YouTube
import com.neui.yupipe.obfuscator.MoriCipherConfig
import com.neui.yupipe.obfuscator.MoriCipherRuntime
import com.neui.yupipe.obfuscator.MoriPlayerScriptProvider
import com.neui.yupipe.obfuscator.MoriRhinoCipherAdapter
import com.neui.yupipe.obfuscator.quickjs.QuickJsCipher
import com.neui.yupipe.obfuscator.quickjs.QuickJsCipherAdapter
import com.neui.yupipe.obfuscator.quickjs.asQuickJsProvider
import java.io.File

object CipherBootstrap {
    private var initialized = false

    @Synchronized
    fun init(
        context: Context,
        defaultEngine: CipherEngineType = CipherEngineType.RHINO,
    ) {
        if (initialized) {
            CipherBridge.selectEngine(defaultEngine)
            return
        }

        CipherTrace.sink = if (BuildConfig.DEBUG) {
            { message -> Log.d("CipherTrace", message) }
        } else {
            null
        }

        val appContext = context.applicationContext
        val cacheDir = File(appContext.noBackupFilesDir, "mori_cipher")

        CipherBridge.registerFactory(CipherEngineType.RHINO) {
            MoriCipherRuntime.initialize(
                MoriCipherConfig(
                    cacheDirectory = cacheDir,
                    proxyProvider = { YouTube.streamProxy },
                ),
            )
            MoriRhinoCipherAdapter()
        }

        CipherBridge.registerFactory(CipherEngineType.QUICKJS) {
            val provider = MoriPlayerScriptProvider(
                cacheDirectory = cacheDir,
                proxyProvider = { YouTube.streamProxy },
            )
            val cipher = QuickJsCipher(
                context = appContext,
                playerScriptProvider = provider.asQuickJsProvider(),
            )
            QuickJsCipherAdapter(cipher)
        }

        CipherBridge.selectEngine(defaultEngine)
        initialized = true
    }
}
