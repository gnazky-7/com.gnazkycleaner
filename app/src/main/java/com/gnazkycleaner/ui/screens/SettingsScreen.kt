@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gnazkycleaner.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.gnazkycleaner.R
import com.gnazkycleaner.ui.components.*
import com.gnazkycleaner.ui.theme.*
import com.gnazkycleaner.ui.navigation.*
import com.gnazkycleaner.utils.*
import com.gnazkycleaner.ui.viewmodel.SettingsViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    settingsViewModel: SettingsViewModel = viewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var loaded by remember { mutableStateOf(false) }
    if (!loaded) {
        loaded = true
        // ViewModel loads locale in init
    }

    var languageMenuExpanded by remember { mutableStateOf(false) }
    var storagePermission by remember { mutableStateOf(PermissionUtils.hasStoragePermission(context)) }
    var darkTheme by remember { mutableStateOf(true) }

    val locale by settingsViewModel.currentLocale.collectAsState()
    val isRtl by settingsViewModel.isRtl.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .verticalScroll(rememberScrollState())
    ) {
        TopAppBar(
            title = {
                Text(text = stringResource(id = R.string.settings), style = MaterialTheme.typography.titleLarge, color = Color.White)
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )
        Spacer(modifier = Modifier.height(8.dp))

        SectionTitle(stringResource(id = R.string.premium_design))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Dark Mode", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Spacer(modifier = Modifier.weight(1f))
            Switch(
                checked = darkTheme,
                onCheckedChange = { darkTheme = it },
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle(stringResource(id = R.string.language))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = stringResource(id = R.string.language), style = MaterialTheme.typography.bodyMedium, color = Color.White)
            Spacer(modifier = Modifier.weight(1f))
            Box {
                Row(
                    modifier = Modifier.clickable { languageMenuExpanded = true },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (locale == "ar") "العربية" else "English",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ElectricBlue
                    )
                    Text(text = " ▾", fontSize = 20.sp, color = ElectricBlue)
                }
                DropdownMenu(
                    expanded = languageMenuExpanded,
                    onDismissRequest = { languageMenuExpanded = false },
                    modifier = Modifier.width(140.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text(text = "English", color = if (locale == "en") NeonGreen else Color.White) },
                        onClick = {
                            languageMenuExpanded = false
                            settingsViewModel.changeLocale("en", context)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(text = "العربية", color = if (locale == "ar") NeonGreen else Color.White) },
                        onClick = {
                            languageMenuExpanded = false
                            settingsViewModel.changeLocale("ar", context)
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle(stringResource(id = R.string.permission_storage))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = stringResource(id = R.string.permission_storage), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                Text(text = if (storagePermission) "Granted" else "Not granted", style = MaterialTheme.typography.bodySmall, color = if (storagePermission) NeonGreen else TextMuted)
            }
            PremiumButton(
                text = if (storagePermission) "Granted" else "Grant",
                onClick = { PermissionUtils.requestStoragePermission(context) },
                enabled = !storagePermission,
                color = NeonGreen,
                modifier = Modifier.width(100.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SectionTitle("Device Information")
        DeviceInfoRow("Model", android.os.Build.MODEL)
        DeviceInfoRow("Android Version", "${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})")
        DeviceInfoRow("App Version", "2.0.0")

        Spacer(modifier = Modifier.height(32.dp))

        PremiumButton(
            text = "Restore Defaults",
            onClick = {},
            color = TextMuted,
            modifier = Modifier.width(200.dp).align(Alignment.CenterHorizontally)
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = TextMuted,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun DeviceInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.width(120.dp))
        Divider(color = ElectricBlue.copy(alpha = 0.2f), modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = Color.White)
    }
}
