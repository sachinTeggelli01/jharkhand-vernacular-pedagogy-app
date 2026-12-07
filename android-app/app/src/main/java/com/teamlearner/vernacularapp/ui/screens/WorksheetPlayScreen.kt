package com.teamlearner.vernacularapp.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.WorksheetDisplayMode
import com.teamlearner.vernacularapp.ui.components.BouncyKidButton
import com.teamlearner.vernacularapp.ui.components.ConfettiRewardDialog
import com.teamlearner.vernacularapp.ui.components.DualScriptToggleChip
import com.teamlearner.vernacularapp.ui.components.KidSpeedToggleChip
import com.teamlearner.vernacularapp.ui.components.SpeakIconButton
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DangerContainer
import com.teamlearner.vernacularapp.ui.theme.DangerRed
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.EmeraldDark
import com.teamlearner.vernacularapp.ui.theme.EmeraldSoft
import com.teamlearner.vernacularapp.ui.theme.GoldenSand
import com.teamlearner.vernacularapp.ui.theme.InkPrimary
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.MarigoldSun
import com.teamlearner.vernacularapp.ui.theme.PastelSky
import com.teamlearner.vernacularapp.ui.theme.SalLeafEmerald
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.ui.theme.TribalFontHelper
import com.teamlearner.vernacularapp.ui.theme.WarmPeach
import com.teamlearner.vernacularapp.viewmodel.WorksheetViewModel
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorksheetPlayScreen(
    sheetId: Long,
    viewModel: WorksheetViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.playState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var includeAnswerKey by remember { mutableStateOf(false) }

    LaunchedEffect(sheetId) {
        if (sheetId > 0L) viewModel.loadWorksheetById(sheetId)
    }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val worksheet = state.worksheet

    fun triggerPdfExport() {
        viewModel.exportPdf(
            includeAnswerKey = state.isTeacherMode && includeAnswerKey,
            onShareReady = { intent: Intent -> runCatching { context.startActivity(intent) } }
        )
    }

    if (state.showConfettiDialog && state.gradeResult != null) {
        ConfettiRewardDialog(
            result = state.gradeResult!!,
            onDismiss = { viewModel.dismissConfettiDialog() },
            onPlayAgain = { viewModel.resetAnswersForReplay() },
            onExportPdf = {
                viewModel.dismissConfettiDialog()
                triggerPdfExport()
            }
        )
    }

    Scaffold(
        containerColor = SoftWarmCream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CrispWhite),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(
                        text = worksheet?.let { "${it.metadata.emoji} ${it.metadata.titleTarget.ifBlank { it.metadata.titleSource }}" }
                            ?: "Loading...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForestTeal
                    )
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleFavorite() }) {
                        Icon(
                            imageVector = if (state.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Favorite",
                            tint = if (state.isFavorite) MarigoldSun else InkSecondary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (worksheet == null) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = DeepForestTeal)
            }
            return@Scaffold
        }

        val targetLang = SupportedLanguage.fromCode(worksheet.metadata.targetLang)
        val sourceLang = SupportedLanguage.fromCode(worksheet.metadata.sourceLang)
        val targetFont = TribalFontHelper.rememberFontForLanguage(targetLang, state.scriptMode)

        fun pickDisplay(src: String, tgt: String): Pair<String, String?> = when (state.displayMode) {
            WorksheetDisplayMode.BILINGUAL -> tgt.ifBlank { src } to src.takeIf { it.isNotBlank() && !it.equals(tgt, true) }
            WorksheetDisplayMode.TARGET_ONLY -> tgt.ifBlank { src } to null
            WorksheetDisplayMode.SOURCE_ONLY -> src.ifBlank { tgt } to null
        }

        val shuffledRightPairs = remember(worksheet.matchPairs) {
            worksheet.matchPairs.shuffled(Random(worksheet.metadata.titleSource.hashCode() + 13))
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            // Progress Bar + Mode & Script Controls + Export Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LinearProgressIndicator(
                        progress = { state.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(50)),
                        color = SalLeafEmerald,
                        trackColor = TealContainer
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WorksheetDisplayMode.entries.forEach { mode ->
                            val active = state.displayMode == mode
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { viewModel.setDisplayMode(mode) },
                                shape = RoundedCornerShape(50),
                                color = if (active) DeepForestTeal else CrispWhite,
                                border = BorderStroke(1.dp, if (active) DeepForestTeal else SoftBorder)
                            ) {
                                Text(
                                    text = mode.label,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) CrispWhite else InkPrimary
                                )
                            }
                        }
                        if (targetLang.supportsDualScript || sourceLang.supportsDualScript) {
                            val dual = if (targetLang.supportsDualScript) targetLang else sourceLang
                            DualScriptToggleChip(
                                scriptMode = state.scriptMode,
                                language = dual,
                                onToggle = { viewModel.togglePlayScriptMode() }
                            )
                        }
                        KidSpeedToggleChip(isSlowMode = state.isSlowTts, onToggle = { viewModel.toggleTtsSpeed() })
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.saveVocabToFlashcards() },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Style, contentDescription = null, tint = MarigoldSun)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("To Flashcards")
                        }
                        OutlinedButton(
                            enabled = !state.isExportingPdf,
                            onClick = { triggerPdfExport() },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = TerracottaCoral)
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(if (state.isExportingPdf) "Creating..." else "A4 PDF")
                        }
                    }

                    if (state.isTeacherMode) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(TealContainer)
                                .clickable { includeAnswerKey = !includeAnswerKey }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Checkbox(checked = includeAnswerKey, onCheckedChange = { includeAnswerKey = it })
                            Text("Teacher Mode: Include Answer Key page in PDF", style = MaterialTheme.typography.labelLarge, color = DeepForestTeal)
                        }
                    }
                }
            }

            // 1. Bilingual Story / Lesson Card
            item {
                val (mainLesson, subLesson) = pickDisplay(worksheet.lessonCard.summarySource, worksheet.lessonCard.summaryTarget)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldenSand),
                    border = BorderStroke(1.5.dp, MarigoldSun)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("1. Story & Lesson Card 📖", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal)
                            SpeakIconButton(
                                onClick = {
                                    viewModel.speak(
                                        displayText = mainLesson,
                                        langCode = worksheet.metadata.targetLang,
                                        devaTtsOverride = worksheet.lessonCard.summaryTargetTts
                                    )
                                }
                            )
                        }
                        Text(text = mainLesson, style = MaterialTheme.typography.bodyLarge.copy(fontFamily = targetFont), color = InkPrimary)
                        if (!subLesson.isNullOrBlank()) {
                            Text(text = subLesson, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                        }
                        if (worksheet.lessonCard.phoneticGuide.isNotBlank()) {
                            Text(text = "🔊 Say: ${worksheet.lessonCard.phoneticGuide}", style = MaterialTheme.typography.labelMedium, color = DeepForestTeal)
                        }
                        if (worksheet.lessonCard.funFactTarget.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(14.dp), color = CrispWhite) {
                                Text(text = worksheet.lessonCard.funFactTarget, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodyMedium, color = DeepForestTeal)
                            }
                        }
                    }
                }
            }

            // 2. Emoji Picture-Word Bridge
            if (worksheet.vocabulary.isNotEmpty()) {
                item { Text("2. Picture-Word Bridge 🌿", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal) }
                itemsIndexed(worksheet.vocabulary, key = { _, v -> v.id }) { _, v ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CrispWhite),
                        border = BorderStroke(1.dp, SoftBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = v.iconEmoji, fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${v.termSource}  →  ${v.termTarget}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = targetFont),
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                if (v.pronunciationHint.isNotBlank()) {
                                    Text(text = "Say: ${v.pronunciationHint}", style = MaterialTheme.typography.labelMedium, color = DeepForestTeal)
                                }
                                if (v.simpleMeaningTarget.isNotBlank()) {
                                    Text(text = v.simpleMeaningTarget, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                }
                            }
                            SpeakIconButton(
                                onClick = {
                                    viewModel.speak(
                                        displayText = v.termTarget,
                                        langCode = worksheet.metadata.targetLang,
                                        devaTtsOverride = v.termTargetTts,
                                        conceptId = v.conceptId.takeIf { it.isNotBlank() }
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // 3. Tap-to-Solve MCQs
            if (worksheet.mcqs.isNotEmpty()) {
                item { Text("3. Tap-to-Solve Quiz 🎯", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal) }
                itemsIndexed(worksheet.mcqs, key = { _, q -> q.id }) { idx, mcq ->
                    val (qMain, qSub) = pickDisplay(mcq.questionSource, mcq.questionTarget)
                    val chosen = state.mcqAnswers[mcq.id]
                    val graded = state.gradeResult != null
                    val opts = if (state.displayMode == WorksheetDisplayMode.SOURCE_ONLY) mcq.optionsSource else mcq.optionsTarget

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CrispWhite),
                        border = BorderStroke(1.dp, SoftBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Q${idx + 1}. $qMain", style = MaterialTheme.typography.titleMedium.copy(fontFamily = targetFont), color = InkPrimary)
                                    if (!qSub.isNullOrBlank()) Text(qSub, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                                }
                                SpeakIconButton(
                                    onClick = { viewModel.speak(qMain, worksheet.metadata.targetLang, mcq.questionTargetTts) }
                                )
                            }
                            opts.forEachIndexed { oIdx, opt ->
                                val selected = chosen == oIdx
                                val isCorrect = oIdx == mcq.correctIndex
                                val bg = when {
                                    graded && isCorrect -> EmeraldSoft
                                    graded && selected && !isCorrect -> DangerContainer
                                    selected -> TealContainer
                                    else -> SoftWarmCream
                                }
                                val border = when {
                                    graded && isCorrect -> SalLeafEmerald
                                    graded && selected && !isCorrect -> DangerRed
                                    selected -> DeepForestTeal
                                    else -> SoftBorder
                                }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable(enabled = !graded) { viewModel.selectMcqOption(mcq.id, oIdx) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = bg,
                                    border = BorderStroke(if (selected || (graded && isCorrect)) 2.dp else 1.dp, border)
                                ) {
                                    Text(
                                        text = "${('A' + oIdx)}.  $opt",
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = targetFont),
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        color = InkPrimary
                                    )
                                }
                            }
                            if (graded && mcq.explanationTarget.isNotBlank()) {
                                Text(text = mcq.explanationTarget, style = MaterialTheme.typography.bodyMedium, color = EmeraldDark)
                            }
                        }
                    }
                }
            }

            // 4. Tap-to-Fill Blanks
            if (worksheet.fillBlanks.isNotEmpty()) {
                item { Text("4. Tap-to-Fill Blanks ✏️", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal) }
                itemsIndexed(worksheet.fillBlanks, key = { _, fb -> fb.id }) { idx, fb ->
                    val (sMain, sSub) = pickDisplay(fb.sentenceSource, fb.sentenceTarget)
                    val chosen = state.fillAnswers[fb.id]
                    val graded = state.gradeResult != null
                    val right = chosen.equals(fb.answerTarget, ignoreCase = true)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CrispWhite),
                        border = BorderStroke(1.5.dp, if (!graded) SoftBorder else if (right) SalLeafEmerald else DangerRed)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            val rendered = if (chosen.isNullOrBlank()) sMain else sMain.replace("_____", "[ $chosen ]")
                            Text("${idx + 1}. $rendered", style = MaterialTheme.typography.titleMedium.copy(fontFamily = targetFont), color = InkPrimary)
                            if (!sSub.isNullOrBlank()) Text(sSub, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                fb.wordChips.forEach { chip ->
                                    val active = chip == chosen
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(enabled = !graded) { viewModel.selectFillChip(fb.id, chip) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (active) DeepForestTeal else GoldenSand
                                    ) {
                                        Text(
                                            text = chip,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = targetFont),
                                            color = if (active) CrispWhite else InkPrimary
                                        )
                                    }
                                }
                            }
                            if (graded && !right) {
                                Text("✅ Answer: ${fb.answerTarget}", style = MaterialTheme.typography.labelLarge, color = EmeraldDark)
                            }
                        }
                    }
                }
            }

            // 5. Tap-to-Connect Match Pairs
            if (worksheet.matchPairs.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CrispWhite),
                        border = BorderStroke(1.dp, SoftBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "5. Match the Pairs 🔗 (${state.matchedPairIds.size}/${worksheet.matchPairs.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepForestTeal
                            )
                            state.matchWrongMessage?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = TerracottaCoral) }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    worksheet.matchPairs.forEach { p ->
                                        val matched = p.id in state.matchedPairIds
                                        val sel = state.selectedMatchLeftId == p.id
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable(enabled = !matched) { viewModel.tapMatchLeft(p.id) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = when {
                                                matched -> EmeraldSoft
                                                sel -> DeepForestTeal
                                                else -> PastelSky
                                            }
                                        ) {
                                            Text(
                                                text = if (matched) "✅ ${p.leftSource}" else p.leftSource,
                                                modifier = Modifier.padding(12.dp),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (sel) CrispWhite else InkPrimary
                                            )
                                        }
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    shuffledRightPairs.forEach { p ->
                                        val matched = p.id in state.matchedPairIds
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable(enabled = !matched) { viewModel.tapMatchRight(p.id) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (matched) EmeraldSoft else WarmPeach
                                        ) {
                                            Text(
                                                text = if (matched) "✅ ${p.rightTarget}" else p.rightTarget,
                                                modifier = Modifier.padding(12.dp),
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = targetFont),
                                                color = InkPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. True or False Quick Check
            if (worksheet.trueFalse.isNotEmpty()) {
                item { Text("6. True or False ✓ ✕", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal) }
                itemsIndexed(worksheet.trueFalse, key = { _, tf -> tf.id }) { idx, tf ->
                    val (stMain, stSub) = pickDisplay(tf.statementSource, tf.statementTarget)
                    val chosen = state.trueFalseAnswers[tf.id]
                    val graded = state.gradeResult != null

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CrispWhite),
                        border = BorderStroke(1.dp, SoftBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("${idx + 1}. $stMain", style = MaterialTheme.typography.titleMedium.copy(fontFamily = targetFont), color = InkPrimary)
                            if (!stSub.isNullOrBlank()) Text(stSub, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf(true to "✓ True", false to "✕ False").forEach { (value, label) ->
                                    val selected = chosen == value
                                    val bg = when {
                                        graded && value == tf.isTrue -> EmeraldSoft
                                        graded && selected && value != tf.isTrue -> DangerContainer
                                        selected -> if (value) SalLeafEmerald else DangerRed
                                        else -> SoftWarmCream
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(enabled = !graded) { viewModel.selectTrueFalse(tf.id, value) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = bg,
                                        border = BorderStroke(1.dp, SoftBorder)
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected && !graded) CrispWhite else InkPrimary
                                            )
                                        }
                                    }
                                }
                            }
                            if (graded && tf.explanationTarget.isNotBlank()) {
                                Text(tf.explanationTarget, style = MaterialTheme.typography.bodyMedium, color = EmeraldDark)
                            }
                        }
                    }
                }
            }

            // 7. Word Builder / Jumbled Tiles
            if (worksheet.wordScrambles.isNotEmpty()) {
                item { Text("7. Word Builder Game 🧩", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal) }
                itemsIndexed(worksheet.wordScrambles, key = { _, s -> s.id }) { idx, scr ->
                    val picked = state.scramblePickedIndices[scr.id].orEmpty()
                    val built = picked.mapNotNull { scr.scrambledTokens.getOrNull(it) }.joinToString("")
                    val graded = state.gradeResult != null
                    val correct = built.replace(" ", "").equals(scr.answerTarget.replace(" ", ""), ignoreCase = true)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = CrispWhite),
                        border = BorderStroke(1.5.dp, if (!graded) SoftBorder else if (correct) SalLeafEmerald else DangerRed)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${idx + 1}. ${scr.clueEmoji} ${scr.clueSource}", style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                                if (picked.isNotEmpty() && !graded) {
                                    TextButton(onClick = { viewModel.clearScramble(scr.id) }) { Text("Reset") }
                                }
                            }
                            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = TealContainer) {
                                Text(
                                    text = built.ifBlank { "Tap tiles below in order..." },
                                    modifier = Modifier.padding(14.dp),
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = targetFont),
                                    color = if (built.isBlank()) InkSecondary else DeepForestTeal
                                )
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                scr.scrambledTokens.forEachIndexed { tileIdx, tile ->
                                    val used = tileIdx in picked
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable(enabled = !graded) { viewModel.tapScrambleTile(scr.id, tileIdx) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (used) SoftBorder else GoldenSand,
                                        border = BorderStroke(1.dp, if (used) SoftBorder else MarigoldSun)
                                    ) {
                                        Text(
                                            text = tile,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = targetFont),
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (used) InkSecondary else InkPrimary
                                        )
                                    }
                                }
                            }
                            if (graded && !correct) {
                                Text("✅ Answer: ${scr.answerTarget}", style = MaterialTheme.typography.labelLarge, color = EmeraldDark)
                            }
                        }
                    }
                }
            }

            // Bottom Action
            item {
                if (state.gradeResult == null) {
                    BouncyKidButton(
                        label = "Check My Answers!",
                        emoji = "🌟",
                        subtitle = "Win up to +20 Birsa Stars offline",
                        containerColor = SalLeafEmerald,
                        onClick = { viewModel.checkMyAnswers() },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedButton(
                        onClick = { viewModel.resetAnswersForReplay() },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Again")
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }
    }
}
