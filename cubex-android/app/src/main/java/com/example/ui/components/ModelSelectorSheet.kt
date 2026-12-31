package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.inference.AiEngineType
import com.example.core.inference.AiModelSpec
import com.example.core.inference.ConnectionStatus
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusPreview
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModelSelectorSheet(
    models: List<AiModelSpec>,
    selectedModelId: String,
    previewSimulatorEnabled: Boolean,
    onSelectModel: (String) -> Unit,
    onTogglePreviewSimulator: (Boolean) -> Unit,
    onOpenModelManager: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalLiquidGlass.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (glass.isDark) androidx.compose.ui.graphics.Color(0xF5040B1D) else glass.glassFillStrong,
        scrimColor = glass.backdrop.copy(alpha = 0.65f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Engine Selector",
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.textPrimary,
                    )
                    Text(
                        text = "Future integration slots · Honest status",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textSecondary,
                    )
                }
                LiquidGlassSurface(
                    shape = CircleShape,
                    onClick = {
                        onDismiss()
                        onOpenModelManager()
                    },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("sheet_open_model_manager"),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Manage models",
                            tint = glass.accent.bright,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Manage",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.accent.bright,
                        )
                    }
                }
            }

            models.forEach { model ->
                val isSelected = model.id == selectedModelId
                val statusColor = when (model.status) {
                    ConnectionStatus.INTEGRATION_PLACEHOLDER -> StatusPreview
                    ConnectionStatus.COMING_SOON -> StatusWarning
                    ConnectionStatus.NOT_CONNECTED -> StatusOffline
                    ConnectionStatus.CONNECTED -> glass.accent.primary
                }
                val icon = when (model.engineType) {
                    AiEngineType.LOCAL_GGUF -> Icons.Rounded.Memory
                    AiEngineType.FANG_ENGINE -> Icons.Rounded.RocketLaunch
                    AiEngineType.EXTERNAL_API -> Icons.Rounded.CloudQueue
                }

                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("model_option_${model.id}"),
                    shape = RoundedCornerShape(20.dp),
                    elevated = isSelected,
                    accentBorder = isSelected,
                    onClick = {
                        onSelectModel(model.id)
                        onDismiss()
                    },
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (isSelected) glass.accent.primary.copy(alpha = 0.22f)
                                    else glass.glassFillStrong,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSelected) glass.accent.bright else glass.textSecondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = model.shortName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(statusColor.copy(alpha = 0.16f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text(
                                        text = model.status.badgeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = statusColor,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${model.parameterCount} · ${model.quantization} · ${model.contextWindow / 1024}K ctx",
                                style = MaterialTheme.typography.labelMedium,
                                color = glass.textTertiary,
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected model",
                                tint = glass.accent.bright,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            GlassDivider(modifier = Modifier.padding(vertical = 2.dp))

            LiquidGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Preview Stream Simulator",
                            style = MaterialTheme.typography.titleSmall,
                            color = glass.textPrimary,
                        )
                        Text(
                            text = "Demonstrates streaming UI while engines remain disconnected",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.textSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = previewSimulatorEnabled,
                        onCheckedChange = onTogglePreviewSimulator,
                        modifier = Modifier.testTag("toggle_preview_stream_sheet"),
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = glass.accent.bright,
                            checkedTrackColor = glass.accent.primary.copy(alpha = 0.45f),
                        ),
                    )
                }
            }
        }
    }
}
