/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.di

import com.neui.yupipe.data.repository.AccountRepository
import com.neui.yupipe.data.repository.AccountRepositoryImpl
import com.neui.yupipe.data.repository.SettingsRepository
import com.neui.yupipe.data.repository.SettingsRepositoryImpl
import com.neui.yupipe.downloads.DownloadRepository
import com.neui.yupipe.downloads.Media3DownloadRepository
import com.neui.yupipe.lyrics.language.LyricsTranslationUseCase
import com.neui.yupipe.lyrics.language.LyricsTranslationUseCaseImpl
import com.neui.yupipe.repository.LyricsRepository
import com.neui.yupipe.repository.LyricsRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindAccountRepository(
        impl: AccountRepositoryImpl
    ): AccountRepository

    @Binds
    @Singleton
    abstract fun bindLyricsRepository(
        impl: LyricsRepositoryImpl
    ): LyricsRepository

    @Binds
    @Singleton
    abstract fun bindLyricsTranslationUseCase(
        impl: LyricsTranslationUseCaseImpl
    ): LyricsTranslationUseCase

    @Binds
    @Singleton
    abstract fun bindDownloadRepository(
        impl: Media3DownloadRepository
    ): DownloadRepository
}