package com.stagecue.shared.engine

import com.stagecue.shared.model.PitchReading
import com.stagecue.shared.model.TuningPreset
import kotlin.math.abs
import kotlin.math.log2

/**
 * Pure Kotlin YIN pitch detector (commercial-safe, zero external audio libraries).
 */
object YinPitchDetector {
    fun detectFrequency(
        samples: FloatArray,
        sampleRate: Int,
        minFreqHz: Double = 60.0,
        maxFreqHz: Double = 1000.0,
        threshold: Double = 0.15
    ): Double? {
        if (samples.size < 512) return null

        // Quick RMS silence gate
        var energy = 0.0
        for (s in samples) energy += s * s
        val rms = kotlin.math.sqrt(energy / samples.size)
        if (rms < 0.01) return null

        val maxTau = (sampleRate / minFreqHz).toInt().coerceAtMost(samples.size / 2)
        val minTau = (sampleRate / maxFreqHz).toInt().coerceAtLeast(2)
        if (minTau >= maxTau) return null

        val yinBuffer = DoubleArray(maxTau + 1)

        // Step 1: Difference function
        for (tau in 1..maxTau) {
            var sum = 0.0
            val limit = samples.size - maxTau
            for (i in 0 until limit) {
                val delta = (samples[i] - samples[i + tau]).toDouble()
                sum += delta * delta
            }
            yinBuffer[tau] = sum
        }

        // Step 2: Cumulative mean normalized difference
        yinBuffer[0] = 1.0
        var runningSum = 0.0
        for (tau in 1..maxTau) {
            runningSum += yinBuffer[tau]
            yinBuffer[tau] = if (runningSum == 0.0) 1.0 else yinBuffer[tau] * tau / runningSum
        }

        // Step 3: Absolute threshold
        var tauEstimate = -1
        for (tau in minTau..maxTau) {
            if (yinBuffer[tau] < threshold) {
                var t = tau
                while (t + 1 <= maxTau && yinBuffer[t + 1] < yinBuffer[t]) {
                    t++
                }
                tauEstimate = t
                break
            }
        }
        if (tauEstimate == -1) return null

        // Step 4: Parabolic interpolation for sub-sample accuracy
        val betterTau = if (tauEstimate > 1 && tauEstimate < maxTau) {
            val s0 = yinBuffer[tauEstimate - 1]
            val s1 = yinBuffer[tauEstimate]
            val s2 = yinBuffer[tauEstimate + 1]
            val denom = 2.0 * (2.0 * s1 - s2 - s0)
            if (abs(denom) > 1e-9) tauEstimate + (s2 - s0) / denom else tauEstimate.toDouble()
        } else {
            tauEstimate.toDouble()
        }

        val freq = sampleRate / betterTau
        return if (freq in minFreqHz..maxFreqHz) freq else null
    }

    fun analyzePitch(frequencyHz: Double, preset: TuningPreset): PitchReading {
        val closest = preset.strings.minByOrNull { abs(centsBetween(frequencyHz, it.frequencyHz)) }
            ?: preset.strings.first()
        val cents = centsBetween(frequencyHz, closest.frequencyHz)
        return PitchReading(
            frequencyHz = frequencyHz,
            targetString = closest,
            centsOff = cents,
            isInTune = abs(cents) <= 5.0
        )
    }

    fun centsBetween(freqHz: Double, targetHz: Double): Double {
        return 1200.0 * log2(freqHz / targetHz)
    }
}
