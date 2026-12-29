package com.stagecue.app.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.stagecue.shared.engine.YinPitchDetector
import com.stagecue.shared.model.PitchReading
import com.stagecue.shared.model.TuningPreset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TunerAudioEngine {
    private val sampleRate = 44100
    private val frameSize = 4096
    private var job: Job? = null

    @SuppressLint("MissingPermission")
    fun start(
        scope: CoroutineScope,
        presetProvider: () -> TuningPreset,
        onReading: (PitchReading?) -> Unit,
        onError: (String) -> Unit
    ) {
        stop()
        job = scope.launch(Dispatchers.Default) {
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(frameSize * 2)

            val recorder = runCatching {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf
                )
            }.getOrNull()

            if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
                onError("Không thể khởi tạo micro trên thiết bị này")
                return@launch
            }

            val pcm = ShortArray(frameSize)
            val floats = FloatArray(frameSize)
            try {
                recorder.startRecording()
                while (isActive) {
                    val read = recorder.read(pcm, 0, frameSize)
                    if (read > 512) {
                        for (i in 0 until read) {
                            floats[i] = pcm[i] / 32768f
                        }
                        val freq = YinPitchDetector.detectFrequency(floats, sampleRate)
                        onReading(freq?.let { YinPitchDetector.analyzePitch(it, presetProvider()) })
                    }
                }
            } catch (t: Throwable) {
                onError(t.message ?: "Lỗi đọc micro")
            } finally {
                runCatching {
                    recorder.stop()
                    recorder.release()
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
