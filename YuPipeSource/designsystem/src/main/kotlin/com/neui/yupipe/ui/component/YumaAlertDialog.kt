/* YuPipe (2026) | Original work by MuwMix | GPL-3.0 License */

package com.neui.yupipe.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.neui.yupipe.ui.settings.SettingsDimensions
import com.neui.yupipe.ui.theme.LocalAccentFontFamily
import com.neui.yupipe.ui.theme.LocalYuPipeColors
import com.neui.yupipe.ui.theme.TestThemeWrapper
import com.neui.yupipe.ui.theme.ThemePreviews

@Composable
fun YuPipeAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    icon: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = modifier
                .padding(horizontal = SettingsDimensions.DialogHorizontalMargin)
                .widthIn(max = SettingsDimensions.DialogMaxWidth)
                .fillMaxWidth(),
            shape = RoundedCornerShape(SettingsDimensions.DialogCornerRadius),
            color = LocalYuPipeColors.current.sheetBackground,
            border = BorderStroke(
                width = SettingsDimensions.GlassBorderThickness,
                color = LocalYuPipeColors.current.glassBorder,
            ),
            tonalElevation = 0.dp,
        ) {
            Column(
                modifier = Modifier.padding(SettingsDimensions.DialogContentPadding),
            ) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (title != null || text != null) 16.dp else 24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CompositionLocalProvider(
                            LocalContentColor provides MaterialTheme.colorScheme.secondary,
                        ) {
                            icon()
                        }
                    }
                }

                if (title != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (text != null) 16.dp else 24.dp),
                        contentAlignment = if (icon != null) Alignment.Center else Alignment.CenterStart,
                    ) {
                        ProvideTextStyle(
                            value = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = LocalAccentFontFamily.current,
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                        ) {
                            title()
                        }
                    }
                }

                if (text != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 24.dp),
                    ) {
                        ProvideTextStyle(
                            value = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        ) {
                            text()
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dismissButton?.invoke()
                    confirmButton()
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun YuPipeAlertDialogPreview() {
    TestThemeWrapper {
        YuPipeAlertDialog(
            onDismissRequest = {},
            title = { Text("Delete playlist?") },
            text = { Text("This action cannot be undone.") },
            dismissButton = {
                YuPipeButton(
                    onClick = {},
                    variant = YuPipeButtonVariant.Secondary,
                ) {
                    Text("Cancel")
                }
            },
            confirmButton = {
                YuPipeButton(
                    onClick = {},
                    variant = YuPipeButtonVariant.Destructive,
                ) {
                    Text("Delete")
                }
            },
        )
    }
}
