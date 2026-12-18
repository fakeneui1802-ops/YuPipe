/*
 * YuPipe (2026) | Modified work by MuwMix
 * Mochy-Music (2026) | Original work by © Mochy
 * GPL-3.0 License | Contributors: see git history
 */

package com.neui.yupipe.viewmodels

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import com.neui.yupipe.audiodsp.AudioLabEqPreset
import com.neui.yupipe.audiodsp.AudioLabState
import com.neui.yupipe.audiodsp.EightDParams
import com.neui.yupipe.audiodsp.LoudnessParams
import com.neui.yupipe.audiodsp.ReverbParams
import com.neui.yupipe.audiodsp.SpatialParams
import com.neui.yupipe.audiodsp.StageListener
import com.neui.yupipe.audiodsp.StageObject
import com.neui.yupipe.audiodsp.StagePreset
import com.neui.yupipe.audiodsp.StageSettings
import com.neui.yupipe.audiodsp.StageSource
import com.neui.yupipe.audiodsp.StageSpeakers
import com.neui.yupipe.playback.EqProfile
import com.neui.yupipe.playback.audio.AudioFxService
import com.neui.yupipe.playback.audio.AudioLabStore
import javax.inject.Inject

@HiltViewModel
class AudioLabViewModel @Inject constructor(
    private val store: AudioLabStore,
    private val audioFxService: AudioFxService,
) : ViewModel() {

    val state: StateFlow<AudioLabState> = store.state
    val bypassed: StateFlow<Boolean> = store.bypassed

    val stageLevels: FloatArray
        get() = audioFxService.stageLevels

    val loudnessReductionDb: Float
        get() = audioFxService.loudnessReductionDb

    fun setEqEnabled(enabled: Boolean) {
        store.setEqEnabled(enabled)
    }

    fun applyEqPreset(preset: AudioLabEqPreset) {
        store.applyEqPreset(preset)
    }

    fun setEqPreamp(preampDb: Float) {
        store.setEqPreamp(preampDb)
    }

    fun setEqBandGain(bandIndex: Int, gainDb: Float) {
        store.setEqBandGain(bandIndex, gainDb)
    }

    fun resetEq() {
        store.resetEq()
    }

    fun saveCustomEqPreset(name: String): AudioLabEqPreset? {
        return store.saveCustomEqPreset(name)
    }

    fun deleteCustomEqPreset(id: String) {
        store.deleteCustomEqPreset(id)
    }

    fun applyCustomEqPreset(preset: AudioLabEqPreset) {
        store.applyCustomEqPreset(preset)
    }

    fun importEqPresets(profiles: List<EqProfile>): Int {
        return store.importEqPresets(profiles)
    }

    fun updateReverb(transform: (ReverbParams) -> ReverbParams) {
        store.updateReverb(transform)
    }

    fun updateLoudness(transform: (LoudnessParams) -> LoudnessParams) {
        store.updateLoudness(transform)
    }

    fun updateSpatial(transform: (SpatialParams) -> SpatialParams) {
        store.updateSpatial(transform)
    }

    fun updateEightD(transform: (EightDParams) -> EightDParams) {
        store.updateEightD(transform)
    }

    fun updateStage(transform: (StageSettings) -> StageSettings) {
        store.updateStage(transform)
    }

    fun updateStageObject(id: Int, transform: (StageObject) -> StageObject) {
        store.updateStageObject(id, transform)
    }

    fun updateStageListener(transform: (StageListener) -> StageListener) {
        store.updateStageListener(transform)
    }

    fun addStageObject(source: StageSource): Boolean {
        return store.addStageObject(source)
    }

    fun removeStageObject(id: Int): Boolean {
        return store.removeStageObject(id)
    }

    fun applyStagePreset(preset: StagePreset) {
        store.applyStagePreset(preset)
    }

    fun setStageSpeakers(speakers: StageSpeakers) {
        store.setStageSpeakers(speakers)
    }

    fun resetAllFx() {
        store.resetAllFx()
    }

    fun toggleBypass() = store.toggleBypass()

    fun setBypassed(bypassed: Boolean) = store.setBypassed(bypassed)

    fun applySoundProfile(profileId: String) = store.applySoundProfile(profileId)
}
