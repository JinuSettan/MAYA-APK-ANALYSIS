package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.preferences.CubeXSettings
import com.example.ui.components.GlassDivider
import com.example.ui.components.GlassSectionHeader
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalLiquidGlass
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: CubeXSettings,
    onUpdateSettings: ((CubeXSettings) -> CubeXSettings) -> Unit,
    onClearHistory: () -> Unit,
    onResetDefaults: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    var showClearDialog by remember { mutableStateOf(false) }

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
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LiquidGlassSurface(shape = CircleShape, elevated = true) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_navigate_back),
                                tint = glass.textPrimary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.nav_settings),
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.textPrimary,
                    )
                }
                LiquidGlassSurface(
                    shape = CircleShape,
                    onClick = onResetDefaults,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.accent.bright,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
            ) {
                item { GlassSectionHeader("Persona & Prompt") }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "System Instruction",
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                            )
                            OutlinedTextField(
                                value = settings.systemPrompt,
                                onValueChange = { prompt ->
                                    onUpdateSettings { it.copy(systemPrompt = prompt) }
                                },
                                minLines = 3,
                                maxLines = 5,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("system_prompt_input"),
                            )
                        }
                    }
                }

                item { GlassSectionHeader("Inference Parameters") }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SliderSetting(
                                title = "Temperature",
                                valueLabel = String.format(Locale.US, "%.2f", settings.temperature),
                                value = settings.temperature,
                                range = 0f..1.5f,
                                onValueChange = { v -> onUpdateSettings { it.copy(temperature = v) } },
                            )
                            GlassDivider()
                            SliderSetting(
                                title = "Max Output Tokens",
                                valueLabel = "${settings.maxTokens}",
                                value = settings.maxTokens.toFloat(),
                                range = 256f..4096f,
                                steps = 14,
                                onValueChange = { v ->
                                    onUpdateSettings { it.copy(maxTokens = (v / 64).toInt() * 64) }
                                },
                            )
                            GlassDivider()
                            SliderSetting(
                                title = "Stream Pacing",
                                valueLabel = String.format(Locale.US, "%.1fx", settings.streamingSpeed),
                                value = settings.streamingSpeed,
                                range = 0.5f..2.2f,
                                onValueChange = { v -> onUpdateSettings { it.copy(streamingSpeed = v) } },
                            )
                            GlassDivider()
                            Text(
                                text = "Context Window Target",
                                style = MaterialTheme.typography.titleSmall,
                                color = glass.textPrimary,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf(2048, 4096, 8192, 16384).forEach { ctx ->
                                    val selected = settings.contextWindow == ctx
                                    LiquidGlassSurface(
                                        shape = CircleShape,
                                        elevated = selected,
                                        accentBorder = selected,
                                        onClick = { onUpdateSettings { it.copy(contextWindow = ctx) } },
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = "${ctx / 1024}K",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) glass.accent.bright else glass.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { GlassSectionHeader("Privacy & Interaction") }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Column {
                            ToggleRow(
                                title = "Save Conversation History Locally",
                                subtitle = "Stored strictly on-device in Room SQLite.",
                                checked = settings.saveHistoryLocally,
                                onCheckedChange = { c -> onUpdateSettings { it.copy(saveHistoryLocally = c) } },
                            )
                            GlassDivider()
                            ToggleRow(
                                title = "Haptic Micro-Feedback",
                                subtitle = "Subtle tactile confirmation for actions.",
                                checked = settings.hapticFeedbackEnabled,
                                onCheckedChange = { c -> onUpdateSettings { it.copy(hapticFeedbackEnabled = c) } },
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        onClick = { showClearDialog = true },
                        contentPadding = PaddingValues(vertical = 14.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Clear All Local Conversations",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = glass.backdrop,
            title = { Text("Delete all history?", color = glass.textPrimary) },
            text = { Text("This clears all locally persisted threads on this device.", color = glass.textSecondary) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        showClearDialog = false
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel", color = glass.textSecondary)
                }
            },
        )
    }
}

@Composable
internal fun SliderSetting(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    onValueChange: (Float) -> Unit,
) {
    val glass = LocalLiquidGlass.current
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary)
            Text(text = valueLabel, style = MaterialTheme.typography.labelMedium, color = glass.accent.bright)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = glass.accent.bright,
                activeTrackColor = glass.accent.primary,
                inactiveTrackColor = glass.divider,
            ),
        )
    }
}

@Composable
internal fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = glass.accent.bright,
                checkedTrackColor = glass.accent.primary.copy(alpha = 0.45f),
            ),
        )
    }
}
