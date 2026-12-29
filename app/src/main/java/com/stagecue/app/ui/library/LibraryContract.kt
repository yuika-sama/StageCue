package com.stagecue.app.ui.library

import com.stagecue.shared.model.AppQuota
import com.stagecue.shared.model.Song
import com.stagecue.shared.model.SongSourceType
import com.stagecue.shared.mvi.UiEffect
import com.stagecue.shared.mvi.UiIntent
import com.stagecue.shared.mvi.UiState

enum class SongFilter(val label: String) {
    ALL("Tất cả"),
    SAMPLE("Mẫu CC0"),
    PERSONAL("Cá nhân")
}

data class LibraryState(
    val songs: List<Song> = emptyList(),
    val filteredSongs: List<Song> = emptyList(),
    val query: String = "",
    val filter: SongFilter = SongFilter.ALL,
    val quota: AppQuota = AppQuota(),
    val showAddDialog: Boolean = false,
    val isLoading: Boolean = false
) : UiState

sealed interface LibraryIntent : UiIntent {
    data class SearchChanged(val query: String) : LibraryIntent
    data class FilterSelected(val filter: SongFilter) : LibraryIntent
    data class SongClicked(val songId: String) : LibraryIntent
    data object OpenAddDialog : LibraryIntent
    data object DismissAddDialog : LibraryIntent
    data class AddPersonalSong(
        val title: String,
        val artist: String,
        val key: String,
        val chordPro: String
    ) : LibraryIntent
    data class DeleteSong(val songId: String) : LibraryIntent
}

sealed interface LibraryEffect : UiEffect {
    data class NavigateToSong(val songId: String) : LibraryEffect
    data class ShowMessage(val message: String) : LibraryEffect
    data object ShowQuotaLimitDialog : LibraryEffect
}

object LibraryFilterReducer {
    fun filterSongs(songs: List<Song>, query: String, filter: SongFilter): List<Song> {
        val q = query.trim().lowercase()
        return songs.filter { song ->
            val matchFilter = when (filter) {
                SongFilter.ALL -> true
                SongFilter.SAMPLE -> song.sourceType == SongSourceType.SAMPLE
                SongFilter.PERSONAL -> song.sourceType == SongSourceType.PERSONAL
            }
            val matchQuery = q.isEmpty() ||
                song.title.lowercase().contains(q) ||
                song.artist.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }
}
