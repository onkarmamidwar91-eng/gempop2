package com.gempop.game.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gempop.game.engine.BOARD_SIZE
import com.gempop.game.engine.BoardCell
import com.gempop.game.engine.Position
import com.gempop.game.engine.VisualEffectEvent
import com.gempop.game.ui.theme.AmethystMain
import com.gempop.game.ui.theme.BoardCellDark
import com.gempop.game.ui.theme.BoardCellLight
import com.gempop.game.ui.theme.EmeraldMain
import com.gempop.game.ui.theme.GoldCoin
import com.gempop.game.ui.theme.RubyMain
import com.gempop.game.ui.theme.SapphireMain
import com.gempop.game.ui.theme.TopazMain
import com.gempop.game.ui.theme.primaryColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun BoardView(
    board: List<List<BoardCell>>,
    selectedPosition: Position?,
    swappingPair: Pair<Position, Position>?,
    revertingPair: Pair<Position, Position>?,
    hintPair: Pair<Position, Position>?,
    activeEffects: List<VisualEffectEvent>,
    onCellTap: (Position) -> Unit,
    onSwipeSwap: (Position, Position) -> Unit,
    modifier: Modifier = Modifier
) {
    if (board.isEmpty()) return

    val effectProgress = remember { Animatable(0f) }
    val effectSignature = activeEffects.map { it.id }
    LaunchedEffect(effectSignature) {
        if (activeEffects.isNotEmpty()) {
            effectProgress.snapTo(0f)
            effectProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing)
            )
        } else {
            effectProgress.snapTo(0f)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFF140D33))
            .border(2.5.dp, Color(0xFF4B3799), RoundedCornerShape(22.dp))
            .padding(6.dp)
    ) {
        val boardWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val cellPx = boardWidthPx / BOARD_SIZE
        val cellDp = maxWidth / BOARD_SIZE

        var dragStartPos by remember { mutableStateOf<Position?>(null) }
        var dragHandled by remember { mutableStateOf(false) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(board) {
                    detectTapGestures { offset ->
                        val c = (offset.x / cellPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                        val r = (offset.y / cellPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                        onCellTap(Position(r, c))
                    }
                }
                .pointerInput(board) {
                    var totalDx = 0f
                    var totalDy = 0f
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            val c = (startOffset.x / cellPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                            val r = (startOffset.y / cellPx).toInt().coerceIn(0, BOARD_SIZE - 1)
                            dragStartPos = Position(r, c)
                            dragHandled = false
                            totalDx = 0f
                            totalDy = 0f
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            if (dragHandled) return@detectDragGestures
                            totalDx += dragAmount.x
                            totalDy += dragAmount.y
                            val threshold = cellPx * 0.34f
                            val origin = dragStartPos ?: return@detectDragGestures
                            if (abs(totalDx) > threshold || abs(totalDy) > threshold) {
                                dragHandled = true
                                val target = if (abs(totalDx) > abs(totalDy)) {
                                    Position(origin.row, origin.col + if (totalDx > 0) 1 else -1)
                                } else {
                                    Position(origin.row + if (totalDy > 0) 1 else -1, origin.col)
                                }
                                if (target.inBounds()) {
                                    onSwipeSwap(origin, target)
                                }
                            }
                        },
                        onDragEnd = {
                            dragStartPos = null
                            dragHandled = false
                        },
                        onDragCancel = {
                            dragStartPos = null
                            dragHandled = false
                        }
                    )
                }
        ) {
            // 1. Checkerboard cell backgrounds
            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    val cell = board[r][c]
                    if (!cell.isRestricted) {
                        val bgColor = if ((r + c) % 2 == 0) BoardCellDark else BoardCellLight
                        Box(
                            modifier = Modifier
                                .offset { IntOffset((c * cellPx).roundToInt(), (r * cellPx).roundToInt()) }
                                .size(cellDp)
                                .padding(1.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgColor)
                        )
                    }
                }
            }

            // 2. Animated gems & obstacles
            for (r in 0 until BOARD_SIZE) {
                for (c in 0 until BOARD_SIZE) {
                    val cell = board[r][c]
                    if (cell.isRestricted) continue

                    val pos = Position(r, c)
                    val swapShift = computeSwapShift(pos, swappingPair, revertingPair, cellPx)
                    val animatedShiftX by animateFloatAsState(
                        targetValue = swapShift.x,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "shiftX_${r}_$c"
                    )
                    val animatedShiftY by animateFloatAsState(
                        targetValue = swapShift.y,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "shiftY_${r}_$c"
                    )

                    val isSelected = selectedPosition == pos
                    val isHinted = hintPair?.first == pos || hintPair?.second == pos
                    val a11yDesc = buildString {
                        append("Row ${r + 1} Column ${c + 1} ")
                        cell.gem?.let { append(it.type.displayName) }
                        if (cell.obstacle != com.gempop.game.engine.ObstacleType.NONE) {
                            append(" ${cell.obstacle.name}")
                        }
                    }

                    key(cell.gem?.id ?: (r * 100L + c)) {
                        Box(
                            modifier = Modifier
                                .offset {
                                    IntOffset(
                                        (c * cellPx + animatedShiftX).roundToInt(),
                                        (r * cellPx + animatedShiftY).roundToInt()
                                    )
                                }
                                .size(cellDp)
                                .graphicsLayer {
                                    if (isSelected) {
                                        scaleX = 1.08f
                                        scaleY = 1.08f
                                    }
                                }
                                .semantics { contentDescription = a11yDesc }
                        ) {
                            GemCellCanvas(
                                cell = cell,
                                isSelected = isSelected,
                                isHinted = isHinted
                            )
                        }
                    }
                }
            }

            // 3. Animated Special Formations (4-bubble, 5-bubble, Bomb) & Activations (Laser, Color Nova)
            if (activeEffects.isNotEmpty()) {
                val p = effectProgress.value
                val fadeOut = (1f - p * 0.65f).coerceIn(0.1f, 1f)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    for (effect in activeEffects) {
                        when (effect) {
                            // 4-Bubble Formation: directional plasma rails collapsing into twin striped blades
                            is VisualEffectEvent.Match4Forge -> {
                                val ax = (effect.position.col + 0.5f) * cellPx
                                val ay = (effect.position.row + 0.5f) * cellPx
                                val anchor = Offset(ax, ay)
                                val forgeColor = effect.gemType.primaryColor()

                                effect.linePositions.forEach { lp ->
                                    val sx = (lp.col + 0.5f) * cellPx
                                    val sy = (lp.row + 0.5f) * cellPx
                                    val curX = sx + (ax - sx) * p
                                    val curY = sy + (ay - sy) * p
                                    drawLine(
                                        color = forgeColor.copy(alpha = 0.85f * fadeOut),
                                        start = Offset(curX, curY),
                                        end = anchor,
                                        strokeWidth = cellPx * 0.16f * (1f - p * 0.5f),
                                        cap = StrokeCap.Round
                                    )
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.9f * fadeOut),
                                        radius = cellPx * 0.14f * (1f - p * 0.4f),
                                        center = Offset(curX, curY)
                                    )
                                }

                                // Converging directional stripe blades across anchor
                                val bladeLen = cellPx * (0.45f + 0.65f * p)
                                if (effect.isHorizontalStripe) {
                                    for (dy in listOf(-cellPx * 0.16f, cellPx * 0.16f)) {
                                        drawLine(
                                            color = GoldCoin.copy(alpha = 0.9f * fadeOut),
                                            start = Offset(ax - bladeLen, ay + dy),
                                            end = Offset(ax + bladeLen, ay + dy),
                                            strokeWidth = 5f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                } else {
                                    for (dx in listOf(-cellPx * 0.16f, cellPx * 0.16f)) {
                                        drawLine(
                                            color = GoldCoin.copy(alpha = 0.9f * fadeOut),
                                            start = Offset(ax + dx, ay - bladeLen),
                                            end = Offset(ax + dx, ay + bladeLen),
                                            strokeWidth = 5f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }

                                drawCircle(
                                    color = Color.White.copy(alpha = 0.85f * (1f - p)),
                                    radius = cellPx * (0.35f + 0.55f * p),
                                    center = anchor,
                                    style = Stroke(width = 6f * (1f - p * 0.7f))
                                )
                            }

                            // 5-Bubble Formation: chromatic vortex + 8-ray rainbow burst into Color Blast / Rainbow gem
                            is VisualEffectEvent.Match5Forge -> {
                                val ax = (effect.position.col + 0.5f) * cellPx
                                val ay = (effect.position.row + 0.5f) * cellPx
                                val anchor = Offset(ax, ay)
                                val palette = listOf(RubyMain, TopazMain, EmeraldMain, SapphireMain, AmethystMain)

                                // Spiraling chromatic comets from each of the 5+ matched gems
                                effect.linePositions.forEachIndexed { idx, lp ->
                                    val sx = (lp.col + 0.5f) * cellPx
                                    val sy = (lp.row + 0.5f) * cellPx
                                    val spiralAngle = p * PI.toFloat() * 1.6f + idx * 0.9f
                                    val spiralOffset = (1f - p) * cellPx * 0.35f
                                    val curX = sx + (ax - sx) * p + cos(spiralAngle) * spiralOffset
                                    val curY = sy + (ay - sy) * p + sin(spiralAngle) * spiralOffset
                                    val cometColor = palette[idx % palette.size]
                                    drawLine(
                                        color = cometColor.copy(alpha = 0.92f * fadeOut),
                                        start = Offset(curX, curY),
                                        end = anchor,
                                        strokeWidth = cellPx * 0.14f,
                                        cap = StrokeCap.Round
                                    )
                                    drawCircle(
                                        color = Color.White.copy(alpha = 0.95f * fadeOut),
                                        radius = cellPx * 0.16f * (1f - p * 0.3f),
                                        center = Offset(curX, curY)
                                    )
                                }

                                // 8 rotating prismatic rays at center
                                val rayLen = cellPx * (0.55f + 0.95f * p)
                                for (k in 0 until 8) {
                                    val angle = k * (PI.toFloat() / 4f) + p * 1.4f
                                    val rayColor = palette[k % palette.size]
                                    drawLine(
                                        color = rayColor.copy(alpha = 0.85f * (1f - p * 0.45f)),
                                        start = anchor,
                                        end = Offset(ax + cos(angle) * rayLen, ay + sin(angle) * rayLen),
                                        strokeWidth = if (effect.isRainbow) 7f else 5.5f,
                                        cap = StrokeCap.Round
                                    )
                                }

                                // Multi-color concentric halo
                                drawCircle(
                                    brush = Brush.sweepGradient(palette + palette.first(), center = anchor),
                                    radius = cellPx * (0.42f + 0.72f * p),
                                    center = anchor,
                                    alpha = 0.88f * (1f - p * 0.55f),
                                    style = Stroke(width = 7f)
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.9f * (1f - p * 0.4f)),
                                    radius = cellPx * (0.28f * (1f - p * 0.5f) + 0.14f),
                                    center = anchor
                                )
                            }

                            // T/L Bomb Formation: golden ember implosion ring
                            is VisualEffectEvent.BombForge -> {
                                val ax = (effect.position.col + 0.5f) * cellPx
                                val ay = (effect.position.row + 0.5f) * cellPx
                                val anchor = Offset(ax, ay)
                                val bombColor = Color(0xFFFF9800)

                                effect.linePositions.forEach { lp ->
                                    val sx = (lp.col + 0.5f) * cellPx
                                    val sy = (lp.row + 0.5f) * cellPx
                                    val cx = sx + (ax - sx) * p
                                    val cy = sy + (ay - sy) * p
                                    drawCircle(
                                        color = bombColor.copy(alpha = 0.85f * fadeOut),
                                        radius = cellPx * 0.14f,
                                        center = Offset(cx, cy)
                                    )
                                }
                                drawCircle(
                                    color = GoldCoin.copy(alpha = 0.9f * (1f - p * 0.5f)),
                                    radius = cellPx * (0.85f - 0.35f * p),
                                    center = anchor,
                                    style = Stroke(width = 6f)
                                )
                            }

                            // 4-Bubble Use (Striped Gem activation): high-energy sweeping laser beam + twin shock heads
                            is VisualEffectEvent.LaserBeam -> {
                                val cx = (effect.origin.col + 0.5f) * cellPx
                                val cy = (effect.origin.row + 0.5f) * cellPx
                                val beamColor = effect.gemType.primaryColor()
                                val stroke = cellPx * 0.48f * effect.spanWidth * (1f - p * 0.25f)
                                val spreadX = size.width * (0.25f + 0.75f * p)
                                val spreadY = size.height * (0.25f + 0.75f * p)

                                if (effect.horizontal) {
                                    val leftX = (cx - spreadX).coerceAtLeast(0f)
                                    val rightX = (cx + spreadX).coerceAtMost(size.width)
                                    drawLine(
                                        color = beamColor.copy(alpha = 0.65f * fadeOut),
                                        start = Offset(leftX, cy),
                                        end = Offset(rightX, cy),
                                        strokeWidth = stroke,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.95f * fadeOut),
                                        start = Offset(leftX, cy),
                                        end = Offset(rightX, cy),
                                        strokeWidth = stroke * 0.32f,
                                        cap = StrokeCap.Round
                                    )
                                    // Twin traveling plasma heads
                                    drawCircle(color = GoldCoin.copy(alpha = fadeOut), radius = stroke * 0.45f, center = Offset(leftX, cy))
                                    drawCircle(color = GoldCoin.copy(alpha = fadeOut), radius = stroke * 0.45f, center = Offset(rightX, cy))
                                }
                                if (effect.vertical) {
                                    val topY = (cy - spreadY).coerceAtLeast(0f)
                                    val bottomY = (cy + spreadY).coerceAtMost(size.height)
                                    drawLine(
                                        color = beamColor.copy(alpha = 0.65f * fadeOut),
                                        start = Offset(cx, topY),
                                        end = Offset(cx, bottomY),
                                        strokeWidth = stroke,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = Color.White.copy(alpha = 0.95f * fadeOut),
                                        start = Offset(cx, topY),
                                        end = Offset(cx, bottomY),
                                        strokeWidth = stroke * 0.32f,
                                        cap = StrokeCap.Round
                                    )
                                    drawCircle(color = GoldCoin.copy(alpha = fadeOut), radius = stroke * 0.45f, center = Offset(cx, topY))
                                    drawCircle(color = GoldCoin.copy(alpha = fadeOut), radius = stroke * 0.45f, center = Offset(cx, bottomY))
                                }
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.85f * (1f - p)),
                                    radius = cellPx * (0.4f + 0.5f * p),
                                    center = Offset(cx, cy)
                                )
                            }

                            is VisualEffectEvent.GemBurst -> {
                                val cx = (effect.position.col + 0.5f) * cellPx
                                val cy = (effect.position.row + 0.5f) * cellPx
                                val baseR = if (effect.isExplosion) cellPx * 1.45f else cellPx * 0.52f
                                val r = baseR * (0.55f + 0.65f * p)
                                drawCircle(
                                    color = effect.gemType.primaryColor().copy(alpha = 0.48f * fadeOut),
                                    radius = r,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.72f * fadeOut),
                                    radius = r * 0.42f,
                                    center = Offset(cx, cy)
                                )
                            }

                            // 5-Bubble Use (Color Blast / Rainbow activation): chromatic shockwave dome + jagged lightning zaps
                            is VisualEffectEvent.ColorZap -> {
                                val ox = (effect.origin.col + 0.5f) * cellPx
                                val oy = (effect.origin.row + 0.5f) * cellPx
                                val origin = Offset(ox, oy)
                                val palette = listOf(RubyMain, TopazMain, EmeraldMain, SapphireMain, AmethystMain)
                                val boltColor = if (effect.targetColor == com.gempop.game.engine.GemType.DIAMOND) {
                                    GoldCoin
                                } else {
                                    effect.targetColor.primaryColor()
                                }

                                // Expanding prismatic nova dome around origin
                                drawCircle(
                                    brush = Brush.sweepGradient(palette + palette.first(), center = origin),
                                    radius = cellPx * (0.5f + 2.2f * p),
                                    center = origin,
                                    alpha = 0.65f * (1f - p * 0.65f),
                                    style = Stroke(width = 8f)
                                )

                                val zapReach = (p * 1.35f).coerceIn(0f, 1f)
                                effect.targets.forEachIndexed { idx, t ->
                                    val tx = (t.col + 0.5f) * cellPx
                                    val ty = (t.row + 0.5f) * cellPx
                                    val reachX = ox + (tx - ox) * zapReach
                                    val reachY = oy + (ty - oy) * zapReach

                                    // Jagged 2-segment lightning bolt with deterministic perpendicular jitter
                                    val midX = (ox + reachX) * 0.5f + ((idx % 3) - 1) * cellPx * 0.22f
                                    val midY = (oy + reachY) * 0.5f + (((idx + 1) % 3) - 1) * cellPx * 0.22f
                                    val boltPath = Path().apply {
                                        moveTo(ox, oy)
                                        lineTo(midX, midY)
                                        lineTo(reachX, reachY)
                                    }
                                    drawPath(
                                        path = boltPath,
                                        color = boltColor.copy(alpha = 0.85f * fadeOut),
                                        style = Stroke(width = 8f, cap = StrokeCap.Round)
                                    )
                                    drawPath(
                                        path = boltPath,
                                        color = Color.White.copy(alpha = 0.92f * fadeOut),
                                        style = Stroke(width = 3f, cap = StrokeCap.Round)
                                    )

                                    if (zapReach > 0.7f) {
                                        drawCircle(
                                            color = boltColor.copy(alpha = 0.7f * fadeOut),
                                            radius = cellPx * (0.28f + 0.42f * p),
                                            center = Offset(tx, ty),
                                            style = Stroke(width = 4f)
                                        )
                                    }
                                }
                            }

                            is VisualEffectEvent.ScorePopup -> Unit
                        }
                    }
                }
            }

            // 4. Floating score popups
            activeEffects.filterIsInstance<VisualEffectEvent.ScorePopup>().forEach { popup ->
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut(),
                    modifier = Modifier.offset {
                        IntOffset(
                            (popup.position.col * cellPx).roundToInt().coerceIn(0, (boardWidthPx - cellPx * 2).roundToInt().coerceAtLeast(0)),
                            (popup.position.row * cellPx).roundToInt()
                        )
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xCC120B2E), RoundedCornerShape(10.dp))
                            .border(1.dp, GoldCoin, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val comboSuffix = if (popup.comboMultiplier > 1) " x${popup.comboMultiplier}!" else ""
                        Text(
                            text = "+${popup.points}$comboSuffix",
                            color = GoldCoin,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

private fun computeSwapShift(
    pos: Position,
    swappingPair: Pair<Position, Position>?,
    revertingPair: Pair<Position, Position>?,
    cellPx: Float
): Offset {
    val active = swappingPair ?: revertingPair ?: return Offset.Zero
    val (a, b) = active
    val sign = if (swappingPair != null) 1f else 0.45f
    return when (pos) {
        a -> Offset((b.col - a.col) * cellPx * sign, (b.row - a.row) * cellPx * sign)
        b -> Offset((a.col - b.col) * cellPx * sign, (a.row - b.row) * cellPx * sign)
        else -> Offset.Zero
    }
}
