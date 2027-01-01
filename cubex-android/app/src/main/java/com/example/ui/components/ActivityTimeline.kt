package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.core.inference.ActivityTimelineEntry
import com.example.core.inference.AiActivityStage
import com.example.core.inference.SearchSource
import com.example.ui.theme.LocalLiquidGlass
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusPreview
import com.example.ui.theme.StatusReady
import com.example.ui.theme.StatusWarning
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Compact, expandable futuristic Crystal Activity Timeline placed above AI responses.
 * Displays strictly the stages that actually occurred; animations execute only while
 * [isActive] is true so completed/idle bubbles consume 0% background CPU/GPU.
 */
@Composable
fun ActivityTimelinePanel(
    entries: List<ActivityTimelineEntry>,
    isActive: Boolean,
    isSimulatedPreview: Boolean,
    modifier: Modifier = Modifier,
) {
    // Hidden in the streamlined chat UI: no completed-step card or preview badge.
}

@Composable
private fun StageLeadingIndicator(
    stage: AiActivityStage,
    isActive: Boolean,
    accentColor: Color,
) {
    when {
        stage == AiActivityStage.COMPLETED -> {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Completed",
                tint = StatusReady,
                modifier = Modifier.size(18.dp),
            )
        }
        stage == AiActivityStage.ERROR -> {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Stopped or error",
                tint = StatusWarning,
                modifier = Modifier.size(18.dp),
            )
        }
        stage == AiActivityStage.SEARCHING -> {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Searching",
                tint = accentColor,
                modifier = Modifier.size(18.dp),
            )
        }
        stage == AiActivityStage.THINKING && isActive -> {
            CrystalThinkingPulse(color = accentColor)
        }
        stage == AiActivityStage.WRITING && isActive -> {
            CrystalTypingCursorIndicator(color = accentColor)
        }
        stage == AiActivityStage.PREPARING && isActive -> {
            CrystalDiamondStatic(color = accentColor)
        }
        else -> {
            CrystalDiamondStatic(color = accentColor.copy(alpha = 0.72f))
        }
    }
}

@Composable
private fun CrystalThinkingPulse(color: Color) {
    val transition = rememberInfiniteTransition(label = "crystal_thinking")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "thinking_phase",
    )

    Canvas(modifier = Modifier.size(20.dp)) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val pulse = 0.78f + 0.22f * sin(phase * 2f * PI.toFloat())
        val r = size.minDimension * 0.27f * pulse

        // Orbiting subtle crystal micro-particles
        for (i in 0 until 3) {
            val ang = phase * 2f * PI.toFloat() + (i * 2f * PI.toFloat() / 3f)
            val orbitR = size.minDimension * 0.42f
            val px = cx + cos(ang) * orbitR
            val py = cy + sin(ang) * orbitR
            drawCircle(
                color = color.copy(alpha = 0.55f + 0.35f * sin(ang)),
                radius = 1.6.dp.toPx(),
                center = Offset(px, py),
            )
        }

        // Outer halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(cx, cy),
                radius = size.minDimension * 0.48f,
            ),
            radius = size.minDimension * 0.48f,
            center = Offset(cx, cy),
        )

        // Crystal diamond facet
        val path = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.85f, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.85f, cy)
            close()
        }
        drawPath(path = path, color = color)
        drawPath(path = path, color = Color.White.copy(alpha = 0.75f), style = Stroke(width = 1.dp.toPx()))
    }
}

@Composable
private fun CrystalDiamondStatic(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val r = size.minDimension * 0.32f
        val path = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r * 0.82f, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r * 0.82f, cy)
            close()
        }
        drawPath(path = path, color = color)
        drawPath(path = path, color = Color.White.copy(alpha = 0.55f), style = Stroke(width = 0.8.dp.toPx()))
    }
}

@Composable
private fun CrystalLightSweepBar(modifier: Modifier = Modifier) {
    val glass = LocalLiquidGlass.current
    val transition = rememberInfiniteTransition(label = "crystal_sweep")
    val offsetFrac by transition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sweep_x",
    )

    Canvas(
        modifier = modifier
            .height(2.5.dp)
            .background(glass.accent.primary.copy(alpha = 0.14f)),
    ) {
        val startX = (offsetFrac - 0.32f) * size.width
        val endX = offsetFrac * size.width
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, glass.accent.bright, Color.Transparent),
                startX = startX,
                endX = endX,
            ),
            start = Offset(0f, size.height * 0.5f),
            end = Offset(size.width, size.height * 0.5f),
            strokeWidth = size.height,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun CrystalTypingCursorIndicator(color: Color) {
    val transition = rememberInfiniteTransition(label = "crystal_typing")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cursor_blink",
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        modifier = Modifier.width(18.dp),
    ) {
        repeat(3) { idx ->
            val alpha = ((phase + idx * 0.3f) % 1f).let { 0.35f + it * 0.65f }
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = alpha)),
            )
        }
    }
}

@Composable
private fun SourceChip(source: SearchSource) {
    val glass = LocalLiquidGlass.current
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(glass.accent.primary.copy(alpha = 0.14f))
            .border(0.75.dp, glass.accent.bright.copy(alpha = 0.34f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!source.faviconUrl.isNullOrBlank()) {
            AsyncImage(
                model = source.faviconUrl,
                contentDescription = source.domain,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(13.dp)
                    .clip(CircleShape),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Public,
                contentDescription = null,
                tint = glass.accent.bright,
                modifier = Modifier.size(13.dp),
            )
        }
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = source.domain,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private fun formatElapsed(ms: Long): String {
    if (ms <= 0L) return "0ms"
    return if (ms < 1000L) "${ms}ms" else String.format(java.util.Locale.US, "%.1fs", ms / 1000f)
}
