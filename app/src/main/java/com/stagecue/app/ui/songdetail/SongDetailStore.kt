package com.stagecue.app.ui.songdetail

import com.stagecue.shared.data.SongRepository
import com.stagecue.shared.engine.ChordEngine
import com.stagecue.shared.engine.GuitarChordCatalog
import com.stagecue.shared.model.ChordComplexity
import com.stagecue.shared.mvi.MviStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class SongDetailStore(
    private val songRepository: SongRepository,
    private val scope: CoroutineScope
) : MviStore<SongDetailState, SongDetailIntent, SongDetailEffect>(SongDetailState()) {

    override fun processIntent(intent: SongDetailIntent) {
        when (intent) {
            is SongDetailIntent.LoadSong -> {
                scope.launch {
                    val song = songRepository.getSongById(intent.songId)
                    setState {
                        copy(
                            song = song,
                            selectedVersionId = song?.versions?.firstOrNull { it.isDefault }?.id
                                ?: song?.versions?.firstOrNull()?.id,
                            transposeSemitones = 0,
                            selectedChordName = null
                        )
                    }
                }
            }

            is SongDetailIntent.SelectVersion -> setState {
                copy(selectedVersionId = intent.versionId)
            }

            is SongDetailIntent.TransposeBy -> setState {
                copy(transposeSemitones = (transposeSemitones + intent.delta).coerceIn(-11, 11))
            }

            SongDetailIntent.ResetTranspose -> setState {
                copy(transposeSemitones = 0)
            }

            is SongDetailIntent.SetDisplayMode -> setState {
                copy(displayMode = intent.mode)
            }

            is SongDetailIntent.SetComplexity -> setState {
                copy(complexity = intent.complexity)
            }

            is SongDetailIntent.ChangeFontSize -> setState {
                copy(fontSizeSp = (fontSizeSp + intent.delta).coerceIn(13, 24))
            }

            is SongDetailIntent.ChordTapped -> {
                val song = currentState.song ?: return
                val currentKey = ChordEngine.transposeKey(song.originalKey, currentState.transposeSemitones)
                val transposed = ChordEngine.transposeChord(intent.rawChord, currentState.transposeSemitones, currentKey)
                val adjusted = when (currentState.complexity) {
                    ChordComplexity.SIMPLE -> ChordEngine.simplifyChord(transposed)
                    ChordComplexity.NORMAL -> transposed
                    ChordComplexity.RICH -> ChordEngine.enrichChord(transposed, currentKey)
                }
                val voicings = GuitarChordCatalog.findVoicings(adjusted)
                setState {
                    copy(
                        selectedChordName = adjusted,
                        selectedChordVoicings = voicings,
                        selectedVoicingIndex = 0
                    )
                }
            }

            SongDetailIntent.NextVoicing -> setState {
                if (selectedChordVoicings.isEmpty()) this
                else copy(selectedVoicingIndex = (selectedVoicingIndex + 1) % selectedChordVoicings.size)
            }

            SongDetailIntent.DismissChordSheet -> setState {
                copy(selectedChordName = null, selectedChordVoicings = emptyList(), selectedVoicingIndex = 0)
            }
        }
    }
}
