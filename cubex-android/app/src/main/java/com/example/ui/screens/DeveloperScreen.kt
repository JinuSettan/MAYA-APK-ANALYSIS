package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.GlassDivider
import com.example.ui.components.GlassSectionHeader
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.StatusReady
import com.example.ui.theme.StatusWarning

@Composable
fun DeveloperScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_dev_monogram_avatar_1798735841642)
    } else {
        null
    }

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("developer_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_navigate_back),
                            tint = glass.textPrimary,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.nav_developer),
                    style = MaterialTheme.typography.headlineMedium,
                    color = glass.textPrimary,
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 28.dp),
            ) {
                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        elevated = true,
                        accentBorder = true,
                        contentPadding = PaddingValues(18.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            AsyncImage(
                                model = R.drawable.img_dev_monogram_avatar_1798735841642,
                                contentDescription = stringResource(R.string.cd_dev_crest),
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(74.dp)
                                    .clip(RoundedCornerShape(20.dp)),
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "CubeX Labs Inc.",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Systems & Spatial UI Engineering",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = glass.accent.bright,
                                )
                                Text(
                                    text = "Android · Kotlin · Jetpack Compose",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = glass.textTertiary,
                                )
                            }
                        }
                    }
                }

                item { GlassSectionHeader("Repository & Branch Isolation") }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoLine("Repository", "JinuSettan/MAYA-APK-ANALYSIS")
                            GlassDivider()
                            InfoLine("Target Branch", "cubex-ui (isolated)")
                            GlassDivider()
                            InfoLine("Protected Branch", "main (unmodified)")
                            GlassDivider()
                            InfoLine("CubeLoader Status", "Native 3D Compose Port Ready")
                            Text(
                                text = "The remote GitHub repository is not accessible from this isolated build container. CubeLoader.kt preserves a clean state/prop contract so exact timings or sticker colors from main/CubeLoader.tsx can be dropped straight in.",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.textSecondary,
                            )
                        }
                    }
                }

                item { GlassSectionHeader("Integration Interface Checklist") }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ChecklistRow("InferenceEngine", "Streaming contract ready", ready = true)
                            GlassDivider()
                            ChecklistRow("LocalGgufRuntimeBridge", "Awaiting .gguf & JNI bridge", ready = false)
                            GlassDivider()
                            ChecklistRow("FangEngineBridge", "Reserved for FANG SDK", ready = false)
                            GlassDivider()
                            ChecklistRow("ExternalProviderClient", "No hardcoded keys · BYO slot", ready = false)
                            GlassDivider()
                            ChecklistRow("ConversationRepository", "Room SQLite + Flow active", ready = true)
                            GlassDivider()
                            ChecklistRow("SettingsDataStore", "Preferences persistence active", ready = true)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistRow(title: String, subtitle: String, ready: Boolean) {
    val glass = LocalLiquidGlass.current
    val tint = if (ready) StatusReady else StatusWarning
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (ready) Icons.Rounded.CheckCircle else Icons.Rounded.HourglassTop,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = glass.textSecondary)
        }
    }
}
