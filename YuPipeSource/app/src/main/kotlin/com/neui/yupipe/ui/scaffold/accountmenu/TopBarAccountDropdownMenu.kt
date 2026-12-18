/*
 * YuPipe (2026) | Original work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.ui.scaffold.accountmenu

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.neui.yupipe.R
import com.neui.yupipe.ui.component.YuPipePopupMenu
import com.neui.yupipe.ui.component.glass.GlassState
import com.neui.yupipe.ui.settings.SettingsDimensions

@Composable
internal fun TopBarAccountDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    glassState: GlassState? = null,
    blurRadius: Float = SettingsDimensions.BlurRadiusDefault,
    blurNavBar: Boolean = true,
    pureBlack: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    YuPipePopupMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        glassState = glassState,
        blurRadius = blurRadius,
        blurNavBar = blurNavBar,
        pureBlack = pureBlack,
        paneTitle = stringResource(R.string.more_options),
        content = content,
    )
}
