package com.teamlearner.vernacularapp.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.teamlearner.vernacularapp.model.DifficultyLevel
import com.teamlearner.vernacularapp.ui.components.BouncyKidButton
import com.teamlearner.vernacularapp.ui.components.DualScriptToggleChip
import com.teamlearner.vernacularapp.ui.components.LanguagePairPill
import com.teamlearner.vernacularapp.ui.components.LanguagePickerSheet
import com.teamlearner.vernacularapp.ui.components.OfflineShieldBadge
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DangerContainer
import com.teamlearner.vernacularapp.ui.theme.DangerRed
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.GoldenSand
import com.teamlearner.vernacularapp.ui.theme.InkPrimary
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.MarigoldSun
import com.teamlearner.vernacularapp.ui.theme.PastelLavender
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.ui.theme.parseHexTint
import com.teamlearner.vernacularapp.viewmodel.WorksheetViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WorksheetCreatorScreen(
    viewModel: WorksheetViewModel,
    onOpenCameraScanner: () -> Unit,
    onWorksheetReady: (Long) -> Unit
) {
    val state by viewModel.creatorState.collectAsState()
    var pickingFor by remember { mutableStateOf<String?>(null) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) viewModel.onInputTextChanged(spoken)
        }
    }

    fun startVoiceTopic() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, state.sourceLang.bcp47Tag)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a topic or textbook line...")
        }
        runCatching { voiceLauncher.launch(intent) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWarmCream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Worksheet Studio 📝",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepForestTeal
                )
                OfflineShieldBadge(label = "Any Language → Santali, Ho, Mundari & 9 Others")
            }
        }

        // Language Pair Pill + Dual Script Switch
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LanguagePairPill(
                    sourceLang = state.sourceLang,
                    targetLang = state.targetLang,
                    scriptMode = state.scriptMode,
                    onSourceClick = { pickingFor = "source" },
                    onTargetClick = { pickingFor = "target" },
                    onSwapClick = { viewModel.swapCreatorLanguages() }
                )
                if (state.sourceLang.supportsDualScript || state.targetLang.supportsDualScript) {
                    val tribalLang = if (state.targetLang.supportsDualScript) state.targetLang else state.sourceLang
                    DualScriptToggleChip(
                        scriptMode = state.scriptMode,
                        language = tribalLang,
                        onToggle = { viewModel.toggleScriptMode() }
                    )
                }
            }
        }

        // 1-Tap Visual Picture Topic Chips (Zero Typing Needed for Class 1!)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "1-Tap Picture Topics (No Typing Needed!)",
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForestTeal
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.topicChips.forEach { chip ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(enabled = !state.isGenerating) {
                                    viewModel.generateFromPack(chip.id, onWorksheetReady)
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = parseHexTint(chip.tintHex, PastelLavender),
                            border = BorderStroke(1.dp, SoftBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = chip.emoji, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(text = chip.titleEn, style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                                    Text(text = chip.titleHi, style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Type / Paste / Speak / Scan Input Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PastelLavender),
                border = BorderStroke(1.dp, DeepForestTeal.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Or Type, Speak, or Scan Any Textbook Paragraph",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestTeal
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = state.inputText,
                        onValueChange = { viewModel.onInputTextChanged(it) },
                        placeholder = {
                            Text("e.g., \"पौधे, पानी और सूरज\" or paste a Hindi/English EVS passage...")
                        },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CrispWhite, RoundedCornerShape(18.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { startVoiceTopic() },
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Mic, contentDescription = null, tint = TerracottaCoral)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Speak")
                        }
                        OutlinedButton(
                            onClick = onOpenCameraScanner,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = DeepForestTeal)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Scan Page")
                        }
                    }
                    state.errorMessage?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(shape = RoundedCornerShape(14.dp), color = DangerContainer) {
                            Text(text = err, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodyMedium, color = DangerRed)
                        }
                    }
                }
            }
        }

        // Grade & Difficulty Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CrispWhite),
                border = BorderStroke(1.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = "NIPUN Bharat 3 Developmental Goals (HW / EC / IL) & Lakshya", style = MaterialTheme.typography.titleSmall, color = DeepForestTeal)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val flnTags = listOf(
                            Triple("HW • Goal 1", "Health & Wellbeing (स्वास्थ्य)", "हाथ धोना, साफ पानी, भोजन, आँख, कान, नाक और स्वस्थ शरीर"),
                            Triple("EC • Goal 2", "Effective Comm. (60 WPM)", "नमस्ते, माता, पिता, घर, स्कूल, किताब और कहानी पढ़ना"),
                            Triple("IL • Goal 3", "Involved Learners (1–9,999)", "एक, दो, तीन, पाँच, दस, बीस, सौ और हज़ार गिनती"),
                            Triple("EVS • FLN", "Jharkhand Forest & Water", "जंगल, साल पेड़, फूल, नदी, बारिश, सूरज, चाँद और पक्षी")
                        )
                        flnTags.forEach { (code, label, seedPrompt) ->
                            val isSelected = state.inputText.contains(seedPrompt.take(8))
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.onInputTextChanged(seedPrompt) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) DeepForestTeal else GoldenSand,
                                border = BorderStroke(1.dp, if (isSelected) DeepForestTeal else MarigoldSun)
                            ) {
                                Text(
                                    text = "$code • $label",
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) CrispWhite else InkPrimary
                                )
                            }
                        }
                    }

                    Text(text = "Multi-Grade Classroom (Balvatika – Class 5)", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        (0..5).forEach { g ->
                            val active = g == state.grade
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.setGrade(if (g == 0) 1 else g) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) DeepForestTeal else TealContainer
                            ) {
                                Text(
                                    text = if (g == 0) "Balvatika" else "Class $g",
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) CrispWhite else DeepForestTeal
                                )
                            }
                        }
                    }
                    Text(text = "Difficulty", style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DifficultyLevel.entries.forEach { level ->
                            val selected = level == state.difficulty
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { viewModel.setDifficulty(level) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) GoldenSand else SoftWarmCream,
                                border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) MarigoldSun else SoftBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = level.emoji, fontSize = 18.sp)
                                    Text(text = level.label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = InkPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Big Glowing Terracotta Coral CTA
        item {
            BouncyKidButton(
                label = if (state.isGenerating) "Creating Offline Sheet..." else "Make Offline Worksheet",
                emoji = "✨",
                subtitle = "${state.sourceLang.preferredDisplayName(state.scriptMode)} → ${state.targetLang.preferredDisplayName(state.scriptMode)}",
                containerColor = TerracottaCoral,
                enabled = !state.isGenerating,
                onClick = { viewModel.generateWorksheetFromInput(onWorksheetReady) },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (pickingFor != null) {
        val isSrc = pickingFor == "source"
        LanguagePickerSheet(
            title = if (isSrc) "Choose Input Language" else "Choose Worksheet Target Language",
            selectedLanguage = if (isSrc) state.sourceLang else state.targetLang,
            scriptMode = state.scriptMode,
            downloadedCodes = state.downloadedLangCodes,
            onSelect = { chosen -> if (isSrc) viewModel.setCreatorSourceLang(chosen) else viewModel.setCreatorTargetLang(chosen) },
            onDismiss = { pickingFor = null }
        )
    }
}
