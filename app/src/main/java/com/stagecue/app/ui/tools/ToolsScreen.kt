package com.stagecue.app.ui.tools

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stagecue.app.ui.theme.StageAmber
import com.stagecue.app.ui.theme.StageAmberSoft
import com.stagecue.app.ui.theme.StageBg
import com.stagecue.app.ui.theme.StageBorder
import com.stagecue.app.ui.theme.StageGreen
import com.stagecue.app.ui.theme.StageRed
import com.stagecue.app.ui.theme.StageSurface
import com.stagecue.app.ui.theme.StageSurfaceElevated
import com.stagecue.app.ui.theme.StageTextPrimary
import com.stagecue.app.ui.theme.StageTextSecondary
import com.stagecue.shared.model.TuningPreset
import java.util.Locale
import kotlin.math.abs

@Composable
fun ToolsScreen(
    state: ToolsState,
    onIntent: (ToolsIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StageBg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Công cụ sân khấu",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = StageTextPrimary
        )

        // ===== GUITAR TUNER =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(StageSurface)
                .border(1.dp, StageBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "GUITAR TUNER (A4 = 440Hz)",
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold,
                color = StageAmber
            )
            Spacer(Modifier.height(10.dp))

            // Tuning preset chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TuningPreset.ALL.forEach { preset ->
                    FilterChip(
                        selected = preset.id == state.selectedPreset.id,
                        onClick = { onIntent(ToolsIntent.SelectPreset(preset)) },
                        label = { Text(preset.name, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StageAmberSoft,
                            selectedLabelColor = StageAmber,
                            containerColor = StageSurfaceElevated,
                            labelColor = StageTextSecondary
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            val reading = state.pitchReading
            val statusColor = when {
                reading == null -> StageTextSecondary
                reading.isInTune -> StageGreen
                abs(reading.centsOff) <= 15.0 -> StageAmber
                else -> StageRed
            }

            Text(
                text = reading?.targetString?.label ?: "--",
                fontSize = 44.sp,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
            Text(
                text = if (reading != null) {
                    String.format(Locale.US, "%.1f Hz · %+.1f cents", reading.frequencyHz, reading.centsOff)
                } else {
                    state.tunerHint
                },
                fontSize = 13.sp,
                color = StageTextSecondary
            )

            Spacer(Modifier.height(14.dp))

            // Horizontal cents meter
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .padding(horizontal = 12.dp)
            ) {
                val centerX = size.width / 2f
                val midY = size.height / 2f
                drawLine(
                    color = StageBorder,
                    start = Offset(0f, midY),
                    end = Offset(size.width, midY),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                // Center tick
                drawLine(
                    color = StageGreen,
                    start = Offset(centerX, midY - 12f),
                    end = Offset(centerX, midY + 12f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
                if (reading != null) {
                    val normalized = (reading.centsOff / 50.0).coerceIn(-1.0, 1.0).toFloat()
                    val indicatorX = centerX + normalized * (size.width / 2f)
                    drawCircle(
                        color = statusColor,
                        radius = 11f,
                        center = Offset(indicatorX, midY)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Quick string buttons (great for emulator testing & reference)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                state.selectedPreset.strings.forEach { string ->
                    val active = reading?.targetString?.label == string.label
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (active) StageAmberSoft else StageSurfaceElevated)
                            .border(1.dp, if (active) StageAmber else StageBorder, CircleShape)
                            .clickable { onIntent(ToolsIntent.SimulateStringPitch(string.frequencyHz)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = string.label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) StageAmber else StageTextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Button(
                onClick = { onIntent(ToolsIntent.ToggleTuner) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isTunerListening) StageRed else StageAmber,
                    contentColor = StageBg
                )
            ) {
                Icon(
                    imageVector = if (state.isTunerListening) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(if (state.isTunerListening) "Dừng micro" else "Bật micro lên dây")
            }
        }

        // ===== METRONOME =====
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(StageSurface)
                .border(1.dp, StageBorder, RoundedCornerShape(18.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "METRONOME",
                fontSize = 11.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold,
                color = StageAmber
            )
            Spacer(Modifier.height(12.dp))

            // Beat indicator dots
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                for (i in 0 until state.beatsPerBar) {
                    val isCurrent = i == state.currentBeat
                    val dotColor = when {
                        isCurrent && i == 0 -> StageAmber
                        isCurrent -> StageGreen
                        else -> StageSurfaceElevated
                    }
                    Box(
                        modifier = Modifier
                            .size(if (i == 0) 24.dp else 18.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .border(1.dp, StageBorder, CircleShape)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onIntent(ToolsIntent.AdjustBpm(-5)) }) {
                    Icon(Icons.Default.Remove, contentDescription = "Giảm BPM", tint = StageTextPrimary)
                }
                Text(
                    text = "${state.bpm}",
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = StageTextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                IconButton(onClick = { onIntent(ToolsIntent.AdjustBpm(5)) }) {
                    Icon(Icons.Default.Add, contentDescription = "Tăng BPM", tint = StageTextPrimary)
                }
            }
            Text("BPM", fontSize = 12.sp, color = StageTextSecondary)

            Slider(
                value = state.bpm.toFloat(),
                onValueChange = { onIntent(ToolsIntent.SetBpm(it.toInt())) },
                valueRange = 30f..300f,
                colors = SliderDefaults.colors(
                    thumbColor = StageAmber,
                    activeTrackColor = StageAmber,
                    inactiveTrackColor = StageSurfaceElevated
                )
            )

            // Time signatures
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3 to "3/4", 4 to "4/4", 6 to "6/8").forEach { (beats, label) ->
                    FilterChip(
                        selected = state.beatsPerBar == beats,
                        onClick = { onIntent(ToolsIntent.SetBeatsPerBar(beats)) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StageAmberSoft,
                            selectedLabelColor = StageAmber,
                            containerColor = StageSurfaceElevated,
                            labelColor = StageTextSecondary
                        )
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { onIntent(ToolsIntent.TapTempo) }) {
                    Text("Tap Tempo", color = StageTextPrimary)
                }
                Button(
                    onClick = { onIntent(ToolsIntent.ToggleMetronome) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.isMetronomeRunning) StageRed else StageAmber,
                        contentColor = StageBg
                    )
                ) {
                    Icon(
                        imageVector = if (state.isMetronomeRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (state.isMetronomeRunning) "Dừng" else "Phát")
                }
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}
