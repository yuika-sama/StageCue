package com.stagecue.shared.engine

import com.stagecue.shared.model.TuningPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class YinPitchDetectorTest {

    private fun sineWave(freqHz: Double, sampleRate: Int, size: Int): FloatArray {
        return FloatArray(size) { i ->
            (0.6 * sin(2.0 * PI * freqHz * i / sampleRate)).toFloat()
        }
    }

    @Test
    fun detectFrequency_findsA440AndE2() {
        val sampleRate = 44100
        val a4 = YinPitchDetector.detectFrequency(sineWave(440.0, sampleRate, 2048), sampleRate)
        assertNotNull(a4)
        assertEquals(440.0, a4!!, 1.5)

        val e2 = YinPitchDetector.detectFrequency(sineWave(82.41, sampleRate, 4096), sampleRate)
        assertNotNull(e2)
        assertEquals(82.41, e2!!, 1.0)
    }

    @Test
    fun detectFrequency_returnsNullForSilence() {
        val silence = FloatArray(2048) { 0f }
        assertNull(YinPitchDetector.detectFrequency(silence, 44100))
    }

    @Test
    fun analyzePitch_identifiesInTuneString() {
        val reading = YinPitchDetector.analyzePitch(110.1, TuningPreset.STANDARD)
        assertEquals("A2", reading.targetString.label)
        assertTrue(reading.isInTune)
    }
}
