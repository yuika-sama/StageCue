package com.stagecue.app.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Low-latency synthesized metronome click (0 third-party WAV assets, 100% commercial-safe).
 */
class MetronomeEngine {
    private val sampleRate = 44100
    private val accentClick = synthesizeClick(freqHz = 1200.0, durationMs = 28, volume = 0.85)
    private val normalClick = synthesizeClick(freqHz = 820.0, durationMs = 22, volume = 0.55)
    private var job: Job? = null

    private fun synthesizeClick(freqHz: Double, durationMs: Int, volume: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val envelope = exp(-t * 140.0)
            val sample = sin(2.0 * PI * freqHz * t) * envelope * volume
            (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    fun start(
        scope: CoroutineScope,
        bpmProvider: () -> Int,
        beatsPerBarProvider: () -> Int,
        onBeat: (Int) -> Unit
    ) {
        stop()
        job = scope.launch(Dispatchers.Default) {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(accentClick.size * 2)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull()

            track?.play()
            var beat = 0
            try {
                while (isActive) {
                    val beatsPerBar = beatsPerBarProvider().coerceAtLeast(1)
                    val currentBeat = beat % beatsPerBar
                    onBeat(currentBeat)
                    val click = if (currentBeat == 0) accentClick else normalClick
                    runCatching { track?.write(click, 0, click.size) }
                    val bpm = bpmProvider().coerceIn(30, 300)
                    val intervalMs = (60_000L / bpm)
                    delay(intervalMs)
                    beat++
                }
            } finally {
                runCatching {
                    track?.stop()
                    track?.release()
                }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
