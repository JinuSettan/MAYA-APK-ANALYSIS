package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.components.CubeXOfficialLogo
import com.example.ui.components.GlassDivider
import com.example.ui.components.GlassSectionHeader
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.LocalLiquidGlass

@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalLiquidGlass.current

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
                    IconButton(onClick = onBack, modifier = Modifier.testTag("about_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_navigate_back),
                            tint = glass.textPrimary,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.nav_about),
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
                        shape = RoundedCornerShape(26.dp),
                        elevated = true,
                        accentBorder = true,
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.Black)
                                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                                    .padding(vertical = 26.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CubeXOfficialLogo(
                                    size = 156.dp,
                                    modifier = Modifier.testTag("about_official_logo"),
                                )
                            }
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.brand_edition),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = glass.accent.bright,
                                )
                                Text(
                                    text = "CubeX AI",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = glass.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Designed and engineered by CubeX Labs Inc. as a modular, liquid-glass spatial AI workspace built for native Android speed and architectural clarity.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.textSecondary,
                                )
                            }
                        }
                    }
                }

                item { GlassSectionHeader("Release Metadata") }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            InfoLine("Product", "CubeX AI — 2026 Edition")
                            GlassDivider()
                            InfoLine("Organization", "CubeX Labs Inc.")
                            GlassDivider()
                            InfoLine("Version", "1.0.0 (Build 2026.1)")
                            GlassDivider()
                            InfoLine("UI Framework", "Jetpack Compose · Material 3")
                            GlassDivider()
                            InfoLine("Android Target", "API 37 (Android 17 Ready)")
                            GlassDivider()
                            InfoLine("Persistence", "Room SQLite + DataStore")
                        }
                    }
                }

                item { GlassSectionHeader("Architecture Principles") }

                item {
                    LiquidGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        elevated = true,
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Honest Placeholder Architecture",
                                style = MaterialTheme.typography.titleMedium,
                                color = glass.textPrimary,
                            )
                            Text(
                                text = "CubeX AI strictly separates its Liquid Glass Compose UI from inference engines. Local GGUF, FANG Engine, and External API providers remain cleanly decoupled interfaces until live runtimes or secure user credentials are supplied. No fake cloud status or hardcoded API keys exist anywhere in the codebase.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.textSecondary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "© 2026 CubeX Labs Inc. All rights reserved.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textTertiary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun InfoLine(label: String, value: String) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = glass.textTertiary)
        Text(text = value, style = MaterialTheme.typography.labelMedium, color = glass.textPrimary)
    }
}
