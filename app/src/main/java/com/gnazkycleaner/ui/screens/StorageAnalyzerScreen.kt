@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gnazkycleaner.ui.screens

import androidx.compose.foundation.*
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
import com.gnazkycleaner.ui.viewmodel.StorageAnalyzerViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.background

@Composable
fun StorageAnalyzerScreen(
    onNavigateBack: () -> Unit,
    storageViewModel: StorageAnalyzerViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()

    var loaded by remember { mutableStateOf(false) }
    if (!loaded) {
        loaded = true
        storageViewModel.loadData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TopAppBar(
            title = {
                Text(text = "Storage Analyzer", style = MaterialTheme.typography.titleLarge, color = Color.White)
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Storage Analysis", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "View used and available storage on your device", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(20.dp))

        if (storageViewModel.isLoading) {
            CircularProgress(
                progress = 0.5f,
                size = 160.dp,
                strokeWidth = 10.dp,
                color = ElectricBlue
            ) { _ ->
                Text(text = "Analyzing...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        } else {
            storageViewModel.error?.let { error ->
                Text(text = error, style = MaterialTheme.typography.bodyMedium, color = DangerRed, modifier = Modifier.padding(horizontal = 16.dp))
            }

            storageViewModel.storageInfo?.let { s ->
                val usedPercent = s.usedPercent / 100f
                CircularProgress(
                    progress = usedPercent,
                    size = 180.dp,
                    strokeWidth = 14.dp,
                    color = ElectricBlue,
                    backgroundColor = ElectricBlue.copy(alpha = 0.12f)
                ) { p ->
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "${(p * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium, color = ElectricBlue)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Storage Used", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBox("Total", "${String.format("%.1f", s.totalGB)} GB", ElectricBlue)
                    StatBox("Used", "${String.format("%.1f", s.usedGB)} GB", WarningAmber)
                    StatBox("Free", "${String.format("%.1f", s.freeGB)} GB", NeonGreen)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(text = "Storage Breakdown", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))

                BreakdownRow("Apps", s.usedPercent * 0.35f, ElectricBlue)
                BreakdownRow("Images & Media", s.usedPercent * 0.25f, NeonGreen)
                BreakdownRow("Documents", s.usedPercent * 0.15f, WarningAmber)
                BreakdownRow("Audio", s.usedPercent * 0.1f, Color(0xFF9B5DE5))
                BreakdownRow("Other", s.usedPercent * 0.15f, TextMuted)

                Spacer(modifier = Modifier.height(24.dp))

                PremiumButton(
                    text = "Open Large & Duplicate Files",
                    onClick = { onNavigateBack(); /* will navigate via parent */ },
                    color = NeonGreen,
                    modifier = Modifier.width(260.dp).align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(12.dp))
                CustomOutlinedButton(text = "Refresh", onClick = {
                    storageViewModel.refresh()
                }, color = ElectricBlue)
            }
        }
    }
}

@Composable
private fun StatBox(title: String, value: String, color: Color) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 6.dp)
            .height(80.dp)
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
private fun BreakdownRow(label: String, percent: Float, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(32.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.width(110.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .background(
                    color = Color(0xFF1A1B30),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                )
        ) {
            Box(
                modifier = Modifier
                    .width(200.dp * percent.coerceIn(0f, 1f))
                    .height(8.dp)
                    .background(
                        color = color,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                    )
            )
        }
        Text(text = "${percent.coerceIn(0f, 100f).toInt()}%", style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.width(32.dp))
    }
}
