@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gnazkycleaner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import com.gnazkycleaner.model.CleaningHistoryItem
import com.gnazkycleaner.ui.viewmodel.HistoryViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import androidx.compose.foundation.background

@Composable
fun HistoryScreen(
    onNavigateBack: () -> Unit,
    historyViewModel: HistoryViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()

    var loaded by remember { mutableStateOf(false) }
    if (!loaded) {
        loaded = true
        historyViewModel.load()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        TopAppBar(
            title = {
                Text(text = "Cleaning History", style = MaterialTheme.typography.titleLarge, color = Color.White)
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        Spacer(modifier = Modifier.height(8.dp))

        val state by historyViewModel.uiState.collectAsState()

        if (state.loading) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "📜", fontSize = 32.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Loading...", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
        } else if (state.items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "📜", fontSize = 32.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "No cleaning history yet", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Text(text = "Run a clean to see records here", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
        } else {
            Text(text = "Past Cleaning Operations", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                items(items = state.items, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .background(
                                color = Color(0xFF121326),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f, fill = false)) {
                            Text(text = item.type, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            val mins = (System.currentTimeMillis() - item.timestamp) / 1000 / 60
                            Text(
                                text = when {
                                    mins < 1 -> "Just now"
                                    mins < 60 -> "$mins min ago"
                                    mins < 1440 -> "${mins / 60} h ago"
                                    else -> "${mins / 1440} d ago"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Row(
                            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val mb = item.bytesFreed / 1024f / 1024f
                            Text(text = "${String.format("%.2f", mb)} MB", style = MaterialTheme.typography.bodyMedium, color = NeonGreen)
                            Text(text = "(${item.filesCount} files)", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            PremiumButton(
                text = "Clear History",
                onClick = {
                    historyViewModel.clear()
                },
                color = DangerRed,
                modifier = Modifier.width(200.dp).align(Alignment.CenterHorizontally)
            )
        }

        state.error?.let { error ->
            Text(text = error, style = MaterialTheme.typography.bodyMedium, color = DangerRed, modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}
