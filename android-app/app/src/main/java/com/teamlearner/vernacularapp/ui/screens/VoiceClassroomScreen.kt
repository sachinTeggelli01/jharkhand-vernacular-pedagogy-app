package com.teamlearner.vernacularapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.teamlearner.vernacularapp.engine.DialogueTurn
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import com.teamlearner.vernacularapp.ui.components.DualScriptToggleChip
import com.teamlearner.vernacularapp.ui.components.JudgeTelemetryHud
import com.teamlearner.vernacularapp.ui.components.KidSpeedToggleChip
import com.teamlearner.vernacularapp.ui.components.MultiGradeClassroomPillBar
import com.teamlearner.vernacularapp.ui.components.SpeakIconButton
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DangerRed
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.EmeraldDark
import com.teamlearner.vernacularapp.ui.theme.EmeraldSoft
import com.teamlearner.vernacularapp.ui.theme.GoldenSand
import com.teamlearner.vernacularapp.ui.theme.InkPrimary
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.MarigoldDark
import com.teamlearner.vernacularapp.ui.theme.MarigoldSun
import com.teamlearner.vernacularapp.ui.theme.MidnightIndigo
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.StudentOchreTint
import com.teamlearner.vernacularapp.ui.theme.TeacherIndigoTint
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.ui.theme.TribalFontHelper
import com.teamlearner.vernacularapp.viewmodel.VoiceClassroomViewModel
import java.util.Locale
import kotlin.math.sin

/**
 * FLAGSHIP SIH 2026 CLASSROOM OS SCREEN — Bidirectional Teacher <-> Student Voice Classroom
 * ("Jharkhand Tribal Hearth" Theme):
 *  - Teacher Mic (72dp Sohrai Terracotta #D84315): Hindi -> Santali / Ho / Mundari
 *  - Student Reply Mic (Sal Green #1B5E20) + 8 Tribal Student Reply Chips: Tribal -> Hindi
 *  - Teacher Hindi bubbles (#E8EAF6 Indigo) vs Student Tribal bubbles (#FBE9E7 Warm Ochre)
 *  - 24-Tile Zero-Latency (<10ms) Offline Classroom Soundboard
 *  - Collapsible Live Judge Telemetry HUD + Multi-Grade Switcher
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceClassroomScreen(
    viewModel: VoiceClassroomViewModel,
    onBack: (() -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var activeSubTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Dialogue, 1 = 24-Tile Soundboard
    var pendingMicRole by remember { mutableStateOf("teacher") }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            if (pendingMicRole == "teacher") viewModel.toggleTeacherMic() else viewModel.toggleStudentReplyMic()
        }
    }

    LaunchedEffect(state.turns.size) {
        if (state.turns.isNotEmpty()) {
            listState.animateScrollToItem(state.turns.lastIndex)
        }
    }

    val studentFont = TribalFontHelper.rememberFontForLanguage(state.studentLang, state.scriptMode)

    Scaffold(
        containerColor = SoftWarmCream,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CrispWhite),
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "कक्षा संवाद • Voice Classroom",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepForestTeal
                        )
                        Text(
                            text = "Hindi ↔ ${state.studentLang.fullDisplayLabel(state.scriptMode)} • Sub-3s Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                },
                actions = {
                    if (state.studentLang.supportsDualScript) {
                        DualScriptToggleChip(
                            scriptMode = state.scriptMode,
                            language = state.studentLang,
                            onToggle = { viewModel.toggleScriptMode() }
                        )
                    }
                    IconButton(onClick = { viewModel.clearDialogue() }) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear", tint = InkSecondary)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Judge Telemetry HUD + Language Switcher + Multi-Grade + Sub-Tab Strip
            Surface(color = CrispWhite, shadowElevation = 1.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    JudgeTelemetryHud(
                        isOnline = state.isOnline,
                        ramSnapshot = state.ramSnapshot,
                        lastAsrMs = state.lastTurn?.asrMs ?: 0L,
                        lastMtMs = state.lastTurn?.mtMs ?: 0L,
                        lastTtsMs = state.lastTurn?.ttsMs ?: 0L
                    )

                    // Santhali | Ho | Mundari 1-Tap Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SupportedLanguage.jharkhandTribalLanguages.forEach { lang ->
                            val active = lang == state.studentLang
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { viewModel.selectTribalLanguage(lang) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) DeepForestTeal else GoldenSand,
                                border = BorderStroke(1.2.dp, if (active) DeepForestTeal else MarigoldSun)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = lang.englishName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (active) CrispWhite else InkPrimary
                                    )
                                    Text(
                                        text = lang.preferredDisplayName(state.scriptMode),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) CrispWhite.copy(alpha = 0.9f) else MarigoldDark
                                    )
                                }
                            }
                        }
                    }

                    // Multi-Grade Switcher (Balvatika | Class 1 | Class 2 | Class 3)
                    MultiGradeClassroomPillBar(
                        selectedGrade = state.activeGrade,
                        onSelectGrade = { viewModel.selectGrade(it) }
                    )

                    // Sub-Tab Switch: Live Dialogue vs 24-Tile Zero-Latency Soundboard
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SubTabChip(
                            label = "🎙️ संवाद / Dialogue",
                            selected = activeSubTab == 0,
                            onClick = { activeSubTab = 0 },
                            modifier = Modifier.weight(1f)
                        )
                        SubTabChip(
                            label = "🔊 साउंडबोर्ड / 24 Tiles",
                            selected = activeSubTab == 1,
                            onClick = { activeSubTab = 1 },
                            modifier = Modifier.weight(1f)
                        )
                        KidSpeedToggleChip(isSlowMode = state.isSlowTts, onToggle = { viewModel.toggleTtsSpeed() })
                    }
                }
            }

            if (activeSubTab == 1) {
                // 24-Tile Zero-Latency (<10ms) Offline Classroom Soundboard
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "⚡ 1-Tap Classroom Soundboard (<10ms Offline Audio • ${state.studentLang.englishName})",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = DeepForestTeal
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(state.soundboardPhrases, key = { it.phraseId }) { phrase ->
                            val tribalText = viewModel.phraseDisplayForTile(phrase)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        viewModel.playSoundboardTile(phrase)
                                    },
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                                border = BorderStroke(1.2.dp, SoftBorder),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = phrase.emoji, fontSize = 22.sp)
                                        Surface(shape = RoundedCornerShape(50), color = EmeraldSoft) {
                                            Text(
                                                text = "🔊 <10ms",
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = EmeraldDark
                                            )
                                        }
                                    }
                                    Text(
                                        text = phrase.hi,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MidnightIndigo,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tribalText,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = studentFont),
                                        fontWeight = FontWeight.Bold,
                                        color = TerracottaCoral,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = phrase.en,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = InkSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Split-Screen Teacher (#E8EAF6) <-> Student (#FBE9E7) Dialogue Bubbles
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.turns, key = { it.id }) { turn ->
                        DialogueTurnCard(
                            turn = turn,
                            scriptMode = state.scriptMode,
                            studentFont = studentFont,
                            onReplay = { viewModel.replayTurn(turn) }
                        )
                    }

                    if (state.partialTranscript.isNotBlank()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = TeacherIndigoTint,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "🎙️ सुन रहे हैं / Hearing: ${state.partialTranscript}...",
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MidnightIndigo
                                )
                            }
                        }
                    }
                }

                // Bidirectional Student Tribal Quick-Reply Strip (Tribal -> Teacher Hindi)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudentOchreTint.copy(alpha = 0.7f))
                        .padding(vertical = 6.dp)
                ) {
                    Text(
                        text = "🧒 छात्र उत्तर / Student Quick Replies (${state.studentLang.englishName} → हिंदी):",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = TerracottaCoral
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.studentReplyChips, key = { it.id }) { chip ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { viewModel.sendStudentReplyChip(chip) },
                                shape = RoundedCornerShape(50),
                                color = CrispWhite,
                                border = BorderStroke(1.dp, TerracottaCoral.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(chip.emoji, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = chip.displayFor(state.studentLang, state.scriptMode),
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = studentFont),
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Bidirectional Mic Dock (72dp Teacher Mic + Student Reply Mic + Type Box)
                Surface(color = CrispWhite, shadowElevation = 8.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.statusHint?.let { hint ->
                            Text(text = hint, style = MaterialTheme.typography.labelMedium, color = TerracottaCoral)
                        }

                        if (state.isListening) {
                            LiveAudioWaveform(rms = state.rmsLevel)
                        }

                        OutlinedTextField(
                            value = state.typedInput,
                            onValueChange = { viewModel.onTypedInputChanged(it) },
                            placeholder = { Text("हिंदी या ${state.studentLang.englishName} लिखें / Type phrase...") },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            trailingIcon = {
                                if (state.typedInput.isNotBlank()) {
                                    IconButton(onClick = { viewModel.sendTypedDialogue() }) {
                                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = DeepForestTeal)
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Dual 56dp+ Bidirectional Classroom Mics (Teacher Hindi -> Tribal | Student Tribal -> Hindi)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val teacherScale by animateFloatAsState(
                                targetValue = if (state.isListening && state.isTeacherToStudent) 1.04f else 1f,
                                animationSpec = tween(200),
                                label = "teacher_mic"
                            )
                            // Primary 72dp-feel Sohrai Terracotta Teacher Mic
                            Surface(
                                modifier = Modifier
                                    .weight(1.25f)
                                    .height(64.dp)
                                    .scale(teacherScale)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        pendingMicRole = "teacher"
                                        if (hasMicPermission) viewModel.toggleTeacherMic()
                                        else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                shape = RoundedCornerShape(20.dp),
                                color = if (state.isListening && state.isTeacherToStudent) DangerRed else TerracottaCoral,
                                shadowElevation = 4.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (state.isListening && state.isTeacherToStudent) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                        contentDescription = "Teacher Speak Hindi",
                                        tint = CrispWhite,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = if (state.isListening && state.isTeacherToStudent) "रोकें / Stop" else "बोलें / Speak Hindi",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CrispWhite
                                        )
                                        Text(
                                            text = "👩‍🏫 → ${state.studentLang.englishName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrispWhite.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }

                            // Secondary Student Reply Mic (Sal Leaf Green #1B5E20)
                            val studentScale by animateFloatAsState(
                                targetValue = if (state.isListening && !state.isTeacherToStudent) 1.04f else 1f,
                                animationSpec = tween(200),
                                label = "student_mic"
                            )
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .scale(studentScale)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        pendingMicRole = "student"
                                        if (hasMicPermission) viewModel.toggleStudentReplyMic()
                                        else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                shape = RoundedCornerShape(20.dp),
                                color = if (state.isListening && !state.isTeacherToStudent) DangerRed else DeepForestTeal,
                                shadowElevation = 3.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (state.isListening && !state.isTeacherToStudent) Icons.Rounded.Stop else Icons.Rounded.Mic,
                                        contentDescription = "Student Reply",
                                        tint = CrispWhite,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(
                                            text = "छात्र / Reply",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CrispWhite
                                        )
                                        Text(
                                            text = "🧒 → हिंदी",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CrispWhite.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SubTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) DeepForestTeal else SoftWarmCream,
        border = BorderStroke(1.dp, if (selected) DeepForestTeal else SoftBorder)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) CrispWhite else InkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LiveAudioWaveform(rms: Float) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 18) {
            val wave = ((sin(i * 0.65) + 1.0) / 2.0).toFloat()
            val heightDp = (8f + (rms.coerceIn(0.15f, 1f) * 22f * (0.45f + 0.55f * wave))).dp
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(heightDp)
                    .clip(RoundedCornerShape(50))
                    .background(if (i % 2 == 0) TerracottaCoral else DeepForestTeal)
            )
        }
    }
}

@Composable
private fun DialogueTurnCard(
    turn: DialogueTurn,
    scriptMode: TribalScriptMode,
    studentFont: androidx.compose.ui.text.font.FontFamily,
    onReplay: () -> Unit
) {
    val totalSec = String.format(Locale.US, "%.2fs", turn.totalMs / 1000.0)
    val sourceIsHindi = turn.sourceLang == SupportedLanguage.HINDI
    val targetIsHindi = turn.targetLang == SupportedLanguage.HINDI

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // Source Bubble (Teacher Hindi = #E8EAF6 Indigo | Student Tribal = #FBE9E7 Saffron-Terracotta)
        Card(
            modifier = Modifier.fillMaxWidth(0.92f),
            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (sourceIsHindi) TeacherIndigoTint else StudentOchreTint
            ),
            border = BorderStroke(
                1.2.dp,
                if (sourceIsHindi) MidnightIndigo.copy(alpha = 0.3f) else TerracottaCoral.copy(alpha = 0.4f)
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (turn.isTeacherToStudent) "👩‍🏫 शिक्षक / Teacher (${turn.sourceLang.nativeDevanagariName})"
                    else "🧒 छात्र / Student (${turn.sourceLang.fullDisplayLabel(scriptMode)})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (sourceIsHindi) MidnightIndigo else TerracottaCoral
                )
                Text(
                    text = turn.sourceText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = if (!sourceIsHindi) studentFont else MaterialTheme.typography.titleMedium.fontFamily
                    ),
                    color = InkPrimary
                )
            }
        }

        // Translated Target Bubble (Student Tribal = #FBE9E7 Saffron-Terracotta | Teacher Hindi = #E8EAF6 Indigo)
        Card(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .align(Alignment.End),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomEnd = 20.dp, bottomStart = 20.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (targetIsHindi) TeacherIndigoTint else StudentOchreTint
            ),
            border = BorderStroke(
                1.5.dp,
                if (targetIsHindi) MidnightIndigo else TerracottaCoral
            )
        ) {
            Column(modifier = Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (turn.isTeacherToStudent) "🧒 सुनें / Tribal (${turn.targetLang.fullDisplayLabel(scriptMode)})"
                        else "👩‍🏫 हिंदी अर्थ / Teacher Meaning",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (targetIsHindi) MidnightIndigo else TerracottaCoral
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (turn.withinThreeSeconds) EmeraldSoft else CrispWhite
                    ) {
                        Text(
                            text = "⚡ $totalSec • Offline ${if (turn.withinThreeSeconds) "✓" else ""}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldDark
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = turn.targetText,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = if (!targetIsHindi) studentFont else MaterialTheme.typography.headlineSmall.fontFamily
                            ),
                            color = InkPrimary
                        )
                        if (turn.targetLang.supportsDualScript &&
                            scriptMode == TribalScriptMode.NATIVE_SCRIPT &&
                            turn.targetDevaTts.isNotBlank() &&
                            turn.targetDevaTts != turn.targetText
                        ) {
                            Text(
                                text = "देवनागरी उच्चारण: ${turn.targetDevaTts}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = TerracottaCoral
                            )
                        }
                        if (turn.phoneticGuide.isNotBlank()) {
                            Text(
                                text = "Say / अर्थ: ${turn.phoneticGuide}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }
                    }
                    SpeakIconButton(onClick = onReplay)
                }

                Text(
                    text = "${turn.engineUsed} • ASR ${turn.asrMs}ms | MT ${turn.mtMs}ms | TTS ${turn.ttsMs}ms",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkSecondary
                )
            }
        }
    }
}
