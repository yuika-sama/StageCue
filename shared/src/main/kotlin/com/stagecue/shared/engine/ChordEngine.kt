package com.stagecue.shared.engine

import com.stagecue.shared.model.ChordComplexity
import com.stagecue.shared.model.ChordDisplayMode
import com.stagecue.shared.model.ParsedLine
import com.stagecue.shared.model.ParsedSegment

data class ParsedChord(
    val root: String,
    val rootIndex: Int,
    val quality: String,
    val bass: String? = null,
    val bassIndex: Int? = null
)

object ChordEngine {
    private val SHARPS = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
    private val FLATS = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    private val FLAT_KEYS = setOf("F", "Bb", "Eb", "Ab", "Db", "Gb", "Dm", "Gm", "Cm", "Fm", "Bbm", "Ebm")

    private val NOTE_TO_INDEX = mapOf(
        "C" to 0, "B#" to 0,
        "C#" to 1, "Db" to 1,
        "D" to 2,
        "D#" to 3, "Eb" to 3,
        "E" to 4, "Fb" to 4,
        "F" to 5, "E#" to 5,
        "F#" to 6, "Gb" to 6,
        "G" to 7,
        "G#" to 8, "Ab" to 8,
        "A" to 9,
        "A#" to 10, "Bb" to 10,
        "B" to 11, "Cb" to 11
    )

    private val MAJOR_SCALE_OFFSETS = listOf(0, 2, 4, 5, 7, 9, 11)
    private val MINOR_SCALE_OFFSETS = listOf(0, 2, 3, 5, 7, 8, 10)

    private val MAJOR_NUMERALS = listOf("I", "II", "III", "IV", "V", "VI", "VII")
    private val CHORD_REGEX = Regex("^([A-G][#b]?)([^/]*)(?:/([A-G][#b]?))?$")
    private val TOKEN_REGEX = Regex("\\[([^\\]]+)]")
    private val SECTION_REGEX = Regex("^\\{([^\\}]+)\\}$")

    fun normalizeMod12(value: Int): Int = ((value % 12) + 12) % 12

    fun parseChord(raw: String): ParsedChord? {
        val trimmed = raw.trim()
        val match = CHORD_REGEX.matchEntire(trimmed) ?: return null
        val root = match.groupValues[1]
        val quality = match.groupValues[2]
        val bass = match.groupValues[3].takeIf { it.isNotEmpty() }
        val rootIndex = NOTE_TO_INDEX[root] ?: return null
        val bassIndex = bass?.let { NOTE_TO_INDEX[it] ?: return null }
        return ParsedChord(root, rootIndex, quality, bass, bassIndex)
    }

    fun isMinorKey(key: String): Boolean {
        val trimmed = key.trim()
        return trimmed.endsWith("m") && !trimmed.endsWith("maj")
    }

    private fun keyRootIndex(key: String): Int {
        val clean = key.trim().removeSuffix("m").removeSuffix("maj")
        return NOTE_TO_INDEX[clean] ?: 0
    }

    private fun preferFlats(key: String): Boolean = key.trim() in FLAT_KEYS

    fun transposeKey(originalKey: String, semitones: Int): String {
        val minor = isMinorKey(originalKey)
        val rootIdx = keyRootIndex(originalKey)
        val newIdx = normalizeMod12(rootIdx + semitones)
        val prefersFlat = preferFlats(originalKey) && semitones % 12 == 0 ||
            (if (minor) FLATS[newIdx] + "m" else FLATS[newIdx]) in FLAT_KEYS
        val name = if (prefersFlat) FLATS[newIdx] else SHARPS[newIdx]
        return if (minor) "${name}m" else name
    }

    fun transposeChord(chord: String, semitones: Int, targetKey: String = "C"): String {
        if (semitones % 12 == 0) return chord.trim()
        val parsed = parseChord(chord) ?: return chord.trim()
        val scale = if (preferFlats(targetKey)) FLATS else SHARPS
        val newRoot = scale[normalizeMod12(parsed.rootIndex + semitones)]
        val newBass = parsed.bassIndex?.let { "/" + scale[normalizeMod12(it + semitones)] }.orEmpty()
        return "$newRoot${parsed.quality}$newBass"
    }

    fun simplifyChord(chord: String): String {
        val parsed = parseChord(chord) ?: return chord.trim()
        val q = parsed.quality
        val isMinor = q.startsWith("m") && !q.startsWith("maj")
        val isDim = q.startsWith("dim") || q.contains("m7b5")
        val simplifiedQuality = when {
            isDim -> "dim"
            isMinor -> "m"
            else -> ""
        }
        return "${parsed.root}$simplifiedQuality"
    }

    fun enrichChord(chord: String, key: String): String {
        val parsed = parseChord(chord) ?: return chord.trim()
        val q = parsed.quality
        if (q.contains("7") || q.contains("9") || q.contains("11") || q.contains("13") ||
            q.contains("sus") || q.contains("add") || q.contains("dim") || q.contains("aug")
        ) {
            return chord.trim()
        }
        val degree = findDiatonicDegree(parsed.rootIndex, key)
        val minorKey = isMinorKey(key)
        val isMinorChord = q == "m"
        val richQuality = if (!minorKey) {
            when (degree) {
                0 -> "maj7"
                1 -> "m7"
                2 -> "m7"
                3 -> "maj7"
                4 -> "7"
                5 -> "m7"
                6 -> "m7b5"
                else -> if (isMinorChord) "m7" else "add9"
            }
        } else {
            when (degree) {
                0 -> "m7"
                1 -> "m7b5"
                2 -> "maj7"
                3 -> "m7"
                4 -> if (isMinorChord) "m7" else "7"
                5 -> "maj7"
                6 -> "7"
                else -> if (isMinorChord) "m7" else "maj7"
            }
        }
        val bassSuffix = parsed.bass?.let { "/$it" }.orEmpty()
        return "${parsed.root}$richQuality$bassSuffix"
    }

    private fun findDiatonicDegree(chordRootIndex: Int, key: String): Int {
        val root = keyRootIndex(key)
        val interval = normalizeMod12(chordRootIndex - root)
        val offsets = if (isMinorKey(key)) MINOR_SCALE_OFFSETS else MAJOR_SCALE_OFFSETS
        return offsets.indexOf(interval)
    }

    fun toRomanNumeral(chord: String, key: String): String {
        val parsed = parseChord(chord) ?: return chord.trim()
        val root = keyRootIndex(key)
        val interval = normalizeMod12(parsed.rootIndex - root)
        val offsets = if (isMinorKey(key)) MINOR_SCALE_OFFSETS else MAJOR_SCALE_OFFSETS

        var degree = offsets.indexOf(interval)
        var accidental = ""
        if (degree == -1) {
            val flatMatch = offsets.indexOf(normalizeMod12(interval + 1))
            if (flatMatch != -1) {
                degree = flatMatch
                accidental = "b"
            } else {
                val sharpMatch = offsets.indexOf(normalizeMod12(interval - 1))
                degree = if (sharpMatch != -1) sharpMatch else 0
                accidental = "#"
            }
        }

        val q = parsed.quality
        val isMinor = (q.startsWith("m") && !q.startsWith("maj")) || q.startsWith("dim")
        val isDim = q.startsWith("dim") || q.contains("m7b5")
        val baseNumeral = MAJOR_NUMERALS[degree].let { if (isMinor) it.lowercase() else it }

        val suffix = when {
            q.startsWith("maj") -> q
            q.startsWith("m7b5") -> "°7"
            q.startsWith("dim") -> "°" + q.removePrefix("dim")
            q.startsWith("m") -> q.removePrefix("m")
            else -> q
        }

        val bass = parsed.bass?.let { bassName ->
            val bIdx = NOTE_TO_INDEX[bassName] ?: return@let ""
            val bInterval = normalizeMod12(bIdx - root)
            val bDeg = offsets.indexOf(bInterval)
            if (bDeg != -1) "/${bDeg + 1}" else "/$bassName"
        }.orEmpty()

        return "$accidental$baseNumeral$suffix$bass"
    }

    fun formatChord(
        rawChord: String,
        originalKey: String,
        semitones: Int,
        displayMode: ChordDisplayMode,
        complexity: ChordComplexity
    ): String {
        val currentKey = transposeKey(originalKey, semitones)
        val transposed = transposeChord(rawChord, semitones, currentKey)
        val adjusted = when (complexity) {
            ChordComplexity.SIMPLE -> simplifyChord(transposed)
            ChordComplexity.NORMAL -> transposed
            ChordComplexity.RICH -> enrichChord(transposed, currentKey)
        }
        return when (displayMode) {
            ChordDisplayMode.LETTERS -> adjusted
            ChordDisplayMode.ROMAN -> toRomanNumeral(adjusted, currentKey)
        }
    }

    fun parseChordPro(content: String): List<ParsedLine> {
        return content.lines().map { rawLine ->
            val trimmed = rawLine.trim()
            val sectionMatch = SECTION_REGEX.matchEntire(trimmed)
            if (sectionMatch != null) {
                return@map ParsedLine(emptyList(), sectionLabel = sectionMatch.groupValues[1].trim())
            }
            if (rawLine.isBlank()) {
                return@map ParsedLine(emptyList())
            }
            val segments = mutableListOf<ParsedSegment>()
            var lastIndex = 0
            val matches = TOKEN_REGEX.findAll(rawLine).toList()
            if (matches.isEmpty()) {
                return@map ParsedLine(listOf(ParsedSegment(chord = null, text = rawLine)))
            }
            for ((i, match) in matches.withIndex()) {
                if (i == 0 && match.range.first > 0) {
                    segments += ParsedSegment(
                        chord = null,
                        text = rawLine.substring(0, match.range.first)
                    )
                }
                val chord = match.groupValues[1].trim()
                val textStart = match.range.last + 1
                val textEnd = if (i + 1 < matches.size) matches[i + 1].range.first else rawLine.length
                val text = if (textStart < textEnd) rawLine.substring(textStart, textEnd) else ""
                segments += ParsedSegment(chord = chord, text = text)
                lastIndex = textEnd
            }
            if (lastIndex < rawLine.length) {
                segments += ParsedSegment(chord = null, text = rawLine.substring(lastIndex))
            }
            ParsedLine(segments)
        }
    }

    fun extractUniqueChords(content: String): List<String> {
        return TOKEN_REGEX.findAll(content)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .toList()
    }
}
