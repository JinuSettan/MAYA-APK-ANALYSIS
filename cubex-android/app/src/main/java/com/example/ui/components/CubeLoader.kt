package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalLiquidGlass
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Explicit generation-driven state contract for the CubeX 3D Rubik's Cube.
 * Rotation and glow animation execute strictly during [GENERATING]; all other
 * states render a stationary, zero-CPU-overhead frame.
 */
enum class CubeLoaderState {
    IDLE,
    GENERATING,
    COMPLETED,
    ERROR,
}

private enum class Axis { X, Y, Z }

private data class CubeMove(
    val axis: Axis,
    val layer: Int, // -1, 0, or 1
    val direction: Int, // +1 (+90 deg) or -1 (-90 deg)
)

private class MutableVec3(var x: Float = 0f, var y: Float = 0f, var z: Float = 0f)

private class CubieStickerColors(
    var right: Color?,  // +X
    var left: Color?,   // -X
    var up: Color?,     // +Y
    var down: Color?,   // -Y
    var front: Color?,  // +Z
    var back: Color?,   // -Z
)

private class Cubie(
    var gx: Int,
    var gy: Int,
    var gz: Int,
    val stickers: CubieStickerColors,
)

private class ProjectedQuad {
    var p0x = 0f; var p0y = 0f
    var p1x = 0f; var p1y = 0f
    var p2x = 0f; var p2y = 0f
    var p3x = 0f; var p3y = 0f

    var s0x = 0f; var s0y = 0f
    var s1x = 0f; var s1y = 0f
    var s2x = 0f; var s2y = 0f
    var s3x = 0f; var s3y = 0f

    var depth = 0f
    var stickerColor: Color? = null
    var lightFactor = 0f
    var rimFactor = 0f
    var specFactor = 0f
}

// Vibrant classic 6-colour Rubik's Cube palette
private object RubikPalette {
    val Red = Color(0xFFF03A35)
    val Orange = Color(0xFFFF8C1A)
    val Yellow = Color(0xFFFFD629)
    val Green = Color(0xFF00C961)
    val Blue = Color(0xFF228BFF)
    val White = Color(0xFFF2F6FC)
    val BodyDark = Color(0xFF0C1018)
    val BodyLight = Color(0xFF1A2230)
}

// Curated 3-move opening pattern so all 6 colours (Red, Orange, Yellow, Green, Blue, White)
// shine vibrantly across the 3 visible hero faces even when the cube sits completely still.
private val HeroDisplayMoves = listOf(
    CubeMove(Axis.X, 1, 1),
    CubeMove(Axis.Y, 1, -1),
    CubeMove(Axis.X, -1, -1),
)

// Smooth, tasteful loop played exclusively while GENERATING
private val GeneratingMovePattern = listOf(
    CubeMove(Axis.Y, 1, 1),
    CubeMove(Axis.X, 1, 1),
    CubeMove(Axis.Z, 1, -1),
    CubeMove(Axis.Y, -1, -1),
    CubeMove(Axis.Z, 1, 1),
    CubeMove(Axis.X, 1, -1),
    CubeMove(Axis.Y, -1, 1),
    CubeMove(Axis.Y, 1, -1),
)

// Precomputed face definitions (avoiding allocations per frame)
private const val HALF = 0.486f
private const val STICKER_INSET = 0.402f
private const val STICKER_LIFT = 0.0045f
private const val SPACING = 1.032f

private class FaceDef(
    val nx: Float, val ny: Float, val nz: Float,
    val corners: FloatArray,   // 4 * 3
    val stickers: FloatArray,  // 4 * 3
    val picker: (CubieStickerColors) -> Color?,
)

private val CubeFaces = arrayOf(
    // +Z Front
    FaceDef(
        0f, 0f, 1f,
        floatArrayOf(-HALF, -HALF, HALF, HALF, -HALF, HALF, HALF, HALF, HALF, -HALF, HALF, HALF),
        floatArrayOf(
            -STICKER_INSET, -STICKER_INSET, HALF + STICKER_LIFT,
            STICKER_INSET, -STICKER_INSET, HALF + STICKER_LIFT,
            STICKER_INSET, STICKER_INSET, HALF + STICKER_LIFT,
            -STICKER_INSET, STICKER_INSET, HALF + STICKER_LIFT,
        ),
    ) { it.front },
    // -Z Back
    FaceDef(
        0f, 0f, -1f,
        floatArrayOf(HALF, -HALF, -HALF, -HALF, -HALF, -HALF, -HALF, HALF, -HALF, HALF, HALF, -HALF),
        floatArrayOf(
            STICKER_INSET, -STICKER_INSET, -HALF - STICKER_LIFT,
            -STICKER_INSET, -STICKER_INSET, -HALF - STICKER_LIFT,
            -STICKER_INSET, STICKER_INSET, -HALF - STICKER_LIFT,
            STICKER_INSET, STICKER_INSET, -HALF - STICKER_LIFT,
        ),
    ) { it.back },
    // +X Right
    FaceDef(
        1f, 0f, 0f,
        floatArrayOf(HALF, -HALF, HALF, HALF, -HALF, -HALF, HALF, HALF, -HALF, HALF, HALF, HALF),
        floatArrayOf(
            HALF + STICKER_LIFT, -STICKER_INSET, STICKER_INSET,
            HALF + STICKER_LIFT, -STICKER_INSET, -STICKER_INSET,
            HALF + STICKER_LIFT, STICKER_INSET, -STICKER_INSET,
            HALF + STICKER_LIFT, STICKER_INSET, STICKER_INSET,
        ),
    ) { it.right },
    // -X Left
    FaceDef(
        -1f, 0f, 0f,
        floatArrayOf(-HALF, -HALF, -HALF, -HALF, -HALF, HALF, -HALF, HALF, HALF, -HALF, HALF, -HALF),
        floatArrayOf(
            -HALF - STICKER_LIFT, -STICKER_INSET, -STICKER_INSET,
            -HALF - STICKER_LIFT, -STICKER_INSET, STICKER_INSET,
            -HALF - STICKER_LIFT, STICKER_INSET, STICKER_INSET,
            -HALF - STICKER_LIFT, STICKER_INSET, -STICKER_INSET,
        ),
    ) { it.left },
    // +Y Up
    FaceDef(
        0f, 1f, 0f,
        floatArrayOf(-HALF, HALF, HALF, HALF, HALF, HALF, HALF, HALF, -HALF, -HALF, HALF, -HALF),
        floatArrayOf(
            -STICKER_INSET, HALF + STICKER_LIFT, STICKER_INSET,
            STICKER_INSET, HALF + STICKER_LIFT, STICKER_INSET,
            STICKER_INSET, HALF + STICKER_LIFT, -STICKER_INSET,
            -STICKER_INSET, HALF + STICKER_LIFT, -STICKER_INSET,
        ),
    ) { it.up },
    // -Y Down
    FaceDef(
        0f, -1f, 0f,
        floatArrayOf(-HALF, -HALF, -HALF, HALF, -HALF, -HALF, HALF, -HALF, HALF, -HALF, -HALF, HALF),
        floatArrayOf(
            -STICKER_INSET, -HALF - STICKER_LIFT, -STICKER_INSET,
            STICKER_INSET, -HALF - STICKER_LIFT, -STICKER_INSET,
            STICKER_INSET, -HALF - STICKER_LIFT, STICKER_INSET,
            -STICKER_INSET, -HALF - STICKER_LIFT, STICKER_INSET,
        ),
    ) { it.down },
)

private fun buildInitialCubies(): List<Cubie> {
    val list = ArrayList<Cubie>(27)
    for (x in -1..1) {
        for (y in -1..1) {
            for (z in -1..1) {
                list.add(
                    Cubie(
                        gx = x,
                        gy = y,
                        gz = z,
                        stickers = CubieStickerColors(
                            right = if (x == 1) RubikPalette.Red else null,
                            left = if (x == -1) RubikPalette.Orange else null,
                            up = if (y == 1) RubikPalette.White else null,
                            down = if (y == -1) RubikPalette.Yellow else null,
                            front = if (z == 1) RubikPalette.Blue else null,
                            back = if (z == -1) RubikPalette.Green else null,
                        ),
                    ),
                )
            }
        }
    }
    HeroDisplayMoves.forEach { applyDiscreteMove(list, it) }
    return list
}

private fun resetCubiesToHero(cubies: List<Cubie>) {
    var idx = 0
    for (x in -1..1) {
        for (y in -1..1) {
            for (z in -1..1) {
                val c = cubies[idx++]
                c.gx = x
                c.gy = y
                c.gz = z
                c.stickers.right = if (x == 1) RubikPalette.Red else null
                c.stickers.left = if (x == -1) RubikPalette.Orange else null
                c.stickers.up = if (y == 1) RubikPalette.White else null
                c.stickers.down = if (y == -1) RubikPalette.Yellow else null
                c.stickers.front = if (z == 1) RubikPalette.Blue else null
                c.stickers.back = if (z == -1) RubikPalette.Green else null
            }
        }
    }
    HeroDisplayMoves.forEach { applyDiscreteMove(cubies, it) }
}

private fun rotateStickerColors(s: CubieStickerColors, axis: Axis, dir: Int) {
    when (axis) {
        Axis.X -> if (dir > 0) {
            val tmp = s.up
            s.up = s.front; s.front = s.down; s.down = s.back; s.back = tmp
        } else {
            val tmp = s.front
            s.front = s.up; s.up = s.back; s.back = s.down; s.down = tmp
        }
        Axis.Y -> if (dir > 0) {
            val tmp = s.right
            s.right = s.front; s.front = s.left; s.left = s.back; s.back = tmp
        } else {
            val tmp = s.front
            s.front = s.right; s.right = s.back; s.back = s.left; s.left = tmp
        }
        Axis.Z -> if (dir > 0) {
            val tmp = s.right
            s.right = s.down; s.down = s.left; s.left = s.up; s.up = tmp
        } else {
            val tmp = s.down
            s.down = s.right; s.right = s.up; s.up = s.left; s.left = tmp
        }
    }
}

private fun applyDiscreteMove(cubies: List<Cubie>, move: CubeMove) {
    for (c in cubies) {
        val matches = when (move.axis) {
            Axis.X -> c.gx == move.layer
            Axis.Y -> c.gy == move.layer
            Axis.Z -> c.gz == move.layer
        }
        if (!matches) continue
        val ox = c.gx
        val oy = c.gy
        val oz = c.gz
        when (move.axis) {
            Axis.X -> if (move.direction > 0) { c.gy = -oz; c.gz = oy } else { c.gy = oz; c.gz = -oy }
            Axis.Y -> if (move.direction > 0) { c.gx = oz; c.gz = -ox } else { c.gx = -oz; c.gz = ox }
            Axis.Z -> if (move.direction > 0) { c.gx = -oy; c.gy = ox } else { c.gx = oy; c.gy = -ox }
        }
        rotateStickerColors(c.stickers, move.axis, move.direction)
    }
}

private fun rotateInPlace(v: MutableVec3, axis: Axis, angleCos: Float, angleSin: Float) {
    when (axis) {
        Axis.X -> {
            val ny = v.y * angleCos - v.z * angleSin
            val nz = v.y * angleSin + v.z * angleCos
            v.y = ny; v.z = nz
        }
        Axis.Y -> {
            val nx = v.x * angleCos + v.z * angleSin
            val nz = -v.x * angleSin + v.z * angleCos
            v.x = nx; v.z = nz
        }
        Axis.Z -> {
            val nx = v.x * angleCos - v.y * angleSin
            val ny = v.x * angleSin + v.y * angleCos
            v.x = nx; v.y = ny
        }
    }
}

private fun easeInOutCubic(t: Float): Float {
    return if (t < 0.5f) 4f * t * t * t else {
        val f = -2f * t + 2f
        1f - (f * f * f) / 2f
    }
}

/**
 * Multicolour 3D articulated Rubik's Cube centerpiece for CubeX AI.
 *
 * Optimised for Samsung Galaxy A36 & smooth 60-120 Hz rendering:
 * - Zero frame loops or infinite transitions when [state] is IDLE, COMPLETED, or ERROR.
 * - Pre-allocated vertex/quad/path buffers eliminate per-frame GC churn during generation.
 * - Vibrant classic 6-colour Rubik's palette (Red, Orange, Yellow, Green, Blue, White)
 *   with glossy Liquid Glass tile reflections and realistic 3D bevel depth.
 */
@Composable
fun CubeLoader(
    modifier: Modifier = Modifier,
    size: Dp = 180.dp,
    state: CubeLoaderState = CubeLoaderState.IDLE,
    speedMultiplier: Float = 1.0f,
    interactive: Boolean = true,
) {
    val glass = LocalLiquidGlass.current
    val effectiveSpeed = if (glass.reduceMotion) 0.45f else speedMultiplier.coerceIn(0.4f, 2.0f)
    val cd = stringResource(R.string.cd_cube_loader)

    val cubies = remember { buildInitialCubies() }

    // Pre-allocated drawing buffers for zero GC pressure during active generation
    val quadPool = remember { List(90) { ProjectedQuad() } }
    val activeQuads = remember { ArrayList<ProjectedQuad>(90) }
    val bodyPath = remember { Path() }
    val stickerPath = remember { Path() }
    val glarePath = remember { Path() }
    val scratch = remember { MutableVec3() }

    // Static heroic isometric viewing angle
    var userYaw by remember { mutableFloatStateOf(-0.62f) }
    var userPitch by remember { mutableFloatStateOf(0.48f) }
    var isDragging by remember { mutableStateOf(false) }

    // Animation-only parameters (completely halted when state != GENERATING)
    var frameCounter by remember { mutableIntStateOf(0) }
    var moveIndex by remember { mutableIntStateOf(0) }
    var moveProgress by remember { mutableFloatStateOf(0f) }
    var pauseRemaining by remember { mutableFloatStateOf(0f) }
    var orbitPhase by remember { mutableFloatStateOf(0f) }
    var bobPhase by remember { mutableFloatStateOf(0f) }
    var glowPulse by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(state, effectiveSpeed, glass.reduceMotion) {
        if (state != CubeLoaderState.GENERATING) {
            // Immediately halt all rotation and restore crisp static multicolour cube
            moveProgress = 0f
            pauseRemaining = 0f
            orbitPhase = 0f
            bobPhase = 0f
            glowPulse = 0f
            if (state == CubeLoaderState.ERROR || state == CubeLoaderState.IDLE) {
                resetCubiesToHero(cubies)
                moveIndex = 0
                userYaw = -0.62f
                userPitch = 0.48f
            }
            frameCounter++
            return@LaunchedEffect
        }

        // Smooth 3D rotation + slice turns execute strictly while GENERATING
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos

                if (!isDragging) {
                    orbitPhase += dt * 1.85f * effectiveSpeed
                }
                bobPhase += dt * 2.2f * effectiveSpeed
                glowPulse = (sin(bobPhase * 1.4f) * 0.5f + 0.5f)

                val turnDuration = 0.28f / effectiveSpeed
                val pauseDuration = 0.045f / effectiveSpeed

                if (pauseRemaining > 0f) {
                    pauseRemaining -= dt
                } else {
                    moveProgress += dt / turnDuration
                    if (moveProgress >= 1f) {
                        applyDiscreteMove(
                            cubies,
                            GeneratingMovePattern[moveIndex % GeneratingMovePattern.size],
                        )
                        moveIndex = (moveIndex + 1) % GeneratingMovePattern.size
                        moveProgress = 0f
                        pauseRemaining = pauseDuration
                    }
                }
                frameCounter++
            }
        }
    }

    val dragModifier = if (interactive) {
        Modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { isDragging = true },
                onDragEnd = { isDragging = false },
                onDragCancel = { isDragging = false },
                onDrag = { change, dragAmount ->
                    change.consume()
                    userYaw += dragAmount.x * 0.008f
                    userPitch = (userPitch + dragAmount.y * 0.008f).coerceIn(-1.1f, 1.1f)
                },
            )
        }
    } else {
        Modifier
    }

    // Normalized studio lighting vectors
    val keyLx = -0.42f; val keyLy = 0.72f; val keyLz = 0.55f
    val rimLx = 0.68f; val rimLy = -0.35f; val rimLz = -0.64f
    val halfLx = -0.22f; val halfLy = 0.40f; val halfLz = 0.89f

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = cd }
            .then(dragModifier),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read state ticks so Canvas redraws only when state changes, dragging, or generating
            val tick = frameCounter
            if (tick < 0) return@Canvas

            val isGenerating = state == CubeLoaderState.GENERATING
            val w = this.size.width
            val h = this.size.height
            val minDim = min(w, h)
            val bobOffsetY = if (isGenerating && !glass.reduceMotion) {
                sin(bobPhase) * minDim * 0.025f
            } else {
                0f
            }
            val center = Offset(w * 0.5f, h * 0.5f + bobOffsetY)

            // Controlled crystal-blue & ice-cyan optical lighting halo around the cube
            if (glass.ambientGlowEnabled && minDim >= 40f) {
                val glowAlpha = if (isGenerating) 0.28f + 0.14f * glowPulse else 0.13f
                val glowRadius = minDim * (if (isGenerating) 0.50f + 0.04f * glowPulse else 0.44f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.accent.bright.copy(alpha = glowAlpha * 0.65f),
                            glass.accent.primary.copy(alpha = glowAlpha * 0.48f),
                            glass.refractionCyan.copy(alpha = glowAlpha * 0.18f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = glowRadius,
                    ),
                    radius = glowRadius,
                    center = center,
                )
                if (isGenerating) {
                    drawCircle(
                        color = glass.accent.bright.copy(alpha = 0.22f + 0.18f * glowPulse),
                        radius = minDim * (0.40f + 0.03f * glowPulse),
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx()),
                    )
                }
            }

            // Ground contact shadow beneath the cube
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = if (glass.isDark) 0.58f else 0.18f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.5f, h * 0.88f),
                    radius = minDim * 0.34f,
                ),
                topLeft = Offset(w * 0.20f, h * 0.82f),
                size = Size(minDim * 0.60f, minDim * 0.11f),
            )

            val activeMove = GeneratingMovePattern[moveIndex % GeneratingMovePattern.size]
            val easedAngle = if (!isGenerating || pauseRemaining > 0f) {
                0f
            } else {
                easeInOutCubic(moveProgress.coerceIn(0f, 1f)) * (PI.toFloat() / 2f) * activeMove.direction
            }
            val moveCos = cos(easedAngle)
            val moveSin = sin(easedAngle)

            val totalYaw = userYaw + orbitPhase
            val totalPitch = userPitch + if (isGenerating) sin(bobPhase * 0.55f) * 0.07f else 0f
            val totalRoll = if (isGenerating) cos(bobPhase * 0.42f) * 0.04f else 0f

            val yawCos = cos(totalYaw); val yawSin = sin(totalYaw)
            val pitchCos = cos(totalPitch); val pitchSin = sin(totalPitch)
            val rollCos = cos(totalRoll); val rollSin = sin(totalRoll)

            val scale = minDim * 0.50f
            val cameraDist = 7.4f
            val bodyBaseColor = if (glass.isDark) RubikPalette.BodyDark else RubikPalette.BodyLight

            fun transformPoint(px: Float, py: Float, pz: Float, inSlice: Boolean) {
                scratch.x = px; scratch.y = py; scratch.z = pz
                if (inSlice && easedAngle != 0f) {
                    rotateInPlace(scratch, activeMove.axis, moveCos, moveSin)
                }
                rotateInPlace(scratch, Axis.Y, yawCos, yawSin)
                rotateInPlace(scratch, Axis.X, pitchCos, pitchSin)
                rotateInPlace(scratch, Axis.Z, rollCos, rollSin)
            }

            fun projectX(): Float {
                val factor = scale / (cameraDist - scratch.z).coerceAtLeast(1.8f) * 2.15f
                return center.x + scratch.x * factor
            }

            fun projectY(): Float {
                val factor = scale / (cameraDist - scratch.z).coerceAtLeast(1.8f) * 2.15f
                return center.y - scratch.y * factor
            }

            activeQuads.clear()
            var poolIdx = 0

            for (c in cubies) {
                val inSlice = isGenerating && when (activeMove.axis) {
                    Axis.X -> c.gx == activeMove.layer
                    Axis.Y -> c.gy == activeMove.layer
                    Axis.Z -> c.gz == activeMove.layer
                }
                val cx = c.gx * SPACING
                val cy = c.gy * SPACING
                val cz = c.gz * SPACING

                for (face in CubeFaces) {
                    // Transform normal & backface cull
                    transformPoint(face.nx, face.ny, face.nz, inSlice)
                    val len = sqrt(scratch.x * scratch.x + scratch.y * scratch.y + scratch.z * scratch.z)
                        .coerceAtLeast(1e-5f)
                    val rnx = scratch.x / len
                    val rny = scratch.y / len
                    val rnz = scratch.z / len
                    if (rnz <= 0.02f) continue

                    if (poolIdx >= quadPool.size) break
                    val q = quadPool[poolIdx++]
                    q.stickerColor = face.picker(c.stickers)
                    q.lightFactor = max(0f, rnx * keyLx + rny * keyLy + rnz * keyLz)
                    q.rimFactor = max(0f, rnx * rimLx + rny * rimLy + rnz * rimLz)
                    val specDot = max(0f, rnx * halfLx + rny * halfLy + rnz * halfLz)
                    q.specFactor = specDot * specDot * specDot * specDot

                    var depthSum = 0f
                    val fc = face.corners
                    transformPoint(cx + fc[0], cy + fc[1], cz + fc[2], inSlice)
                    q.p0x = projectX(); q.p0y = projectY(); depthSum += scratch.z
                    transformPoint(cx + fc[3], cy + fc[4], cz + fc[5], inSlice)
                    q.p1x = projectX(); q.p1y = projectY(); depthSum += scratch.z
                    transformPoint(cx + fc[6], cy + fc[7], cz + fc[8], inSlice)
                    q.p2x = projectX(); q.p2y = projectY(); depthSum += scratch.z
                    transformPoint(cx + fc[9], cy + fc[10], cz + fc[11], inSlice)
                    q.p3x = projectX(); q.p3y = projectY(); depthSum += scratch.z
                    q.depth = depthSum * 0.25f

                    val sc = face.stickers
                    transformPoint(cx + sc[0], cy + sc[1], cz + sc[2], inSlice)
                    q.s0x = projectX(); q.s0y = projectY()
                    transformPoint(cx + sc[3], cy + sc[4], cz + sc[5], inSlice)
                    q.s1x = projectX(); q.s1y = projectY()
                    transformPoint(cx + sc[6], cy + sc[7], cz + sc[8], inSlice)
                    q.s2x = projectX(); q.s2y = projectY()
                    transformPoint(cx + sc[9], cy + sc[10], cz + sc[11], inSlice)
                    q.s3x = projectX(); q.s3y = projectY()

                    activeQuads.add(q)
                }
            }

            activeQuads.sortBy { it.depth }
            val strokeWidth = (minDim * 0.008f).coerceAtLeast(0.9f)
            val showGlassDetails = minDim >= 36f

            for (q in activeQuads) {
                bodyPath.reset()
                bodyPath.moveTo(q.p0x, q.p0y)
                bodyPath.lineTo(q.p1x, q.p1y)
                bodyPath.lineTo(q.p2x, q.p2y)
                bodyPath.lineTo(q.p3x, q.p3y)
                bodyPath.close()

                val shadedBody = lerp(
                    bodyBaseColor,
                    Color(0xFF283244),
                    (q.lightFactor * 0.35f).coerceIn(0f, 0.35f),
                )
                drawPath(path = bodyPath, color = shadedBody)
                if (showGlassDetails) {
                    drawPath(
                        path = bodyPath,
                        color = Color.White.copy(alpha = 0.06f + q.rimFactor * 0.14f),
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }

                val sticker = q.stickerColor
                if (sticker != null) {
                    stickerPath.reset()
                    stickerPath.moveTo(q.s0x, q.s0y)
                    stickerPath.lineTo(q.s1x, q.s1y)
                    stickerPath.lineTo(q.s2x, q.s2y)
                    stickerPath.lineTo(q.s3x, q.s3y)
                    stickerPath.close()

                    // Keep all 6 classic colours rich, vivid, and distinctly shaded across 3D faces
                    val ambientShade = lerp(Color(0xFF0A0D12), sticker, 0.70f + q.lightFactor * 0.30f)
                    val topGloss = lerp(ambientShade, Color.White, (0.14f + q.specFactor * 0.34f).coerceIn(0f, 0.44f))
                    val bottomDepth = lerp(ambientShade, Color.Black, 0.10f)

                    drawPath(
                        path = stickerPath,
                        brush = Brush.linearGradient(
                            colors = listOf(topGloss, ambientShade, bottomDepth),
                            start = Offset(q.s3x, q.s3y),
                            end = Offset(q.s1x, q.s1y),
                        ),
                    )

                    if (showGlassDetails) {
                        // Subtle glass specular streak along upper bevel edge
                        glarePath.reset()
                        glarePath.moveTo(q.s3x, q.s3y)
                        glarePath.lineTo(q.s2x, q.s2y)
                        glarePath.lineTo((q.s2x + q.s1x) * 0.5f, (q.s2y + q.s1y) * 0.5f)
                        glarePath.lineTo((q.s3x + q.s0x) * 0.5f, (q.s3y + q.s0y) * 0.5f)
                        glarePath.close()
                        drawPath(
                            path = glarePath,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f + q.specFactor * 0.20f),
                                    Color.Transparent,
                                ),
                                start = Offset(q.s3x, q.s3y),
                                end = Offset((q.s0x + q.s1x) * 0.5f, (q.s0y + q.s1y) * 0.5f),
                            ),
                        )

                        // Crisp glass rim border framing each square tile
                        drawPath(
                            path = stickerPath,
                            color = Color.White.copy(alpha = 0.24f + q.lightFactor * 0.26f),
                            style = Stroke(width = strokeWidth * 0.72f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }
            }
        }
    }
}
