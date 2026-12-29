package com.stagecue.app.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.stagecue.shared.data.CloudSyncRepository
import com.stagecue.shared.data.ReminderScheduler
import com.stagecue.shared.data.SetlistRepository
import com.stagecue.shared.data.SongRepository
import com.stagecue.shared.data.SongSourceProvider
import com.stagecue.shared.model.Setlist
import com.stagecue.shared.model.Song
import com.stagecue.shared.model.SongSourceType
import com.stagecue.shared.model.SongVersion
import com.stagecue.shared.model.SyncState
import com.stagecue.shared.model.SyncStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class LocalSongRepository(private val db: StageCueDatabase) : SongRepository {
    private val _songs = MutableStateFlow(db.getAllSongs())

    override fun observeSongs(): Flow<List<Song>> = _songs.asStateFlow()

    override suspend fun getSongById(id: String): Song? = withContext(Dispatchers.IO) {
        db.getSongById(id)
    }

    override suspend fun upsertSong(song: Song) = withContext(Dispatchers.IO) {
        db.upsertSong(song)
        _songs.value = db.getAllSongs()
    }

    override suspend fun deleteSong(id: String) = withContext(Dispatchers.IO) {
        db.deleteSong(id)
        _songs.value = db.getAllSongs()
    }

    override suspend fun countPersonalSongs(): Int = withContext(Dispatchers.IO) {
        db.countBySource(SongSourceType.PERSONAL)
    }

    override suspend fun countPendingSync(): Int = withContext(Dispatchers.IO) {
        db.countPendingSync()
    }

    override suspend fun markAllSynced() = withContext(Dispatchers.IO) {
        db.markAllSynced()
        _songs.value = db.getAllSongs()
    }
}

class LocalSetlistRepository(private val db: StageCueDatabase) : SetlistRepository {
    private val _setlists = MutableStateFlow(db.getAllSetlists())

    override fun observeSetlists(): Flow<List<Setlist>> = _setlists.asStateFlow()

    override suspend fun upsertSetlist(setlist: Setlist) = withContext(Dispatchers.IO) {
        db.upsertSetlist(setlist)
        _setlists.value = db.getAllSetlists()
    }

    override suspend fun deleteSetlist(id: String) = withContext(Dispatchers.IO) {
        db.deleteSetlist(id)
        _setlists.value = db.getAllSetlists()
    }
}

/**
 * BYO-Cloud Google Drive appDataFolder sync adapter.
 * Simulated locally for emulator preview; plug in real Google OAuth client_id for production.
 */
class GoogleDriveSyncStubRepository(
    private val songRepository: SongRepository
) : CloudSyncRepository {
    private val _syncState = MutableStateFlow(SyncState())

    override fun observeSyncState(): Flow<SyncState> = _syncState.asStateFlow()

    suspend fun refreshPendingCount() {
        val pending = songRepository.countPendingSync()
        _syncState.update { it.copy(pendingChanges = pending) }
    }

    override suspend fun connectGoogleDrive(): Result<String> {
        delay(350)
        val email = "musician@gmail.com (demo OAuth)"
        _syncState.update {
            it.copy(
                isConnected = true,
                accountEmail = email,
                pendingChanges = songRepository.countPendingSync()
            )
        }
        return Result.success(email)
    }

    override suspend fun disconnect() {
        _syncState.update {
            it.copy(isConnected = false, accountEmail = null, isSyncing = false)
        }
    }

    override suspend fun syncNow(): Result<Int> {
        if (!_syncState.value.isConnected) {
            return Result.failure(IllegalStateException("Chưa kết nối Google Drive (appDataFolder)"))
        }
        _syncState.update { it.copy(isSyncing = true) }
        val pending = songRepository.countPendingSync()
        delay(500)
        songRepository.markAllSynced()
        val timeLabel = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        _syncState.update {
            it.copy(
                isSyncing = false,
                pendingChanges = 0,
                lastSyncedLabel = "Đã sao lưu lúc $timeLabel (Drive appDataFolder)"
            )
        }
        return Result.success(pending)
    }
}

class ChordProSongSourceProvider : SongSourceProvider {
    override val providerName: String = "ChordPro / Personal Import"

    override suspend fun importFromChordProText(
        title: String,
        artist: String,
        key: String,
        content: String
    ): Song {
        val now = System.currentTimeMillis()
        val songId = "personal_${UUID.randomUUID().toString().take(8)}"
        return Song(
            id = songId,
            title = title.trim(),
            artist = artist.trim().ifBlank { "Unknown" },
            originalKey = key.trim().ifBlank { "C" },
            bpm = 96,
            tuning = "Standard",
            sourceType = SongSourceType.PERSONAL,
            syncStatus = SyncStatus.PENDING_UPLOAD,
            updatedAt = now,
            versions = listOf(
                SongVersion(
                    id = "v_${UUID.randomUUID().toString().take(8)}",
                    songId = songId,
                    label = "Bản của tôi",
                    contentChordPro = content.trim(),
                    isDefault = true,
                    updatedAt = now
                )
            )
        )
    }
}

class AndroidReminderScheduler(private val context: Context) : ReminderScheduler {
    override fun scheduleReminder(id: String, title: String, message: String, delayMillis: Long) {
        ensureChannel(context)
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_ID, id.hashCode())
        }
        val pending = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = System.currentTimeMillis() + delayMillis
        alarm.set(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    override fun cancelReminder(id: String) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            id.hashCode(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.cancel(pending)
    }

    companion object {
        const val CHANNEL_ID = "stagecue_reminders"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_ID = "extra_id"

        fun ensureChannel(context: Context) {
            val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (mgr.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Nhắc nhở StageCue",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Nhắc trước giờ tập/diễn, thay dây đàn và ôn bài"
                }
                mgr.createNotificationChannel(channel)
            }
        }
    }
}

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AndroidReminderScheduler.ensureChannel(context)
        val title = intent.getStringExtra(AndroidReminderScheduler.EXTRA_TITLE) ?: "StageCue"
        val message = intent.getStringExtra(AndroidReminderScheduler.EXTRA_MESSAGE) ?: "Đã đến giờ luyện tập!"
        val id = intent.getIntExtra(AndroidReminderScheduler.EXTRA_ID, 1001)
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(context, AndroidReminderScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        mgr.notify(id, notification)
    }
}
