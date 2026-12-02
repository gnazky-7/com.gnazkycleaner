@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gnazkycleaner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gnazkycleaner.ui.components.*
import com.gnazkycleaner.ui.theme.*
import com.gnazkycleaner.ui.navigation.*
import com.gnazkycleaner.model.*
import com.gnazkycleaner.ui.viewmodel.RamOptimizerViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.background

@Composable
fun RamOptimizerScreen(
    onNavigateBack: () -> Unit,
    ramViewModel: RamOptimizerViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()

    var loaded by remember { mutableStateOf(false) }
    if (!loaded) {
        loaded = true
        ramViewModel.loadData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TopAppBar(
            title = {
                Text(text = "RAM Optimizer", style = MaterialTheme.typography.titleLarge, color = Color.White)
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Memory Optimization", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Safe memory cleanup supported by Android", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(24.dp))

        CircularProgress(
            progress = ramViewModel.progress,
            size = 180.dp,
            strokeWidth = 12.dp,
            color = ElectricBlue,
            backgroundColor = ElectricBlue.copy(alpha = 0.15f)
        ) { p ->
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "${(p * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium, color = ElectricBlue)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Memory freed: ${formatBytes(ramViewModel.freed)}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        }

        ramViewModel.error?.let { error ->
            Text(text = error, style = MaterialTheme.typography.bodyMedium, color = DangerRed, modifier = Modifier.padding(horizontal = 16.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        ramViewModel.memoryInfo?.let { mem ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatCardLike(
                    title = "Total RAM",
                    value = "${String.format("%.1f", mem.totalMB)} MB",
                    subtitle = "Device memory",
                    color = ElectricBlue
                )
                StatCardLike(
                    title = "Used RAM",
                    value = "${String.format("%.1f", mem.usedMB)} MB",
                    subtitle = "${mem.usedPercent.toInt()}% in use",
                    color = WarningAmber
                )
                StatCardLike(
                    title = "Available RAM",
                    value = "${String.format("%.1f", mem.availableMB)} MB",
                    subtitle = "Free for apps",
                    color = NeonGreen
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        PremiumButton(
            text = if (ramViewModel.isOptimizing) "Optimizing..." else "Optimize Memory",
            onClick = {
                if (!ramViewModel.isOptimizing) {
                    ramViewModel.optimize()
                }
            },
            color = NeonGreen,
            modifier = Modifier.width(240.dp).align(Alignment.CenterHorizontally),
            enabled = !ramViewModel.isOptimizing
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Note: Android manages memory automatically. This safely clears the app's own caches and suggests system trim. It does not force-kill other apps' processes.",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

private fun formatBytes(bytes: Long): String {
    val mb = bytes / 1024f / 1024f
    return if (mb > 1024) "${String.format("%.2f", mb / 1024f)} GB" else "${String.format("%.2f", mb)} MB"
}

@Composable
private fun StatCardLike(
    title: String,
    value: String,
    subtitle: String,
    color: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(64.dp)
            .background(
                color = Color(0xFF121326),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            modifier = Modifier.weight(1f).padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = color)
        }
        Spacer(modifier = Modifier.width(12.dp))
    }
}
