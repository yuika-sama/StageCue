package com.stagecue.app.ui.tools

import com.stagecue.app.audio.MetronomeEngine
import com.stagecue.app.audio.TunerAudioEngine
import com.stagecue.shared.engine.YinPitchDetector
import com.stagecue.shared.mvi.MviStore
import kotlinx.coroutines.CoroutineScope

class ToolsStore(
    private val metronomeEngine: MetronomeEngine,
    private val tunerAudioEngine: TunerAudioEngine,
    private val scope: CoroutineScope
) : MviStore<ToolsState, ToolsIntent, ToolsEffect>(ToolsState()) {

    private val tapTimestamps = mutableListOf<Long>()

    override fun processIntent(intent: ToolsIntent) {
        when (intent) {
            is ToolsIntent.SelectPreset -> setState {
                copy(
                    selectedPreset = intent.preset,
                    pitchReading = pitchReading?.let { YinPitchDetector.analyzePitch(it.frequencyHz, intent.preset) }
                )
            }

            is ToolsIntent.MicPermissionChanged -> {
                setState { copy(hasMicPermission = intent.granted) }
                if (!intent.granted) {
                    tunerAudioEngine.stop()
                    setState {
                        copy(
                            isTunerListening = false,
                            tunerHint = "Chưa có quyền micro. Bạn vẫn có thể chọn dây mẫu để kiểm thử."
                        )
                    }
                }
            }

            ToolsIntent.ToggleTuner -> {
                if (currentState.isTunerListening) {
                    tunerAudioEngine.stop()
                    setState { copy(isTunerListening = false, tunerHint = "Đã tắt micro") }
                } else if (!currentState.hasMicPermission) {
                    sendEffect(ToolsEffect.RequestMicPermission)
                } else {
                    startTuner()
                }
            }

            is ToolsIntent.SimulateStringPitch -> {
                val reading = YinPitchDetector.analyzePitch(intent.frequencyHz, currentState.selectedPreset)
                setState {
                    copy(
                        pitchReading = reading,
                        tunerHint = "Đang mô phỏng dây ${reading.targetString.label}"
                    )
                }
            }

            is ToolsIntent.SetBpm -> setState { copy(bpm = intent.bpm.coerceIn(30, 300)) }

            is ToolsIntent.AdjustBpm -> setState { copy(bpm = (bpm + intent.delta).coerceIn(30, 300)) }

            is ToolsIntent.SetBeatsPerBar -> setState { copy(beatsPerBar = intent.beats, currentBeat = -1) }

            ToolsIntent.TapTempo -> handleTapTempo()

            ToolsIntent.ToggleMetronome -> {
                if (currentState.isMetronomeRunning) {
                    metronomeEngine.stop()
                    setState { copy(isMetronomeRunning = false, currentBeat = -1) }
                } else {
                    setState { copy(isMetronomeRunning = true) }
                    metronomeEngine.start(
                        scope = scope,
                        bpmProvider = { currentState.bpm },
                        beatsPerBarProvider = { currentState.beatsPerBar },
                        onBeat = { beat -> setState { copy(currentBeat = beat) } }
                    )
                }
            }

            ToolsIntent.StopAll -> {
                metronomeEngine.stop()
                tunerAudioEngine.stop()
                setState { copy(isMetronomeRunning = false, isTunerListening = false, currentBeat = -1) }
            }
        }
    }

    private fun startTuner() {
        setState { copy(isTunerListening = true, tunerHint = "Đang lắng nghe... hãy gảy một dây") }
        tunerAudioEngine.start(
            scope = scope,
            presetProvider = { currentState.selectedPreset },
            onReading = { reading ->
                if (reading != null) {
                    setState { copy(pitchReading = reading) }
                }
            },
            onError = { error ->
                setState { copy(isTunerListening = false, tunerHint = error) }
                sendEffect(ToolsEffect.ShowMessage(error))
            }
        )
    }

    private fun handleTapTempo() {
        val now = System.currentTimeMillis()
        if (tapTimestamps.isNotEmpty() && now - tapTimestamps.last() > 2500L) {
            tapTimestamps.clear()
        }
        tapTimestamps += now
        if (tapTimestamps.size >= 2) {
            val recent = tapTimestamps.takeLast(5)
            val intervals = recent.zipWithNext { a, b -> b - a }
            val avg = intervals.average()
            if (avg > 0) {
                val computed = (60_000.0 / avg).toInt().coerceIn(30, 300)
                setState { copy(bpm = computed) }
            }
        }
    }
}
