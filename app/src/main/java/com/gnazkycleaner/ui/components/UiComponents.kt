package com.gnazkycleaner.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gnazkycleaner.ui.theme.*

fun colorToHex(color: Color): String {
    val r = (color.red * 255).toInt()
    val g = (color.green * 255).toInt()
    val b = (color.blue * 255).toInt()
    return "${r.toString(16).padStart(2, '0')}${g.toString(16).padStart(2, '0')}${b.toString(16).padStart(2, '0')}"
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        color = SurfaceCard.copy(alpha = 0.85f),
        shape = RoundedCornerShape(16.dp),
        content = content
    )
}

@Composable
fun PremiumButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = NeonGreen
) {
    Button(
        onClick = { if (enabled) onClick() },
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (enabled) color else Color(0xFF333333),
            contentColor = Color(0xFF000000),
            disabledContainerColor = Color(0xFF333333)
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

@Composable
fun CustomOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = ElectricBlue,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = color
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(text = text, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: String = "",
    accentColor: Color = ElectricBlue
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .height(120.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                Text(text = title, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = value, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            if (icon.isNotEmpty()) {
                Text(
                    text = icon,
                    fontSize = 24.sp,
                    color = accentColor,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
    }
}

@Composable
fun CircularProgress(
    progress: Float, // 0 to 1
    size: Dp = 200.dp,
    strokeWidth: Dp = 12.dp,
    color: Color = NeonGreen,
    backgroundColor: Color = ElectricBlue.copy(alpha = 0.15f),
    content: @Composable (Float) -> Unit
) {
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = progress,
            modifier = Modifier.size(size),
            strokeWidth = strokeWidth,
            color = color,
            trackColor = backgroundColor
        )
        content(progress)
    }
}

@Composable
fun ToggleChip(
    selected: MutableState<Boolean>,
    label: String,
    onToggle: () -> Unit
) {
    val isSelected by selected
    Row(
        modifier = Modifier.clickable { onToggle() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isSelected,
            onCheckedChange = { selected.value = it },
        )
        Text(text = label, color = if (isSelected) NeonGreen else TextSecondary)
    }
}

@Composable
fun CleaningItemRow(
    item: String,
    sizeText: String,
    selected: MutableState<Boolean>,
    onToggle: () -> Unit,
    enabled: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 16.dp)
            .clickable(enabled = enabled) { onToggle() }
    ) {
        Checkbox(
            checked = selected.value,
            onCheckedChange = { selected.value = it },
        )
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(text = item, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Text(text = sizeText, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}

@Composable
fun ConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    fileCount: Int,
    sizeBytes: Long
) {
    val mb = sizeBytes / 1024f / 1024f
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(text = "Delete", style = MaterialTheme.typography.labelLarge.copy(color = DangerRed))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(text = "Cancel", style = MaterialTheme.typography.labelLarge.copy(color = TextSecondary))
            }
        },
        title = {
            Text(text = "Confirm Delete", style = MaterialTheme.typography.titleMedium, color = Color.White)
        },
        text = {
            Text(
                text = "Are you sure you want to delete $fileCount files (${String.format("%.2f", mb)} MB)? This cannot be undone.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    )
}
