package com.stagecue.app.ui.tools

import com.stagecue.shared.model.PitchReading
import com.stagecue.shared.model.TuningPreset
import com.stagecue.shared.mvi.UiEffect
import com.stagecue.shared.mvi.UiIntent
import com.stagecue.shared.mvi.UiState

data class ToolsState(
    // Tuner
    val selectedPreset: TuningPreset = TuningPreset.STANDARD,
    val isTunerListening: Boolean = false,
    val pitchReading: PitchReading? = null,
    val hasMicPermission: Boolean = false,
    val tunerHint: String = "Bấm Bật micro để lên dây hoặc chọn dây để kiểm thử",
    // Metronome
    val bpm: Int = 100,
    val beatsPerBar: Int = 4,
    val isMetronomeRunning: Boolean = false,
    val currentBeat: Int = -1
) : UiState

sealed interface ToolsIntent : UiIntent {
    data class SelectPreset(val preset: TuningPreset) : ToolsIntent
    data class MicPermissionChanged(val granted: Boolean) : ToolsIntent
    data object ToggleTuner : ToolsIntent
    data class SimulateStringPitch(val frequencyHz: Double) : ToolsIntent
    data class SetBpm(val bpm: Int) : ToolsIntent
    data class AdjustBpm(val delta: Int) : ToolsIntent
    data class SetBeatsPerBar(val beats: Int) : ToolsIntent
    data object TapTempo : ToolsIntent
    data object ToggleMetronome : ToolsIntent
    data object StopAll : ToolsIntent
}

sealed interface ToolsEffect : UiEffect {
    data object RequestMicPermission : ToolsEffect
    data class ShowMessage(val message: String) : ToolsEffect
}
