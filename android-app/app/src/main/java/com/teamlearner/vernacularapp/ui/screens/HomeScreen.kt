package com.teamlearner.vernacularapp.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teamlearner.vernacularapp.data.local.WorksheetEntity
import com.teamlearner.vernacularapp.model.JharkhandPackTemplate
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.ui.components.BirsaMascotBanner
import com.teamlearner.vernacularapp.ui.components.DualScriptToggleChip
import com.teamlearner.vernacularapp.ui.components.JudgeTelemetryHud
import com.teamlearner.vernacularapp.ui.components.KidSpeedToggleChip
import com.teamlearner.vernacularapp.ui.components.LanguagePairPill
import com.teamlearner.vernacularapp.ui.components.LanguagePickerSheet
import com.teamlearner.vernacularapp.ui.components.MultiGradeClassroomPillBar
import com.teamlearner.vernacularapp.ui.components.OfflineShieldBadge
import com.teamlearner.vernacularapp.ui.components.TeacherModeHoldToggle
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
import com.teamlearner.vernacularapp.ui.theme.MidnightIndigo
import com.teamlearner.vernacularapp.ui.theme.PastelLavender
import com.teamlearner.vernacularapp.ui.theme.PastelMint
import com.teamlearner.vernacularapp.ui.theme.PastelPeach
import com.teamlearner.vernacularapp.ui.theme.PastelSky
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.ui.theme.WarmPeach
import com.teamlearner.vernacularapp.ui.theme.parseHexTint
import com.teamlearner.vernacularapp.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenVoiceClassroom: () -> Unit,
    onOpenPictureBoard: () -> Unit,
    onOpenStudentPulse: () -> Unit,
    onOpenWorksheetStudio: () -> Unit,
    onOpenTranslate: () -> Unit,
    onOpenCameraScanner: () -> Unit,
    onOpenFlashcards: () -> Unit,
    onOpenWorksheetPlay: (Long) -> Unit,
    onOpenVillageWordbook: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var pickingFor by remember { mutableStateOf<String?>(null) }

    if (state.showOnboarding) {
        OnboardingDialog(
            initialName = state.profile.name,
            initialSource = state.sourceLanguage,
            initialTarget = state.targetLanguage,
            initialScriptMode = state.scriptMode,
            onComplete = { name, avatar, role, grade, src, tgt, script ->
                viewModel.completeOnboarding(name, avatar, role, grade, src, tgt, script)
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftWarmCream),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Profile & Kid/Teacher Mode Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(GoldenSand),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = state.profile.avatarEmoji, fontSize = 27.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Johar, ${state.profile.name}!",
                            style = MaterialTheme.typography.headlineSmall,
                            color = DeepForestTeal
                        )
                        Text(
                            text = "${if (state.profile.grade == 0) "Balvatika" else "Class ${state.profile.grade}"} • ${state.targetLanguage.fullDisplayLabel(state.scriptMode)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary
                        )
                    }
                }
                TeacherModeHoldToggle(
                    isTeacherMode = state.isTeacherMode,
                    onToggleRole = { viewModel.toggleRoleMode() }
                )
            }
        }

        // 2. Toggleable SIH Judge Telemetry HUD, Multi-Grade Switcher, Stars & Voice Speed
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                JudgeTelemetryHud(
                    isOnline = state.isOnline,
                    ramSnapshot = state.ramSnapshot
                )
                MultiGradeClassroomPillBar(
                    selectedGrade = state.profile.grade,
                    onSelectGrade = { viewModel.selectGrade(it) }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MiniStatPill("⭐", "${state.profile.starsCount}", GoldenSand, MarigoldDark)
                    MiniStatPill("🔥", "${state.profile.streakDays}d", WarmPeach, TerracottaCoral)
                    Spacer(modifier = Modifier.weight(1f))
                    KidSpeedToggleChip(isSlowMode = state.isSlowTts, onToggle = { viewModel.toggleTtsSpeed() })
                }
            }
        }

        // 2b. FLAGSHIP SIH 2026 HERO — Real-Time Offline Voice Classroom Mode
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onOpenVoiceClassroom),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DeepForestTeal),
                border = BorderStroke(1.8.dp, MarigoldSun),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(TerracottaCoral),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🎙️", fontSize = 27.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Voice Classroom Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = CrispWhite
                            )
                            Surface(shape = RoundedCornerShape(50), color = MarigoldSun) {
                                Text(
                                    text = "⚡ <3s",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = InkPrimary
                                )
                            }
                        }
                        Text(
                            text = "Live Hindi ↔ Santali / Ho / Mundari speech dialogue with latency timer & offline TTS",
                            style = MaterialTheme.typography.labelMedium,
                            color = CrispWhite.copy(alpha = 0.9f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "→", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MarigoldSun)
                }
            }
        }

        // 3. Birsa the Owl Mascot Helper
        item {
            BirsaMascotBanner(
                title = "Birsa the Owl says: Johar!",
                message = "Tap any picture to make a bilingual worksheet — 100% offline in Santali, Ho & Mundari!",
                onSpeakClick = { viewModel.speakBirsaGreeting() }
            )
        }

        // 4. Always-Visible Language Pair Pill + Dual Script Switch
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OfflineShieldBadge(label = "100% Offline Ready")
                    if (state.sourceLanguage.supportsDualScript || state.targetLanguage.supportsDualScript) {
                        val dualLang = if (state.targetLanguage.supportsDualScript) state.targetLanguage else state.sourceLanguage
                        DualScriptToggleChip(
                            scriptMode = state.scriptMode,
                            language = dualLang,
                            onToggle = { viewModel.toggleTribalScriptMode() }
                        )
                    }
                }
                LanguagePairPill(
                    sourceLang = state.sourceLanguage,
                    targetLang = state.targetLanguage,
                    scriptMode = state.scriptMode,
                    onSourceClick = { pickingFor = "source" },
                    onTargetClick = { pickingFor = "target" },
                    onSwapClick = { viewModel.swapLanguages() }
                )
            }
        }

        // 5. 3x2 Bilingual Rural Classroom OS Tool Cards (56dp+ Daylight High-Contrast)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PastelToolTile(
                        emoji = "🔢",
                        title = "चित्र बोर्ड / Visual",
                        subtitle = "1–20 + 9,999 & Words",
                        bg = PastelMint,
                        accent = DeepForestTeal,
                        onClick = onOpenPictureBoard,
                        modifier = Modifier.weight(1f)
                    )
                    PastelToolTile(
                        emoji = "📊",
                        title = "निपुण / ORF Pulse",
                        subtitle = "HW/EC/IL • 60 WPM",
                        bg = GoldenSand,
                        accent = MarigoldDark,
                        onClick = onOpenStudentPulse,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PastelToolTile(
                        emoji = "🎙️",
                        title = "अनुवाद / Translate",
                        subtitle = "12 languages offline",
                        bg = PastelSky,
                        accent = MidnightIndigo,
                        onClick = onOpenTranslate,
                        modifier = Modifier.weight(1f)
                    )
                    PastelToolTile(
                        emoji = "📝",
                        title = "कार्यपत्रक / Sheet",
                        subtitle = "NIPUN PDF & Quiz",
                        bg = PastelLavender,
                        accent = DeepForestTeal,
                        onClick = onOpenWorksheetStudio,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PastelToolTile(
                        emoji = "📸",
                        title = "स्कैन / Scan Book",
                        subtitle = "Offline camera OCR",
                        bg = PastelPeach,
                        accent = TerracottaCoral,
                        onClick = onOpenCameraScanner,
                        modifier = Modifier.weight(1f)
                    )
                    PastelToolTile(
                        emoji = "🃏",
                        title = "कार्ड / Flip Cards",
                        subtitle = "${state.masteredCards} mastered",
                        bg = PastelMint,
                        accent = EmeraldDark,
                        onClick = onOpenFlashcards,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Teacher Shortcut Banner (Village Wordbook Studio)
        if (state.isTeacherMode) {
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🏡", fontSize = 30.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Village Wordbook Editor (Teacher)",
                                style = MaterialTheme.typography.titleMedium,
                                color = CrispWhite
                            )
                            Text(
                                text = "Add local Dumka / Chaibasa / Khunti Santali, Ho & Mundari words live!",
                                style = MaterialTheme.typography.labelMedium,
                                color = CrispWhite.copy(alpha = 0.85f)
                            )
                        }
                        Text(text = "→", fontSize = 22.sp, color = MarigoldSun)
                    }
                }
            }
        }

        // 6. Jharkhand Tribal Explorer Spotlight Strip (1-Tap Starter Lessons in Santali, Ho, Mundari)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "🌳 Jharkhand Tribal Explorer (1-Tap Play)",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepForestTeal
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        TribalSpotlightCard(
                            emoji = "🌳",
                            languageTitle = "Santali • ᱥᱟᱱᱛᱟᱲᱤ",
                            topicTitle = "Forest & Sal Trees",
                            subtitle = "बीर आर सरजोम दारे",
                            isLoading = state.isLaunchingPackId == "jh_pack_forest",
                            onClick = { viewModel.launchPack("jh_pack_forest", SupportedLanguage.SANTALI, onOpenWorksheetPlay) }
                        )
                    }
                    item {
                        TribalSpotlightCard(
                            emoji = "💧",
                            languageTitle = "Ho • 𑢹𑣉𑣉",
                            topicTitle = "Water & Rivers",
                            subtitle = "दाअ्, गामा ओड़ोः गाड़ा",
                            isLoading = state.isLaunchingPackId == "jh_pack_water",
                            onClick = { viewModel.launchPack("jh_pack_water", SupportedLanguage.HO, onOpenWorksheetPlay) }
                        )
                    }
                    item {
                        TribalSpotlightCard(
                            emoji = "☀️",
                            languageTitle = "Mundari • मुंडारी",
                            topicTitle = "Sun, Moon & Sky",
                            subtitle = "सिंगी, चंदु ओड़ोः सिरमा",
                            isLoading = state.isLaunchingPackId == "jh_pack_sky",
                            onClick = { viewModel.launchPack("jh_pack_sky", SupportedLanguage.MUNDARI, onOpenWorksheetPlay) }
                        )
                    }
                }
            }
        }

        // 7. All 8 Bundled Jharkhand Curriculum Packs
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Instant Offline Packs (Grades 1–5)",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepForestTeal
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(state.bundledPacks, key = { it.packId }) { pack ->
                        PackPreviewCard(
                            pack = pack,
                            isLoading = state.isLaunchingPackId == pack.packId,
                            onClick = { viewModel.launchPack(pack.packId, null, onOpenWorksheetPlay) }
                        )
                    }
                }
            }
        }

        // 8. Continue Learning (Recent Worksheets)
        if (state.recentWorksheets.isNotEmpty()) {
            item {
                Text(
                    text = "Continue Learning 📘",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepForestTeal
                )
            }
            items(state.recentWorksheets, key = { it.sheetId }) { sheet ->
                RecentSheetItem(sheet = sheet, onClick = { onOpenWorksheetPlay(sheet.sheetId) })
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }

    if (pickingFor != null) {
        val isSrc = pickingFor == "source"
        LanguagePickerSheet(
            title = if (isSrc) "Choose School Language" else "Choose Mother Tongue",
            selectedLanguage = if (isSrc) state.sourceLanguage else state.targetLanguage,
            scriptMode = state.scriptMode,
            downloadedCodes = state.downloadedLangCodes,
            onSelect = { chosen ->
                if (isSrc) viewModel.updateLanguagePair(chosen, state.targetLanguage)
                else viewModel.updateLanguagePair(state.sourceLanguage, chosen)
            },
            onDismiss = { pickingFor = null }
        )
    }
}

@Composable
private fun MiniStatPill(emoji: String, value: String, bg: Color, fg: Color) {
    Surface(shape = RoundedCornerShape(50), color = bg) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = value, style = MaterialTheme.typography.labelLarge, color = fg)
        }
    }
}

@Composable
private fun PastelToolTile(
    emoji: String,
    title: String,
    subtitle: String,
    bg: Color,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(116.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = bg),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = emoji, fontSize = 30.sp)
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TribalSpotlightCard(
    emoji: String,
    languageTitle: String,
    topicTitle: String,
    subtitle: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(196.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(enabled = !isLoading, onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = GoldenSand),
        border = BorderStroke(1.5.dp, MarigoldSun)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = emoji, fontSize = 28.sp)
                Surface(shape = RoundedCornerShape(50), color = CrispWhite) {
                    Text(
                        text = languageTitle,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepForestTeal
                    )
                }
            }
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp, color = DeepForestTeal)
            } else {
                Text(text = topicTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = InkPrimary)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MarigoldDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun PackPreviewCard(
    pack: JharkhandPackTemplate,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(156.dp)
            .height(142.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(enabled = !isLoading, onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = parseHexTint(pack.cardTintHex, PastelMint)),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(13.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = pack.emoji, fontSize = 28.sp)
                Surface(shape = RoundedCornerShape(50), color = CrispWhite.copy(alpha = 0.85f)) {
                    Text(
                        text = "Gr ${pack.grade}",
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepForestTeal
                    )
                }
            }
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Column {
                    Text(text = pack.topicEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = InkPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(text = pack.topicHi, style = MaterialTheme.typography.labelMedium, color = InkSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun RecentSheetItem(sheet: WorksheetEntity, onClick: () -> Unit) {
    val src = SupportedLanguage.fromCode(sheet.sourceLang)
    val tgt = SupportedLanguage.fromCode(sheet.targetLang)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(TealContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(text = sheet.emoji, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sheet.titleTarget.ifBlank { sheet.titleSource },
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${src.nativeDevanagariName} → ${tgt.nativeDevanagariName} • Class ${sheet.grade}",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
            }
            sheet.bestScorePct?.let { score ->
                Surface(shape = RoundedCornerShape(50), color = EmeraldSoft) {
                    Text(
                        text = "🏆 $score%",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldDark
                    )
                }
            }
        }
    }
}
