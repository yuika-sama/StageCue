package com.stagecue.app

import android.app.Application
import com.stagecue.app.audio.MetronomeEngine
import com.stagecue.app.audio.TunerAudioEngine
import com.stagecue.app.data.AndroidReminderScheduler
import com.stagecue.app.data.ChordProSongSourceProvider
import com.stagecue.app.data.GoogleDriveSyncStubRepository
import com.stagecue.app.data.LocalSetlistRepository
import com.stagecue.app.data.LocalSongRepository
import com.stagecue.app.data.StageCueDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manual DI container (zero reflection/annotation-processor overhead, KMP-friendly).
 */
class AppContainer(app: Application) {
    private val db = StageCueDatabase(app)
    val songRepository = LocalSongRepository(db)
    val setlistRepository = LocalSetlistRepository(db)
    val syncRepository = GoogleDriveSyncStubRepository(songRepository)
    val reminderScheduler = AndroidReminderScheduler(app)
    val songSourceProvider = ChordProSongSourceProvider()
    val metronomeEngine = MetronomeEngine()
    val tunerAudioEngine = TunerAudioEngine()

    private val _isPro = MutableStateFlow(false)
    val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

    fun setPro(enabled: Boolean) {
        _isPro.value = enabled
    }
}

class StageCueApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
