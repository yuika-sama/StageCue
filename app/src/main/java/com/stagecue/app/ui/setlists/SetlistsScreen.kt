package com.stagecue.app.ui.setlists

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stagecue.app.ui.theme.StageAmber
import com.stagecue.app.ui.theme.StageBg
import com.stagecue.app.ui.theme.StageBorder
import com.stagecue.app.ui.theme.StageGreen
import com.stagecue.app.ui.theme.StageSurface
import com.stagecue.app.ui.theme.StageTextPrimary
import com.stagecue.app.ui.theme.StageTextSecondary

@Composable
fun SetlistsScreen(
    state: SetlistsState,
    onIntent: (SetlistsIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StageBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Setlist & Sao lưu",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = StageTextPrimary
            )
            OutlinedButton(onClick = { onIntent(SetlistsIntent.OpenCreateDialog) }) {
                Icon(Icons.Default.Add, contentDescription = null, tint = StageAmber, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Mới", color = StageAmber)
            }
        }

        // Setlists list
        state.setlists.forEach { setlist ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(StageSurface)
                    .border(1.dp, StageBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = null, tint = StageAmber)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(setlist.name, fontWeight = FontWeight.SemiBold, color = StageTextPrimary)
                    if (setlist.gigNote.isNotBlank()) {
                        Text(setlist.gigNote, fontSize = 12.sp, color = StageTextSecondary)
                    }
                    Text("${setlist.songIds.size} bài", fontSize = 11.sp, color = StageAmber)
                }
                IconButton(onClick = { onIntent(SetlistsIntent.DeleteSetlist(setlist.id)) }) {
                    Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = StageTextSecondary)
                }
            }
        }

        // Google Drive appDataFolder Sync Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(StageSurface)
                .border(1.dp, StageBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Cloud,
                    contentDescription = null,
                    tint = if (state.syncState.isConnected) StageGreen else StageAmber
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Google Drive appDataFolder (BYO-Cloud)",
                    fontWeight = FontWeight.Bold,
                    color = StageTextPrimary
                )
            }
            Text(
                text = if (state.syncState.isConnected) {
                    "Đã kết nối: ${state.syncState.accountEmail}"
                } else {
                    "Chưa kết nối · Chi phí backend = $0, dữ liệu nằm trên Drive cá nhân"
                },
                fontSize = 12.sp,
                color = StageTextSecondary
            )
            Text(
                text = "${state.syncState.lastSyncedLabel} · ${state.syncState.pendingChanges} thay đổi chờ sync",
                fontSize = 12.sp,
                color = StageAmber
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!state.syncState.isConnected) {
                    Button(
                        onClick = { onIntent(SetlistsIntent.ConnectGoogleDrive) },
                        colors = ButtonDefaults.buttonColors(containerColor = StageAmber, contentColor = StageBg)
                    ) {
                        Text("Kết nối OAuth")
                    }
                } else {
                    Button(
                        onClick = { onIntent(SetlistsIntent.SyncNow) },
                        enabled = !state.syncState.isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = StageAmber, contentColor = StageBg)
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (state.syncState.isSyncing) "Đang sync..." else "Đồng bộ ngay")
                    }
                    OutlinedButton(onClick = { onIntent(SetlistsIntent.DisconnectGoogleDrive) }) {
                        Text("Ngắt", color = StageTextSecondary)
                    }
                }
            }
        }

        // Local Reminder Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(StageSurface)
                .border(1.dp, StageBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = StageAmber)
                Spacer(Modifier.width(8.dp))
                Text("Nhắc nhở cục bộ (offline)", fontWeight = FontWeight.Bold, color = StageTextPrimary)
            }
            Text(
                "Đặt thông báo kiểm tra dây đàn, pin pedal và ôn setlist không cần push server.",
                fontSize = 12.sp,
                color = StageTextSecondary
            )
            OutlinedButton(onClick = { onIntent(SetlistsIntent.ScheduleGigReminder) }) {
                Text("Thử thông báo sau 10 giây", color = StageAmber)
            }
        }

        // Pro / Commercial-safe Info Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(StageSurface)
                .border(1.dp, StageBorder, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Chế độ Pro (Demo)", fontWeight = FontWeight.Bold, color = StageTextPrimary)
                    Text(
                        "Gỡ ads & mở không giới hạn bài hát/setlist cá nhân",
                        fontSize = 12.sp,
                        color = StageTextSecondary
                    )
                }
                Switch(
                    checked = state.quota.isPro,
                    onCheckedChange = { onIntent(SetlistsIntent.ToggleProDemo(it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = StageBg, checkedTrackColor = StageAmber)
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Bản quyền thương mại: Kotlin, Compose, Coroutines, Serialization (Apache 2.0) · Audio click & thế bấm tự tổng hợp · Bài mẫu Public Domain.",
                fontSize = 11.sp,
                color = StageTextSecondary
            )
        }
    }

    if (state.showCreateDialog) {
        CreateSetlistDialog(
            onDismiss = { onIntent(SetlistsIntent.DismissCreateDialog) },
            onCreate = { name, note -> onIntent(SetlistsIntent.CreateSetlist(name, note)) }
        )
    }
}

@Composable
private fun CreateSetlistDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StageSurface,
        title = { Text("Tạo Setlist mới", color = StageTextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên show / buổi tập") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Ghi chú (giờ tập, tuning, pedal...)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name, note) }) {
                Text("Tạo", color = StageAmber, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy", color = StageTextSecondary)
            }
        }
    )
}
