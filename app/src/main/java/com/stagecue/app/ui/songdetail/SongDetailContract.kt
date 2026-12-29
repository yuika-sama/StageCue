package com.stagecue.app.ui.songdetail

import com.stagecue.shared.model.ChordComplexity
import com.stagecue.shared.model.ChordDisplayMode
import com.stagecue.shared.model.GuitarChordVoicing
import com.stagecue.shared.model.Song
import com.stagecue.shared.model.SongVersion
import com.stagecue.shared.mvi.UiEffect
import com.stagecue.shared.mvi.UiIntent
import com.stagecue.shared.mvi.UiState

data class SongDetailState(
    val song: Song? = null,
    val selectedVersionId: String? = null,
    val transposeSemitones: Int = 0,
    val displayMode: ChordDisplayMode = ChordDisplayMode.LETTERS,
    val complexity: ChordComplexity = ChordComplexity.NORMAL,
    val fontSizeSp: Int = 16,
    val selectedChordName: String? = null,
    val selectedChordVoicings: List<GuitarChordVoicing> = emptyList(),
    val selectedVoicingIndex: Int = 0
) : UiState {
    val activeVersion: SongVersion?
        get() = song?.versions?.firstOrNull { it.id == selectedVersionId }
            ?: song?.versions?.firstOrNull()
}

sealed interface SongDetailIntent : UiIntent {
    data class LoadSong(val songId: String) : SongDetailIntent
    data class SelectVersion(val versionId: String) : SongDetailIntent
    data class TransposeBy(val delta: Int) : SongDetailIntent
    data object ResetTranspose : SongDetailIntent
    data class SetDisplayMode(val mode: ChordDisplayMode) : SongDetailIntent
    data class SetComplexity(val complexity: ChordComplexity) : SongDetailIntent
    data class ChangeFontSize(val delta: Int) : SongDetailIntent
    data class ChordTapped(val rawChord: String) : SongDetailIntent
    data object NextVoicing : SongDetailIntent
    data object DismissChordSheet : SongDetailIntent
}

sealed interface SongDetailEffect : UiEffect {
    data class ShowMessage(val message: String) : SongDetailEffect
}
