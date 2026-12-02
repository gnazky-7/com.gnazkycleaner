package com.gnazkycleaner.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.gnazkycleaner.ui.screens.*
import com.gnazkycleaner.ui.theme.*
import com.gnazkycleaner.data.repository.DefaultCleanRepository
import com.gnazkycleaner.data.repository.DefaultHistoryRepository
import com.gnazkycleaner.data.repository.DefaultLocaleRepository
import com.gnazkycleaner.data.repository.DefaultMemoryRepository
import com.gnazkycleaner.data.repository.DefaultStorageRepository
import com.gnazkycleaner.ui.viewmodel.HistoryViewModel
import com.gnazkycleaner.ui.viewmodel.HomeViewModel
import com.gnazkycleaner.ui.viewmodel.LargeDuplicateViewModel
import com.gnazkycleaner.ui.viewmodel.RamOptimizerViewModel
import com.gnazkycleaner.ui.viewmodel.SettingsViewModel
import com.gnazkycleaner.ui.viewmodel.SmartCleanViewModel
import com.gnazkycleaner.ui.viewmodel.StorageAnalyzerViewModel

enum class Screen {
    Splash,
    Home,
    SmartClean,
    ScanResults,
    RamOptimizer,
    StorageAnalyzer,
    LargeDuplicate,
    DuplicateFiles,
    History,
    Settings
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current

    val storageRepository = remember { DefaultStorageRepository(context) }
    val memoryRepository = remember { DefaultMemoryRepository(context) }
    val cleanRepository = remember { DefaultCleanRepository(context) }
    val historyRepository = remember { DefaultHistoryRepository(context) }
    val localeRepository = remember { DefaultLocaleRepository(context) }

    val homeViewModel = remember { HomeViewModel(storageRepository, memoryRepository) }
    val smartCleanViewModel = remember { SmartCleanViewModel(cleanRepository) }
    val ramViewModel = remember { RamOptimizerViewModel(memoryRepository) }
    val storageViewModel = remember { StorageAnalyzerViewModel(storageRepository) }
    val largeDuplicateViewModel = remember { LargeDuplicateViewModel(cleanRepository) }
    val historyViewModel = remember { HistoryViewModel(historyRepository) }
    val settingsViewModel = remember { SettingsViewModel(localeRepository) }

    var screen by remember { mutableStateOf(Screen.Splash) }

    when (screen) {
        Screen.Splash -> SplashScreen(onComplete = { screen = Screen.Home })
        else -> Scaffold(
            bottomBar = {
                BottomNav(
                    currentScreen = screen,
                    onScreenSelected = { screen = it }
                )
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                when (screen) {
                    Screen.Home -> HomeScreen(onNavigate = { screen = it }, homeViewModel = homeViewModel)
                    Screen.SmartClean -> SmartCleanScreen(onNavigateBack = { screen = Screen.Home }, smartCleanViewModel = smartCleanViewModel)
                    Screen.ScanResults -> ScanResultsScreen(
                        onNavigateBack = { screen = Screen.Home },
                        junkFiles = emptyList(),
                        totalSize = 0L,
                        smartCleanViewModel = smartCleanViewModel
                    )
                    Screen.RamOptimizer -> RamOptimizerScreen(onNavigateBack = { screen = Screen.Home }, ramViewModel = ramViewModel)
                    Screen.StorageAnalyzer -> StorageAnalyzerScreen(onNavigateBack = { screen = Screen.Home }, storageViewModel = storageViewModel)
                    Screen.LargeDuplicate -> LargeDuplicateScreen(onNavigateBack = { screen = Screen.Home }, largeDuplicateViewModel = largeDuplicateViewModel)
                    Screen.DuplicateFiles -> DuplicateFilesScreen(onNavigateBack = { screen = Screen.Home })
                    Screen.History -> HistoryScreen(onNavigateBack = { screen = Screen.Home }, historyViewModel = historyViewModel)
                    Screen.Settings -> SettingsScreen(onNavigateBack = { screen = Screen.Home }, settingsViewModel = settingsViewModel)
                    Screen.Splash -> {}
                }
            }
        }
    }
}

@Composable
fun BottomNav(
    currentScreen: Screen,
    onScreenSelected: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
            .height(72.dp)
    ) {
        Divider(color = ElectricBlue.copy(alpha = 0.2f), thickness = 1.dp)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                icon = Icons.Filled.Home,
                label = "Home",
                selected = currentScreen == Screen.Home,
                onClick = { onScreenSelected(Screen.Home) }
            )
            NavItem(
                icon = Icons.Filled.CleaningServices,
                label = "Clean",
                selected = currentScreen == Screen.SmartClean,
                onClick = { onScreenSelected(Screen.SmartClean) }
            )
            NavItem(
                icon = Icons.Filled.Memory,
                label = "RAM",
                selected = currentScreen == Screen.RamOptimizer,
                onClick = { onScreenSelected(Screen.RamOptimizer) }
            )
            NavItem(
                icon = Icons.Filled.Storage,
                label = "Storage",
                selected = currentScreen == Screen.StorageAnalyzer,
                onClick = { onScreenSelected(Screen.StorageAnalyzer) }
            )
            NavItem(
                icon = Icons.Filled.Settings,
                label = "Settings",
                selected = currentScreen == Screen.Settings,
                onClick = { onScreenSelected(Screen.Settings) }
            )
        }
    }
}

@Composable
private fun NavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable { onClick() }
            .size(56.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) NeonGreen else ElectricBlue.copy(alpha = 0.6f),
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (selected) NeonGreen else ElectricBlue.copy(alpha = 0.6f),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}
