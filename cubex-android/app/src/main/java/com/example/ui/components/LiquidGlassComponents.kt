package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LocalLiquidGlass

/**
 * Full-bleed atmospheric deep black & midnight navy crystal refraction backdrop.
 */
@Composable
fun AmbientCausticBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalLiquidGlass.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ambient_obsidian_bg_1798735840398)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = if (glass.isDark) {
                        listOf(
                            glass.backdrop,
                            Color(0xFF040B1D),
                            glass.backdrop,
                        )
                    } else {
                        listOf(glass.backdrop, Color(0xFFE2EEFC), glass.backdrop)
                    },
                ),
            ),
    ) {
        if (glass.isDark && glass.ambientGlowEnabled) {
            AsyncImage(
                model = R.drawable.img_ambient_obsidian_bg_1798735840398,
                contentDescription = null,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                alpha = if (glass.mode.name == "MIDNIGHT_GLASS") 0.50f else 0.30f,
                modifier = Modifier.fillMaxSize(),
            )
        }

        if (glass.ambientGlowEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        // Crisp electric-blue atmospheric sheen top-left
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glass.accent.primary.copy(alpha = if (glass.isDark) 0.16f else 0.11f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.12f, size.height * 0.06f),
                                radius = size.width * 0.85f,
                            ),
                            radius = size.width * 0.85f,
                            center = Offset(size.width * 0.12f, size.height * 0.06f),
                        )
                        // Controlled ice-cyan secondary refraction bottom-right
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    glass.accent.bright.copy(alpha = if (glass.isDark) 0.09f else 0.07f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.90f, size.height * 0.90f),
                                radius = size.width * 0.72f,
                            ),
                            radius = size.width * 0.72f,
                            center = Offset(size.width * 0.90f, size.height * 0.90f),
                        )
                    },
            )
        }

        content()
    }
}

/**
 * Core Crystal Glass slab with razor-sharp ice-blue bevel rim, subtle cyan corner
 * refraction, controlled top reflection sheen, and spring micro-interaction on tap.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    accentBorder: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalLiquidGlass.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.982f else 1f,
        animationSpec = spring(stiffness = 680f, dampingRatio = 0.74f),
        label = "crystal_press_scale",
    )

    val fillBrush = Brush.linearGradient(
        colors = if (elevated) {
            listOf(
                glass.glassFillStrong.copy(alpha = (glass.glassFillStrong.alpha + 0.10f).coerceAtMost(0.92f)),
                glass.glassFillStrong,
                glass.glassFill,
            )
        } else {
            listOf(
                glass.glassFill.copy(alpha = (glass.glassFill.alpha + 0.08f).coerceAtMost(0.86f)),
                glass.glassFill,
            )
        },
        start = Offset(0f, 0f),
        end = Offset(420f, 420f),
    )

    val borderBrush = if (accentBorder) {
        Brush.linearGradient(
            colors = listOf(
                glass.accent.bright.copy(alpha = 0.78f * glass.glassIntensity),
                glass.accent.primary.copy(alpha = 0.36f * glass.glassIntensity),
                glass.refractionCyan.copy(alpha = 0.48f * glass.glassIntensity),
            ),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                glass.glassBorderTop,
                glass.glassBorderBottom,
                glass.accent.bright.copy(alpha = 0.14f * glass.glassIntensity),
            ),
        )
    }

    val clickableMod = if (onClick != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .scale(scale)
            .clip(shape)
            .background(brush = fillBrush, shape = shape)
            .drawBehind {
                // Sharp crystal top-edge reflection band
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            glass.specularSheen,
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.30f,
                    ),
                )
                // Controlled diagonal cyan refraction glint on elevated/accented panels
                if (elevated || accentBorder) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                glass.refractionCyan.copy(alpha = if (accentBorder) 0.11f else 0.06f),
                                Color.Transparent,
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(size.width * 0.55f, size.height * 0.65f),
                        ),
                    )
                }
            }
            .border(width = if (accentBorder) 1.1.dp else 0.9.dp, brush = borderBrush, shape = shape)
            .then(clickableMod)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun GlassStatusPill(
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val glass = LocalLiquidGlass.current
    val shape = CircleShape
    val mod = if (onClick != null) {
        modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    LiquidGlassSurface(
        modifier = mod,
        shape = shape,
        elevated = true,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = glass.textPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun GlassSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = glass.accent.bright.copy(alpha = 0.78f),
        )
        trailing?.invoke()
    }
}

@Composable
fun GlassDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 0.75.dp,
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = thickness,
        color = LocalLiquidGlass.current.divider,
    )
}
