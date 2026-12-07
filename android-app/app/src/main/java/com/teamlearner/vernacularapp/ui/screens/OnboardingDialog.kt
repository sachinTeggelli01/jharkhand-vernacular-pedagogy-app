package com.teamlearner.vernacularapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.teamlearner.vernacularapp.model.SupportedLanguage
import com.teamlearner.vernacularapp.model.TribalScriptMode
import com.teamlearner.vernacularapp.ui.components.BouncyKidButton
import com.teamlearner.vernacularapp.ui.components.DualScriptToggleChip
import com.teamlearner.vernacularapp.ui.components.LanguagePairPill
import com.teamlearner.vernacularapp.ui.components.LanguagePickerSheet
import com.teamlearner.vernacularapp.ui.components.OfflineShieldBadge
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.GoldenSand
import com.teamlearner.vernacularapp.ui.theme.InkPrimary
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.MarigoldSun
import com.teamlearner.vernacularapp.ui.theme.SalLeafEmerald
import com.teamlearner.vernacularapp.ui.theme.SoftBorder
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingDialog(
    initialName: String,
    initialSource: SupportedLanguage,
    initialTarget: SupportedLanguage,
    initialScriptMode: TribalScriptMode,
    onComplete: (
        name: String,
        avatarEmoji: String,
        role: String,
        grade: Int,
        sourceLang: SupportedLanguage,
        targetLang: SupportedLanguage,
        scriptMode: TribalScriptMode
    ) -> Unit
) {
    val avatars = listOf("🦉", "🐘", "🦚", "🦋", "🌳", "🌻")
    var name by remember { mutableStateOf(initialName) }
    var selectedAvatar by remember { mutableStateOf("🦉") }
    var selectedRole by remember { mutableStateOf("student") }
    var selectedGrade by remember { mutableIntStateOf(3) }
    var sourceLang by remember { mutableStateOf(initialSource) }
    var targetLang by remember { mutableStateOf(initialTarget) }
    var scriptMode by remember { mutableStateOf(initialScriptMode) }
    var pickingFor by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { /* Complete setup first */ },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SoftWarmCream)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OfflineShieldBadge(label = "100% Offline • Jharkhand Tribal Edition")
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = selectedAvatar, fontSize = 52.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Johar! Welcome to Birsa 🦉",
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepForestTeal
                )
                Text(
                    text = "Santali, Ho, Mundari & 9 Indian languages — zero internet needed!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    avatars.forEach { emoji ->
                        val chosen = emoji == selectedAvatar
                        Surface(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedAvatar = emoji },
                            shape = CircleShape,
                            color = if (chosen) GoldenSand else CrispWhite,
                            border = BorderStroke(if (chosen) 2.5.dp else 1.dp, if (chosen) MarigoldSun else SoftBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 24.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf("student" to "🎒 Student", "teacher" to "👩‍🏫 Teacher").forEach { (code, label) ->
                        val active = selectedRole == code
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { selectedRole = code },
                            shape = RoundedCornerShape(18.dp),
                            color = if (active) DeepForestTeal else CrispWhite,
                            border = BorderStroke(1.5.dp, if (active) DeepForestTeal else SoftBorder)
                        ) {
                            Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) CrispWhite else InkPrimary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Choose Class (Grades 1–5)",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    (1..5).forEach { g ->
                        val active = g == selectedGrade
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { selectedGrade = g },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) TealContainer else CrispWhite,
                            border = BorderStroke(1.5.dp, if (active) DeepForestTeal else SoftBorder)
                        ) {
                            Text(
                                text = "Class $g",
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) DeepForestTeal else InkPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "School Language → Mother Tongue",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))
                LanguagePairPill(
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    scriptMode = scriptMode,
                    onSourceClick = { pickingFor = "source" },
                    onTargetClick = { pickingFor = "target" },
                    onSwapClick = {
                        val tmp = sourceLang
                        sourceLang = targetLang
                        targetLang = tmp
                    }
                )

                if (sourceLang.supportsDualScript || targetLang.supportsDualScript) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val tribalLang = if (targetLang.supportsDualScript) targetLang else sourceLang
                    DualScriptToggleChip(
                        scriptMode = scriptMode,
                        language = tribalLang,
                        onToggle = {
                            scriptMode = if (scriptMode == TribalScriptMode.DEVANAGARI) {
                                TribalScriptMode.NATIVE_SCRIPT
                            } else TribalScriptMode.DEVANAGARI
                        }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                BouncyKidButton(
                    label = "Johar! Start Learning",
                    emoji = "🌳",
                    containerColor = SalLeafEmerald,
                    onClick = {
                        onComplete(
                            name.trim().ifBlank { "Birsa" },
                            selectedAvatar,
                            selectedRole,
                            selectedGrade,
                            sourceLang,
                            targetLang,
                            scriptMode
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (pickingFor != null) {
        val isSrc = pickingFor == "source"
        LanguagePickerSheet(
            title = if (isSrc) "Choose School Book Language" else "Choose Mother Tongue",
            selectedLanguage = if (isSrc) sourceLang else targetLang,
            scriptMode = scriptMode,
            onSelect = { chosen -> if (isSrc) sourceLang = chosen else targetLang = chosen },
            onDismiss = { pickingFor = null }
        )
    }
}
