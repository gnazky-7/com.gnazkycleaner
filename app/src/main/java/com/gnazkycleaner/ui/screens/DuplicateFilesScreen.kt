@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gnazkycleaner.ui.screens

import android.os.Environment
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gnazkycleaner.ui.components.*
import com.gnazkycleaner.ui.theme.*
import com.gnazkycleaner.ui.navigation.*
import com.gnazkycleaner.utils.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

@Composable
fun DuplicateFilesScreen(
    onNavigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var duplicateGroups by remember { mutableStateOf<List<DuplicateGroup>>(emptyList()) }
    var selected by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var scanning by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val selectedCount = selected.count { it.value }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TopAppBar(
            title = {
                Text(text = "Duplicate Files", style = MaterialTheme.typography.titleLarge, color = Color.White)
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(text = "Find Duplicate Files", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Uses SHA-256 hashing to find identical files", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(16.dp))

        if (!scanning && duplicateGroups.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "🔄", fontSize = 32.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Tap scan to find duplicate files", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(24.dp))
                PremiumButton(
                    text = "Scan for Duplicates",
                    onClick = {
                        scanning = true
                        progress = 0f
                        scope.launch {
                            try {
                                for (i in 1..50) { delay(20); progress = i / 100f }
                                val groups = withContext(Dispatchers.IO) {
                                    findDuplicateFiles()
                                }
                                duplicateGroups = groups
                                selected = mapOf()
                                scanning = false
                                progress = 1f
                                errorMessage = null
                            } catch (e: Exception) {
                                scanning = false
                                progress = 1f
                                errorMessage = "Scan failed: ${e.message}"
                            }
                        }
                    },
                    color = NeonGreen,
                    modifier = Modifier.width(220.dp)
                )
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                if (scanning) {
                    CircularProgress(progress = progress, size = 120.dp, strokeWidth = 8.dp, color = NeonGreen) { p ->
                        Text(text = "${(p * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = NeonGreen)
                    }
                }
                errorMessage?.let { error ->
                    Text(text = error, style = MaterialTheme.typography.bodyMedium, color = DangerRed, modifier = Modifier.padding(horizontal = 16.dp))
                }
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Duplicate Groups: ${duplicateGroups.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp)
                ) {
                    items(items = duplicateGroups, key = { it.hash }) { group ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                                .background(Color(0xFF121326))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Hash: ${group.hash.substring(0, 16)}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Column(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                group.files.forEach { filePath ->
                                    val isSel = selected[filePath] == true
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clickable { selected = selected + (filePath to !isSel) },
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isSel,
                                            onCheckedChange = { selected = selected + (filePath to it) }
                                        )
                                        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                            Text(text = filePath.split("/").last(), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                            Text(text = filePath, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 1)
                                        }
                                        val file = File(filePath)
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
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (selectedCount > 0) {
                    PremiumButton(
                        text = "Delete Selected ($selectedCount)",
                        onClick = { confirmDelete = true },
                        color = DangerRed,
                        modifier = Modifier.width(260.dp).align(Alignment.CenterHorizontally)
                    )
                }

                // Confirmation dialog before deletion (never delete without explicit confirmation)
                if (confirmDelete) {
                    AlertDialog(
                        onDismissRequest = { confirmDelete = false },
                        confirmButton = {
                            TextButton(onClick = {
                                confirmDelete = false
                                val toDelete = selected.filter { it.value }.keys.toList()
                                var deleted = 0
                                var freed = 0L
                                for (path in toDelete) {
                                    val file = File(path)
                                    if (file.exists() && file.delete()) {
                                        deleted++
                                        freed += file.length()
                                    }
                                }
                                duplicateGroups = duplicateGroups.map { group ->
                                    group.copy(files = group.files.filterNot { toDelete.contains(it) })
                                }.filter { it.files.size > 1 }
                                selected = mapOf()
                            }) {
                                Text(text = "Delete", style = MaterialTheme.typography.labelLarge.copy(color = DangerRed))
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { confirmDelete = false }) {
                                Text(text = "Cancel", style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary))
                            }
                        },
                        title = {
                            Text(text = "Confirm Delete", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        },
                        text = {
                            Text(
                                text = "Are you sure you want to delete $selectedCount duplicate file(s)? This cannot be undone.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                CustomOutlinedButton(text = "Rescan", onClick = {
                    scanning = true
                    progress = 0f
                    scope.launch {
                        try {
                            for (i in 1..50) { delay(20); progress = i / 100f }
                            val groups = withContext(Dispatchers.IO) {
                                findDuplicateFiles()
                            }
                            duplicateGroups = groups
                            selected = mapOf()
                            scanning = false
                            progress = 1f
                            errorMessage = null
                        } catch (e: Exception) {
                            scanning = false
                            progress = 1f
                            errorMessage = "Scan failed: ${e.message}"
                        }
                    }
                }, color = ElectricBlue)
            }
        }
    }
}

private data class DuplicateGroup(val hash: String, val files: List<String>)

/**
 * Finds duplicate files using SHA-256 hashing.
 * Scans common directories for files > 1MB and groups identical files by hash.
 * Safety: Never deletes personal files without explicit user confirmation.
 */
private suspend fun findDuplicateFiles(): List<DuplicateGroup> = withContext(Dispatchers.IO) {
    val hashToFiles = mutableMapOf<String, MutableList<String>>()
    val roots = listOf(
        Environment.getExternalStorageDirectory(),
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    ).filter { it.exists() && it.isDirectory }

    for (root in roots) {
        collectFilesForHashing(root, hashToFiles, 0)
    }

    hashToFiles
        .filter { it.value.size > 1 }
        .map { (hash, files) -> DuplicateGroup(hash, files.sorted()) }
        .sortedByDescending { it.files.size }
}

private suspend fun collectFilesForHashing(dir: File, hashToFiles: MutableMap<String, MutableList<String>>, depth: Int) {
    if (depth > 4) return
    try {
        val list = dir.listFiles() ?: return
        for (f in list) {
            if (f.isDirectory) {
                collectFilesForHashing(f, hashToFiles, depth + 1)
            } else if (f.isFile && f.canRead() && f.length() > 1024 * 1024) {
                try {
                    val hash = computeFileHash(f.absolutePath)
                    hashToFiles.getOrPut(hash) { mutableListOf() }.add(f.absolutePath)
                } catch (e: Exception) {
                    // skip files that can't be hashed
                }
            }
        }
    } catch (e: Exception) {
        // skip inaccessible dirs
    }
}

private suspend fun computeFileHash(path: String): String = withContext(Dispatchers.IO) {
    val digest = MessageDigest.getInstance("SHA-256")
    File(path).inputStream().use { input ->
        val buffer = ByteArray(8192)
        var read: Int
        while (input.read(buffer).also { read = it } != -1) {
            digest.update(buffer, 0, read)
        }
    }
    digest.digest().joinToString("") { "%02x".format(it) }
}
