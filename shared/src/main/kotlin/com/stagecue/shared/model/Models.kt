package com.stagecue.shared.model

import kotlinx.serialization.Serializable

@Serializable
enum class SongSourceType {
    SAMPLE,
    PERSONAL,
    EXTERNAL_REF
}

@Serializable
enum class SyncStatus {
    SYNCED,
    PENDING_UPLOAD,
    PENDING_DELETE,
    CONFLICT_BACKUP
}

@Serializable
enum class ChordDisplayMode {
    LETTERS,
    ROMAN
}

@Serializable
enum class ChordComplexity {
    SIMPLE,
    NORMAL,
    RICH
}

@Serializable
data class SongVersion(
    val id: String,
    val songId: String,
    val label: String,
    val contentChordPro: String,
    val isDefault: Boolean = false,
    val updatedAt: Long = 0L
)

@Serializable
data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val originalKey: String = "C",
    val bpm: Int = 100,
    val tuning: String = "Standard",
    val sourceType: SongSourceType = SongSourceType.PERSONAL,
    val syncStatus: SyncStatus = SyncStatus.PENDING_UPLOAD,
    val versions: List<SongVersion> = emptyList(),
    val updatedAt: Long = 0L
)

@Serializable
data class Setlist(
    val id: String,
    val name: String,
    val gigNote: String = "",
    val songIds: List<String> = emptyList(),
    val updatedAt: Long = 0L
)

@Serializable
data class GuitarChordVoicing(
    val name: String,
    val label: String,
    /** 6 strings from low E (index 0) to high e (index 5). -1 = muted, 0 = open, >0 = fret. */
    val frets: List<Int>,
    /** 0 = no finger / open / muted, 1..4 = index..pinky. */
    val fingers: List<Int> = listOf(0, 0, 0, 0, 0, 0),
    val baseFret: Int = 1
)

@Serializable
data class TuningString(
    val label: String,
    val frequencyHz: Double
)

@Serializable
data class TuningPreset(
    val id: String,
    val name: String,
    val strings: List<TuningString>
) {
    companion object {
        val STANDARD = TuningPreset(
            id = "standard",
            name = "Standard",
            strings = listOf(
                TuningString("E2", 82.41),
                TuningString("A2", 110.00),
                TuningString("D3", 146.83),
                TuningString("G3", 196.00),
                TuningString("B3", 246.94),
                TuningString("E4", 329.63)
            )
        )

        val DROP_D = TuningPreset(
            id = "drop_d",
            name = "Drop D",
            strings = listOf(
                TuningString("D2", 73.42),
                TuningString("A2", 110.00),
                TuningString("D3", 146.83),
                TuningString("G3", 196.00),
                TuningString("B3", 246.94),
                TuningString("E4", 329.63)
            )
        )

        val HALF_STEP_DOWN = TuningPreset(
            id = "eb_standard",
            name = "Eb Standard",
            strings = listOf(
                TuningString("D#2", 77.78),
                TuningString("G#2", 103.83),
                TuningString("C#3", 138.59),
                TuningString("F#3", 185.00),
                TuningString("A#3", 233.08),
                TuningString("D#4", 311.13)
            )
        )

        val ALL = listOf(STANDARD, DROP_D, HALF_STEP_DOWN)
    }
}

data class PitchReading(
    val frequencyHz: Double,
    val targetString: TuningString,
    val centsOff: Double,
    val isInTune: Boolean
)

data class AppQuota(
    val isPro: Boolean = false,
    val personalSongCount: Int = 0,
    val maxFreePersonalSongs: Int = 15,
    val setlistCount: Int = 0,
    val maxFreeSetlists: Int = 2
) {
    val canAddPersonalSong: Boolean
        get() = isPro || personalSongCount < maxFreePersonalSongs

    val canAddSetlist: Boolean
        get() = isPro || setlistCount < maxFreeSetlists
}

data class SyncState(
    val isConnected: Boolean = false,
    val accountEmail: String? = null,
    val pendingChanges: Int = 0,
    val isSyncing: Boolean = false,
    val lastSyncedLabel: String = "Chưa đồng bộ"
)

data class ParsedSegment(
    val chord: String?,
    val text: String
)

data class ParsedLine(
    val segments: List<ParsedSegment>,
    val sectionLabel: String? = null
)

/**
 * 100% Public Domain / traditional songs seeded for instant offline preview.
 */
object SampleSongs {
    fun list(now: Long): List<Song> = listOf(
        Song(
            id = "sample_amazing_grace",
            title = "Amazing Grace",
            artist = "Traditional (Public Domain)",
            originalKey = "G",
            bpm = 72,
            tuning = "Standard",
            sourceType = SongSourceType.SAMPLE,
            syncStatus = SyncStatus.SYNCED,
            updatedAt = now,
            versions = listOf(
                SongVersion(
                    id = "v_ag_1",
                    songId = "sample_amazing_grace",
                    label = "Cơ bản",
                    isDefault = true,
                    updatedAt = now,
                    contentChordPro = """
                        {Verse 1}
                        A[G]mazing grace, how [C]sweet the [G]sound
                        That saved a wretch like [D7]me
                        I [G]once was lost, but [C]now am [G]found
                        Was blind, but [D7]now I [G]see

                        {Verse 2}
                        'Twas [G]grace that taught my [C]heart to [G]fear
                        And grace my fears re[D7]lieved
                        How [G]precious did that [C]grace ap[G]pear
                        The hour I [D7]first be[G]lieved
                    """.trimIndent()
                ),
                SongVersion(
                    id = "v_ag_2",
                    songId = "sample_amazing_grace",
                    label = "Ballad (Slash)",
                    isDefault = false,
                    updatedAt = now,
                    contentChordPro = """
                        {Verse 1}
                        A[Gmaj7]mazing grace, how [C/G]sweet the [G]sound
                        That [Em7]saved a wretch like [Dsus4]me [D7]
                        I [G]once was lost, but [Cadd9]now am [G/B]found
                        Was [Am7]blind, but [D7]now I [G]see
                    """.trimIndent()
                )
            )
        ),
        Song(
            id = "sample_rising_sun",
            title = "House of the Rising Sun",
            artist = "Traditional Folk (Public Domain)",
            originalKey = "Am",
            bpm = 78,
            tuning = "Standard",
            sourceType = SongSourceType.SAMPLE,
            syncStatus = SyncStatus.SYNCED,
            updatedAt = now,
            versions = listOf(
                SongVersion(
                    id = "v_rs_1",
                    songId = "sample_rising_sun",
                    label = "6/8 Arpeggio",
                    isDefault = true,
                    updatedAt = now,
                    contentChordPro = """
                        {Verse 1}
                        There [Am]is a [C]house in [D]New Or[F]leans
                        They [Am]call the [C]Rising [E7]Sun
                        And it's [Am]been the [C]ruin of [D]many a poor [F]boy
                        And [Am]God, I [E7]know I'm [Am]one
                    """.trimIndent()
                )
            )
        ),
        Song(
            id = "sample_scarborough",
            title = "Scarborough Fair",
            artist = "English Traditional (Public Domain)",
            originalKey = "Am",
            bpm = 96,
            tuning = "Standard",
            sourceType = SongSourceType.SAMPLE,
            syncStatus = SyncStatus.SYNCED,
            updatedAt = now,
            versions = listOf(
                SongVersion(
                    id = "v_sf_1",
                    songId = "sample_scarborough",
                    label = "Acoustic",
                    isDefault = true,
                    updatedAt = now,
                    contentChordPro = """
                        {Verse 1}
                        [Am]Are you going to [G]Scarborough [Am]Fair?
                        [C]Parsley, [Am]sage, rose[C]mary and [D]thyme [Am]
                        Re[C]member me to [G]one who lives there
                        [Am]He once [G]was a true love of [Am]mine
                    """.trimIndent()
                )
            )
        ),
        Song(
            id = "sample_auld_lang_syne",
            title = "Auld Lang Syne",
            artist = "Robert Burns / Traditional",
            originalKey = "C",
            bpm = 92,
            tuning = "Standard",
            sourceType = SongSourceType.SAMPLE,
            syncStatus = SyncStatus.SYNCED,
            updatedAt = now,
            versions = listOf(
                SongVersion(
                    id = "v_als_1",
                    songId = "sample_auld_lang_syne",
                    label = "Campfire",
                    isDefault = true,
                    updatedAt = now,
                    contentChordPro = """
                        {Verse}
                        Should [C]auld ac[G7]quaintance [Am]be for[F]got
                        And [C]never [G7]brought to [C]mind?
                        Should [C]auld ac[G7]quaintance [Am]be for[F]got
                        And [Dm7]days of [G7]auld lang [C]syne?

                        {Chorus}
                        For [C]auld lang [G7]syne, my [Am]dear, [F]
                        For [C]auld lang [G7]syne
                        We'll [C]tak a [G7]cup o' [Am]kindness [F]yet
                        For [Dm7]auld lang [G7]syne [C]
                    """.trimIndent()
                )
            )
        )
    )
}
