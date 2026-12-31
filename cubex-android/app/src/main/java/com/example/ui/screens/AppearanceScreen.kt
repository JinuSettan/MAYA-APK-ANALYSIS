package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.preferences.CubeXSettings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.components.CubeLoader
import com.example.ui.components.CubeLoaderState
import com.example.ui.components.GlassDivider
import com.example.ui.components.GlassSectionHeader
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.AppearanceMode
import com.example.ui.theme.LocalLiquidGlass
import java.util.Locale

@Composable
fun AppearanceScreen(
    settings: CubeXSettings,
    onSelectMode: (AppearanceMode) -> Unit,
    onSelectAccent: (AccentPreset) -> Unit,
    onUpdateSettings: ((CubeXSettings) -> CubeXSettings) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    var previewGenerating by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidGlassSurface(shape = CircleShape, elevated = true) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("appearance_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_navigate_back),
                            tint = glass.textPrimary,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.nav_appearance),
                    style = MaterialTheme.typography.headlineMedium,
                    color = glass.textPrimary,
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
            ) {
                // Live Liquid Glass Preview Card
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        elevated = true,
                        accentBorder = true,
                        contentPadding = PaddingValues(20.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CubeLoader(
                                size = 138.dp,
                                state = if (previewGenerating) CubeLoaderState.GENERATING else CubeLoaderState.IDLE,
                                speedMultiplier = settings.cubeSpeedMultiplier,
                                interactive = true,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "${settings.appearanceMode.label} · ${settings.accentPreset.label}",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.accent.bright,
                            )
                            Text(
                                text = if (previewGenerating) {
                                    "Previewing Generating rotation state"
                                } else {
                                    "Idle (stationary) · 0% background CPU"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LiquidGlassSurface(
                                shape = CircleShape,
                                elevated = previewGenerating,
                                accentBorder = previewGenerating,
                                onClick = { previewGenerating = !previewGenerating },
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("appearance_toggle_cube_preview"),
                            ) {
                                Text(
                                    text = if (previewGenerating) "Stop Preview" else "Preview Rotation",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (previewGenerating) glass.accent.bright else glass.textPrimary,
                                )
                            }
                        }
                    }
                }

                item { GlassSectionHeader("Surface Mode") }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppearanceMode.entries.forEach { mode ->
                            val selected = settings.appearanceMode == mode
                            LiquidGlassSurface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("appearance_mode_${mode.name}"),
                                shape = RoundedCornerShape(18.dp),
                                elevated = selected,
                                accentBorder = selected,
                                onClick = { onSelectMode(mode) },
                                contentPadding = PaddingValues(14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = glass.textPrimary,
                                        )
                                        Text(
                                            text = mode.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = glass.textSecondary,
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = glass.accent.bright,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { GlassSectionHeader("Accent Highlight") }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true,
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            AccentPreset.entries.forEach { preset ->
                                val selected = settings.accentPreset == preset
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onSelectAccent(preset) }
                                        .padding(6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(preset.primary)
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) glass.textPrimary else glass.glassBorderTop,
                                                shape = CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = preset.label,
                                                tint = androidx.compose.ui.graphics.Color(0xFF03050A),
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = preset.label.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) glass.textPrimary else glass.textSecondary,
                                    )
                                }
                            }
                        }
                    }
                }

                item { GlassSectionHeader("Optics & Motion") }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SliderSetting(
                                title = "Glass Reflection Intensity",
                                valueLabel = "${(settings.glassIntensity * 100).toInt()}%",
                                value = settings.glassIntensity,
                                range = 0.35f..1.0f,
                                onValueChange = { v -> onUpdateSettings { it.copy(glassIntensity = v) } },
                            )
                            GlassDivider()
                            SliderSetting(
                                title = "Cube Animation Speed",
                                valueLabel = String.format(Locale.US, "%.1fx", settings.cubeSpeedMultiplier),
                                value = settings.cubeSpeedMultiplier,
                                range = 0.4f..2.0f,
                                onValueChange = { v -> onUpdateSettings { it.copy(cubeSpeedMultiplier = v) } },
                            )
                            GlassDivider()
                            ToggleRow(
                                title = "Ambient Caustic Bloom",
                                subtitle = "Subtle electric-blue light beneath glass panels.",
                                checked = settings.ambientGlowEnabled,
                                onCheckedChange = { c -> onUpdateSettings { it.copy(ambientGlowEnabled = c) } },
                            )
                            GlassDivider()
                            ToggleRow(
                                title = "Reduce Motion",
                                subtitle = "Softens cube turns and ambient movement.",
                                checked = settings.reduceMotion,
                                onCheckedChange = { c -> onUpdateSettings { it.copy(reduceMotion = c) } },
                            )
                        }
                    }
                }
            }
        }
    }
}
