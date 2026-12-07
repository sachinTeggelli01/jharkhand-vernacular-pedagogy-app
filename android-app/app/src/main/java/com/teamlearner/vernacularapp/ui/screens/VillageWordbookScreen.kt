package com.teamlearner.vernacularapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.teamlearner.vernacularapp.data.local.CustomWordEntity
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.ui.components.EmptyStorybookCard
import com.teamlearner.vernacularapp.ui.components.OfflineShieldBadge
import com.teamlearner.vernacularapp.ui.components.SpeakIconButton
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.GoldenSand
import com.teamlearner.vernacularapp.ui.theme.InkPrimary
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.MarigoldDark
import com.teamlearner.vernacularapp.ui.theme.MarigoldSun
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.viewmodel.BackpackViewModel

/**
 * Village Wordbook / Teacher Dictionary Studio:
 * Lets rural Jharkhand teachers (Dumka, Chaibasa, Khunti, Gumla, etc.) add or edit
 * block-specific Santali, Ho, or Mundari words & phrases locally in Room DB.
 * Both the Offline Translator and Offline Worksheet Engine pick them up immediately!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillageWordbookScreen(
    viewModel: BackpackViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var editingWord by remember { mutableStateOf<CustomWordEntity?>(null) }
    var showEditorDialog by remember { mutableStateOf(false) }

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
                        Text("Village Wordbook Studio 🏡", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal)
                        Text("Custom Santali, Ho & Mundari Local Dialect Words", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingWord = null
                    showEditorDialog = true
                },
                containerColor = TerracottaCoral,
                contentColor = CrispWhite
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add village word")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldenSand),
                    border = BorderStroke(1.dp, MarigoldSun)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OfflineShieldBadge(label = "Instant Live Engine Override • 100% Local Room DB")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Dialects vary across Dumka, Chaibasa, Khunti, and Gumla. Any word you add here overrides the offline translator and worksheet generator immediately!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkPrimary
                        )
                    }
                }
            }

            if (state.customVillageWords.isEmpty()) {
                item {
                    EmptyStorybookCard(
                        emoji = "🏡",
                        title = "No custom village words yet",
                        subtitle = "Tap + below to add a local Santali, Ho, or Mundari word or classroom sentence!"
                    )
                }
            } else {
                items(state.customVillageWords, key = { it.wordId }) { word ->
                    val lang = SupportedLanguage.fromCode(word.languageCode)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                editingWord = word
                                showEditorDialog = true
                            },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = CrispWhite),
                        border = BorderStroke(1.dp, SoftBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = word.emoji, fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(50), color = TealContainer) {
                                        Text(
                                            text = lang.englishName,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DeepForestTeal
                                        )
                                    }
                                    Text(word.blockDialect, style = MaterialTheme.typography.labelMedium, color = MarigoldDark)
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${word.hindiTerm}" +
                                        (word.englishTerm.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: "") +
                                        "  →  ${word.tribalDeva}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                if (word.tribalNativeScript.isNotBlank() && word.tribalNativeScript != word.tribalDeva) {
                                    Text(text = word.tribalNativeScript, style = MaterialTheme.typography.bodyMedium, color = DeepForestTeal)
                                }
                                if (word.romanPhonetic.isNotBlank()) {
                                    Text(text = "Say: ${word.romanPhonetic}", style = MaterialTheme.typography.labelMedium, color = InkSecondary)
                                }
                            }
                            SpeakIconButton(
                                onClick = { viewModel.speak(word.tribalDeva, word.languageCode, word.tribalDeva) }
                            )
                            IconButton(onClick = { viewModel.deleteVillageWord(word.wordId) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = InkSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditorDialog) {
        val initial = editingWord
        var selectedLang by remember {
            mutableStateOf(
                initial?.let { SupportedLanguage.fromCode(it.languageCode) } ?: SupportedLanguage.SANTALI
            )
        }
        var hindi by remember { mutableStateOf(initial?.hindiTerm.orEmpty()) }
        var english by remember { mutableStateOf(initial?.englishTerm.orEmpty()) }
        var tribalDeva by remember { mutableStateOf(initial?.tribalDeva.orEmpty()) }
        var roman by remember { mutableStateOf(initial?.romanPhonetic.orEmpty()) }
        var block by remember { mutableStateOf(initial?.blockDialect ?: "Dumka / Khunti Block") }

        AlertDialog(
            onDismissRequest = { showEditorDialog = false },
            title = { Text(if (initial == null) "Add Village Word 🏡" else "Edit Village Word ✏️") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SupportedLanguage.jharkhandTribalLanguages.forEach { lang ->
                            val active = lang == selectedLang
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { selectedLang = lang },
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) DeepForestTeal else TealContainer
                            ) {
                                Text(
                                    text = lang.englishName,
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) CrispWhite else DeepForestTeal,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                    OutlinedTextField(value = hindi, onValueChange = { hindi = it }, label = { Text("Hindi Word / Phrase *") }, singleLine = true)
                    OutlinedTextField(value = english, onValueChange = { english = it }, label = { Text("English Word (optional)") }, singleLine = true)
                    OutlinedTextField(value = tribalDeva, onValueChange = { tribalDeva = it }, label = { Text("${selectedLang.englishName} in Devanagari *") }, singleLine = true)
                    OutlinedTextField(value = roman, onValueChange = { roman = it }, label = { Text("Pronunciation Guide (optional)") }, singleLine = true)
                    OutlinedTextField(value = block, onValueChange = { block = it }, label = { Text("Block / Dialect Region") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    enabled = hindi.isNotBlank() && tribalDeva.isNotBlank(),
                    onClick = {
                        viewModel.saveVillageWord(
                            wordId = initial?.wordId ?: 0L,
                            language = selectedLang,
                            hindiTerm = hindi,
                            englishTerm = english,
                            tribalDeva = tribalDeva,
                            tribalNativeScript = "",
                            romanPhonetic = roman,
                            category = "village",
                            emoji = "🏡",
                            exampleSentence = "",
                            blockDialect = block
                        )
                        showEditorDialog = false
                    }
                ) { Text("Save Live") }
            },
            dismissButton = { TextButton(onClick = { showEditorDialog = false }) { Text("Cancel") } }
        )
    }
}
