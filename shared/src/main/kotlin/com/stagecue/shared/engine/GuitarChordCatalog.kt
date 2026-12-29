package com.stagecue.shared.engine

import com.stagecue.shared.model.GuitarChordVoicing

/**
 * Self-authored, commercial-safe guitar chord dictionary.
 * Frets ordered from low E (index 0) to high e (index 5). -1 = muted, 0 = open.
 */
object GuitarChordCatalog {
    private val voicings: Map<String, List<GuitarChordVoicing>> = mapOf(
        "C" to listOf(
            GuitarChordVoicing("C", "Open", listOf(-1, 3, 2, 0, 1, 0), listOf(0, 3, 2, 0, 1, 0), 1),
            GuitarChordVoicing("C", "Barre (3rd)", listOf(-1, 3, 5, 5, 5, 3), listOf(0, 1, 2, 3, 4, 1), 3)
        ),
        "Cmaj7" to listOf(
            GuitarChordVoicing("Cmaj7", "Open", listOf(-1, 3, 2, 0, 0, 0), listOf(0, 3, 2, 0, 0, 0), 1)
        ),
        "Cadd9" to listOf(
            GuitarChordVoicing("Cadd9", "Open", listOf(-1, 3, 2, 0, 3, 0), listOf(0, 2, 1, 0, 3, 0), 1)
        ),
        "C7" to listOf(
            GuitarChordVoicing("C7", "Open", listOf(-1, 3, 2, 3, 1, 0), listOf(0, 3, 2, 4, 1, 0), 1)
        ),
        "C/G" to listOf(
            GuitarChordVoicing("C/G", "Open", listOf(3, 3, 2, 0, 1, 0), listOf(3, 4, 2, 0, 1, 0), 1)
        ),
        "D" to listOf(
            GuitarChordVoicing("D", "Open", listOf(-1, -1, 0, 2, 3, 2), listOf(0, 0, 0, 1, 3, 2), 1),
            GuitarChordVoicing("D", "Barre (5th)", listOf(-1, 5, 7, 7, 7, 5), listOf(0, 1, 2, 3, 4, 1), 5)
        ),
        "Dm" to listOf(
            GuitarChordVoicing("Dm", "Open", listOf(-1, -1, 0, 2, 3, 1), listOf(0, 0, 0, 2, 3, 1), 1)
        ),
        "Dm7" to listOf(
            GuitarChordVoicing("Dm7", "Open", listOf(-1, -1, 0, 2, 1, 1), listOf(0, 0, 0, 2, 1, 1), 1)
        ),
        "D7" to listOf(
            GuitarChordVoicing("D7", "Open", listOf(-1, -1, 0, 2, 1, 2), listOf(0, 0, 0, 2, 1, 3), 1)
        ),
        "Dmaj7" to listOf(
            GuitarChordVoicing("Dmaj7", "Open", listOf(-1, -1, 0, 2, 2, 2), listOf(0, 0, 0, 1, 1, 1), 1)
        ),
        "Dsus4" to listOf(
            GuitarChordVoicing("Dsus4", "Open", listOf(-1, -1, 0, 2, 3, 3), listOf(0, 0, 0, 1, 3, 4), 1)
        ),
        "E" to listOf(
            GuitarChordVoicing("E", "Open", listOf(0, 2, 2, 1, 0, 0), listOf(0, 2, 3, 1, 0, 0), 1)
        ),
        "Em" to listOf(
            GuitarChordVoicing("Em", "Open", listOf(0, 2, 2, 0, 0, 0), listOf(0, 2, 3, 0, 0, 0), 1),
            GuitarChordVoicing("Em", "Barre (7th)", listOf(-1, 7, 9, 9, 8, 7), listOf(0, 1, 3, 4, 2, 1), 7)
        ),
        "Em7" to listOf(
            GuitarChordVoicing("Em7", "Open", listOf(0, 2, 0, 0, 0, 0), listOf(0, 2, 0, 0, 0, 0), 1)
        ),
        "E7" to listOf(
            GuitarChordVoicing("E7", "Open", listOf(0, 2, 0, 1, 0, 0), listOf(0, 2, 0, 1, 0, 0), 1)
        ),
        "F" to listOf(
            GuitarChordVoicing("F", "Easy", listOf(-1, -1, 3, 2, 1, 1), listOf(0, 0, 3, 2, 1, 1), 1),
            GuitarChordVoicing("F", "Full Barre", listOf(1, 3, 3, 2, 1, 1), listOf(1, 3, 4, 2, 1, 1), 1)
        ),
        "Fmaj7" to listOf(
            GuitarChordVoicing("Fmaj7", "Open", listOf(-1, -1, 3, 2, 1, 0), listOf(0, 0, 3, 2, 1, 0), 1)
        ),
        "F#m" to listOf(
            GuitarChordVoicing("F#m", "Barre (2nd)", listOf(2, 4, 4, 2, 2, 2), listOf(1, 3, 4, 1, 1, 1), 2)
        ),
        "F#m7" to listOf(
            GuitarChordVoicing("F#m7", "Barre (2nd)", listOf(2, 4, 2, 2, 2, 2), listOf(1, 3, 1, 1, 1, 1), 2)
        ),
        "G" to listOf(
            GuitarChordVoicing("G", "Open", listOf(3, 2, 0, 0, 0, 3), listOf(2, 1, 0, 0, 0, 3), 1),
            GuitarChordVoicing("G", "4-Finger", listOf(3, 2, 0, 0, 3, 3), listOf(2, 1, 0, 0, 3, 4), 1)
        ),
        "G/B" to listOf(
            GuitarChordVoicing("G/B", "Open", listOf(-1, 2, 0, 0, 3, 3), listOf(0, 1, 0, 0, 3, 4), 1)
        ),
        "G7" to listOf(
            GuitarChordVoicing("G7", "Open", listOf(3, 2, 0, 0, 0, 1), listOf(3, 2, 0, 0, 0, 1), 1)
        ),
        "Gmaj7" to listOf(
            GuitarChordVoicing("Gmaj7", "Open", listOf(3, 2, 0, 0, 0, 2), listOf(3, 2, 0, 0, 0, 1), 1)
        ),
        "Gsus4" to listOf(
            GuitarChordVoicing("Gsus4", "Open", listOf(3, 3, 0, 0, 1, 3), listOf(2, 3, 0, 0, 1, 4), 1)
        ),
        "A" to listOf(
            GuitarChordVoicing("A", "Open", listOf(-1, 0, 2, 2, 2, 0), listOf(0, 0, 1, 2, 3, 0), 1)
        ),
        "Am" to listOf(
            GuitarChordVoicing("Am", "Open", listOf(-1, 0, 2, 2, 1, 0), listOf(0, 0, 2, 3, 1, 0), 1),
            GuitarChordVoicing("Am", "Barre (5th)", listOf(5, 7, 7, 5, 5, 5), listOf(1, 3, 4, 1, 1, 1), 5)
        ),
        "Am7" to listOf(
            GuitarChordVoicing("Am7", "Open", listOf(-1, 0, 2, 0, 1, 0), listOf(0, 0, 2, 0, 1, 0), 1)
        ),
        "A7" to listOf(
            GuitarChordVoicing("A7", "Open", listOf(-1, 0, 2, 0, 2, 0), listOf(0, 0, 2, 0, 3, 0), 1)
        ),
        "Amaj7" to listOf(
            GuitarChordVoicing("Amaj7", "Open", listOf(-1, 0, 2, 1, 2, 0), listOf(0, 0, 2, 1, 3, 0), 1)
        ),
        "B" to listOf(
            GuitarChordVoicing("B", "Barre (2nd)", listOf(-1, 2, 4, 4, 4, 2), listOf(0, 1, 2, 3, 4, 1), 2)
        ),
        "Bm" to listOf(
            GuitarChordVoicing("Bm", "Barre (2nd)", listOf(-1, 2, 4, 4, 3, 2), listOf(0, 1, 3, 4, 2, 1), 2)
        ),
        "Bm7" to listOf(
            GuitarChordVoicing("Bm7", "Barre (2nd)", listOf(-1, 2, 4, 2, 3, 2), listOf(0, 1, 3, 1, 2, 1), 2)
        ),
        "B7" to listOf(
            GuitarChordVoicing("B7", "Open", listOf(-1, 2, 1, 2, 0, 2), listOf(0, 2, 1, 3, 0, 4), 1)
        ),
        "Bb" to listOf(
            GuitarChordVoicing("Bb", "Barre (1st)", listOf(-1, 1, 3, 3, 3, 1), listOf(0, 1, 2, 3, 4, 1), 1)
        ),
        "Bbmaj7" to listOf(
            GuitarChordVoicing("Bbmaj7", "Barre (1st)", listOf(-1, 1, 3, 2, 3, 1), listOf(0, 1, 3, 2, 4, 1), 1)
        ),
        "Eb" to listOf(
            GuitarChordVoicing("Eb", "Barre (6th)", listOf(-1, 6, 8, 8, 8, 6), listOf(0, 1, 2, 3, 4, 1), 6)
        ),
        "Ab" to listOf(
            GuitarChordVoicing("Ab", "Barre (4th)", listOf(4, 6, 6, 5, 4, 4), listOf(1, 3, 4, 2, 1, 1), 4)
        ),
        "C#m" to listOf(
            GuitarChordVoicing("C#m", "Barre (4th)", listOf(-1, 4, 6, 6, 5, 4), listOf(0, 1, 3, 4, 2, 1), 4)
        ),
        "C#m7" to listOf(
            GuitarChordVoicing("C#m7", "Barre (4th)", listOf(-1, 4, 6, 4, 5, 4), listOf(0, 1, 3, 1, 2, 1), 4)
        ),
        "G#m" to listOf(
            GuitarChordVoicing("G#m", "Barre (4th)", listOf(4, 6, 6, 4, 4, 4), listOf(1, 3, 4, 1, 1, 1), 4)
        )
    )

    fun findVoicings(chordName: String): List<GuitarChordVoicing> {
        val clean = chordName.trim()
        voicings[clean]?.let { return it }
        // Fallback: try simplified version if rich extension not in dictionary
        val simplified = ChordEngine.simplifyChord(clean)
        return voicings[simplified].orEmpty()
    }
}
