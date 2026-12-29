package com.stagecue.app.ui.library

import com.stagecue.app.data.GoogleDriveSyncStubRepository
import com.stagecue.shared.data.SongRepository
import com.stagecue.shared.data.SongSourceProvider
import com.stagecue.shared.model.AppQuota
import com.stagecue.shared.model.SongSourceType
import com.stagecue.shared.mvi.MviStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class LibraryStore(
    private val songRepository: SongRepository,
    private val songSourceProvider: SongSourceProvider,
    private val syncRepository: GoogleDriveSyncStubRepository,
    isProFlow: StateFlow<Boolean>,
    private val scope: CoroutineScope
) : MviStore<LibraryState, LibraryIntent, LibraryEffect>(LibraryState()) {

    init {
        scope.launch {
            combine(songRepository.observeSongs(), isProFlow) { songs, isPro ->
                songs to isPro
            }.collect { (songs, isPro) ->
                val personalCount = songs.count { it.sourceType == SongSourceType.PERSONAL }
                setState {
                    copy(
                        songs = songs,
                        filteredSongs = LibraryFilterReducer.filterSongs(songs, query, filter),
                        quota = AppQuota(
                            isPro = isPro,
                            personalSongCount = personalCount
                        )
                    )
                }
            }
        }
    }

    override fun processIntent(intent: LibraryIntent) {
        when (intent) {
            is LibraryIntent.SearchChanged -> setState {
                copy(
                    query = intent.query,
                    filteredSongs = LibraryFilterReducer.filterSongs(songs, intent.query, filter)
                )
            }

            is LibraryIntent.FilterSelected -> setState {
                copy(
                    filter = intent.filter,
                    filteredSongs = LibraryFilterReducer.filterSongs(songs, query, intent.filter)
                )
            }

            is LibraryIntent.SongClicked -> sendEffect(LibraryEffect.NavigateToSong(intent.songId))

            LibraryIntent.OpenAddDialog -> {
                if (currentState.quota.canAddPersonalSong) {
                    setState { copy(showAddDialog = true) }
                } else {
                    sendEffect(
                        LibraryEffect.ShowMessage(
                            "Đã đạt giới hạn ${currentState.quota.maxFreePersonalSongs} bài cá nhân (bản Free). Bật Pro ở mục Setlists để mở không giới hạn!"
                        )
                    )
                }
            }

            LibraryIntent.DismissAddDialog -> setState { copy(showAddDialog = false) }

            is LibraryIntent.AddPersonalSong -> addSong(intent)

            is LibraryIntent.DeleteSong -> deleteSong(intent.songId)
        }
    }

    private fun addSong(intent: LibraryIntent.AddPersonalSong) {
        if (intent.title.isBlank() || intent.chordPro.isBlank()) {
            sendEffect(LibraryEffect.ShowMessage("Vui lòng nhập tên bài hát và nội dung hợp âm"))
            return
        }
        scope.launch {
            val song = songSourceProvider.importFromChordProText(
                title = intent.title,
                artist = intent.artist,
                key = intent.key,
                content = intent.chordPro
            )
            songRepository.upsertSong(song)
            syncRepository.refreshPendingCount()
            setState { copy(showAddDialog = false) }
            sendEffect(LibraryEffect.ShowMessage("Đã lưu offline: ${song.title}"))
        }
    }

    private fun deleteSong(songId: String) {
        scope.launch {
            songRepository.deleteSong(songId)
            syncRepository.refreshPendingCount()
            sendEffect(LibraryEffect.ShowMessage("Đã xóa bài hát"))
        }
    }
}
