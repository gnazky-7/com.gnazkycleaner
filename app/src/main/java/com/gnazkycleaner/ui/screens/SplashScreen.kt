@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.gnazkycleaner.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gnazkycleaner.R
import com.gnazkycleaner.ui.navigation.*
import com.gnazkycleaner.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var logoScale by remember { mutableFloatStateOf(0.5f) }
    var logoAlpha by remember { mutableFloatStateOf(0f) }
    var textAlpha by remember { mutableFloatStateOf(0f) }

    remember {
        scope.launch {
            logoScale = 0.5f
            logoAlpha = 0f
            delay(100)
            logoScale = 1f
            delay(400)
            logoAlpha = 1f
            delay(500)
            textAlpha = 1f
            delay(1500)
            onComplete()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0B1E))
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.3f))

            Image(
                painter = painterResource(id = R.drawable.gnazky_logo),
                contentDescription = "Gnazky Cleaner Logo",
                modifier = Modifier
                    .size(120.dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        alpha = logoAlpha
                    }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Gnazky",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                modifier = Modifier.graphicsLayer { alpha = textAlpha }
            )
            Text(
                text = "Cleaner",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = NeonGreen,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                ),
                modifier = Modifier.graphicsLayer { alpha = textAlpha }
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Smart Cleaning. Better Performance.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.graphicsLayer { alpha = textAlpha }
            )

            Spacer(modifier = Modifier.weight(0.4f))

            CircularProgressIndicator(
                progress = 1f,
                modifier = Modifier.size(40.dp).graphicsLayer { alpha = textAlpha },
                strokeWidth = 4.dp,
                color = NeonGreen,
                trackColor = ElectricBlue.copy(alpha = 0.2f)
            )
        }
    }
}
