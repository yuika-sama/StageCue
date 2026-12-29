package com.stagecue.app.ui.songdetail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stagecue.app.ui.theme.StageAmber
import com.stagecue.app.ui.theme.StageTextPrimary
import com.stagecue.app.ui.theme.StageTextSecondary
import com.stagecue.shared.model.GuitarChordVoicing

/**
 * Vector guitar chord diagram rendered directly with Compose Canvas (0 copyright assets).
 */
@Composable
fun ChordDiagramCanvas(
    voicing: GuitarChordVoicing,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${voicing.name} · ${voicing.label}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = StageTextPrimary
        )
        if (voicing.baseFret > 1) {
            Text(
                text = "Ngăn ${voicing.baseFret}",
                fontSize = 12.sp,
                color = StageAmber
            )
        }
        Spacer(Modifier.height(8.dp))

        Canvas(modifier = Modifier.size(width = 180.dp, height = 200.dp)) {
            val topPadding = 32f
            val bottomPadding = 18f
            val sidePadding = 26f
            val fretCount = 5
            val stringCount = 6

            val gridWidth = size.width - sidePadding * 2
            val gridHeight = size.height - topPadding - bottomPadding
            val stringSpacing = gridWidth / (stringCount - 1)
            val fretSpacing = gridHeight / fretCount

            // Nut or top line
            drawLine(
                color = StageTextPrimary,
                start = Offset(sidePadding, topPadding),
                end = Offset(sidePadding + gridWidth, topPadding),
                strokeWidth = if (voicing.baseFret == 1) 8f else 3f,
                cap = StrokeCap.Round
            )

            // Fret lines
            for (f in 1..fretCount) {
                val y = topPadding + f * fretSpacing
                drawLine(
                    color = StageTextSecondary.copy(alpha = 0.55f),
                    start = Offset(sidePadding, y),
                    end = Offset(sidePadding + gridWidth, y),
                    strokeWidth = 2.5f
                )
            }

            // String lines (thicker on bass side)
            for (s in 0 until stringCount) {
                val x = sidePadding + s * stringSpacing
                val strokeW = (4.2f - s * 0.45f).coerceAtLeast(1.8f)
                drawLine(
                    color = StageTextSecondary.copy(alpha = 0.75f),
                    start = Offset(x, topPadding),
                    end = Offset(x, topPadding + gridHeight),
                    strokeWidth = strokeW
                )
            }

            // Open / muted indicators & fret dots
            voicing.frets.forEachIndexed { stringIdx, fret ->
                val x = sidePadding + stringIdx * stringSpacing
                when {
                    fret < 0 -> {
                        // Draw X
                        val cy = topPadding - 16f
                        val r = 6f
                        drawLine(
                            color = StageTextSecondary,
                            start = Offset(x - r, cy - r),
                            end = Offset(x + r, cy + r),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = StageTextSecondary,
                            start = Offset(x + r, cy - r),
                            end = Offset(x - r, cy + r),
                            strokeWidth = 3f,
                            cap = StrokeCap.Round
                        )
                    }

                    fret == 0 -> {
                        // Draw O
                        drawCircle(
                            color = Color(0xFF10B981),
                            radius = 7f,
                            center = Offset(x, topPadding - 16f),
                            style = Stroke(width = 3f)
                        )
                    }

                    else -> {
                        val relFret = fret - voicing.baseFret + 1
                        if (relFret in 1..fretCount) {
                            val cy = topPadding + (relFret - 0.5f) * fretSpacing
                            drawCircle(
                                color = StageAmber,
                                radius = 12f,
                                center = Offset(x, cy)
                            )
                        }
                    }
                }
            }
        }
    }
}
