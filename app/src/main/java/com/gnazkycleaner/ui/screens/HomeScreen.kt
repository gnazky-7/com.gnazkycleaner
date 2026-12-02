@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gnazkycleaner.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import com.gnazkycleaner.R
import com.gnazkycleaner.ui.components.*
import com.gnazkycleaner.ui.theme.*
import com.gnazkycleaner.ui.navigation.*
import com.gnazkycleaner.model.*
import com.gnazkycleaner.ui.viewmodel.HomeViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    onNavigate: (Screen) -> Unit,
    homeViewModel: HomeViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Load data on first composition
    var loaded by remember { mutableStateOf(false) }
    if (!loaded) {
        loaded = true
        homeViewModel.loadData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TopAppBar(
            title = {
                Text(
                    text = stringResource(id = R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            },
            actions = {
                IconButton(onClick = { homeViewModel.refresh() }) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh",
                        tint = ElectricBlue
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Welcome back", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
        Text(text = "Ready to clean?", style = MaterialTheme.typography.headlineMedium.copy(color = Color.White, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(24.dp))

        // Mini stat cards with real-time data
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MiniStatCard("Storage Used", "${String.format("%.1f", homeViewModel.storageInfo?.usedGB ?: 0f)} GB", ElectricBlue)
            MiniStatCard("RAM Used", "${String.format("%.1f", homeViewModel.memoryInfo?.usedMB ?: 0f)} MB", NeonGreen)
            MiniStatCard("Storage Free", "${String.format("%.1f", homeViewModel.storageInfo?.freeGB ?: 0f)} GB", WarningAmber)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // One Tap Clean Card with progress ring
        GlassCard(
            modifier = Modifier.fillMaxWidth().height(180.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = homeViewModel.storageInfo?.usedPercent?.div(100f) ?: 0f,
                        modifier = Modifier.size(64.dp),
                        strokeWidth = 6.dp,
                        color = NeonGreen,
                        trackColor = ElectricBlue.copy(alpha = 0.15f)
                    )
                    Icon(
                        imageVector = Icons.Filled.CleaningServices,
                        contentDescription = "Clean",
                        tint = NeonGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "One Tap Clean", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Scan and clean junk files with one tap", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            PremiumButton(text = "Clean Now", onClick = { onNavigate(Screen.SmartClean) }, modifier = Modifier.weight(1f), color = NeonGreen)
            PremiumButton(text = "Smart Scan", onClick = { onNavigate(Screen.SmartClean) }, modifier = Modifier.weight(1f).padding(start = 12.dp), color = ElectricBlue)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Feature cards with Material Icons
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ActionChipBox("RAM Optimizer", "Free up memory", Icons.Filled.Memory, ElectricBlue, { onNavigate(Screen.RamOptimizer) })
            ActionChipBox("Storage Analyzer", "Analyze disk usage", Icons.Filled.Storage, WarningAmber, { onNavigate(Screen.StorageAnalyzer) })
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ActionChipBox("Large & Duplicate Files", "Find space wasters", Icons.Filled.Folder, DangerRed, { onNavigate(Screen.LargeDuplicate) })
            ActionChipBox("Cleaning History", "Past operations", Icons.Filled.History, TextMuted, { onNavigate(Screen.History) })
            ActionChipBox("Settings", "App settings", Icons.Filled.Settings, ElectricBlue, { onNavigate(Screen.Settings) })
        }

        homeViewModel.error?.let { error ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = error, style = MaterialTheme.typography.bodyMedium, color = DangerRed, modifier = Modifier.padding(horizontal = 16.dp))
        }

        // Loading indicator
        if (homeViewModel.loading) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    color = NeonGreen,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniStatCard(title: String, value: String, color: Color) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 6.dp)
            .height(90.dp)
            .background(
                color = Color(0xFF121326),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            )
    ) {
        Text(text = title, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = colorToHex(color), style = MaterialTheme.typography.bodySmall, color = color)
    }
}

@Composable
private fun ActionChipBox(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth().height(110.dp).clickable { onClick() }
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = color,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}