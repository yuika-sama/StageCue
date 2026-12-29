package com.stagecue.app.ui.songdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stagecue.app.ui.theme.StageAmber
import com.stagecue.app.ui.theme.StageAmberSoft
import com.stagecue.app.ui.theme.StageBg
import com.stagecue.app.ui.theme.StageBorder
import com.stagecue.app.ui.theme.StageSurface
import com.stagecue.app.ui.theme.StageSurfaceElevated
import com.stagecue.app.ui.theme.StageTextPrimary
import com.stagecue.app.ui.theme.StageTextSecondary
import com.stagecue.shared.engine.ChordEngine
import com.stagecue.shared.model.ChordComplexity
import com.stagecue.shared.model.ChordDisplayMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SongDetailScreen(
    state: SongDetailState,
    onIntent: (SongDetailIntent) -> Unit,
    onBack: () -> Unit
) {
    val song = state.song
    val version = state.activeVersion

    Scaffold(
        containerColor = StageBg,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = song?.title ?: "Đang tải...",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = StageTextPrimary,
                            maxLines = 1
                        )
                        if (song != null) {
                            Text(
                                text = "${song.artist} · ${song.bpm} BPM",
                                fontSize = 12.sp,
                                color = StageTextSecondary
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại", tint = StageTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { onIntent(SongDetailIntent.ChangeFontSize(-1)) }) {
                        Text("A-", color = StageTextSecondary, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { onIntent(SongDetailIntent.ChangeFontSize(1)) }) {
                        Text("A+", color = StageAmber, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = StageBg)
            )
        }
    ) { innerPadding ->
        if (song == null || version == null) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("Không tìm thấy bài hát", color = StageTextSecondary)
            }
            return@Scaffold
        }

        val currentKey = ChordEngine.transposeKey(song.originalKey, state.transposeSemitones)
        val parsedLines = remember(version.contentChordPro) {
            ChordEngine.parseChordPro(version.contentChordPro)
        }
        val uniqueChords = remember(version.contentChordPro) {
            ChordEngine.extractUniqueChords(version.contentChordPro)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            // Control Bar: Transpose + Key + Reset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(StageSurface)
                    .border(1.dp, StageBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onIntent(SongDetailIntent.TransposeBy(-1)) }) {
                        Icon(Icons.Default.Remove, contentDescription = "Giảm tone", tint = StageTextPrimary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Tone: $currentKey",
                            fontWeight = FontWeight.Bold,
                            color = StageAmber,
                            fontSize = 15.sp
                        )
                        val offsetLabel = when {
                            state.transposeSemitones == 0 -> "Gốc"
                            state.transposeSemitones > 0 -> "+${state.transposeSemitones}"
                            else -> "${state.transposeSemitones}"
                        }
                        Text(offsetLabel, fontSize = 11.sp, color = StageTextSecondary)
                    }
                    IconButton(onClick = { onIntent(SongDetailIntent.TransposeBy(1)) }) {
                        Icon(Icons.Default.Add, contentDescription = "Tăng tone", tint = StageTextPrimary)
                    }
                }
                if (state.transposeSemitones != 0) {
                    TextButton(onClick = { onIntent(SongDetailIntent.ResetTranspose) }) {
                        Text("Về gốc", color = StageAmber)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Mode & Complexity chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.displayMode == ChordDisplayMode.LETTERS,
                    onClick = { onIntent(SongDetailIntent.SetDisplayMode(ChordDisplayMode.LETTERS)) },
                    label = { Text("Chữ cái (C, Am)") },
                    colors = chipColors()
                )
                FilterChip(
                    selected = state.displayMode == ChordDisplayMode.ROMAN,
                    onClick = { onIntent(SongDetailIntent.SetDisplayMode(ChordDisplayMode.ROMAN)) },
                    label = { Text("La Mã (I, vi)") },
                    colors = chipColors()
                )
                FilterChip(
                    selected = state.complexity == ChordComplexity.SIMPLE,
                    onClick = { onIntent(SongDetailIntent.SetComplexity(ChordComplexity.SIMPLE)) },
                    label = { Text("Đơn giản") },
                    colors = chipColors()
                )
                FilterChip(
                    selected = state.complexity == ChordComplexity.NORMAL,
                    onClick = { onIntent(SongDetailIntent.SetComplexity(ChordComplexity.NORMAL)) },
                    label = { Text("Chuẩn") },
                    colors = chipColors()
                )
                FilterChip(
                    selected = state.complexity == ChordComplexity.RICH,
                    onClick = { onIntent(SongDetailIntent.SetComplexity(ChordComplexity.RICH)) },
                    label = { Text("Mở rộng") },
                    colors = chipColors()
                )
            }

            // Version switcher if multiple versions exist
            if (song.versions.size > 1) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    song.versions.forEach { v ->
                        FilterChip(
                            selected = v.id == version.id,
                            onClick = { onIntent(SongDetailIntent.SelectVersion(v.id)) },
                            label = { Text("Bản: ${v.label}") },
                            colors = chipColors()
                        )
                    }
                }
            }

            // Quick chord palette strip (tap to inspect guitar shape)
            if (uniqueChords.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Chạm hợp âm để xem thế bấm guitar",
                    fontSize = 11.sp,
                    color = StageTextSecondary
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uniqueChords.forEach { rawChord ->
                        val formatted = ChordEngine.formatChord(
                            rawChord = rawChord,
                            originalKey = song.originalKey,
                            semitones = state.transposeSemitones,
                            displayMode = state.displayMode,
                            complexity = state.complexity
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(StageAmberSoft)
                                .border(1.dp, StageAmber.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .clickable { onIntent(SongDetailIntent.ChordTapped(rawChord)) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = formatted,
                                fontWeight = FontWeight.Bold,
                                color = StageAmber,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ChordPro Sheet
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(StageSurface)
                    .border(1.dp, StageBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                parsedLines.forEach { line ->
                    when {
                        line.sectionLabel != null -> {
                            Text(
                                text = line.sectionLabel!!.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                                color = StageAmber,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }

                        line.segments.isEmpty() -> {
                            Spacer(Modifier.height(6.dp))
                        }

                        else -> {
                            FlowRow(
                                horizontalArrangement = Arrangement.Start,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                line.segments.forEach { seg ->
                                    Column {
                                        if (seg.chord != null) {
                                            val displayChord = ChordEngine.formatChord(
                                                rawChord = seg.chord!!,
                                                originalKey = song.originalKey,
                                                semitones = state.transposeSemitones,
                                                displayMode = state.displayMode,
                                                complexity = state.complexity
                                            )
                                            Text(
                                                text = "$displayChord ",
                                                color = StageAmber,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = (state.fontSizeSp - 2).sp,
                                                modifier = Modifier.clickable {
                                                    onIntent(SongDetailIntent.ChordTapped(seg.chord!!))
                                                }
                                            )
                                        } else {
                                            Text(
                                                text = " ",
                                                fontSize = (state.fontSizeSp - 2).sp
                                            )
                                        }
                                        Text(
                                            text = seg.text,
                                            color = StageTextPrimary,
                                            fontSize = state.fontSizeSp.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
        }
    }

    if (state.selectedChordName != null) {
        ModalBottomSheet(
            onDismissRequest = { onIntent(SongDetailIntent.DismissChordSheet) },
            containerColor = StageSurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val voicing = state.selectedChordVoicings.getOrNull(state.selectedVoicingIndex)
                if (voicing != null) {
                    ChordDiagramCanvas(voicing = voicing)
                    if (state.selectedChordVoicings.size > 1) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onIntent(SongDetailIntent.NextVoicing) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StageAmber,
                                contentColor = StageBg
                            )
                        ) {
                            Text("Xem thế bấm khác (${state.selectedVoicingIndex + 1}/${state.selectedChordVoicings.size})")
                        }
                    }
                } else {
                    Text(
                        text = state.selectedChordName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = StageAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Chưa có sơ đồ thế bấm trong từ điển offline cho hợp âm này.",
                        color = StageTextSecondary
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = StageAmberSoft,
    selectedLabelColor = StageAmber,
    containerColor = StageSurface,
    labelColor = StageTextSecondary
)
