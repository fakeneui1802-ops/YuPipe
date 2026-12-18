/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.domain.repository

import com.neui.yupipe.constants.UpdateChannel
import com.neui.yupipe.models.AppUpdateInfo
import kotlinx.coroutines.flow.Flow

interface UpdateRepository {
    fun checkForUpdates(channel: UpdateChannel): Flow<AppUpdateInfo?>
    fun forceCheckForUpdates(channel: UpdateChannel): Flow<AppUpdateInfo?>
}