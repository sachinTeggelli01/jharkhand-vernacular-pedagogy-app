package com.teamlearner.vernacularapp.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Translate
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
import com.teamlearner.vernacularapp.ui.screens.TextbookScannerScreen
import com.teamlearner.vernacularapp.ui.screens.TranslateScreen
import com.teamlearner.vernacularapp.ui.screens.VillageWordbookScreen
import com.teamlearner.vernacularapp.ui.screens.WorksheetCreatorScreen
import com.teamlearner.vernacularapp.ui.screens.WorksheetPlayScreen
import com.teamlearner.vernacularapp.ui.theme.CrispWhite
import com.teamlearner.vernacularapp.ui.theme.DeepForestTeal
import com.teamlearner.vernacularapp.ui.theme.InkSecondary
import com.teamlearner.vernacularapp.ui.theme.SoftWarmCream
import com.teamlearner.vernacularapp.ui.theme.TealContainer
import com.teamlearner.vernacularapp.viewmodel.BackpackViewModel
import com.teamlearner.vernacularapp.viewmodel.HomeViewModel
import com.teamlearner.vernacularapp.viewmodel.TranslateViewModel
import com.teamlearner.vernacularapp.viewmodel.WorksheetViewModel

object Routes {
    const val HOME = "home"
    const val SHEETS = "sheets"
    const val SPEAK = "speak"
    const val SAVED = "saved"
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

    var backpackSubTab by remember { mutableIntStateOf(0) }

    val tabs = remember {
        listOf(
            BottomNavTab(Routes.HOME, "Learn", Icons.Rounded.Home),
            BottomNavTab(Routes.SHEETS, "Sheets", Icons.Rounded.Description),
            BottomNavTab(Routes.SPEAK, "Translate", Icons.Rounded.Translate),
            BottomNavTab(Routes.SAVED, "Saved", Icons.Rounded.Backpack)
        )
    }

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = currentRoute in setOf(Routes.HOME, Routes.SHEETS, Routes.SPEAK, Routes.SAVED)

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
                            label = { Text(tab.label) },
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
                    onOpenWorksheetStudio = { switchTab(Routes.SHEETS) },
                    onOpenTranslate = { switchTab(Routes.SPEAK) },
                    onOpenCameraScanner = { navController.navigate(Routes.SCANNER) },
                    onOpenFlashcards = { navController.navigate(Routes.FLASHCARDS) },
                    onOpenWorksheetPlay = { id -> navController.navigate(Routes.play(id)) },
                    onOpenVillageWordbook = { navController.navigate(Routes.VILLAGE_WORDBOOK) }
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
                        switchTab(Routes.SPEAK)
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
