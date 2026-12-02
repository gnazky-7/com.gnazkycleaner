@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gnazkycleaner.ui.screens

import kotlin.math.min

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.gnazkycleaner.ui.components.*
import com.gnazkycleaner.ui.theme.*
import com.gnazkycleaner.ui.navigation.*
import com.gnazkycleaner.data.repository.CleanRepository
import com.gnazkycleaner.model.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gnazkycleaner.ui.viewmodel.LargeDuplicateViewModel
import kotlinx.coroutines.launch

@Composable
fun LargeDuplicateScreen(
    onNavigateBack: () -> Unit,
    largeDuplicateViewModel: LargeDuplicateViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showConfirmDialog by remember { mutableStateOf(false) }
    var filesToDelete by remember { mutableStateOf<List<LargeFileInfo>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TopAppBar(
            title = {
                Text(text = "Large & Duplicate Files", style = MaterialTheme.typography.titleLarge, color = Color.White)
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Space Wasters", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Find large and duplicate files consuming storage", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            TabItem("Large Files", largeDuplicateViewModel.selectedTab == 0) { largeDuplicateViewModel.selectTab(0) }
            TabItem("Duplicate Files", largeDuplicateViewModel.selectedTab == 1) { largeDuplicateViewModel.selectTab(1) }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!largeDuplicateViewModel.isScanning && largeDuplicateViewModel.largeFiles.isEmpty() && largeDuplicateViewModel.duplicateFiles.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "🔍", fontSize = 32.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Tap scan to find files", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(24.dp))
                PremiumButton(
                    text = "Start Smart Scan",
                    onClick = { largeDuplicateViewModel.startScan() },
                    color = NeonGreen,
                    modifier = Modifier.width(220.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                if (largeDuplicateViewModel.isScanning) {
                    CircularProgress(
                        progress = largeDuplicateViewModel.scanProgress,
                        size = 120.dp,
                        strokeWidth = 8.dp,
                        color = NeonGreen
                    ) { p ->
                        Text(text = "${(p * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = NeonGreen)
                    }
                }
                largeDuplicateViewModel.errorMessage?.let { error ->
                    Text(text = error, style = MaterialTheme.typography.bodyMedium, color = DangerRed, modifier = Modifier.padding(horizontal = 16.dp))
                }
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = if (largeDuplicateViewModel.selectedTab == 0) "Large Files (${largeDuplicateViewModel.largeFiles.size})" else "Duplicate Groups (${largeDuplicateViewModel.duplicateFiles.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    if (largeDuplicateViewModel.selectedTab == 0) {
                        items(items = largeDuplicateViewModel.largeFiles, key = { it.path }) { item ->
                            val isSel = largeDuplicateViewModel.isSelected(item.path)
                            LargeFileRow(
                                item = item,
                                isSelected = isSel,
                                onToggle = { largeDuplicateViewModel.toggleSelection(item.path) }
                            )
                        }
                    } else {
                        items(items = largeDuplicateViewModel.duplicateFiles, key = { it.hash }) { group ->
                            DuplicateGroupRow(
                                group = group,
                                selectedPaths = largeDuplicateViewModel.selectedPaths,
                                onToggle = { path -> largeDuplicateViewModel.toggleSelection(path) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (largeDuplicateViewModel.selectedCount > 0) {
                    PremiumButton(
                        text = "Delete Selected (${largeDuplicateViewModel.selectedCount})",
                        onClick = {
                            filesToDelete = largeDuplicateViewModel.getSelectedFiles()
                            showConfirmDialog = true
                        },
                        color = DangerRed,
                        modifier = Modifier.width(280.dp).align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                CustomOutlinedButton(
                    text = "Rescan",
                    onClick = { largeDuplicateViewModel.startScan() },
                    color = ElectricBlue
                )
            }
        }
    }

    // Confirmation dialog before deletion
    if (showConfirmDialog) {
        ConfirmDialog(
            onDismiss = { showConfirmDialog = false },
            onConfirm = {
                showConfirmDialog = false
                scope.launch {
                    val result = largeDuplicateViewModel.deleteSelectedFiles(filesToDelete)
                    largeDuplicateViewModel.setLastResult(result)
                }
            },
            onCancel = { showConfirmDialog = false },
            fileCount = largeDuplicateViewModel.selectedCount,
            sizeBytes = largeDuplicateViewModel.selectedSize
        )
    }

    // Show last clean result
    largeDuplicateViewModel.lastCleanResult?.let { result ->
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
                        Text(text = "${result.filesDeleted} files deleted, ${String.format("%.2f", result.mbFreed)} MB freed", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    TextButton(onClick = { largeDuplicateViewModel.clearLastResult() }) {
                        Text(text = "Dismiss")
                    }
                }
            }
        }
    }
}

@Composable
private fun TabItem(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .height(32.dp)
            .clickable { onClick() }
            .background(
                color = if (selected) NeonGreen else Color.Transparent,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
            )
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else TextSecondary,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun LargeFileRow(
    item: LargeFileInfo,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(
                color = if (isSelected) NeonGreen.copy(alpha = 0.15f) else Color.Transparent
            )
            .clickable { onToggle() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle() }
        )
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(text = item.path.split("/").last(), style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Text(text = item.path, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
            Text(text = "${String.format("%.2f", item.sizeMB)} MB", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
    }
    Divider(color = ElectricBlue.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth())
}

@Composable
private fun DuplicateGroupRow(
    group: DuplicateFile,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .background(Color(0xFF121326))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Hash: ${group.hash.substring(0, min(16, group.hash.length))}...",
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            group.files.forEach { filePath ->
                val isSel = selectedPaths.contains(filePath)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable { onToggle(filePath) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isSel,
                        onCheckedChange = { onToggle(filePath) }
                    )
                    Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(text = filePath.split("/").last(), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text(text = filePath, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
                    }
                    val file = java.io.File(filePath)
                    if (file.exists()) {
                        Text(
                            text = "${String.format("%.2f", file.length() / 1024f / 1024f)} MB",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
                Divider(color = ElectricBlue.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth())
            }
        }
    }
}