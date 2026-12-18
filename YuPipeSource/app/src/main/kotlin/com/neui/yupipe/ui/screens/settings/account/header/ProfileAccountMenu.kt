/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.settings.account.header

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import com.neui.yupipe.home.state.AccountChannelUiModel
import com.neui.yupipe.home.state.AccountChannelsState
import com.neui.yupipe.ui.screens.settings.account.menu.AccountActionGroup
import com.neui.yupipe.ui.screens.settings.account.menu.AccountChannelsSection
import com.neui.yupipe.ui.screens.settings.account.menu.AccountMenuSheet
import com.neui.yupipe.ui.screens.settings.account.menu.SavedAccountsSection
import com.neui.yupipe.utils.SavedAccount
import com.neui.yupipe.utils.SavedAccountCollection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileAccountMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    accountChannelsState: AccountChannelsState,
    activeDataSyncId: String?,
    onSwitchAccountChannel: (AccountChannelUiModel) -> Unit,
    savedAccounts: SavedAccountCollection,
    activeInnerTubeCookie: String,
    onRemoveAccount: (SavedAccount) -> Unit,
    onSwitchAccount: (SavedAccount) -> Unit,
    isLoggedIn: Boolean,
    onSaveAccount: () -> Unit,
    onAddAnotherAccount: () -> Unit,
    onRetryAccountChannels: () -> Unit = {},
    onLogout: () -> Unit = {},
    onBrowserLogin: () -> Unit = {},
    onAdvancedLogin: () -> Unit = {},
) {
    if (!expanded) return

    AccountMenuSheet(
        onDismissRequest = onDismissRequest,
    ) {
        if (isLoggedIn) {
            AccountChannelsSection(
                accountChannelsState = accountChannelsState,
                activeDataSyncId = activeDataSyncId,
                onSwitchAccountChannel = onSwitchAccountChannel,
                onDismissRequest = onDismissRequest,
                onRetry = onRetryAccountChannels,
            )
        }

        SavedAccountsSection(
            savedAccounts = savedAccounts,
            activeInnerTubeCookie = activeInnerTubeCookie,
            onSwitchAccount = onSwitchAccount,
            onRemoveAccount = onRemoveAccount,
            onDismissRequest = onDismissRequest,
        )

        AccountActionGroup(
            isLoggedIn = isLoggedIn,
            isCurrentSaved = savedAccounts.accounts.any { it.innerTubeCookie == activeInnerTubeCookie },
            onSaveAccount = onSaveAccount,
            onAddAnotherAccount = onAddAnotherAccount,
            onAdvancedLogin = onAdvancedLogin,
            onDismissRequest = onDismissRequest,
            onLogout = onLogout,
            onBrowserLogin = onBrowserLogin,
        )
    }
}
