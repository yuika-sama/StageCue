package com.stagecue.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.stagecue.shared.model.SampleSongs
import com.stagecue.shared.model.Setlist
import com.stagecue.shared.model.Song
import com.stagecue.shared.model.SongSourceType
import com.stagecue.shared.model.SongVersion
import com.stagecue.shared.model.SyncStatus
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class StageCueDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    private val json = Json { ignoreUnknownKeys = true }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE songs (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                artist TEXT NOT NULL,
                original_key TEXT NOT NULL,
                bpm INTEGER NOT NULL,
                tuning TEXT NOT NULL,
                source_type TEXT NOT NULL,
                sync_status TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE song_versions (
                id TEXT PRIMARY KEY,
                song_id TEXT NOT NULL,
                label TEXT NOT NULL,
                content_chordpro TEXT NOT NULL,
                is_default INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(song_id) REFERENCES songs(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE setlists (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                gig_note TEXT NOT NULL,
                song_ids_json TEXT NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        val now = System.currentTimeMillis()
        SampleSongs.list(now).forEach { insertSongInternal(db, it) }

        val seedSetlist = Setlist(
            id = "setlist_seed_1",
            name = "Acoustic Rehearsal",
            gigNote = "Phòng tập thứ 7 - 19:30 (Nhớ kiểm tra pin pedal & dây E cao)",
            songIds = listOf("sample_amazing_grace", "sample_rising_sun"),
            updatedAt = now
        )
        insertSetlistInternal(db, seedSetlist)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Future migrations go here
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    private fun insertSongInternal(db: SQLiteDatabase, song: Song) {
        val values = ContentValues().apply {
            put("id", song.id)
            put("title", song.title)
            put("artist", song.artist)
            put("original_key", song.originalKey)
            put("bpm", song.bpm)
            put("tuning", song.tuning)
            put("source_type", song.sourceType.name)
            put("sync_status", song.syncStatus.name)
            put("updated_at", song.updatedAt)
        }
        db.insertWithOnConflict("songs", null, values, SQLiteDatabase.CONFLICT_REPLACE)
        db.delete("song_versions", "song_id = ?", arrayOf(song.id))
        song.versions.forEach { version ->
            val vValues = ContentValues().apply {
                put("id", version.id)
                put("song_id", song.id)
                put("label", version.label)
                put("content_chordpro", version.contentChordPro)
                put("is_default", if (version.isDefault) 1 else 0)
                put("updated_at", version.updatedAt)
            }
            db.insertWithOnConflict("song_versions", null, vValues, SQLiteDatabase.CONFLICT_REPLACE)
        }
    }

    private fun insertSetlistInternal(db: SQLiteDatabase, setlist: Setlist) {
        val values = ContentValues().apply {
            put("id", setlist.id)
            put("name", setlist.name)
            put("gig_note", setlist.gigNote)
            put("song_ids_json", json.encodeToString(setlist.songIds))
            put("updated_at", setlist.updatedAt)
        }
        db.insertWithOnConflict("setlists", null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun getAllSongs(): List<Song> {
        val db = readableDatabase
        val songs = mutableListOf<Song>()
        db.rawQuery("SELECT * FROM songs ORDER BY updated_at DESC, title ASC", null).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getString(cursor.getColumnIndexOrThrow("id"))
                val versions = getVersionsForSong(db, id)
                songs += Song(
                    id = id,
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                    artist = cursor.getString(cursor.getColumnIndexOrThrow("artist")),
                    originalKey = cursor.getString(cursor.getColumnIndexOrThrow("original_key")),
                    bpm = cursor.getInt(cursor.getColumnIndexOrThrow("bpm")),
                    tuning = cursor.getString(cursor.getColumnIndexOrThrow("tuning")),
                    sourceType = SongSourceType.valueOf(
                        cursor.getString(cursor.getColumnIndexOrThrow("source_type"))
                    ),
                    syncStatus = SyncStatus.valueOf(
                        cursor.getString(cursor.getColumnIndexOrThrow("sync_status"))
                    ),
                    versions = versions,
                    updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"))
                )
            }
        }
        return songs
    }

    private fun getVersionsForSong(db: SQLiteDatabase, songId: String): List<SongVersion> {
        val list = mutableListOf<SongVersion>()
        db.rawQuery(
            "SELECT * FROM song_versions WHERE song_id = ? ORDER BY is_default DESC, updated_at DESC",
            arrayOf(songId)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list += SongVersion(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    songId = cursor.getString(cursor.getColumnIndexOrThrow("song_id")),
                    label = cursor.getString(cursor.getColumnIndexOrThrow("label")),
                    contentChordPro = cursor.getString(cursor.getColumnIndexOrThrow("content_chordpro")),
                    isDefault = cursor.getInt(cursor.getColumnIndexOrThrow("is_default")) == 1,
                    updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"))
                )
            }
        }
        return list
    }

    fun getSongById(id: String): Song? = getAllSongs().firstOrNull { it.id == id }

    fun upsertSong(song: Song) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            insertSongInternal(db, song)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun deleteSong(id: String) {
        writableDatabase.delete("songs", "id = ?", arrayOf(id))
    }

    fun countBySource(sourceType: SongSourceType): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM songs WHERE source_type = ?",
            arrayOf(sourceType.name)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun countPendingSync(): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM songs WHERE sync_status != ?",
            arrayOf(SyncStatus.SYNCED.name)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getInt(0) else 0
        }
    }

    fun markAllSynced() {
        val values = ContentValues().apply { put("sync_status", SyncStatus.SYNCED.name) }
        writableDatabase.update("songs", values, null, null)
    }

    fun getAllSetlists(): List<Setlist> {
        val list = mutableListOf<Setlist>()
        readableDatabase.rawQuery("SELECT * FROM setlists ORDER BY updated_at DESC", null).use { cursor ->
            while (cursor.moveToNext()) {
                val idsRaw = cursor.getString(cursor.getColumnIndexOrThrow("song_ids_json"))
                val ids = runCatching { json.decodeFromString<List<String>>(idsRaw) }.getOrDefault(emptyList())
                list += Setlist(
                    id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    gigNote = cursor.getString(cursor.getColumnIndexOrThrow("gig_note")),
                    songIds = ids,
                    updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow("updated_at"))
                )
            }
        }
        return list
    }

    fun upsertSetlist(setlist: Setlist) {
        insertSetlistInternal(writableDatabase, setlist)
    }

    fun deleteSetlist(id: String) {
        writableDatabase.delete("setlists", "id = ?", arrayOf(id))
    }

    companion object {
        private const val DB_NAME = "stagecue_offline.db"
        private const val DB_VERSION = 1
    }
}
