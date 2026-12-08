package com.teamlearner.vernacularapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.teamlearner.vernacularapp.ui.screens.BackpackScreen
import com.teamlearner.vernacularapp.ui.screens.FlashcardsScreen
import com.teamlearner.vernacularapp.ui.screens.HomeScreen
import com.teamlearner.vernacularapp.ui.screens.PictureNumberBoardScreen
import com.teamlearner.vernacularapp.ui.screens.StudentPulseScreen
import com.teamlearner.vernacularapp.ui.screens.TextbookScannerScreen
import com.teamlearner.vernacularapp.ui.screens.TranslateScreen
import com.teamlearner.vernacularapp.ui.screens.VillageWordbookScreen
import com.teamlearner.vernacularapp.ui.screens.VoiceClassroomScreen
import com.teamlearner.vernacularapp.ui.screens.WorksheetCreatorScreen
import com.teamlearner.vernacularapp.ui.screens.WorksheetPlayScreen
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.viewmodel.BackpackViewModel
import com.teamlearner.vernacularapp.viewmodel.ClassroomBoardViewModel
import com.teamlearner.vernacularapp.viewmodel.HomeViewModel
import com.teamlearner.vernacularapp.viewmodel.TranslateViewModel
import com.teamlearner.vernacularapp.viewmodel.VoiceClassroomViewModel
import com.teamlearner.vernacularapp.viewmodel.WorksheetViewModel

object Routes {
    const val HOME = "home"
    const val VOICE_CLASSROOM = "voice_classroom"
    const val SHEETS = "sheets"
    const val SAVED = "saved"
    const val SPEAK = "speak"
    const val PICTURE_BOARD = "picture_board"
    const val STUDENT_PULSE = "student_pulse"
    const val PLAY = "play/{sheetId}"
    const val SCANNER = "scanner"
    const val FLASHCARDS = "flashcards"
    const val VILLAGE_WORDBOOK = "village_wordbook"

    fun play(sheetId: Long): String = "play/$sheetId"
}

private data class BottomNavTab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    val homeViewModel: HomeViewModel = viewModel()
    val translateViewModel: TranslateViewModel = viewModel()
    val worksheetViewModel: WorksheetViewModel = viewModel()
    val backpackViewModel: BackpackViewModel = viewModel()
    val voiceClassroomViewModel: VoiceClassroomViewModel = viewModel()
    val classroomBoardViewModel: ClassroomBoardViewModel = viewModel()

    var backpackSubTab by remember { mutableIntStateOf(0) }

    // 4 Bilingual Rural Classroom OS Bottom Tabs (Daylight high-contrast >=56dp)
    val tabs = remember {
        listOf(
            BottomNavTab(Routes.HOME, "कक्षा/Home", Icons.Rounded.Home),
            BottomNavTab(Routes.VOICE_CLASSROOM, "संवाद/Voice", Icons.Rounded.RecordVoiceOver),
            BottomNavTab(Routes.SHEETS, "पाठ/Sheets", Icons.Rounded.Description),
            BottomNavTab(Routes.SAVED, "संग्रह/Saved", Icons.Rounded.Backpack)
        )
    }

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.VOICE_CLASSROOM, Routes.SHEETS, Routes.SAVED)

    fun switchTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        containerColor = SoftWarmCream,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = CrispWhite) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (tab.route == Routes.SAVED) backpackSubTab = 0
                                switchTab(tab.route)
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = DeepForestTeal,
                                selectedTextColor = DeepForestTeal,
                                indicatorColor = TealContainer,
                                unselectedIconColor = InkSecondary,
                                unselectedTextColor = InkSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    viewModel = homeViewModel,
                    onOpenVoiceClassroom = { switchTab(Routes.VOICE_CLASSROOM) },
                    onOpenPictureBoard = { navController.navigate(Routes.PICTURE_BOARD) },
                    onOpenStudentPulse = { navController.navigate(Routes.STUDENT_PULSE) },
                    onOpenWorksheetStudio = { switchTab(Routes.SHEETS) },
                    onOpenTranslate = { navController.navigate(Routes.SPEAK) },
                    onOpenCameraScanner = { navController.navigate(Routes.SCANNER) },
                    onOpenFlashcards = { navController.navigate(Routes.FLASHCARDS) },
                    onOpenWorksheetPlay = { id -> navController.navigate(Routes.play(id)) },
                    onOpenVillageWordbook = { navController.navigate(Routes.VILLAGE_WORDBOOK) }
                )
            }

            composable(Routes.VOICE_CLASSROOM) {
                VoiceClassroomScreen(
                    viewModel = voiceClassroomViewModel,
                    onBack = null
                )
            }

            composable(Routes.PICTURE_BOARD) {
                PictureNumberBoardScreen(
                    viewModel = classroomBoardViewModel,
                    onBack = { navController.popBackStack() },
                    onOpenFlashcards = { navController.navigate(Routes.FLASHCARDS) }
                )
            }

            composable(Routes.STUDENT_PULSE) {
                StudentPulseScreen(
                    viewModel = classroomBoardViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SHEETS) {
                WorksheetCreatorScreen(
                    viewModel = worksheetViewModel,
                    onOpenCameraScanner = { navController.navigate(Routes.SCANNER) },
                    onWorksheetReady = { id -> navController.navigate(Routes.play(id)) }
                )
            }

            composable(Routes.SPEAK) {
                TranslateScreen(
                    viewModel = translateViewModel,
                    onOpenCameraScanner = { navController.navigate(Routes.SCANNER) },
                    onSendToWorksheetCreator = { text, lang ->
                        worksheetViewModel.applyScannedTextToCreator(text, lang)
                        switchTab(Routes.SHEETS)
                    }
                )
            }

            composable(Routes.SAVED) {
                BackpackScreen(
                    viewModel = backpackViewModel,
                    initialSubTab = backpackSubTab,
                    onOpenWorksheetPlay = { id -> navController.navigate(Routes.play(id)) },
                    onOpenFlashcards = { navController.navigate(Routes.FLASHCARDS) },
                    onOpenVillageWordbook = { navController.navigate(Routes.VILLAGE_WORDBOOK) }
                )
            }

            composable(
                route = Routes.PLAY,
                arguments = listOf(navArgument("sheetId") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("sheetId") ?: 0L
                WorksheetPlayScreen(
                    sheetId = id,
                    viewModel = worksheetViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SCANNER) {
                TextbookScannerScreen(
                    onBack = { navController.popBackStack() },
                    onSendToWorksheet = { text, lang ->
                        worksheetViewModel.applyScannedTextToCreator(text, lang)
                        navController.popBackStack()
                        switchTab(Routes.SHEETS)
                    },
                    onSendToTranslate = { text, lang ->
                        translateViewModel.applyScannedText(text, lang)
                        navController.popBackStack()
                        navController.navigate(Routes.SPEAK)
                    }
                )
            }

            composable(Routes.FLASHCARDS) {
                FlashcardsScreen(
                    viewModel = backpackViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.VILLAGE_WORDBOOK) {
                VillageWordbookScreen(
                    viewModel = backpackViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
