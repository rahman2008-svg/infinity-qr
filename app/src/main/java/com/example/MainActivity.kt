package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MainViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core Constructor Injection for our MainViewModel without Hilt complexity
        val app = application as InfinityQrApplication
        val viewModel: MainViewModel by viewModels {
            MainViewModelFactory(
                scanRepository = app.container.scanRepository,
                myQrRepository = app.container.myQrRepository,
                settingsManager = app.container.settingsManager
            )
        }

        setContent {
            // Collect User Preferences Flows
            val themeState by viewModel.theme.collectAsStateWithLifecycle()
            val dynamicColorState by viewModel.dynamicColor.collectAsStateWithLifecycle()
            val soundState by viewModel.soundEnabled.collectAsStateWithLifecycle()
            val vibrationState by viewModel.vibrationEnabled.collectAsStateWithLifecycle()
            val autoCopyState by viewModel.autoCopy.collectAsStateWithLifecycle()
            val autoOpenLinkState by viewModel.autoOpenLink.collectAsStateWithLifecycle()
            val autoSaveState by viewModel.autoSave.collectAsStateWithLifecycle()

            // Collect Local Room Databases lists
            val historyList by viewModel.scanHistory.collectAsStateWithLifecycle()
            val favoritesList by viewModel.favorites.collectAsStateWithLifecycle()
            val myQrCodesList by viewModel.myQrCodes.collectAsStateWithLifecycle()
            val foldersList by viewModel.myQrFolders.collectAsStateWithLifecycle()

            MyApplicationTheme(
                themeMode = themeState,
                dynamicColor = dynamicColorState
            ) {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home"
                    ) {
                        // 1. HOME SCREEN / CENTRAL DASHBOARD
                        composable("home") {
                            HomeScreen(
                                historyCount = historyList.size,
                                favoritesCount = favoritesList.size,
                                myQrCount = myQrCodesList.size,
                                onNavigate = { route -> navController.navigate(route) }
                            )
                        }

                        // 2. CAMERA SCANNERS (QR OR BARCODE)
                        composable(
                            route = "scanner/{type}",
                            arguments = listOf(navArgument("type") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val type = backStackEntry.arguments?.getString("type") ?: "qr"
                            ScannerScreen(
                                scannerType = type,
                                isContinuous = false, // Individual scanner
                                onResultScanned = { content, typeKey, formatKey ->
                                    viewModel.insertScanHistory(content, typeKey, formatKey)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 3. QR / BARCODE GENERATORS (QR OR BARCODE)
                        composable(
                            route = "generator/{mode}",
                            arguments = listOf(navArgument("mode") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val mode = backStackEntry.arguments?.getString("mode") ?: "qr"
                            GeneratorScreen(
                                mode = mode,
                                onSaveCode = { title, content, typeKey, formatKey, folder ->
                                    viewModel.saveMyQr(title, content, typeKey, formatKey, folder)
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 4. MY SAVED FOLDERS
                        composable("my_qr") {
                            MyQrScreen(
                                savedCodes = myQrCodesList,
                                folders = foldersList,
                                onUpdateCode = { updated -> viewModel.updateMyQr(updated) },
                                onDeleteCode = { deleted -> viewModel.deleteMyQr(deleted) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 5. SCAN HISTORY LOG
                        composable("history") {
                            HistoryScreen(
                                historyList = historyList,
                                onToggleFavorite = { item -> viewModel.toggleFavorite(item) },
                                onDeleteScan = { item -> viewModel.deleteScan(item) },
                                onDeleteMultiple = { list -> viewModel.deleteMultipleScans(list) },
                                onClearAll = { viewModel.clearAllHistory() },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 6. FAVORITE SCAN LOGS
                        composable("favorites") {
                            FavoritesScreen(
                                favoritesList = favoritesList,
                                onToggleFavorite = { item -> viewModel.toggleFavorite(item) },
                                onDeleteScan = { item -> viewModel.deleteScan(item) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 7. INTERACTIVE DOCUMENT SCANNER & OCR
                        composable("doc_scanner") {
                            DocumentScannerScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 8. SECURITY AUDITING & VALIDATION TOOLS
                        composable("tools") {
                            ToolsScreen(
                                historyList = historyList,
                                onDeleteScanById = { id -> viewModel.deleteScanById(id) },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 9. APP SETTINGS & ABOUT SECTION
                        composable("settings") {
                            SettingsScreen(
                                themeMode = themeState,
                                dynamicColor = dynamicColorState,
                                sound = soundState,
                                vibration = vibrationState,
                                autoCopy = autoCopyState,
                                autoOpenLink = autoOpenLinkState,
                                autoSave = autoSaveState,
                                onThemeChange = { mode -> viewModel.setTheme(mode) },
                                onDynamicColorChange = { enabled -> viewModel.setDynamicColor(enabled) },
                                onSoundChange = { enabled -> viewModel.setSoundEnabled(enabled) },
                                onVibrationChange = { enabled -> viewModel.setVibrationEnabled(enabled) },
                                onAutoCopyChange = { enabled -> viewModel.setAutoCopy(enabled) },
                                onAutoOpenLinkChange = { enabled -> viewModel.setAutoOpenLink(enabled) },
                                onAutoSaveChange = { enabled -> viewModel.setAutoSave(enabled) },
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
