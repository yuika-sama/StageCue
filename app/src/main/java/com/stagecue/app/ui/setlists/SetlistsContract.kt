package com.stagecue.app.ui.setlists

import com.stagecue.shared.model.AppQuota
import com.stagecue.shared.model.Setlist
import com.stagecue.shared.model.SyncState
import com.stagecue.shared.mvi.UiEffect
import com.stagecue.shared.mvi.UiIntent
import com.stagecue.shared.mvi.UiState

data class SetlistsState(
    val setlists: List<Setlist> = emptyList(),
    val syncState: SyncState = SyncState(),
    val quota: AppQuota = AppQuota(),
    val showCreateDialog: Boolean = false
) : UiState

sealed interface SetlistsIntent : UiIntent {
    data object OpenCreateDialog : SetlistsIntent
    data object DismissCreateDialog : SetlistsIntent
    data class CreateSetlist(val name: String, val note: String) : SetlistsIntent
    data class DeleteSetlist(val id: String) : SetlistsIntent
    data object ConnectGoogleDrive : SetlistsIntent
    data object DisconnectGoogleDrive : SetlistsIntent
    data object SyncNow : SetlistsIntent
    data object ScheduleGigReminder : SetlistsIntent
    data class ToggleProDemo(val enabled: Boolean) : SetlistsIntent
}

sealed interface SetlistsEffect : UiEffect {
    data class ShowMessage(val message: String) : SetlistsEffect
}
