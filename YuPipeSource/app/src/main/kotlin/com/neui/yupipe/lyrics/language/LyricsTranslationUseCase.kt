/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.lyrics.language

import android.content.Context
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import com.neui.yupipe.ai.AiLyricsTranslator
import com.neui.yupipe.ai.AiServiceConfig
import com.neui.yupipe.constants.AiApiKeyKey
import com.neui.yupipe.constants.AiApiValidationStatus
import com.neui.yupipe.constants.AiApiValidationStatusKey
import com.neui.yupipe.constants.AiCustomEndpointKey
import com.neui.yupipe.constants.AiCustomModelKey
import com.neui.yupipe.constants.AiProvider
import com.neui.yupipe.constants.AiProviderKey
import com.neui.yupipe.constants.AiSelectedModelKey
import com.neui.yupipe.extensions.toEnum
import com.neui.yupipe.utils.dataStore
import javax.inject.Inject
import javax.inject.Singleton

interface LyricsTranslationUseCase {
    suspend fun translateAi(lyrics: String, targetLanguage: String): String
    suspend fun onAiTranslationFailed()
    suspend fun translateStandard(lyrics: String, targetLanguage: String, trackId: String? = null): String
}

@Singleton
class LyricsTranslationUseCaseImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : LyricsTranslationUseCase {
    override suspend fun translateAi(lyrics: String, targetLanguage: String): String = withContext(Dispatchers.IO) {
        val prefs = context.dataStore.data.first()
        val config = AiServiceConfig(
            provider = prefs[AiProviderKey].toEnum(AiProvider.NONE),
            apiKey = prefs[AiApiKeyKey].orEmpty(),
            customEndpoint = prefs[AiCustomEndpointKey].orEmpty(),
            model = if (prefs[AiProviderKey].toEnum(AiProvider.NONE) == AiProvider.CUSTOM) {
                prefs[AiCustomModelKey].orEmpty()
            } else {
                prefs[AiSelectedModelKey].orEmpty()
            },
        )
        val translatedLyrics = AiLyricsTranslator().translate(
            config = config,
            lyrics = lyrics,
            targetLanguage = targetLanguage.ifBlank { "ENGLISH" },
        )
        context.dataStore.edit { settings ->
            settings[AiApiValidationStatusKey] = AiApiValidationStatus.SUCCESS.name
        }
        translatedLyrics
    }

    override suspend fun onAiTranslationFailed(): Unit = withContext(Dispatchers.IO) {
        context.dataStore.edit { settings ->
            settings[AiApiValidationStatusKey] = AiApiValidationStatus.FAILED.name
        }
    }

    override suspend fun translateStandard(
        lyrics: String,
        targetLanguage: String,
        trackId: String?,
    ): String = withContext(Dispatchers.IO) {
        val resolvedTarget = targetLanguage.ifBlank {
            context.resources.configuration.locales[0]?.toLanguageTag().orEmpty().ifBlank { "en" }
        }
        val cacheKey = if (!trackId.isNullOrBlank()) {
            "${trackId}_${lyrics.hashCode()}"
        } else {
            lyrics.hashCode().toString()
        }
        LyricsTranslator.translate(
            lyrics = lyrics,
            targetLanguage = resolvedTarget,
            cacheDir = context.cacheDir,
            cacheKey = cacheKey,
        )
    }
}
