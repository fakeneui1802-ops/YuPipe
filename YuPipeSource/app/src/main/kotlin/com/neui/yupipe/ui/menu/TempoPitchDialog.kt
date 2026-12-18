/*
 * YuPipe (2026) | Modified work by MuwMix
 * YuPipe (2026) | Original work by © Rukamori
 * GPL-3.0 License | Contributors: see git history
 */

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.neui.yupipe.ui.menu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.media3.common.PlaybackParameters
import com.neui.yupipe.ui.component.YuPipeAlertDialog
import com.neui.yupipe.ui.component.YuPipeButton
import com.neui.yupipe.ui.component.YuPipeButtonVariant
import com.neui.yupipe.ui.main.LocalPlayerConnection
import com.neui.yupipe.R
import com.neui.yupipe.ui.menu.tempo.PitchControls
import com.neui.yupipe.ui.menu.tempo.PitchMax
import com.neui.yupipe.ui.menu.tempo.PitchMin
import com.neui.yupipe.ui.menu.tempo.PitchMode
import com.neui.yupipe.ui.menu.tempo.TempoControls
import com.neui.yupipe.ui.menu.tempo.TempoMax
import com.neui.yupipe.ui.menu.tempo.TempoMin
import com.neui.yupipe.ui.menu.tempo.isPitchSemitoneAligned
import com.neui.yupipe.ui.menu.tempo.safeCoerceIn

@Composable
fun TempoPitchDialog(onDismiss: () -> Unit) {
    val playerConnection = LocalPlayerConnection.current ?: return
    val initialSpeed = remember { playerConnection.player.playbackParameters.speed }
    val initialPitch = remember { playerConnection.player.playbackParameters.pitch }

    var tempo by remember {
        mutableFloatStateOf(initialSpeed.safeCoerceIn(TempoMin, TempoMax, fallback = 1f))
    }

    var pitch by remember {
        mutableFloatStateOf(initialPitch.safeCoerceIn(PitchMin, PitchMax, fallback = 1f))
    }

    var pitchMode by rememberSaveable {
        mutableStateOf(
            if (isPitchSemitoneAligned(pitch)) PitchMode.Semitones else PitchMode.Multiplier,
        )
    }

    val applyPlaybackParameters: (Float, Float) -> Unit =
        remember(playerConnection) {
            { speed, pitchMultiplier ->
                playerConnection.player.playbackParameters =
                    PlaybackParameters(
                        speed.coerceIn(TempoMin, TempoMax),
                        pitchMultiplier.coerceIn(PitchMin, PitchMax),
                    )
            }
        }

    YuPipeAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.tempo_and_pitch))
        },
        dismissButton = {
            YuPipeButton(
                onClick = {
                    tempo = 1f
                    pitch = 1f
                    applyPlaybackParameters(tempo, pitch)
                },
                variant = YuPipeButtonVariant.Ghost,
            ) {
                Text(stringResource(R.string.reset))
            }
        },
        confirmButton = {
            YuPipeButton(
                onClick = onDismiss,
                variant = YuPipeButtonVariant.Primary,
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
            ) {
                TempoControls(
                    tempo = tempo,
                    pitch = pitch,
                    onTempoChange = { tempo = it },
                    applyPlaybackParameters = applyPlaybackParameters,
                )

                HorizontalDivider()

                PitchControls(
                    pitch = pitch,
                    tempo = tempo,
                    pitchMode = pitchMode,
                    onPitchModeChange = { pitchMode = it },
                    onPitchChange = { pitch = it },
                    applyPlaybackParameters = applyPlaybackParameters,
                )
            }
        },
    )
}
