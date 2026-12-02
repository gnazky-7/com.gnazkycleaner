@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gnazkycleaner.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.gnazkycleaner.R
import com.gnazkycleaner.ui.components.*
import com.gnazkycleaner.ui.theme.*
import com.gnazkycleaner.ui.navigation.*
import com.gnazkycleaner.model.*
import com.gnazkycleaner.ui.viewmodel.SmartCleanViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun ScanResultsScreen(
    onNavigateBack: () -> Unit,
    junkFiles: List<JunkFile>,
    totalSize: Long,
    smartCleanViewModel: SmartCleanViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    var showConfirmDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TopAppBar(
            title = {
                Text(text = "Scan Results", style = MaterialTheme.typography.titleLarge, color = Color.White)
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Scan Complete", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Found ${junkFiles.size} items totaling ${formatBytes(totalSize)}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val isAll = junkFiles.all { smartCleanViewModel.selectedPaths.contains(it.path) }
            TextButton(onClick = {
                if (isAll) smartCleanViewModel.selectNone() else smartCleanViewModel.selectAll()
            }) {
                Text(text = if (isAll) "Select None" else "Select All")
            }
            Text(text = "${smartCleanViewModel.selectedCount} selected", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            items(items = junkFiles, key = { it.path }) { item ->
                val isSelected = smartCleanViewModel.selectedPaths.contains(item.path)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp, horizontal = 16.dp)
                        .clickable { smartCleanViewModel.toggleSelection(item.path, !isSelected) }
                ) {
                    Checkbox(
                        checked = isSelected,
                        onCheckedChange = { smartCleanViewModel.toggleSelection(item.path, it) }
                    )
                    Column(modifier = Modifier.weight(1f, fill = false).padding(horizontal = 12.dp)) {
                        Text(text = item.path.split("/").last(), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Text(text = "${String.format("%.2f", item.sizeMB)} MB", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
                Divider(color = ElectricBlue.copy(alpha = 0.1f), modifier = Modifier.fillMaxWidth())
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        PremiumButton(
            text = "Clean Selected (${smartCleanViewModel.selectedCount})",
            onClick = {
                if (smartCleanViewModel.selectedCount > 0) {
                    showConfirmDialog = true
                }
            },
            enabled = smartCleanViewModel.selectedCount > 0,
            color = DangerRed,
            modifier = Modifier.width(260.dp).align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(16.dp))
        CustomOutlinedButton(text = "Back", onClick = onNavigateBack, color = ElectricBlue)

        if (showConfirmDialog) {
            ConfirmDialog(
                onDismiss = { showConfirmDialog = false },
                onConfirm = {
                    showConfirmDialog = false
                    smartCleanViewModel.cleanSelected(confirmed = true)
                },
                onCancel = {
                    showConfirmDialog = false
                    smartCleanViewModel.cleanSelected(confirmed = false)
                },
                fileCount = smartCleanViewModel.selectedCount,
                sizeBytes = smartCleanViewModel.selectedSize
            )
        }

        smartCleanViewModel.lastCleanResult?.let { result ->
            if (result.filesDeleted > 0) {
                Spacer(modifier = Modifier.height(16.dp))
                GlassCard(
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Cleaning Complete", style = MaterialTheme.typography.titleMedium, color = NeonGreen)
                            Text(text = "${result.filesDeleted} files deleted, ${result.mbFreed.toString().take(4)} MB freed", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                        TextButton(onClick = { smartCleanViewModel.lastCleanResult = null }) {
                            Text(text = "Dismiss")
                        }
                    }
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    val mb = bytes / 1024f / 1024f
    return if (mb > 1024) "${String.format("%.2f", mb / 1024f)} GB" else "${String.format("%.2f", mb)} MB"
}
