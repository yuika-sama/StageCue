package com.stagecue.app.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stagecue.app.ui.theme.StageAmber
import com.stagecue.app.ui.theme.StageAmberSoft
import com.stagecue.app.ui.theme.StageBg
import com.stagecue.app.ui.theme.StageBorder
import com.stagecue.app.ui.theme.StageGreen
import com.stagecue.app.ui.theme.StageSurface
import com.stagecue.app.ui.theme.StageSurfaceElevated
import com.stagecue.app.ui.theme.StageTextPrimary
import com.stagecue.app.ui.theme.StageTextSecondary
import com.stagecue.shared.model.Song
import com.stagecue.shared.model.SongSourceType
import com.stagecue.shared.model.SyncStatus

@Composable
fun LibraryScreen(
    state: LibraryState,
    onIntent: (LibraryIntent) -> Unit
) {
    Scaffold(
        containerColor = StageBg,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onIntent(LibraryIntent.OpenAddDialog) },
                containerColor = StageAmber,
                contentColor = StageBg
            ) {
                Icon(Icons.Default.Add, contentDescription = "Thêm bài hát cá nhân")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "StageCue",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = StageTextPrimary
                    )
                    Text(
                        text = "Kho hợp âm offline-first · Sẵn sàng lên sân khấu",
                        fontSize = 12.sp,
                        color = StageTextSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (state.quota.isPro) StageAmberSoft else StageSurfaceElevated)
                        .border(1.dp, if (state.quota.isPro) StageAmber else StageBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (state.quota.isPro) "PRO" else "FREE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (state.quota.isPro) StageAmber else StageTextSecondary
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Search box
            OutlinedTextField(
                value = state.query,
                onValueChange = { onIntent(LibraryIntent.SearchChanged(it)) },
                placeholder = { Text("Tìm bài hát hoặc nghệ sĩ...", color = StageTextSecondary) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = StageTextSecondary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = StageAmber,
                    unfocusedBorderColor = StageBorder,
                    focusedContainerColor = StageSurface,
                    unfocusedContainerColor = StageSurface,
                    focusedTextColor = StageTextPrimary,
                    unfocusedTextColor = StageTextPrimary
                )
            )

            Spacer(Modifier.height(10.dp))

            // Filter chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SongFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = state.filter == filter,
                        onClick = { onIntent(LibraryIntent.FilterSelected(filter)) },
                        label = { Text(filter.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StageAmberSoft,
                            selectedLabelColor = StageAmber,
                            containerColor = StageSurface,
                            labelColor = StageTextSecondary
                        )
                    )
                }
            }

            // Personal Quota Bar (only when Free)
            if (!state.quota.isPro) {
                Spacer(Modifier.height(8.dp))
                val ratio = (state.quota.personalSongCount.toFloat() / state.quota.maxFreePersonalSongs).coerceIn(0f, 1f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(StageSurface)
                        .border(1.dp, StageBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Upload cá nhân (Free)",
                            fontSize = 12.sp,
                            color = StageTextSecondary
                        )
                        Text(
                            text = "${state.quota.personalSongCount} / ${state.quota.maxFreePersonalSongs}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = StageAmber
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(4.dp)),
                        color = StageAmber,
                        trackColor = StageSurfaceElevated
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Song list
            LazyColumn(
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.filteredSongs, key = { it.id }) { song ->
                    SongCard(
                        song = song,
                        onClick = { onIntent(LibraryIntent.SongClicked(song.id)) },
                        onDelete = if (song.sourceType == SongSourceType.PERSONAL) {
                            { onIntent(LibraryIntent.DeleteSong(song.id)) }
                        } else null
                    )
                }
            }
        }
    }

    if (state.showAddDialog) {
        AddPersonalSongDialog(
            onDismiss = { onIntent(LibraryIntent.DismissAddDialog) },
            onSave = { title, artist, key, content ->
                onIntent(LibraryIntent.AddPersonalSong(title, artist, key, content))
            }
        )
    }
}

@Composable
private fun SongCard(
    song: Song,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(StageSurface)
            .border(1.dp, StageBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StageAmberSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = song.originalKey,
                fontWeight = FontWeight.Bold,
                color = StageAmber,
                fontSize = 15.sp
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = song.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = StageTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${song.artist} · ${song.bpm} BPM · ${song.versions.size} phiên bản",
                fontSize = 12.sp,
                color = StageTextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = if (song.syncStatus == SyncStatus.SYNCED) Icons.Default.CloudDone else Icons.Default.CloudUpload,
            contentDescription = null,
            tint = if (song.syncStatus == SyncStatus.SYNCED) StageGreen else StageAmber,
            modifier = Modifier.size(18.dp)
        )
        if (onDelete != null) {
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Xóa",
                    tint = StageTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AddPersonalSongDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var artist by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("C") }
    var chordPro by remember {
        mutableStateOf("{Verse}\n[C]Nhập lời bài hát [Am]kèm hợp âm\n[F]Trong ngoặc vuông [G]như thế này")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StageSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.MusicNote, contentDescription = null, tint = StageAmber)
                Spacer(Modifier.width(8.dp))
                Text("Thêm bài hát cá nhân", color = StageTextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên bài hát") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = artist,
                        onValueChange = { artist = it },
                        label = { Text("Nghệ sĩ") },
                        singleLine = true,
                        modifier = Modifier.weight(1.6f)
                    )
                    OutlinedTextField(
                        value = key,
                        onValueChange = { key = it },
                        label = { Text("Tone") },
                        singleLine = true,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                OutlinedTextField(
                    value = chordPro,
                    onValueChange = { chordPro = it },
                    label = { Text("Lời & hợp âm (ChordPro)") },
                    minLines = 4,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title, artist, key, chordPro) }) {
                Text("Lưu offline", color = StageAmber, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = StageTextSecondary)
            }
        }
    )
}
