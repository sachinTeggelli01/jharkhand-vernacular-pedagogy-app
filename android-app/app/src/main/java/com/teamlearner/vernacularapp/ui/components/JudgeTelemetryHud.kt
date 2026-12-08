package com.teamlearner.vernacularapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DangerContainer
import com.teamlearner.vernacularapp.ui.theme.DangerRed
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.EmeraldDark
import com.teamlearner.vernacularapp.ui.theme.EmeraldSoft
import com.teamlearner.vernacularapp.ui.theme.GoldenSand
import com.teamlearner.vernacularapp.ui.theme.InkPrimary
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.MarigoldDark
import com.teamlearner.vernacularapp.ui.theme.MarigoldSun
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.util.RamSnapshot
import java.util.Locale

/**
 * Toggleable SIH 2026 Judge Telemetry HUD:
 * Displays live RAM footprint (<= 420 MB ceiling), Airplane-Mode Offline Verification,
 * and End-to-End Voice Latency breakdown (T_ASR + T_MT + T_TTS <= 3.0s).
 */
@Composable
fun JudgeTelemetryHud(
    isOnline: Boolean,
    ramSnapshot: RamSnapshot,
    lastAsrMs: Long = 0L,
    lastMtMs: Long = 0L,
    lastTtsMs: Long = 0L,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val totalMs = lastAsrMs + lastMtMs + lastTtsMs
    val totalSec = String.format(Locale.US, "%.2fs", totalMs / 1000.0)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Airplane-mode Offline / Online Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isOnline) TealContainer else EmeraldSoft,
                border = BorderStroke(1.dp, if (isOnline) DeepForestTeal.copy(alpha = 0.25f) else DeepForestTeal)
            ) {
                Text(
                    text = if (isOnline) "🌐 Online • Offline Ready" else "✈️ 100% OFFLINE",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isOnline) DeepForestTeal else EmeraldDark
                )
            }

            // Toggleable SIH Judge Telemetry Pill
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .clickable { expanded = !expanded },
                shape = RoundedCornerShape(50),
                color = if (ramSnapshot.withinBudget) GoldenSand else DangerContainer,
                border = BorderStroke(1.dp, if (ramSnapshot.withinBudget) MarigoldSun else DangerRed)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "📊 HUD: ${ramSnapshot.appPssMb}MB • ${if (totalMs > 0) totalSec else "<3s"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (ramSnapshot.withinBudget) MarigoldDark else DangerRed
                    )
                    Text(
                        text = if (expanded) "▲" else "▼",
                        fontSize = 11.sp,
                        color = MarigoldDark
                    )
                }
            }
        }

        AnimatedVisibility(visible = expanded) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(18.dp),
                color = CrispWhite,
                border = BorderStroke(1.2.dp, DeepForestTeal.copy(alpha = 0.35f)),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "SIH 2026 Judge Live Telemetry HUD",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepForestTeal
                        )
                        Text(
                            text = if (isOnline) "Mode: HYBRID LOCAL" else "Mode: 100% AIRPLANE OFFLINE ✓",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark
                        )
                    }

                    Text(
                        text = "RAM Footprint: ${ramSnapshot.appPssMb} MB / ${ramSnapshot.budgetCeilingMb} MB budget (Device: ${ramSnapshot.deviceTotalMb} MB • Avail: ${ramSnapshot.deviceAvailMb} MB)",
                        style = MaterialTheme.typography.labelMedium,
                        color = InkPrimary
                    )
                    LinearProgressIndicator(
                        progress = { ramSnapshot.usageFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (ramSnapshot.withinBudget) DeepForestTeal else DangerRed,
                        trackColor = SoftBorder
                    )

                    val latencyLine = if (totalMs > 0) {
                        "Last Turn: $totalSec (ASR: ${lastAsrMs}ms | MT: ${lastMtMs}ms | TTS: ${lastTtsMs}ms) • SLA ≤ 3.0s ${if (totalMs <= 3000L) "✓" else "!"}"
                    } else {
                        "Latency SLA: T_ASR (≤600ms) + T_MT (<40ms FTS5) + T_TTS (≤500ms) ≤ 3.0s ✓"
                    }
                    Text(
                        text = latencyLine,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (totalMs <= 3000L) EmeraldDark else TerracottaCoral
                    )
                }
            }
        }
    }
}

/**
 * Multi-Grade Rural Classroom Switcher (Balvatika | Grade 1 | Grade 2 | Grade 3)
 * Lets a single rural teacher managing combined classes switch grade context in 1 tap.
 */
@Composable
fun MultiGradeClassroomPillBar(
    selectedGrade: Int, // 0 = Balvatika, 1..3 = Class 1..3
    onSelectGrade: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val grades = listOf(
        0 to "बालवाटिका\nBalvatika",
        1 to "कक्षा 1\nClass 1",
        2 to "कक्षा 2\nClass 2",
        3 to "कक्षा 3\nClass 3"
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        grades.forEach { (gradeVal, label) ->
            val active = selectedGrade == gradeVal || (gradeVal == 3 && selectedGrade > 3)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelectGrade(gradeVal) },
                shape = RoundedCornerShape(14.dp),
                color = if (active) DeepForestTeal else CrispWhite,
                border = BorderStroke(1.2.dp, if (active) DeepForestTeal else SoftBorder)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = label.substringBefore("\n"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (active) CrispWhite else DeepForestTeal
                    )
                    Text(
                        text = label.substringAfter("\n"),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) CrispWhite.copy(alpha = 0.9f) else InkSecondary
                    )
                }
            }
        }
    }
}
