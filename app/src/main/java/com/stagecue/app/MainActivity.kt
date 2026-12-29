package com.stagecue.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.stagecue.app.ui.library.LibraryEffect
import com.stagecue.app.ui.library.LibraryScreen
import com.stagecue.app.ui.library.LibraryStore
import com.stagecue.app.ui.setlists.SetlistsEffect
import com.stagecue.app.ui.setlists.SetlistsScreen
import com.stagecue.app.ui.setlists.SetlistsStore
import com.stagecue.app.ui.songdetail.SongDetailIntent
import com.stagecue.app.ui.songdetail.SongDetailScreen
import com.stagecue.app.ui.songdetail.SongDetailStore
import com.stagecue.app.ui.theme.StageAmber
import com.stagecue.app.ui.theme.StageAmberSoft
import com.stagecue.app.ui.theme.StageBg
import com.stagecue.app.ui.theme.StageCueTheme
import com.stagecue.app.ui.theme.StageSurface
import com.stagecue.app.ui.theme.StageTextSecondary
import com.stagecue.app.ui.tools.ToolsEffect
import com.stagecue.app.ui.tools.ToolsIntent
import com.stagecue.app.ui.tools.ToolsScreen
import com.stagecue.app.ui.tools.ToolsStore

private enum class AppTab(val label: String) {
    LIBRARY("Bài hát"),
    TOOLS("Tuner & Nhịp"),
    SETLISTS("Setlist")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as StageCueApp).container
        setContent {
            StageCueTheme {
                StageCueRoot(container)
            }
        }
    }
}

@Composable
private fun StageCueRoot(container: AppContainer) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val libraryStore = remember {
        LibraryStore(
            songRepository = container.songRepository,
            songSourceProvider = container.songSourceProvider,
            syncRepository = container.syncRepository,
            isProFlow = container.isPro,
            scope = scope
        )
    }
    val songDetailStore = remember { SongDetailStore(container.songRepository, scope) }
    val toolsStore = remember {
        ToolsStore(container.metronomeEngine, container.tunerAudioEngine, scope)
    }
    val setlistsStore = remember {
        SetlistsStore(
            setlistRepository = container.setlistRepository,
            songRepository = container.songRepository,
            syncRepository = container.syncRepository,
            reminderScheduler = container.reminderScheduler,
            isProFlow = container.isPro,
            onSetPro = container::setPro,
            scope = scope
        )
    }

    var currentTab by remember { mutableStateOf(AppTab.LIBRARY) }
    var openSongId by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        toolsStore.processIntent(ToolsIntent.MicPermissionChanged(granted))
        if (granted) {
            toolsStore.processIntent(ToolsIntent.ToggleTuner)
        }
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        toolsStore.processIntent(ToolsIntent.MicPermissionChanged(granted))
    }

    // Collect one-shot MVI effects
    LaunchedEffect(libraryStore) {
        libraryStore.effects.collect { effect ->
            when (effect) {
                is LibraryEffect.NavigateToSong -> {
                    openSongId = effect.songId
                    songDetailStore.processIntent(SongDetailIntent.LoadSong(effect.songId))
                }
                is LibraryEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                LibraryEffect.ShowQuotaLimitDialog -> snackbarHostState.showSnackbar("Đã đạt giới hạn Free!")
            }
        }
    }
    LaunchedEffect(toolsStore) {
        toolsStore.effects.collect { effect ->
            when (effect) {
                ToolsEffect.RequestMicPermission -> micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                is ToolsEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }
    LaunchedEffect(setlistsStore) {
        setlistsStore.effects.collect { effect ->
            when (effect) {
                is SetlistsEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { toolsStore.processIntent(ToolsIntent.StopAll) }
    }

    if (openSongId != null) {
        val detailState by songDetailStore.state.collectAsState()
        SongDetailScreen(
            state = detailState,
            onIntent = songDetailStore::processIntent,
            onBack = { openSongId = null }
        )
        return
    }

    Scaffold(
        containerColor = StageBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = StageSurface) {
                AppTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        AppTab.LIBRARY -> Icons.Default.LibraryMusic
                        AppTab.TOOLS -> Icons.Default.Tune
                        AppTab.SETLISTS -> Icons.AutoMirrored.Filled.QueueMusic
                    }
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = {
                            if (currentTab == AppTab.TOOLS && tab != AppTab.TOOLS) {
                                toolsStore.processIntent(ToolsIntent.StopAll)
                            }
                            currentTab = tab
                        },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = StageAmber,
                            selectedTextColor = StageAmber,
                            indicatorColor = StageAmberSoft,
                            unselectedIconColor = StageTextSecondary,
                            unselectedTextColor = StageTextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding)) {
            when (currentTab) {
                AppTab.LIBRARY -> {
                    val state by libraryStore.state.collectAsState()
                    LibraryScreen(state = state, onIntent = libraryStore::processIntent)
                }
                AppTab.TOOLS -> {
                    val state by toolsStore.state.collectAsState()
                    ToolsScreen(state = state, onIntent = toolsStore::processIntent)
                }
                AppTab.SETLISTS -> {
                    val state by setlistsStore.state.collectAsState()
                    SetlistsScreen(state = state, onIntent = setlistsStore::processIntent)
                }
            }
        }
    }
}
