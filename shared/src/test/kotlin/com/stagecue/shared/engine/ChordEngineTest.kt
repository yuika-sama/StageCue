package com.stagecue.shared.engine

import com.stagecue.shared.model.ChordComplexity
import com.stagecue.shared.model.ChordDisplayMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordEngineTest {

    @Test
    fun transposeChord_handlesBasicAndSlashChords() {
        assertEquals("D", ChordEngine.transposeChord("C", 2, "D"))
        assertEquals("G/B", ChordEngine.transposeChord("F/A", 2, "G"))
        assertEquals("Bb", ChordEngine.transposeChord("G", 3, "Bb"))
        assertEquals("Am7", ChordEngine.transposeChord("Am7", 12, "Am"))
    }

    @Test
    fun transposeKey_preservesMinorAndFlats() {
        assertEquals("D", ChordEngine.transposeKey("C", 2))
        assertEquals("Bm", ChordEngine.transposeKey("Am", 2))
        assertEquals("F", ChordEngine.transposeKey("G", -2))
        assertEquals("Eb", ChordEngine.transposeKey("C", 3))
    }

    @Test
    fun toRomanNumeral_majorKey() {
        assertEquals("I", ChordEngine.toRomanNumeral("C", "C"))
        assertEquals("ii", ChordEngine.toRomanNumeral("Dm", "C"))
        assertEquals("IV", ChordEngine.toRomanNumeral("F", "C"))
        assertEquals("V7", ChordEngine.toRomanNumeral("G7", "C"))
        assertEquals("vi", ChordEngine.toRomanNumeral("Am", "C"))
        assertEquals("Imaj7", ChordEngine.toRomanNumeral("Cmaj7", "C"))
        assertEquals("V/7", ChordEngine.toRomanNumeral("G/B", "C"))
    }

    @Test
    fun toRomanNumeral_minorKey() {
        assertEquals("i", ChordEngine.toRomanNumeral("Am", "Am"))
        assertEquals("III", ChordEngine.toRomanNumeral("C", "Am"))
        assertEquals("VI", ChordEngine.toRomanNumeral("F", "Am"))
        assertEquals("VII", ChordEngine.toRomanNumeral("G", "Am"))
        assertEquals("V7", ChordEngine.toRomanNumeral("E7", "Am"))
    }

    @Test
    fun simplifyAndEnrich_workCorrectly() {
        assertEquals("C", ChordEngine.simplifyChord("Cmaj7"))
        assertEquals("Am", ChordEngine.simplifyChord("Am9"))
        assertEquals("G", ChordEngine.simplifyChord("G13"))
        assertEquals("D", ChordEngine.simplifyChord("Dsus4"))
        assertEquals("Cmaj7", ChordEngine.enrichChord("C", "C"))
        assertEquals("Dm7", ChordEngine.enrichChord("Dm", "C"))
        assertEquals("G7", ChordEngine.enrichChord("G", "C"))
    }

    @Test
    fun formatChord_combinesTransposeComplexityAndRoman() {
        val result = ChordEngine.formatChord(
            rawChord = "Cmaj7",
            originalKey = "C",
            semitones = 2,
            displayMode = ChordDisplayMode.ROMAN,
            complexity = ChordComplexity.SIMPLE
        )
        assertEquals("I", result)
    }

    @Test
    fun parseChordPro_parsesSectionsAndSegments() {
        val input = """
            {Verse 1}
            A[G]mazing grace, how [C]sweet the [G]sound
        """.trimIndent()
        val lines = ChordEngine.parseChordPro(input)
        assertEquals(2, lines.size)
        assertEquals("Verse 1", lines[0].sectionLabel)
        assertEquals(4, lines[1].segments.size)
        assertEquals(null, lines[1].segments[0].chord)
        assertEquals("A", lines[1].segments[0].text)
        assertEquals("G", lines[1].segments[1].chord)
        assertEquals("mazing grace, how ", lines[1].segments[1].text)
    }

    @Test
    fun guitarCatalog_returnsVoicingsAndFallback() {
        assertTrue(GuitarChordCatalog.findVoicings("C").isNotEmpty())
        assertTrue(GuitarChordCatalog.findVoicings("G/B").isNotEmpty())
        assertTrue(GuitarChordCatalog.findVoicings("Am11").isNotEmpty()) // falls back to Am
    }
}
