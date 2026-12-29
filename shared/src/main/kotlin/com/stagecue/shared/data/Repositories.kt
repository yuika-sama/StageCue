package com.stagecue.shared.data

import com.stagecue.shared.model.Setlist
import com.stagecue.shared.model.Song
import com.stagecue.shared.model.SyncState
import kotlinx.coroutines.flow.Flow

interface SongRepository {
    fun observeSongs(): Flow<List<Song>>
    suspend fun getSongById(id: String): Song?
    suspend fun upsertSong(song: Song)
    suspend fun deleteSong(id: String)
    suspend fun countPersonalSongs(): Int
    suspend fun countPendingSync(): Int
    suspend fun markAllSynced()
}

interface SetlistRepository {
    fun observeSetlists(): Flow<List<Setlist>>
    suspend fun upsertSetlist(setlist: Setlist)
    suspend fun deleteSetlist(id: String)
}

interface CloudSyncRepository {
    fun observeSyncState(): Flow<SyncState>
    suspend fun connectGoogleDrive(): Result<String>
    suspend fun disconnect()
    suspend fun syncNow(): Result<Int>
}

interface ReminderScheduler {
    fun scheduleReminder(id: String, title: String, message: String, delayMillis: Long)
    fun cancelReminder(id: String)
}

/**
 * Clean boundary for external chord sources (e.g., licensed API or user-triggered import).
 * Keeps the core app free of unauthorized scraping infrastructure.
 */
interface SongSourceProvider {
    val providerName: String
    suspend fun importFromChordProText(title: String, artist: String, key: String, content: String): Song
}
