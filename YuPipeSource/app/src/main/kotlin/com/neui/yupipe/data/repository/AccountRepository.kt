/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.data.repository

import kotlinx.coroutines.flow.Flow
import com.neui.yupipe.utils.SavedAccountCollection

data class UserAccountInfo(
    val name: String,
    val email: String,
    val handle: String,
    val avatarUrl: String?,
    val savedAccounts: SavedAccountCollection,
    val activeInnerTubeCookie: String,
    val activeDataSyncId: String,
    val isLoggedIn: Boolean
)

interface AccountRepository {
    fun getAccountInfo(): Flow<UserAccountInfo>
    suspend fun logout(): Result<Unit>
}
