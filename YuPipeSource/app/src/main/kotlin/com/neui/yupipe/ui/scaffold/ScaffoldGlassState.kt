/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.scaffold

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import com.neui.yupipe.constants.DisableBlurKey
import com.neui.yupipe.ui.component.glass.GlassState
import com.neui.yupipe.ui.component.glass.rememberGlassState
import com.neui.yupipe.utils.rememberPreference

@Immutable
internal data class ScaffoldGlassState(
    val glassState: GlassState,
    val effectiveGlassState: GlassState?,
)

@Composable
internal fun rememberScaffoldGlassState(blurNavBar: Boolean): ScaffoldGlassState {
    val (disableBlur) = rememberPreference(DisableBlurKey, false)
    val blurEnabled = blurNavBar && !disableBlur
    val glassState = rememberGlassState()

    return remember(glassState, blurEnabled) {
        ScaffoldGlassState(
            glassState = glassState,
            effectiveGlassState = if (blurEnabled) glassState else null,
        )
    }
}
