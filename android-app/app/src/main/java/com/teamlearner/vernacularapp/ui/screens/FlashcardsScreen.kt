package com.teamlearner.vernacularapp.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.ui.components.BouncyKidButton
import com.teamlearner.vernacularapp.ui.components.EmptyStorybookCard
import com.teamlearner.vernacularapp.ui.components.KidSpeedToggleChip
import com.teamlearner.vernacularapp.ui.components.SpeakIconButton
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.EmeraldDark
import com.teamlearner.vernacularapp.ui.theme.EmeraldSoft
import com.teamlearner.vernacularapp.ui.theme.GoldenSand
import com.teamlearner.vernacularapp.ui.theme.InkPrimary
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.MarigoldSun
import com.teamlearner.vernacularapp.ui.theme.SalLeafEmerald
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.viewmodel.BackpackViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardsScreen(
    viewModel: BackpackViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val cards = state.visibleFlashcards
    var currentIndex by remember(cards.size, state.selectedDeck) { mutableIntStateOf(0) }
    var isFlipped by remember(currentIndex, state.selectedDeck) { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    val safeIdx = if (cards.isEmpty()) 0 else currentIndex.coerceIn(0, cards.lastIndex)
    val card = cards.getOrNull(safeIdx)

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "3d_flip"
    )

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
                title = { Text("3D Flip Flashcards 🃏", style = MaterialTheme.typography.titleLarge, color = DeepForestTeal) },
                actions = {
                    KidSpeedToggleChip(
                        isSlowMode = state.isSlowTts,
                        onToggle = { viewModel.toggleTtsSpeed() },
                        modifier = Modifier.padding(end = 10.dp)
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = TerracottaCoral,
                contentColor = CrispWhite
            ) { Icon(Icons.Rounded.Add, contentDescription = "Add card") }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 2.dp)) {
                item {
                    DeckFilterPill("All (${state.flashcards.size})", state.selectedDeck == null) { viewModel.selectDeck(null) }
                }
                items(state.deckNames) { deck ->
                    DeckFilterPill(deck, state.selectedDeck == deck) { viewModel.selectDeck(deck) }
                }
            }

            if (card == null) {
                EmptyStorybookCard(
                    emoji = "🃏",
                    title = "No flashcards yet!",
                    subtitle = "Tap + to add your own word, or tap 'To Flashcards' inside any worksheet."
                )
            } else {
                val masteredCount = cards.count { it.isMastered }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Card ${safeIdx + 1} / ${cards.size}", style = MaterialTheme.typography.titleSmall, color = DeepForestTeal)
                        Text("⭐ $masteredCount / ${cards.size} Mastered", style = MaterialTheme.typography.titleSmall, color = EmeraldDark)
                    }
                    LinearProgressIndicator(
                        progress = { (safeIdx + 1f) / cards.size.coerceAtLeast(1) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = SalLeafEmerald,
                        trackColor = TealContainer
                    )
                }

                val showingBack = rotation > 90f
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 14f * density
                        }
                        .clip(RoundedCornerShape(28.dp))
                        .clickable { isFlipped = !isFlipped },
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = if (showingBack) EmeraldSoft else GoldenSand),
                    border = BorderStroke(2.dp, if (showingBack) SalLeafEmerald else MarigoldSun),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { if (showingBack) rotationY = 180f }
                            .padding(20.dp)
                    ) {
                        IconButton(
                            onClick = { viewModel.deleteFlashcard(card.cardId) },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = InkSecondary)
                        }

                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = card.iconEmoji, fontSize = 48.sp)
                            Text(
                                text = if (showingBack) card.backText else card.frontText,
                                style = MaterialTheme.typography.displaySmall,
                                color = InkPrimary,
                                textAlign = TextAlign.Center
                            )
                            if (showingBack && card.pronunciationHint.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(50), color = CrispWhite) {
                                    Text(
                                        text = "Say: ${card.pronunciationHint}",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepForestTeal
                                    )
                                }
                            }
                            if (showingBack && card.exampleText.isNotBlank()) {
                                Text(card.exampleText, style = MaterialTheme.typography.bodyMedium, color = InkSecondary, textAlign = TextAlign.Center)
                            }
                            if (!showingBack) {
                                Text("Tap card to flip ✨", style = MaterialTheme.typography.labelLarge, color = DeepForestTeal)
                            }
                        }

                        SpeakIconButton(
                            onClick = {
                                if (showingBack) {
                                    viewModel.speak(card.backText, card.targetLang, card.backDevaTts.ifBlank { card.backText })
                                } else {
                                    viewModel.speak(card.frontText, card.sourceLang, card.frontText)
                                }
                            },
                            modifier = Modifier.align(Alignment.BottomEnd)
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BouncyKidButton(
                        label = "Practice Again",
                        emoji = "🔁",
                        containerColor = DeepForestTeal,
                        onClick = {
                            viewModel.markCardMastered(card.cardId, false)
                            currentIndex = if (safeIdx < cards.lastIndex) safeIdx + 1 else 0
                            isFlipped = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                    BouncyKidButton(
                        label = "I Know This!",
                        emoji = "⭐",
                        containerColor = SalLeafEmerald,
                        onClick = {
                            viewModel.markCardMastered(card.cardId, true)
                            currentIndex = if (safeIdx < cards.lastIndex) safeIdx + 1 else 0
                            isFlipped = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    OutlinedButton(
                        enabled = safeIdx > 0,
                        onClick = { currentIndex = (safeIdx - 1).coerceAtLeast(0); isFlipped = false },
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("← Prev") }
                    OutlinedButton(
                        enabled = safeIdx < cards.lastIndex,
                        onClick = { currentIndex = (safeIdx + 1).coerceAtMost(cards.lastIndex); isFlipped = false },
                        shape = RoundedCornerShape(16.dp)
                    ) { Text("Next →") }
                }
            }
        }
    }

    if (showAddDialog) {
        var deck by remember { mutableStateOf(state.selectedDeck ?: "My Jharkhand Words") }
        var front by remember { mutableStateOf("") }
        var back by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Bilingual Card 🃏") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = deck, onValueChange = { deck = it }, label = { Text("Deck Name") }, singleLine = true)
                    OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("Front Word") }, singleLine = true)
                    OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("Mother Tongue Meaning") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addCustomFlashcard(
                        deckName = deck,
                        frontText = front,
                        backText = back,
                        sourceLang = SupportedLanguage.fromCode(state.profile.sourceLang),
                        targetLang = SupportedLanguage.fromCode(state.profile.motherTongue)
                    )
                    showAddDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun DeckFilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) DeepForestTeal else CrispWhite,
        border = BorderStroke(1.dp, if (selected) DeepForestTeal else SoftBorder)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) CrispWhite else InkPrimary
        )
    }
}
