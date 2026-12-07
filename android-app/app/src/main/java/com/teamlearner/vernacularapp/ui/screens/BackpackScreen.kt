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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teamlearner.vernacularapp.data.local.WorksheetEntity
import com.teamlearner.vernacularapp.model.StarBadge
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.ui.components.BouncyKidButton
import com.teamlearner.vernacularapp.ui.components.EmptyStorybookCard
import com.teamlearner.vernacularapp.ui.components.OfflinePackRowCard
import com.teamlearner.vernacularapp.ui.components.OfflineShieldBadge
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
import com.teamlearner.vernacularapp.ui.theme.SalLeafEmerald
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.ui.theme.WarmDivider
import com.teamlearner.vernacularapp.viewmodel.BackpackViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BackpackScreen(
    viewModel: BackpackViewModel,
    initialSubTab: Int = 0,
    onOpenWorksheetPlay: (Long) -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenVillageWordbook: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var activeTab by remember(initialSubTab) { mutableIntStateOf(initialSubTab.coerceIn(0, 2)) }

    LaunchedEffect(activeTab) {
        if (activeTab == 2) viewModel.refreshLanguagePacks()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWarmCream),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("My Backpack 🎒", style = MaterialTheme.typography.headlineMedium, color = DeepForestTeal)
                OfflineShieldBadge(label = "100% Local Room SQLite Vault")
            }
        }

        // Sub-Tabs: Saved Sheets | Stars & Cards | Teacher Tools & Packs
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("📘 Sheets", "🌟 Stars", "📦 Packs").forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { activeTab = idx },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) DeepForestTeal else CrispWhite,
                        border = BorderStroke(1.dp, if (selected) DeepForestTeal else SoftBorder)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 11.dp), contentAlignment = Alignment.Center) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) CrispWhite else InkPrimary)
                        }
                    }
                }
            }
        }

        when (activeTab) {
            0 -> {
                item {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        placeholder = { Text("Search saved worksheets...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { g ->
                            val active = state.selectedGradeFilter == g
                            Surface(
                                modifier = Modifier.clip(RoundedCornerShape(50)).clickable { viewModel.setGradeFilter(g) },
                                shape = RoundedCornerShape(50),
                                color = if (active) DeepForestTeal else TealContainer
                            ) {
                                Text(
                                    text = "Class $g",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) CrispWhite else DeepForestTeal
                                )
                            }
                        }
                    }
                }
                val sheets = state.filteredWorksheets
                if (sheets.isEmpty()) {
                    item {
                        EmptyStorybookCard(
                            emoji = "📘",
                            title = "No worksheets saved yet",
                            subtitle = "Create a custom worksheet or tap a Jharkhand starter pack on Learn!"
                        )
                    }
                } else {
                    items(sheets, key = { it.sheetId }) { sheet ->
                        SavedSheetRow(
                            sheet = sheet,
                            onOpen = { onOpenWorksheetPlay(sheet.sheetId) },
                            onToggleFav = { viewModel.toggleWorksheetFavorite(sheet) },
                            onDelete = { viewModel.deleteWorksheet(sheet.sheetId) }
                        )
                    }
                }
            }

            1 -> {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = GoldenSand),
                        border = BorderStroke(1.5.dp, MarigoldSun)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatCol("⭐", "${state.profile.starsCount}", "Stars")
                            StatCol("🔥", "${state.profile.streakDays}d", "Streak")
                            StatCol("🏆", "${state.profile.worksheetsCompleted}", "Sheets")
                            StatCol("🃏", "${state.masteredCardsCount}", "Words")
                        }
                    }
                }
                item {
                    BouncyKidButton(
                        label = "Open 3D Flashcards (${state.flashcards.size})",
                        emoji = "🃏",
                        containerColor = SalLeafEmerald,
                        onClick = onOpenFlashcards,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item { Text("Trophy Badges 🏆", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal) }
                items(state.badges, key = { it.id }) { badge -> BadgeItemRow(badge) }
            }

            else -> {
                // Teacher Village Wordbook Entry Card
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenVillageWordbook),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MidnightIndigo)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🏡", fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Village Wordbook / Teacher Studio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = CrispWhite)
                                Text(
                                    text = "${state.customVillageWords.size} local dialect words saved • Tap to add Dumka/Chaibasa/Khunti words",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CrispWhite.copy(alpha = 0.85f)
                                )
                            }
                            Text("→", fontSize = 22.sp, color = MarigoldSun)
                        }
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = TealContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Offline Language Pack Manager 📦", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DeepForestTeal)
                            Text(
                                text = "Santali, Ho & Mundari are 100% built-in (0 MB). Download ~30 MB ML Kit packs once for major Indian languages to translate full paragraphs in Airplane Mode.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary
                            )
                        }
                    }
                }

                state.packMessage?.let { msg ->
                    item {
                        Surface(shape = RoundedCornerShape(16.dp), color = EmeraldSoft, modifier = Modifier.fillMaxWidth()) {
                            Text(msg, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = EmeraldDark)
                        }
                    }
                }

                items(state.languagePacks, key = { it.language.code }) { status ->
                    OfflinePackRowCard(
                        status = status,
                        onDownload = { viewModel.downloadLanguagePack(status.language) },
                        onDelete = { viewModel.deleteLanguagePack(status.language) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedSheetRow(
    sheet: WorksheetEntity,
    onOpen: () -> Unit,
    onToggleFav: () -> Unit,
    onDelete: () -> Unit
) {
    val src = SupportedLanguage.fromCode(sheet.sourceLang)
    val tgt = SupportedLanguage.fromCode(sheet.targetLang)
    Card(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(onClick = onOpen),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(46.dp).clip(RoundedCornerShape(14.dp)).background(TealContainer),
                contentAlignment = Alignment.Center
            ) { Text(sheet.emoji, fontSize = 24.sp) }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(sheet.titleTarget.ifBlank { sheet.titleSource }, style = MaterialTheme.typography.titleMedium, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${src.nativeDevanagariName} → ${tgt.nativeDevanagariName} • Class ${sheet.grade}" +
                        (sheet.bestScorePct?.let { " • 🏆 $it%" } ?: ""),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
            }
            IconButton(onClick = onToggleFav) {
                Icon(if (sheet.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline, contentDescription = "Fav", tint = if (sheet.isFavorite) MarigoldSun else InkSecondary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = InkSecondary)
            }
        }
    }
}

@Composable
private fun StatCol(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 24.sp)
        Text(value, style = MaterialTheme.typography.headlineSmall, color = InkPrimary)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MarigoldDark)
    }
}

@Composable
private fun BadgeItemRow(badge: StarBadge) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (badge.isUnlocked) EmeraldSoft else WarmDivider),
        border = BorderStroke(1.dp, if (badge.isUnlocked) SalLeafEmerald else SoftBorder)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(if (badge.isUnlocked) badge.emoji else "🔒", fontSize = 30.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(badge.title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
                Text(badge.description, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
            }
            if (badge.isUnlocked) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SalLeafEmerald)
        }
    }
}
