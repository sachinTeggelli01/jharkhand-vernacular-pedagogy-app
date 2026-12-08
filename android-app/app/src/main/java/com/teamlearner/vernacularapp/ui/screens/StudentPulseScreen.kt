package com.teamlearner.vernacularapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teamlearner.vernacularapp.data.local.StudentProgressEntity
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
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.StudentOchreTint
import com.teamlearner.vernacularapp.ui.theme.TeacherIndigoTint
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.viewmodel.ClassroomBoardViewModel
import kotlinx.coroutines.delay

/**
 * Oral Reading Fluency (ORF 60 WPM) & NIPUN Bharat 3-Goal Student Pulse Tracker (Offline SQLite):
 * Lets rural Jharkhand teachers log 1-tap mastery checks across HW / EC / IL goals
 * and run a live 60-second Oral Reading Fluency (WPM) test completely offline,
 * preparing aggregated JSON sync bundles for PALASH / DIKSHA coordinators.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentPulseScreen(
    viewModel: ClassroomBoardViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var orfTargetStudent by remember { mutableStateOf<StudentProgressEntity?>(null) }

    val visibleStudents = if (state.selectedGradeFilter < 0) {
        state.students
    } else {
        state.students.filter { it.grade == state.selectedGradeFilter }
    }

    val nipunAchievedCount = state.students.count {
        it.hwStatus == "NIPUN_READY" && it.ecStatus == "NIPUN_READY" && it.ilStatus == "NIPUN_READY"
    }

    Scaffold(
        containerColor = SoftWarmCream,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CrispWhite),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "निपुण प्रगति • ORF & Student Pulse",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepForestTeal
                        )
                        Text(
                            text = "Offline SQLite • Goals HW / EC / IL & 60 WPM Target",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.prepareDikshaSyncBundle() }) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = "Pack PALASH/DIKSHA Sync", tint = DeepForestTeal)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = TerracottaCoral,
                contentColor = CrispWhite
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Student")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            state.syncToast?.let { toast ->
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = EmeraldSoft,
                        border = BorderStroke(1.2.dp, DeepForestTeal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "✅ $toast",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDark
                        )
                    }
                }
            }

            // Classroom NIPUN Summary Banner
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepForestTeal)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PALASH / DIKSHA Offline Pulse",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = CrispWhite
                            )
                            Text(
                                text = "${state.students.size} students • $nipunAchievedCount NIPUN Achieved • Grade 3 Target: 60 WPM",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispWhite.copy(alpha = 0.9f)
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { viewModel.prepareDikshaSyncBundle() },
                            shape = RoundedCornerShape(14.dp),
                            color = MarigoldSun
                        ) {
                            Text(
                                text = "Sync Pack",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }

            // Multi-Grade Filter Pills
            item {
                val gradeFilters = listOf(
                    -1 to "All",
                    0 to "Balvatika",
                    1 to "Class 1",
                    2 to "Class 2",
                    3 to "Class 3"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    gradeFilters.forEach { (g, label) ->
                        val active = state.selectedGradeFilter == g
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.selectGradeFilter(g) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) TerracottaCoral else CrispWhite,
                            border = BorderStroke(1.dp, if (active) TerracottaCoral else SoftBorder)
                        ) {
                            Text(
                                text = label,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (active) CrispWhite else InkPrimary
                            )
                        }
                    }
                }
            }

            // Legend for 3 NIPUN Goals
            item {
                Text(
                    text = "Tap any goal pill to cycle: 🔴 Needs Help → 🟡 Developing → 🟢 NIPUN Achieved",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
            }

            items(visibleStudents, key = { it.studentId }) { student ->
                StudentPulseCard(
                    student = student,
                    onCycleGoal = { goal -> viewModel.cycleGoalStatus(student, goal) },
                    onStartOrfTest = { orfTargetStudent = student },
                    onDelete = { viewModel.deleteStudent(student.studentId) }
                )
            }

            item { Spacer(modifier = Modifier.height(64.dp)) }
        }
    }

    if (showAddDialog) {
        AddStudentDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, grade, lang ->
                viewModel.addStudent(name, grade, lang)
                showAddDialog = false
            }
        )
    }

    orfTargetStudent?.let { student ->
        OrfStopwatchDialog(
            student = student,
            onDismiss = { orfTargetStudent = null },
            onSaveWpm = { wpm ->
                viewModel.saveStudentOrfWpm(student.studentId, wpm)
                orfTargetStudent = null
            }
        )
    }
}

@Composable
private fun StudentPulseCard(
    student: StudentProgressEntity,
    onCycleGoal: (String) -> Unit,
    onStartOrfTest: () -> Unit,
    onDelete: () -> Unit
) {
    val gradeLabel = if (student.grade == 0) "Balvatika" else "Class ${student.grade}"
    val langLabel = when (student.motherTongue) {
        "sat" -> "Santali"
        "hoc" -> "Ho"
        "unr" -> "Mundari"
        else -> "Hindi"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.2.dp, SoftBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = student.avatarEmoji, fontSize = 28.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = student.studentName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = InkPrimary
                        )
                        Text(
                            text = "$gradeLabel • $langLabel • ${if (student.syncedToDiksha) "Synced ✓" else "Stored Offline"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onStartOrfTest),
                        shape = RoundedCornerShape(50),
                        color = if (student.lastOrfWpm >= 60) EmeraldSoft else TeacherIndigoTint
                    ) {
                        Text(
                            text = "⏱️ ${student.lastOrfWpm} WPM",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (student.lastOrfWpm >= 60) EmeraldDark else DeepForestTeal
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Remove", tint = InkSecondary)
                    }
                }
            }

            // 3 NIPUN Developmental Goal Mastery Pills: HW | EC | IL
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GoalStatusPill("HW • Health", student.hwStatus, { onCycleGoal("HW") }, Modifier.weight(1f))
                GoalStatusPill("EC • Comm.", student.ecStatus, { onCycleGoal("EC") }, Modifier.weight(1f))
                GoalStatusPill("IL • Learn", student.ilStatus, { onCycleGoal("IL") }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun GoalStatusPill(
    title: String,
    status: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (bg: Color, fg: Color, tag: String) = when (status) {
        "NIPUN_READY" -> Triple(EmeraldSoft, EmeraldDark, "🟢 NIPUN")
        "DEVELOPING" -> Triple(GoldenSand, MarigoldDark, "🟡 Grow")
        else -> Triple(DangerContainer, DangerRed, "🔴 Help")
    }
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = InkPrimary, fontWeight = FontWeight.Bold)
            Text(text = tag, style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun OrfStopwatchDialog(
    student: StudentProgressEntity,
    onDismiss: () -> Unit,
    onSaveWpm: (Int) -> Unit
) {
    var running by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var wordsRead by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        while (running && elapsedSec < 60) {
            delay(1000L)
            elapsedSec += 1
        }
        if (elapsedSec >= 60) running = false
    }

    val computedWpm = if (elapsedSec > 0) ((wordsRead * 60) / elapsedSec) else wordsRead

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "⏱️ ORF Check: ${student.studentName}",
                fontWeight = FontWeight.ExtraBold,
                color = DeepForestTeal
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "NIPUN Bharat Grade 3 Lakshya: 60 words/min with comprehension.",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
                Surface(shape = RoundedCornerShape(16.dp), color = StudentOchreTint, modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${60 - elapsedSec}s remaining • $wordsRead words",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = TerracottaCoral
                        )
                        Text(
                            text = "Live Fluency: $computedWpm WPM ${if (computedWpm >= 60) "🏆" else ""}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = if (computedWpm >= 60) EmeraldDark else DeepForestTeal
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { running = !running },
                        colors = ButtonDefaults.buttonColors(containerColor = if (running) DangerRed else DeepForestTeal),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(if (running) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (running) "Pause" else "Start 60s")
                    }
                    Button(
                        onClick = { wordsRead += 5 },
                        colors = ButtonDefaults.buttonColors(containerColor = TerracottaCoral),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+5 Words")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { wordsRead += 1 }, modifier = Modifier.weight(1f)) { Text("+1 Word") }
                    OutlinedButton(onClick = { elapsedSec = 0; wordsRead = 0; running = false }, modifier = Modifier.weight(1f)) { Text("Reset") }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveWpm(computedWpm) },
                colors = ButtonDefaults.buttonColors(containerColor = DeepForestTeal)
            ) {
                Text("Save $computedWpm WPM")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddStudentDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var grade by remember { mutableIntStateOf(1) }
    var lang by remember { mutableStateOf("sat") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Classroom Student", fontWeight = FontWeight.ExtraBold, color = DeepForestTeal) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Student Name (e.g., Somra Oraon)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Grade", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0 to "Bal.", 1 to "Cl 1", 2 to "Cl 2", 3 to "Cl 3").forEach { (g, l) ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { grade = g },
                            color = if (grade == g) DeepForestTeal else SoftWarmCream,
                            border = BorderStroke(1.dp, SoftBorder)
                        ) {
                            Text(
                                text = l,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (grade == g) CrispWhite else InkPrimary
                            )
                        }
                    }
                }
                Text("Mother Tongue", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("sat" to "Santali", "hoc" to "Ho", "unr" to "Mundari").forEach { (c, l) ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { lang = c },
                            color = if (lang == c) TerracottaCoral else SoftWarmCream,
                            border = BorderStroke(1.dp, SoftBorder)
                        ) {
                            Text(
                                text = l,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (lang == c) CrispWhite else InkPrimary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onConfirm(name, grade, lang) },
                colors = ButtonDefaults.buttonColors(containerColor = DeepForestTeal)
            ) { Text("Add Offline") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
