/*
 * YuPipe (2026) | Original work by MuwMix / GPL-3.0 License
 */

package com.neui.yupipe.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.neui.yupipe.designsystem.R

enum class YuPipeMood(@DrawableRes val drawableRes: Int) {
    Chill(R.drawable.yupipe_chill),
    Alert(R.drawable.yupipe_alert),
    Stress(R.drawable.yupipe_stress),
    Panic(R.drawable.yupipe_panic),
    Shrug(R.drawable.yupipe_shrug)
}

@Composable
fun YuPipeMascot(
    mood: YuPipeMood,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
) {
    Image(
        painter = painterResource(mood.drawableRes),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
    )
}
