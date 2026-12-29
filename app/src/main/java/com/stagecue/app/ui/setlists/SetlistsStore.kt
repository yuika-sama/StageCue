package com.stagecue.app.ui.setlists

import com.stagecue.app.data.GoogleDriveSyncStubRepository
import com.stagecue.shared.data.ReminderScheduler
import com.stagecue.shared.data.SetlistRepository
import com.stagecue.shared.data.SongRepository
import com.stagecue.shared.model.AppQuota
import com.stagecue.shared.model.Setlist
import com.stagecue.shared.model.SongSourceType
import com.stagecue.shared.mvi.MviStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.UUID

class SetlistsStore(
    private val setlistRepository: SetlistRepository,
    private val songRepository: SongRepository,
    private val syncRepository: GoogleDriveSyncStubRepository,
    private val reminderScheduler: ReminderScheduler,
    private val isProFlow: StateFlow<Boolean>,
    private val onSetPro: (Boolean) -> Unit,
    private val scope: CoroutineScope
) : MviStore<SetlistsState, SetlistsIntent, SetlistsEffect>(SetlistsState()) {

    init {
        scope.launch { syncRepository.refreshPendingCount() }
        scope.launch {
            combine(
                setlistRepository.observeSetlists(),
                songRepository.observeSongs(),
                syncRepository.observeSyncState(),
                isProFlow
            ) { setlists, songs, sync, isPro ->
                val personalCount = songs.count { it.sourceType == SongSourceType.PERSONAL }
                SetlistsState(
                    setlists = setlists,
                    syncState = sync,
                    quota = AppQuota(
                        isPro = isPro,
                        personalSongCount = personalCount,
                        setlistCount = setlists.size
                    ),
                    showCreateDialog = currentState.showCreateDialog
                )
            }.collect { newState ->
                setState { newState }
            }
        }
    }

    override fun processIntent(intent: SetlistsIntent) {
        when (intent) {
            SetlistsIntent.OpenCreateDialog -> {
                if (currentState.quota.canAddSetlist) {
                    setState { copy(showCreateDialog = true) }
                } else {
                    sendEffect(
                        SetlistsEffect.ShowMessage(
                            "Bản Free giới hạn ${currentState.quota.maxFreeSetlists} setlist. Bật Pro bên dưới để tạo không giới hạn!"
                        )
                    )
                }
            }

            SetlistsIntent.DismissCreateDialog -> setState { copy(showCreateDialog = false) }

            is SetlistsIntent.CreateSetlist -> {
                if (intent.name.isBlank()) {
                    sendEffect(SetlistsEffect.ShowMessage("Vui lòng nhập tên setlist"))
                    return
                }
                scope.launch {
                    setlistRepository.upsertSetlist(
                        Setlist(
                            id = "setlist_${UUID.randomUUID().toString().take(8)}",
                            name = intent.name.trim(),
                            gigNote = intent.note.trim(),
                            songIds = emptyList(),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                    setState { copy(showCreateDialog = false) }
                    sendEffect(SetlistsEffect.ShowMessage("Đã tạo setlist: ${intent.name.trim()}"))
                }
            }

            is SetlistsIntent.DeleteSetlist -> scope.launch {
                setlistRepository.deleteSetlist(intent.id)
                sendEffect(SetlistsEffect.ShowMessage("Đã xóa setlist"))
            }

            SetlistsIntent.ConnectGoogleDrive -> scope.launch {
                syncRepository.connectGoogleDrive()
                    .onSuccess { email -> sendEffect(SetlistsEffect.ShowMessage("Đã kết nối: $email")) }
                    .onFailure { sendEffect(SetlistsEffect.ShowMessage(it.message ?: "Lỗi kết nối")) }
            }

            SetlistsIntent.DisconnectGoogleDrive -> scope.launch {
                syncRepository.disconnect()
                sendEffect(SetlistsEffect.ShowMessage("Đã ngắt kết nối Google Drive"))
            }

            SetlistsIntent.SyncNow -> scope.launch {
                syncRepository.syncNow()
                    .onSuccess { count -> sendEffect(SetlistsEffect.ShowMessage("Đồng bộ thành công ($count thay đổi)")) }
                    .onFailure { sendEffect(SetlistsEffect.ShowMessage(it.message ?: "Cần kết nối Drive trước")) }
            }

            SetlistsIntent.ScheduleGigReminder -> {
                reminderScheduler.scheduleReminder(
                    id = "gig_demo_reminder",
                    title = "StageCue · Nhắc lịch tập",
                    message = "Kiểm tra dây đàn, pin pedal và ôn setlist trước giờ tập!",
                    delayMillis = 10_000L
                )
                sendEffect(SetlistsEffect.ShowMessage("Đã đặt nhắc nhở cục bộ (thông báo sau 10 giây)"))
            }

            is SetlistsIntent.ToggleProDemo -> {
                onSetPro(intent.enabled)
                sendEffect(
                    SetlistsEffect.ShowMessage(
                        if (intent.enabled) "Đã bật chế độ Pro (demo): không giới hạn & không ads"
                        else "Đã chuyển về bản Free (demo)"
                    )
                )
            }
        }
    }
}
