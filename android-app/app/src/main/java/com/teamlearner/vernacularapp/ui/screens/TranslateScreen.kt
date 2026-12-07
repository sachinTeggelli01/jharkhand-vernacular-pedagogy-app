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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.teamlearner.vernacularapp.data.local.TranslationEntity
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import com.teamlearner.vernacularapp.ui.components.BouncyKidButton
import com.teamlearner.vernacularapp.ui.components.DualScriptToggleChip
import com.teamlearner.vernacularapp.ui.components.EmptyStorybookCard
import com.teamlearner.vernacularapp.ui.components.KidSpeedToggleChip
import com.teamlearner.vernacularapp.ui.components.LanguagePairPill
import com.teamlearner.vernacularapp.ui.components.LanguagePickerSheet
import com.teamlearner.vernacularapp.ui.components.OfflineShieldBadge
import com.teamlearner.vernacularapp.ui.components.SpeakIconButton
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.EmeraldDark
import com.teamlearner.vernacularapp.ui.theme.EmeraldSoft
import com.teamlearner.vernacularapp.ui.theme.GoldenSand
import com.teamlearner.vernacularapp.ui.theme.InkPrimary
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.MarigoldDark
import com.teamlearner.vernacularapp.ui.theme.MarigoldSun
import com.teamlearner.vernacularapp.ui.theme.PastelSky
import com.teamlearner.vernacularapp.ui.theme.SalLeafEmerald
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.ui.theme.TribalFontHelper
import com.teamlearner.vernacularapp.viewmodel.TranslateViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TranslateScreen(
    viewModel: TranslateViewModel,
    onOpenCameraScanner: () -> Unit,
    onSendToWorksheetCreator: (String, SupportedLanguage) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var pickingFor by remember { mutableStateOf<String?>(null) }
    var showWordbookOnly by remember { mutableStateOf(false) }

    val targetFont = TribalFontHelper.rememberFontForLanguage(state.targetLang, state.scriptMode)

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                viewModel.onInputTextChanged(spoken)
                viewModel.translateNow(autoSpeak = true)
            }
        }
    }

    fun startOfflineMic() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, state.sourceLang.bcp47Tag)
            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak in ${state.sourceLang.fullDisplayLabel()}...")
        }
        runCatching { voiceLauncher.launch(intent) }
    }

    val history = if (showWordbookOnly) state.savedWordbook else state.recentHistory

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWarmCream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Talk & Translate 🎙️",
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepForestTeal
                    )
                    OfflineShieldBadge(label = "Santali, Ho, Mundari + 9 Languages")
                }
                KidSpeedToggleChip(isSlowMode = state.isSlowTts, onToggle = { viewModel.toggleTtsSpeed() })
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
                    onSwapClick = { viewModel.swapLanguages() }
                )
                if (state.showDualScriptToggle) {
                    val dualLang = if (state.targetLang.supportsDualScript) state.targetLang else state.sourceLang
                    DualScriptToggleChip(
                        scriptMode = state.scriptMode,
                        language = dualLang,
                        onToggle = { viewModel.toggleTribalScriptMode() }
                    )
                }
            }
        }

        // Stacked Pastel Input Card (Sky)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PastelSky),
                border = BorderStroke(1.dp, DeepForestTeal.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = state.inputText,
                        onValueChange = { viewModel.onInputTextChanged(it) },
                        placeholder = { Text("Type or speak: e.g., \"पानी बचाओ\", \"पेड़\", \"Hello\"...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(18.dp),
                        trailingIcon = {
                            if (state.inputText.isNotEmpty()) {
                                IconButton(onClick = { viewModel.clearInput() }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CrispWhite, RoundedCornerShape(18.dp))
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { startOfflineMic() },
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
                            Text("Scan")
                        }
                        if (state.inputText.isNotBlank()) {
                            SpeakIconButton(onClick = { viewModel.speakSource() })
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    BouncyKidButton(
                        label = if (state.isTranslating) "Translating..." else "Translate Offline",
                        emoji = "✨",
                        containerColor = DeepForestTeal,
                        enabled = state.inputText.isNotBlank() && !state.isTranslating,
                        onClick = { viewModel.translateNow(autoSpeak = false) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Stacked Pastel Output Card (Mint / Golden Sand for Tribal)
        if (state.translatedText.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (state.targetLang.isJharkhandTribal) GoldenSand else EmeraldSoft
                    ),
                    border = BorderStroke(1.5.dp, if (state.targetLang.isJharkhandTribal) MarigoldSun else SalLeafEmerald)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = state.targetLang.fullDisplayLabel(state.scriptMode),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepForestTeal
                            )
                            Surface(shape = RoundedCornerShape(50), color = CrispWhite) {
                                Text(
                                    text = when (state.engineUsed) {
                                        "village_wordbook" -> "🏡 Village Wordbook"
                                        "jharkhand_tribal" -> "🌳 Jharkhand Offline"
                                        "offline_pivot" -> "🔄 Offline Pivot"
                                        "offline_mlkit" -> "⚡ Offline ML Kit"
                                        else -> "📖 Offline Glossary"
                                    },
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepForestTeal
                                )
                            }
                        }

                        Text(
                            text = state.translatedText,
                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = targetFont),
                            color = InkPrimary
                        )

                        // Zero-Tofu Safety: When displaying Native Ol Chiki / Warang Citi, show easy Devanagari + Roman below!
                        if (state.targetLang.supportsDualScript &&
                            state.scriptMode == TribalScriptMode.NATIVE_SCRIPT &&
                            state.ttsDevanagariText.isNotBlank() &&
                            state.ttsDevanagariText != state.translatedText
                        ) {
                            Text(
                                text = "देवनागरी: ${state.ttsDevanagariText}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MarigoldDark
                            )
                        }
                        if (state.phoneticGuide.isNotBlank()) {
                            Text(
                                text = "Say: ${state.phoneticGuide}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkSecondary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BouncyKidButton(
                                label = "Listen",
                                emoji = "🔊",
                                containerColor = SalLeafEmerald,
                                onClick = { viewModel.speakTarget() },
                                modifier = Modifier.weight(1f)
                            )
                            BouncyKidButton(
                                label = "Make Worksheet",
                                emoji = "📝",
                                containerColor = TerracottaCoral,
                                onClick = { onSendToWorksheetCreator(state.inputText, state.sourceLang) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (state.isMlKitModelMissing) {
                            Surface(shape = RoundedCornerShape(16.dp), color = CrispWhite) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Download ~30 MB ML Kit pack once for full major-language sentences.",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = InkSecondary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (state.isDownloadingPacks) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                    } else {
                                        TextButton(onClick = { viewModel.downloadMissingPacksForCurrentPair() }) {
                                            Icon(Icons.Rounded.Download, contentDescription = null)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Get")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        state.statusBanner?.let { msg ->
            item {
                Surface(shape = RoundedCornerShape(16.dp), color = TealContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(text = msg, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = DeepForestTeal)
                }
            }
        }

        // Jharkhand Quick Classroom Phrases
        if (state.quickPhrases.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quick Classroom Phrases (1-Tap Speak)",
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForestTeal
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        state.quickPhrases.forEach { p ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { viewModel.applyQuickPhrase(p) },
                                shape = RoundedCornerShape(18.dp),
                                color = CrispWhite,
                                border = BorderStroke(1.dp, SoftBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = p.emoji, fontSize = 15.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = p.en, style = MaterialTheme.typography.labelLarge, color = InkPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent vs Wordbook Toggle
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TabPill("Recent (${state.recentHistory.size})", !showWordbookOnly) { showWordbookOnly = false }
                TabPill("⭐ Saved (${state.savedWordbook.size})", showWordbookOnly) { showWordbookOnly = true }
            }
        }

        if (history.isEmpty()) {
            item {
                EmptyStorybookCard(
                    emoji = "🦉",
                    title = if (showWordbookOnly) "No bookmarked words yet" else "Try saying 'Johar' or 'पानी'!",
                    subtitle = "All translations save locally in your phone database."
                )
            }
        } else {
            items(history, key = { it.transId }) { item ->
                HistoryRow(
                    entity = item,
                    onSpeak = { viewModel.speakHistoryItem(item) },
                    onToggleSave = { viewModel.toggleWordbook(item) },
                    onDelete = { viewModel.deleteHistoryItem(item.transId) }
                )
            }
        }
    }

    if (pickingFor != null) {
        val isSrc = pickingFor == "source"
        LanguagePickerSheet(
            title = if (isSrc) "Translate From" else "Translate To",
            selectedLanguage = if (isSrc) state.sourceLang else state.targetLang,
            scriptMode = state.scriptMode,
            downloadedCodes = state.downloadedLangCodes,
            onSelect = { chosen -> if (isSrc) viewModel.setSourceLang(chosen) else viewModel.setTargetLang(chosen) },
            onDismiss = { pickingFor = null }
        )
    }
}

@Composable
private fun TabPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) DeepForestTeal else CrispWhite,
        border = BorderStroke(1.dp, if (selected) DeepForestTeal else SoftBorder)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) CrispWhite else InkPrimary
        )
    }
}

@Composable
private fun HistoryRow(
    entity: TranslationEntity,
    onSpeak: () -> Unit,
    onToggleSave: () -> Unit,
    onDelete: () -> Unit
) {
    val src = SupportedLanguage.fromCode(entity.sourceLang)
    val tgt = SupportedLanguage.fromCode(entity.targetLang)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "${src.nativeDevanagariName} → ${tgt.nativeDevanagariName}", style = MaterialTheme.typography.labelMedium, color = EmeraldDark)
                Text(text = entity.sourceText, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                Text(text = entity.targetText, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                if (entity.phoneticGuide.isNotBlank()) {
                    Text(text = "Say: ${entity.phoneticGuide}", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                }
            }
            SpeakIconButton(onClick = onSpeak)
            IconButton(onClick = onToggleSave) {
                Icon(
                    imageVector = if (entity.isSavedWordbook) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "Save",
                    tint = if (entity.isSavedWordbook) MarigoldSun else InkSecondary
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = InkSecondary)
            }
        }
    }
}
