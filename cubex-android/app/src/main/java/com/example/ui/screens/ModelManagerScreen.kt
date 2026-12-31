package com.example.ui.screens

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.inference.AiEngineType
import com.example.core.inference.AiModelSpec
import com.example.core.inference.ConnectionStatus
import com.example.core.preferences.CubeXSettings
import com.example.ui.components.GlassDivider
import com.example.ui.components.GlassSectionHeader
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.StatusOffline
import com.example.ui.theme.StatusPreview
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelManagerScreen(
    models: List<AiModelSpec>,
    settings: CubeXSettings,
    onSelectModel: (String) -> Unit,
    onTogglePreviewSimulator: (Boolean) -> Unit,
    onUpdateCustomProvider: (endpoint: String, modelName: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    val context = LocalContext.current
    var expandedId by remember { mutableStateOf<String?>(models.firstOrNull()?.id) }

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("models_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_navigate_back),
                            tint = glass.textPrimary,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.nav_models),
                        style = MaterialTheme.typography.headlineMedium,
                        color = glass.textPrimary,
                    )
                    Text(
                        text = "3 modular runtime slots",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.textTertiary,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
            ) {
                // Honest Status Notice Banner
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        accentBorder = false,
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = StatusWarning,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.models_honest_banner),
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary,
                            )
                        }
                    }
                }

                // Preview Stream toggle
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        elevated = true,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Preview Stream Mode",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                )
                                Text(
                                    text = "Enables clearly labeled mock streaming replies for UI preview.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.textSecondary,
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = settings.previewSimulatorEnabled,
                                onCheckedChange = onTogglePreviewSimulator,
                                modifier = Modifier.testTag("models_preview_switch"),
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = glass.accent.bright,
                                    checkedTrackColor = glass.accent.primary.copy(alpha = 0.45f),
                                ),
                            )
                        }
                    }
                }

                item { GlassSectionHeader("Engine Slots") }

                items(models, key = { it.id }) { model ->
                    val isSelected = model.id == settings.selectedModelId
                    val isExpanded = expandedId == model.id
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
                            .testTag("manager_model_card_${model.id}"),
                        shape = RoundedCornerShape(22.dp),
                        elevated = isSelected,
                        accentBorder = isSelected,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(glass.accent.primary.copy(alpha = if (isSelected) 0.24f else 0.12f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (isSelected) glass.accent.bright else glass.textSecondary,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = model.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = glass.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = model.provider,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = glass.textTertiary,
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(statusColor.copy(alpha = 0.15f))
                                                .padding(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text(
                                                text = model.status.badgeLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = statusColor,
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { expandedId = if (isExpanded) null else model.id },
                                ) {
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse details" else "Expand details",
                                        tint = glass.textSecondary,
                                    )
                                }
                            }

                            Text(
                                text = model.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textSecondary,
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                model.capabilities.forEach { cap ->
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(glass.glassFillStrong)
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                    ) {
                                        Text(
                                            text = cap,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = glass.textSecondary,
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GlassDivider()
                                    SpecRow("Interface", model.runtimeInterfaceName)
                                    SpecRow("Parameters", model.parameterCount)
                                    SpecRow("Format", model.quantization)
                                    SpecRow("Context Window", "${model.contextWindow} tokens")
                                    SpecRow(
                                        "Memory Target",
                                        if (model.estimatedMemoryMb > 0) "~${model.estimatedMemoryMb} MB RAM" else "Remote compute",
                                    )
                                    Text(
                                        text = model.integrationNotes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = glass.textTertiary,
                                    )
                                    if (model.engineType == AiEngineType.LOCAL_GGUF) {
                                        LiquidGlassSurface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp),
                                            elevated = true,
                                            onClick = { enqueueCubeXModelDownload(context) },
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                        ) {
                                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                Icon(imageVector = Icons.Rounded.CloudQueue, contentDescription = null, tint = glass.accent.bright, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = "Download CubeX Nano · 469 MiB", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
                                            }
                                        }
                                        Text(text = "Downloads the GGUF into Downloads. Live inference still requires the native llama.cpp runtime.", style = MaterialTheme.typography.labelSmall, color = glass.textTertiary)
                                    }
                                    if (model.requiresApiKey) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        OutlinedTextField(
                                            value = settings.customProviderEndpoint,
                                            onValueChange = {
                                                onUpdateCustomProvider(it, settings.customProviderModelName)
                                            },
                                            label = { Text("Endpoint URL (placeholder)") },
                                            placeholder = { Text("https://api.example.com/v1") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        OutlinedTextField(
                                            value = settings.customProviderModelName,
                                            onValueChange = {
                                                onUpdateCustomProvider(settings.customProviderEndpoint, it)
                                            },
                                            label = { Text("Model identifier") },
                                            placeholder = { Text("your-model-id") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        Text(
                                            text = "No API keys are stored or hardcoded in source code. Supply credentials through a secure Secrets/keystore provider when wiring ExternalProviderClient.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = glass.textTertiary,
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                LiquidGlassSurface(
                                    shape = CircleShape,
                                    elevated = isSelected,
                                    accentBorder = isSelected,
                                    onClick = { onSelectModel(model.id) },
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = glass.accent.bright,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = if (isSelected) "Active Slot" else "Select Slot",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isSelected) glass.accent.bright else glass.textPrimary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = glass.textTertiary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = glass.textPrimary,
        )
    }
}

private fun enqueueCubeXModelDownload(context: Context) {
    val url = "https://media.githubusercontent.com/media/JinuSettan/MAYA-APK-ANALYSIS/main/models/ABCD_CubeXnano1.0-0.5b_v1.gguf"
    val request = DownloadManager.Request(Uri.parse(url))
        .setTitle("CubeX Nano 1.0 · 0.5B")
        .setDescription("Downloading GGUF model · 469 MiB")
        .setMimeType("application/octet-stream")
        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
        .setAllowedOverMetered(true)
        .setAllowedOverRoaming(false)
        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "ABCD_CubeXnano1.0-0.5b_v1.gguf")
    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    manager.enqueue(request)
    Toast.makeText(context, "CubeX Nano download started. Check Downloads for progress.", Toast.LENGTH_LONG).show()
}
