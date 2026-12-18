/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.settings.account.providers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neui.yupipe.R
import com.neui.yupipe.spotify.SpotifyAccountUiState
import com.neui.yupipe.ui.component.YuPipeAlertDialog
import com.neui.yupipe.ui.component.YuPipeGooSwitch
import com.neui.yupipe.ui.screens.settings.SpotifyLoginSheet
import com.neui.yupipe.ui.theme.yupipeClickable

@Composable
fun AccountSpotifyLoginSheet(
    show: Boolean,
    spotifyState: SpotifyAccountUiState,
    onDismiss: () -> Unit,
    onLoginWithEmail: (email: String) -> Unit,
    onLoginWithPassword: (usernameOrEmail: String, password: String) -> Unit,
    onSubmitOtpCode: (code: String) -> Unit,
    onCancelLogin: () -> Unit,
    onLoginWithGoogle: (authCode: String?, idToken: String?) -> Unit = { _, _ -> },
) {
    if (show) {
        SpotifyLoginSheet(
            uiState = spotifyState,
            onLoginWithEmail = onLoginWithEmail,
            onLoginWithPassword = onLoginWithPassword,
            onSubmitOtpCode = onSubmitOtpCode,
            onCancelLogin = onCancelLogin,
            onDismiss = onDismiss,
            onLoginWithGoogle = onLoginWithGoogle,
        )
    }
}

@Composable
internal fun SpotifyOptionsDialog(
    spotifyState: SpotifyAccountUiState,
    showSpotifyPlaylists: Boolean,
    onShowSpotifyPlaylistsChange: (Boolean) -> Unit,
    onConnectSpotify: () -> Unit,
    onLogout: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    YuPipeAlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(text = stringResource(R.string.spotify_account))
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (!spotifyState.isAuthenticated) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .yupipeClickable(onClick = onConnectSpotify),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.spotify_icon),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.spotify_connect),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text =
                                        stringResource(
                                            if (spotifyState.requiresRelogin) {
                                                R.string.spotify_relogin_required
                                            } else {
                                                R.string.spotify_not_connected
                                            },
                                        ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .yupipeClickable(onClick = {
                                onShowSpotifyPlaylistsChange(!showSpotifyPlaylists)
                            }),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.spotify_icon),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.spotify_show_playlist),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stringResource(R.string.spotify_show_playlist_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                )
                            }
                            YuPipeGooSwitch(
                                checked = showSpotifyPlaylists,
                                onCheckedChange = onShowSpotifyPlaylistsChange,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.30f),
                        contentColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .fillMaxWidth()
                            .yupipeClickable(onClick = onLogout),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.logout),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.action_logout),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text(text = stringResource(R.string.cancel))
            }
        },
    )
}
