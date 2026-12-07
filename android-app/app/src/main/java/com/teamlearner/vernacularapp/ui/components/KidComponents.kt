package com.teamlearner.vernacularapp.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.teamlearner.vernacularapp.model.GradeScoreResult
import com.teamlearner.vernacularapp.model.OfflinePackStatus
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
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
import com.teamlearner.vernacularapp.ui.theme.PastelSky
import com.teamlearner.vernacularapp.ui.theme.SalLeafEmerald
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.ui.theme.TerracottaCoral
import com.teamlearner.vernacularapp.ui.theme.WarmPeach
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

/**
 * Tactile, child-first primary CTA button: min 56.dp touch target, 24.dp rounded corners,
 * playful spring scale bounce on every press.
 */
@Composable
fun BouncyKidButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emoji: String? = null,
    subtitle: String? = null,
    containerColor: Color = TerracottaCoral,
    contentColor: Color = CrispWhite,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bouncy_kid_btn"
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = SoftBorder,
            disabledContentColor = InkSecondary
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        modifier = modifier
            .scale(scale)
            .heightIn(min = 56.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (!emoji.isNullOrBlank()) {
                Text(text = emoji, fontSize = 22.sp)
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (enabled) contentColor else InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = contentColor.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Friendly Mascot Companion ("Birsa the Owl" 🦉) with cheerful 1-line guidance & optional voice cue.
 */
@Composable
fun BirsaMascotBanner(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    containerColor: Color = GoldenSand,
    onSpeakClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.5.dp, MarigoldSun.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(CrispWhite)
                    .border(2.dp, MarigoldSun, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🦉", fontSize = 30.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = DeepForestTeal
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkPrimary
                )
            }
            if (onSpeakClick != null) {
                Spacer(modifier = Modifier.width(8.dp))
                SpeakIconButton(onClick = onSpeakClick, tint = DeepForestTeal)
            }
        }
    }
}

/**
 * Always-visible Language Pair Pill (`हिन्दी ⇄ ᱥᱟᱱᱛᱟᱲᱤ` / `हिन्दी ⇄ संताली`) with 1-tap swap.
 */
@Composable
fun LanguagePairPill(
    sourceLang: SupportedLanguage,
    targetLang: SupportedLanguage,
    scriptMode: TribalScriptMode,
    onSourceClick: () -> Unit,
    onTargetClick: () -> Unit,
    onSwapClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CrispWhite,
        border = BorderStroke(1.5.dp, DeepForestTeal.copy(alpha = 0.3f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LanguageSlotChip(
                lang = sourceLang,
                scriptMode = scriptMode,
                tag = "FROM",
                bg = PastelSky,
                onClick = onSourceClick,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onSwapClick,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = WarmPeach,
                    contentColor = TerracottaCoral
                ),
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .size(44.dp)
            ) {
                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap languages")
            }
            LanguageSlotChip(
                lang = targetLang,
                scriptMode = scriptMode,
                tag = "TO",
                bg = if (targetLang.isJharkhandTribal) GoldenSand else EmeraldSoft,
                onClick = onTargetClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun LanguageSlotChip(
    lang: SupportedLanguage,
    scriptMode: TribalScriptMode,
    tag: String,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(CrispWhite),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (lang.supportsDualScript && scriptMode == TribalScriptMode.DEVANAGARI) {
                        lang.nativeDevanagariName.take(1)
                    } else lang.scriptGlyph,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = DeepForestTeal
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = if (lang.isJharkhandTribal) "$tag • 🌳" else tag,
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 10.sp,
                    color = InkSecondary
                )
                Text(
                    text = lang.preferredDisplayName(scriptMode),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 1-tap Dual-Script Switch for Santali (Devanagari vs Ol Chiki) and Ho (Devanagari vs Warang Citi).
 */
@Composable
fun DualScriptToggleChip(
    scriptMode: TribalScriptMode,
    language: SupportedLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isNative = scriptMode == TribalScriptMode.NATIVE_SCRIPT
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(50),
        color = if (isNative) DeepForestTeal else GoldenSand,
        border = BorderStroke(1.dp, if (isNative) DeepForestTeal else MarigoldSun)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = null,
                tint = if (isNative) CrispWhite else MarigoldDark,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isNative) {
                    "Script: ${language.nativeScriptLabel}"
                } else {
                    "Script: देवनागरी (Easy)"
                },
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (isNative) CrispWhite else InkPrimary
            )
        }
    }
}

@Composable
fun KidSpeedToggleChip(
    isSlowMode: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(20.dp),
        color = if (isSlowMode) GoldenSand else TealContainer,
        border = BorderStroke(1.dp, if (isSlowMode) MarigoldSun else DeepForestTeal.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = if (isSlowMode) "🐢" else "🐇", fontSize = 15.sp)
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = if (isSlowMode) "Slow 0.72x" else "Normal 0.95x",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
        }
    }
}

@Composable
fun OfflineShieldBadge(
    label: String = "100% Offline Ready",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = EmeraldSoft,
        border = BorderStroke(1.dp, SalLeafEmerald.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = SalLeafEmerald,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldDark
            )
        }
    }
}

@Composable
fun SpeakIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = DeepForestTeal,
    containerColor: Color = CrispWhite
) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = containerColor,
            contentColor = tint
        ),
        modifier = modifier
            .size(48.dp)
            .border(1.dp, SoftBorder, CircleShape)
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
            contentDescription = "Listen aloud"
        )
    }
}

/**
 * Kid Mode vs. Teacher Mode Lock:
 * Hold for 1.5 seconds to unlock Teacher Mode (protects Answer Keys, PDF controls,
 * Offline Pack Manager, and Village Wordbook Editor from accidental taps by young children).
 * Tap once when already in Teacher Mode to lock back into Kid Mode.
 */
@Composable
fun TeacherModeHoldToggle(
    isTeacherMode: Boolean,
    onToggleRole: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isHolding by remember { mutableStateOf(false) }
    var holdProgress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isHolding) {
        if (isHolding && !isTeacherMode) {
            val steps = 30
            for (i in 1..steps) {
                delay(50L) // 30 * 50ms = 1.5s hold
                holdProgress = i / steps.toFloat()
            }
            isHolding = false
            holdProgress = 0f
            onToggleRole()
        } else {
            holdProgress = 0f
        }
    }

    Column(horizontalAlignment = Alignment.End, modifier = modifier) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .pointerInput(isTeacherMode) {
                    detectTapGestures(
                        onPress = {
                            if (isTeacherMode) {
                                tryAwaitRelease()
                                onToggleRole()
                            } else {
                                isHolding = true
                                tryAwaitRelease()
                                isHolding = false
                            }
                        }
                    )
                },
            shape = RoundedCornerShape(50),
            color = if (isTeacherMode) MidnightIndigo else WarmPeach,
            border = BorderStroke(1.dp, if (isTeacherMode) MidnightIndigo else TerracottaCoral.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isTeacherMode) Icons.Rounded.School else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (isTeacherMode) CrispWhite else TerracottaCoral,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        isTeacherMode -> "Teacher Mode"
                        isHolding -> "Hold..."
                        else -> "Kid Mode (Hold 1.5s)"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isTeacherMode) CrispWhite else InkPrimary
                )
            }
        }
        if (holdProgress > 0f) {
            Spacer(modifier = Modifier.height(3.dp))
            LinearProgressIndicator(
                progress = { holdProgress },
                modifier = Modifier
                    .width(120.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = TerracottaCoral,
                trackColor = SoftBorder
            )
        }
    }
}

/**
 * Grouped Language Picker ModalBottomSheet:
 * Section 1: Jharkhand Tribal Languages (100% Built-in Offline, Zero Downloads)
 * Section 2: Major Indian & Link Languages (ML Kit + Embedded Glossary)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerSheet(
    title: String,
    selectedLanguage: SupportedLanguage,
    scriptMode: TribalScriptMode,
    downloadedCodes: Set<String> = emptySet(),
    onSelect: (SupportedLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SoftWarmCream,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = DeepForestTeal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "12 languages • Santali, Ho & Mundari are 100% built-in offline!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                item {
                    Text(
                        text = "🌳 Jharkhand Tribal Languages (100% Built-In Offline)",
                        style = MaterialTheme.typography.labelLarge,
                        color = SalLeafEmerald,
                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                    )
                }
                items(SupportedLanguage.jharkhandTribalLanguages) { lang ->
                    LanguageRowItem(
                        lang = lang,
                        selected = lang == selectedLanguage,
                        scriptMode = scriptMode,
                        statusLabel = "Built-in Offline • ${lang.nativeScriptLabel}",
                        isReady = true,
                        onClick = {
                            onSelect(lang)
                            onDismiss()
                        }
                    )
                }
                item {
                    Text(
                        text = "🇮🇳 Indian & Link Languages (ML Kit + Offline Glossary)",
                        style = MaterialTheme.typography.labelLarge,
                        color = DeepForestTeal,
                        modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
                    )
                }
                items(SupportedLanguage.majorIndianLanguages) { lang ->
                    val downloaded = lang.code in downloadedCodes
                    LanguageRowItem(
                        lang = lang,
                        selected = lang == selectedLanguage,
                        scriptMode = scriptMode,
                        statusLabel = if (downloaded) "Offline AI Pack Ready" else "Offline Glossary Ready",
                        isReady = downloaded,
                        onClick = {
                            onSelect(lang)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LanguageRowItem(
    lang: SupportedLanguage,
    selected: Boolean,
    scriptMode: TribalScriptMode,
    statusLabel: String,
    isReady: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) TealContainer else CrispWhite,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) DeepForestTeal else SoftBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (lang.isJharkhandTribal) GoldenSand else PastelSky),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (lang.supportsDualScript && scriptMode == TribalScriptMode.DEVANAGARI) {
                        lang.nativeDevanagariName.take(1)
                    } else lang.scriptGlyph,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = DeepForestTeal
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (lang.supportsDualScript) {
                        "${lang.nativeDevanagariName} • ${lang.nativeScriptName} (${lang.englishName})"
                    } else lang.fullDisplayLabel(scriptMode),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isReady) SalLeafEmerald else InkSecondary
                )
            }
            if (selected) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = SalLeafEmerald)
            }
        }
    }
}

/**
 * Festive animated Confetti Star Reward Dialog when a child finishes a worksheet!
 */
@Composable
fun ConfettiRewardDialog(
    result: GradeScoreResult,
    onDismiss: () -> Unit,
    onPlayAgain: () -> Unit,
    onExportPdf: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "confetti_loop")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "confetti_phase"
    )
    val confettiColors = listOf(MarigoldSun, SalLeafEmerald, TerracottaCoral, DeepForestTeal, Color(0xFF8B5CF6))

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SoftWarmCream),
            border = BorderStroke(2.dp, MarigoldSun)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                ) {
                    for (i in 0 until 18) {
                        val x = (size.width / 18f) * i + sin(phase + i) * 10f
                        val y = ((i * 29f + phase * 24f) % size.height)
                        drawCircle(
                            color = confettiColors[i % confettiColors.size].copy(alpha = 0.7f),
                            radius = 6f + (i % 4) * 2f,
                            center = Offset(x, y + cos(phase + i) * 6f)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "🦉🎉", fontSize = 52.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = result.celebrationTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        color = DeepForestTeal,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${result.correctCount} / ${result.totalCount} Correct  •  ${result.percentage}%",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(shape = RoundedCornerShape(50), color = GoldenSand) {
                        Text(
                            text = "⭐ +${result.starsEarned} Stars Added!",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MarigoldDark
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = result.celebrationSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    BouncyKidButton(
                        label = "Review Answers",
                        emoji = "✅",
                        containerColor = SalLeafEmerald,
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPlayAgain,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("Play Again") }
                        OutlinedButton(
                            onClick = onExportPdf,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("A4 PDF") }
                    }
                }
            }
        }
    }
}

/**
 * Reusable Offline Language Pack Manager Row (used inside Backpack -> Packs).
 */
@Composable
fun OfflinePackRowCard(
    status: OfflinePackStatus,
    onDownload: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (status.isBuiltIn) GoldenSand.copy(alpha = 0.55f) else CrispWhite
        ),
        border = BorderStroke(
            1.dp,
            if (status.isDownloaded) SalLeafEmerald.copy(alpha = 0.6f) else SoftBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (status.isBuiltIn) GoldenSand else if (status.isDownloaded) EmeraldSoft else PastelSky),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = status.language.scriptGlyph,
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepForestTeal
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = status.language.fullDisplayLabel(),
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Text(
                    text = when {
                        status.isBuiltIn -> "🌳 100% Built-in Jharkhand Engine (0 MB download)"
                        status.isDownloaded -> "✅ Saved on Phone (~${status.estimatedSizeMb} MB)"
                        else -> "Glossary offline • AI pack ~${status.estimatedSizeMb} MB"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (status.isDownloaded) EmeraldDark else InkSecondary
                )
            }
            when {
                status.isBuiltIn -> {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Built-in", tint = SalLeafEmerald)
                }
                status.isDownloading -> {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.5.dp)
                }
                status.isDownloaded -> {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete pack", tint = InkSecondary)
                    }
                }
                else -> {
                    OutlinedButton(onClick = onDownload, shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Get")
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStorybookCard(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CrispWhite),
        border = BorderStroke(1.dp, SoftBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 44.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = DeepForestTeal)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = InkSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}
