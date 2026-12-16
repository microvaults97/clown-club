package com.ladmoqo4.tagvun.presentation.game

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ladmoqo4.tagvun.core.config.GameConfig
import com.ladmoqo4.tagvun.core.theme.Amethyst
import com.ladmoqo4.tagvun.core.theme.AmethystDeep
import com.ladmoqo4.tagvun.core.theme.AppraisalGold
import com.ladmoqo4.tagvun.core.theme.BorderLight
import com.ladmoqo4.tagvun.core.theme.BorderSoft
import com.ladmoqo4.tagvun.core.theme.FlawCrimson
import com.ladmoqo4.tagvun.core.theme.FlawMuted
import com.ladmoqo4.tagvun.core.theme.Lilac
import com.ladmoqo4.tagvun.core.theme.SurfaceGlass
import com.ladmoqo4.tagvun.domain.model.CellState
import com.ladmoqo4.tagvun.domain.model.CutPlane
import com.ladmoqo4.tagvun.domain.model.StoneGrid
import kotlin.math.abs

@Composable
fun StoneBoard(
    state: GameUiState,
    boardSize: Dp,
    modifier: Modifier = Modifier
) {
    val spin by animateFloatAsState(
        targetValue = state.orientation * 90f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "spin"
    )
    val shard by animateFloatAsState(
        targetValue = if (state.phase == GamePhase.CUTTING) 1f else 0f,
        animationSpec = tween(if (state.phase == GamePhase.CUTTING) 420 else 1),
        label = "shard"
    )
    val scatter by animateFloatAsState(
        targetValue = if (state.phase == GamePhase.SHATTERING) 1f else 0f,
        animationSpec = tween(520),
        label = "scatter"
    )
    val shake by animateFloatAsState(
        targetValue = if (state.phase == GamePhase.SHATTERING) 1f else 0f,
        animationSpec = tween(220),
        label = "shake"
    )
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .size(boardSize)
            .graphicsLayer {
                translationX = (if (scatter > 0f) abs(0.5f - scatter) * 16f else 0f) * shake
            }
            .shadow(12.dp, shape, ambientColor = Amethyst, spotColor = Color.Black)
            .clip(shape)
            .background(SurfaceGlass.copy(alpha = 0.88f))
            .border(2.dp, BorderSoft, shape)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp)
                .graphicsLayer { rotationZ = spin - state.orientation * 90f }
        ) {
            drawLamp()
            drawPlaneTint(state)
            drawCells(state, shard, scatter)
            drawGuides(state)
            drawSelectedPlane(state)
        }
    }
}

private fun DrawScope.frame(): Float = GameConfig.BOARD_PAD_DP.dp.toPx()

private fun DrawScope.cellSize(): Float =
    (size.width - 2f * frame()) / GameConfig.GRID_SIZE.toFloat()

private fun DrawScope.toPixel(x: Float, y: Float): Offset {
    val cell = cellSize()
    return Offset(frame() + (x + 0.5f) * cell, frame() + (y + 0.5f) * cell)
}

private fun DrawScope.drawLamp() {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(AppraisalGold.copy(alpha = 0.10f), Color.Transparent),
            center = Offset(size.width * 0.22f, size.height * 0.18f),
            radius = size.minDimension * 0.75f
        ),
        radius = size.minDimension * 0.75f,
        center = Offset(size.width * 0.22f, size.height * 0.18f)
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.45f)),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.minDimension * 0.80f
        ),
        radius = size.minDimension * 0.80f,
        center = Offset(size.width / 2f, size.height / 2f)
    )
}

private fun DrawScope.drawPlaneTint(state: GameUiState) {
    val plane = state.selectedPlane ?: return
    val cell = cellSize()
    val grid = state.grid
    for (y in 0 until grid.size) {
        for (x in 0 until grid.size) {
            val discard = plane.removes(x, y)
            drawRect(
                color = if (discard) {
                    FlawCrimson.copy(alpha = 0.12f)
                } else {
                    Amethyst.copy(alpha = 0.10f)
                },
                topLeft = Offset(frame() + x * cell, frame() + y * cell),
                size = Size(cell, cell)
            )
        }
    }
}

private fun DrawScope.drawCells(state: GameUiState, shard: Float, scatter: Float) {
    val grid = state.grid
    val cell = cellSize()
    val radius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
    val stoneBrush = Brush.linearGradient(
        colors = listOf(Amethyst.copy(alpha = 0.78f), AmethystDeep.copy(alpha = 0.92f)),
        start = Offset(frame(), frame()),
        end = Offset(size.width - frame(), size.height - frame())
    )
    val centre = (grid.size - 1) / 2f
    for (y in 0 until grid.size) {
        for (x in 0 until grid.size) {
            val cellState = grid.at(x, y)
            if (cellState == CellState.EMPTY) continue
            val index = y * grid.size + x
            var alpha = 1f
            var dx = 0f
            var dy = 0f
            if (state.pendingRemoved.contains(index) && shard > 0f) {
                alpha = 1f - shard
                dx = (x - centre) * shard * 6f
                dy = shard * 20f
            }
            if (scatter > 0f) {
                alpha = 1f - scatter
                dx += (x - centre) * scatter * 14f
                dy += (y - centre) * scatter * 14f
            }
            if (alpha <= 0.02f) continue
            val topLeft = Offset(frame() + x * cell + dx, frame() + y * cell + dy)
            val boxSize = Size(cell - 1.5f, cell - 1.5f)
            drawRoundRect(
                brush = stoneBrush,
                topLeft = topLeft,
                size = boxSize,
                cornerRadius = radius,
                alpha = alpha
            )
            drawRoundRect(
                color = Lilac.copy(alpha = 0.35f),
                topLeft = topLeft,
                size = boxSize,
                cornerRadius = radius,
                alpha = alpha,
                style = Stroke(width = 0.8.dp.toPx())
            )
            if (cellState == CellState.FLAW) {
                if (state.revealFlaws) {
                    drawRoundRect(
                        color = FlawCrimson.copy(alpha = 0.85f),
                        topLeft = topLeft,
                        size = boxSize,
                        cornerRadius = radius,
                        alpha = alpha
                    )
                    drawCircle(
                        color = FlawCrimson.copy(alpha = 0.30f),
                        radius = cell * 0.78f,
                        center = Offset(topLeft.x + cell / 2f, topLeft.y + cell / 2f),
                        alpha = alpha
                    )
                } else {
                    drawRoundRect(
                        color = FlawMuted.copy(alpha = 0.75f),
                        topLeft = topLeft,
                        size = boxSize,
                        cornerRadius = radius,
                        alpha = alpha
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawGuides(state: GameUiState) {
    if (!state.planeGuides) return
    val selected = state.selectedPlane
    for (plane in state.planes) {
        if (plane == selected) continue
        val ends = planeEnds(plane, state.grid) ?: continue
        drawLine(
            color = BorderLight.copy(alpha = 0.55f),
            start = toPixel(ends.first.x, ends.first.y),
            end = toPixel(ends.second.x, ends.second.y),
            strokeWidth = 1.dp.toPx()
        )
    }
}

private fun DrawScope.drawSelectedPlane(state: GameUiState) {
    val plane = state.selectedPlane ?: return
    val ends = planeEnds(plane, state.grid) ?: return
    val start = toPixel(ends.first.x, ends.first.y)
    val end = toPixel(ends.second.x, ends.second.y)
    drawLine(
        color = AppraisalGold.copy(alpha = 0.35f),
        start = start,
        end = end,
        strokeWidth = 6.dp.toPx(),
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
    )
    drawLine(
        color = AppraisalGold,
        start = start,
        end = end,
        strokeWidth = 2.dp.toPx()
    )
}

private fun planeEnds(plane: CutPlane, grid: StoneGrid): Pair<Offset, Offset>? {
    val lo = -0.5f
    val hi = grid.size - 0.5f
    val coefficients = when (plane.angleDeg) {
        0 -> 0f to 1f
        45 -> 1f to 1f
        90 -> 1f to 0f
        else -> 1f to -1f
    }
    val a = coefficients.first
    val b = coefficients.second
    val c = if (plane.discardAbove) plane.offset - 0.5f else plane.offset + 0.5f
    val points = ArrayList<Offset>()
    if (b != 0f) {
        for (x in listOf(lo, hi)) {
            val y = (c - a * x) / b
            if (y in lo..hi) points.add(Offset(x, y))
        }
    }
    if (a != 0f) {
        for (y in listOf(lo, hi)) {
            val x = (c - b * y) / a
            if (x in lo..hi) points.add(Offset(x, y))
        }
    }
    if (points.size < 2) return null
    var best = points[0] to points[1]
    var bestDistance = -1f
    for (i in points.indices) {
        for (j in i + 1 until points.size) {
            val dx = points[i].x - points[j].x
            val dy = points[i].y - points[j].y
            val distance = dx * dx + dy * dy
            if (distance > bestDistance) {
                bestDistance = distance
                best = points[i] to points[j]
            }
        }
    }
    if (bestDistance <= 0f) return null
    return best
}
