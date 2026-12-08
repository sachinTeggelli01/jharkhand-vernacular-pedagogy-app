package com.teamlearner.vernacularapp.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import com.teamlearner.vernacularapp.ui.components.DualScriptToggleChip
import com.teamlearner.vernacularapp.ui.components.KidSpeedToggleChip
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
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
import com.teamlearner.vernacularapp.viewmodel.ClassroomBoardViewModel

/**
 * Interactive Picture-Word & Number-Sense Board (Toy & Visual Pedagogy — SIH 2026):
 * Designed for Balvatika & Grades 1–3 early learners who cannot read dense text.
 * Features visual counting dots (1–20 + Grade 3 100/1,000/9,999 NIPUN Lakshya blocks)
 * and cultural Jharkhand picture cards with simultaneous Hindi + Tribal audio & script highlights.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PictureNumberBoardScreen(
    viewModel: ClassroomBoardViewModel,
    onBack: (() -> Unit)? = null,
    onOpenFlashcards: (() -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsState()
    val tribalFont = TribalFontHelper.rememberFontForLanguage(state.selectedLang, state.scriptMode)

    val categories = listOf(
        "numbers" to "🔢 संख्या / Numbers",
        "animals" to "🐾 पशु / Animals",
        "nature" to "🌳 जंगल / Nature",
        "family" to "🏡 परिवार / Family",
        "food" to "🌾 फसल / Food",
        "school" to "🏫 कक्षा / School",
        "body" to "🖐️ शरीर / Body",
        "colors" to "🎨 रंग / Colors"
    )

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
                            text = "चित्र व संख्या बोर्ड • Visual Board",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = DeepForestTeal
                        )
                        Text(
                            text = "Tap any tile → Hindi + ${state.selectedLang.englishName} Audio (100% Offline)",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSecondary
                        )
                    }
                },
                actions = {
                    if (onOpenFlashcards != null) {
                        Surface(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenFlashcards),
                            shape = RoundedCornerShape(50),
                            color = GoldenSand,
                            border = BorderStroke(1.dp, MarigoldSun)
                        ) {
                            Text(
                                text = "🃏 3D Cards",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MarigoldDark
                            )
                        }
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
            // Controls Bar: Language Switch + Dual Script + Slow/Normal TTS
            Surface(color = CrispWhite, shadowElevation = 1.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SupportedLanguage.jharkhandTribalLanguages.forEach { lang ->
                            val active = lang == state.selectedLang
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { viewModel.selectLanguage(lang) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (active) DeepForestTeal else SoftWarmCream,
                                border = BorderStroke(1.dp, if (active) DeepForestTeal else SoftBorder)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = lang.englishName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (active) CrispWhite else InkPrimary
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.selectedLang.supportsDualScript) {
                            DualScriptToggleChip(
                                scriptMode = state.scriptMode,
                                language = state.selectedLang,
                                onToggle = { viewModel.toggleScriptMode() }
                            )
                        } else {
                            Text(
                                text = "Script: Devanagari",
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepForestTeal
                            )
                        }
                        KidSpeedToggleChip(isSlowMode = state.isSlowTts, onToggle = { viewModel.toggleSlowTts() })
                    }

                    // Category Tabs
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories, key = { it.first }) { (key, label) ->
                            val selected = state.selectedCategory == key
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { viewModel.selectCategory(key) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) TerracottaCoral else SoftWarmCream,
                                border = BorderStroke(1.dp, if (selected) TerracottaCoral else SoftBorder)
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) CrispWhite else InkPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Live Spoken Script Spotlight Banner (Highlights Ol Chiki + Devanagari Phonetics)
            if (state.lastSpokenTitle.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = StudentOchreTint,
                    border = BorderStroke(1.5.dp, TerracottaCoral)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = TerracottaCoral, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = state.lastSpokenTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MidnightIndigo
                            )
                            Text(
                                text = state.lastSpokenTribal,
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = tribalFont),
                                fontWeight = FontWeight.ExtraBold,
                                color = TerracottaCoral
                            )
                            if (state.lastSpokenDeva.isNotBlank() && state.lastSpokenDeva != state.lastSpokenTribal) {
                                Text(
                                    text = "देवनागरी: ${state.lastSpokenDeva}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepForestTeal
                                )
                            }
                        }
                    }
                }
            }

            // Main Interactive Visual Grid
            if (state.selectedCategory == "numbers") {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.numberItems, key = { it.number }) { num ->
                        val tribalText = num.displayFor(state.selectedLang, state.scriptMode)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { viewModel.speakNumberItem(num) },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (num.isLakshyaMilestone) GoldenSand else CrispWhite
                            ),
                            border = BorderStroke(
                                1.5.dp,
                                if (num.isLakshyaMilestone) MarigoldSun else SoftBorder
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = num.number.toString(),
                                        fontSize = if (num.number >= 100) 24.sp else 30.sp,
                                        fontWeight = FontWeight.Black,
                                        color = DeepForestTeal
                                    )
                                    Surface(shape = RoundedCornerShape(50), color = TeacherIndigoTint) {
                                        Text(
                                            text = if (num.isLakshyaMilestone) "🎯 NIPUN" else "🔊 सुनें",
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MidnightIndigo
                                        )
                                    }
                                }

                                // Visual Toy-Pedagogy Counting Dots for 1–20
                                if (num.number in 1..20) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        repeat(num.number) { idx ->
                                            Box(
                                                modifier = Modifier
                                                    .size(9.dp)
                                                    .clip(CircleShape)
                                                    .background(if (idx < 10) TerracottaCoral else DeepForestTeal)
                                            )
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "Place-Value Goal (Class 3 FLN)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MarigoldDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Text(
                                    text = num.hi,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MidnightIndigo,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tribalText,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = tribalFont),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TerracottaCoral,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                val filtered = state.lexiconEntries.filter { entry ->
                    entry.category.contains(state.selectedCategory, ignoreCase = true) ||
                        (state.selectedCategory == "nature" && entry.category in setOf("nature", "forest", "water", "sky", "plants")) ||
                        (state.selectedCategory == "food" && entry.category in setOf("food", "crops", "fruits", "vegetables"))
                }.ifEmpty { state.lexiconEntries.take(36) }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered.take(40), key = { it.conceptId }) { item ->
                        val tribalWord = when (state.selectedLang) {
                            SupportedLanguage.SANTALI -> if (state.scriptMode == TribalScriptMode.NATIVE_SCRIPT) item.satOlchiki else item.satDeva
                            SupportedLanguage.HO -> if (state.scriptMode == TribalScriptMode.NATIVE_SCRIPT) item.hocWarang else item.hocDeva
                            SupportedLanguage.MUNDARI -> item.unrDeva
                            else -> item.satDeva
                        }
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { viewModel.speakLexiconEntry(item) },
                            shape = RoundedCornerShape(20.dp),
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
                                    Text(text = item.emoji, fontSize = 34.sp)
                                    Surface(shape = RoundedCornerShape(50), color = EmeraldSoft) {
                                        Text(
                                            text = "🔊 Tap",
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldDark
                                        )
                                    }
                                }
                                Text(
                                    text = "${item.hi} • ${item.en}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MidnightIndigo,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tribalWord,
                                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = tribalFont),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TerracottaCoral,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
