package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CubeXOfficialLogo
import com.example.ui.navigation.CubeXAppShell
import com.example.ui.state.CubeXViewModel
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.CubeXTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val viewModel: CubeXViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(true) }
            var logoRevealed by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                if (showSplash) {
                    logoRevealed = true
                    delay(900L)
                    showSplash = false
                }
            }

            LaunchedEffect(settings.appearanceMode, showSplash) {
                val isLight = !showSplash && settings.appearanceMode == AppearanceMode.FROST_LIGHT
                val style = if (isLight) {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                } else {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            val logoScale by animateFloatAsState(
                targetValue = if (logoRevealed) 1f else 0.90f,
                animationSpec = tween(durationMillis = 480),
                label = "splash_logo_scale",
            )

            CubeXTheme(
                // Claude-inspired monochrome shell: pure black, neutral controls,
                // with light-cyan reserved for assistant response text.
                appearanceMode = AppearanceMode.VOID_BLACK,
                accentPreset = com.example.ui.theme.AccentPreset.SILVER_FROST,
                glassIntensity = settings.glassIntensity,
                ambientGlowEnabled = false,
                reduceMotion = settings.reduceMotion,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    CubeXAppShell(viewModel = viewModel)

                    AnimatedVisibility(
                        visible = showSplash,
                        exit = fadeOut(animationSpec = tween(durationMillis = 360)),
                    ) {
                        // Exact official CubeX AI logo on pure black background — no added text or rings
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(androidx.compose.ui.graphics.Color.Black),
                            contentAlignment = Alignment.Center,
                        ) {
                            CubeXOfficialLogo(
                                size = 196.dp,
                                modifier = Modifier.scale(logoScale),
                            )
                        }
                    }
                }
            }
        }
    }
}
