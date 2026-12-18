/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.screens.downloads

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.neui.yupipe.R
import com.neui.yupipe.ui.component.YuPipeAlertDialog
import com.neui.yupipe.ui.component.YuPipeButton
import com.neui.yupipe.ui.component.YuPipeButtonVariant
import com.neui.yupipe.viewmodels.DownloadRemovalConfirmation

@Composable
internal fun DownloadRemovalConfirmationDialog(
    pendingRemoval: DownloadRemovalConfirmation,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    YuPipeAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.remove_download))
        },
        text = {
            Text(text = stringResource(pendingRemoval.confirmationMessageRes()))
        },
        confirmButton = {
            YuPipeButton(
                onClick = onConfirm,
                variant = YuPipeButtonVariant.Destructive,
            ) {
                Text(text = stringResource(R.string.delete))
            }
        },
        dismissButton = {
            YuPipeButton(
                onClick = onDismiss,
                variant = YuPipeButtonVariant.Ghost,
            ) {
                Text(text = stringResource(android.R.string.cancel))
            }
        },
    )
}

private fun DownloadRemovalConfirmation.confirmationMessageRes(): Int =
    when (this) {
        is DownloadRemovalConfirmation.Entry -> R.string.remove_download_confirm
        is DownloadRemovalConfirmation.Section -> R.string.remove_download_section_confirm
    }
