package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Direction
import com.example.model.FoodItem
import com.example.model.FoodType
import com.example.model.GRID_SIZE
import com.example.model.GridPoint
import com.example.model.SnakePattern
import com.example.model.SnakeSkin
import com.example.ui.theme.AccentGold
import com.example.ui.theme.BoardBg
import com.example.ui.theme.BoardCellAlt
import com.example.ui.theme.BoardGridLine
import com.example.ui.theme.FoodGlow
import com.example.ui.theme.FoodHighlight
import com.example.ui.theme.FoodLeaf
import com.example.ui.theme.FoodRed
import com.example.ui.theme.FoodRedDeep
import kotlin.math.abs

@Composable
fun GameBoard(
    snake: List<GridPoint>,
    direction: Direction,
    food: FoodItem?,
    skin: SnakeSkin,
    onSwipeDirection: (Direction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnSwipe by rememberUpdatedState(onSwipeDirection)
    val boardDescription = stringResource(R.string.cd_game_board)
    val swipeThresholdPx = with(LocalDensity.current) { 24.dp.toPx() }
    val boardShape = RoundedCornerShape(14.dp)

    val infiniteTransition = rememberInfiniteTransition(label = "big_food_pulse")
    val bigFoodPulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "big_food_scale",
    )

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(boardShape)
            .background(BoardBg)
            .border(
                width = 2.5.dp,
                color = skin.accentColor,
                shape = boardShape,
            )
            .padding(2.dp)
            .semantics { contentDescription = boardDescription }
            .testTag("game_board")
            .pointerInput(swipeThresholdPx) {
                var accumX = 0f
                var accumY = 0f
                detectDragGestures(
                    onDragStart = {
                        accumX = 0f
                        accumY = 0f
                    },
                    onDragEnd = {
                        accumX = 0f
                        accumY = 0f
                    },
                    onDragCancel = {
                        accumX = 0f
                        accumY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumX += dragAmount.x
                        accumY += dragAmount.y
                        val absX = abs(accumX)
                        val absY = abs(accumY)
                        if (absX >= swipeThresholdPx || absY >= swipeThresholdPx) {
                            val dir = if (absX > absY) {
                                if (accumX > 0f) Direction.RIGHT else Direction.LEFT
                            } else {
                                if (accumY > 0f) Direction.DOWN else Direction.UP
                            }
                            currentOnSwipe(dir)
                            accumX = 0f
                            accumY = 0f
                        }
                    },
                )
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellSize = minOf(size.width, size.height) / GRID_SIZE.toFloat()
            drawGrid(cellSize)
            if (food != null) {
                drawFood(food, cellSize, bigFoodPulse)
            }
            drawSnake(snake, direction, skin, cellSize)
        }
    }
}

private fun DrawScope.drawGrid(cellSize: Float) {
    for (row in 0 until GRID_SIZE) {
        for (col in 0 until GRID_SIZE) {
            if ((row + col) % 2 == 1) {
                drawRect(
                    color = BoardCellAlt,
                    topLeft = Offset(col * cellSize, row * cellSize),
                    size = Size(cellSize, cellSize),
                )
            }
        }
    }

    val strokeWidth = (cellSize * 0.04f).coerceAtLeast(0.8f)
    for (i in 1 until GRID_SIZE) {
        val pos = i * cellSize
        drawLine(
            color = BoardGridLine,
            start = Offset(pos, 0f),
            end = Offset(pos, GRID_SIZE * cellSize),
            strokeWidth = strokeWidth,
        )
        drawLine(
            color = BoardGridLine,
            start = Offset(0f, pos),
            end = Offset(GRID_SIZE * cellSize, pos),
            strokeWidth = strokeWidth,
        )
    }
}

private fun DrawScope.drawFood(
    food: FoodItem,
    cellSize: Float,
    bigPulse: Float,
) {
    val center = Offset(
        x = (food.position.x + 0.5f) * cellSize,
        y = (food.position.y + 0.53f) * cellSize,
    )
    val isBig = food.type == FoodType.BIG
    val baseRadius = if (isBig) cellSize * 0.44f * bigPulse else cellSize * 0.31f

    if (isBig) {
        drawCircle(
            color = AccentGold.copy(alpha = 0.30f),
            radius = baseRadius * 1.48f,
            center = center,
        )
        drawCircle(
            color = AccentGold.copy(alpha = 0.85f),
            radius = baseRadius * 1.14f,
            center = center,
            style = Stroke(width = (cellSize * 0.08f).coerceAtLeast(1.5f)),
        )
    } else {
        drawCircle(
            color = FoodGlow,
            radius = baseRadius * 1.42f,
            center = center,
        )
    }

    drawCircle(
        color = FoodRedDeep,
        radius = baseRadius,
        center = center,
    )
    drawCircle(
        color = FoodRed,
        radius = baseRadius * 0.9f,
        center = Offset(center.x - baseRadius * 0.06f, center.y - baseRadius * 0.06f),
    )
    drawCircle(
        color = FoodHighlight,
        radius = baseRadius * 0.28f,
        center = Offset(center.x - baseRadius * 0.32f, center.y - baseRadius * 0.32f),
    )

    if (isBig) {
        drawCircle(
            color = Color.White.copy(alpha = 0.85f),
            radius = baseRadius * 0.13f,
            center = Offset(center.x + baseRadius * 0.26f, center.y - baseRadius * 0.22f),
        )
    }

    val leafPath = Path().apply {
        moveTo(center.x, center.y - baseRadius * 0.85f)
        quadraticTo(
            center.x + baseRadius * 0.48f,
            center.y - baseRadius * 1.42f,
            center.x + baseRadius * 0.68f,
            center.y - baseRadius * 1.04f,
        )
        quadraticTo(
            center.x + baseRadius * 0.3f,
            center.y - baseRadius * 0.72f,
            center.x,
            center.y - baseRadius * 0.85f,
        )
        close()
    }
    drawPath(path = leafPath, color = FoodLeaf)
}

private fun DrawScope.drawSnake(
    snake: List<GridPoint>,
    direction: Direction,
    skin: SnakeSkin,
    cellSize: Float,
) {
    if (snake.isEmpty()) return

    for (index in snake.lastIndex downTo 1) {
        val segment = snake[index]
        val isTail = index == snake.lastIndex
        val inset = if (isTail) cellSize * 0.14f else cellSize * 0.08f
        val segSize = cellSize - inset * 2f
        val corner = CornerRadius(cellSize * 0.28f, cellSize * 0.28f)
        val topLeft = Offset(
            x = segment.x * cellSize + inset,
            y = segment.y * cellSize + inset,
        )

        drawRoundRect(
            color = if (index % 2 == 0) skin.bodyPrimary else skin.bodySecondary,
            topLeft = topLeft,
            size = Size(segSize, segSize),
            cornerRadius = corner,
        )

        drawSegmentPattern(
            pattern = skin.pattern,
            topLeft = topLeft,
            segSize = segSize,
            isEven = index % 2 == 0,
        )
    }

    val head = snake.first()
    val headInset = cellSize * 0.04f
    val headSize = cellSize - headInset * 2f
    val headTopLeft = Offset(
        x = head.x * cellSize + headInset,
        y = head.y * cellSize + headInset,
    )
    val headCorner = CornerRadius(cellSize * 0.34f, cellSize * 0.34f)

    drawRoundRect(
        color = skin.headColor,
        topLeft = headTopLeft,
        size = Size(headSize, headSize),
        cornerRadius = headCorner,
    )
    drawRoundRect(
        color = skin.headBorderColor,
        topLeft = headTopLeft,
        size = Size(headSize, headSize),
        cornerRadius = headCorner,
        style = Stroke(width = (cellSize * 0.07f).coerceAtLeast(1.2f)),
    )

    if (skin.pattern == SnakePattern.ROYAL_DIAMOND) {
        val cx = headTopLeft.x + headSize * 0.44f
        val cy = headTopLeft.y + headSize * 0.5f
        val d = headSize * 0.14f
        val crest = Path().apply {
            moveTo(cx, cy - d)
            lineTo(cx + d, cy)
            lineTo(cx, cy + d)
            lineTo(cx - d, cy)
            close()
        }
        drawPath(crest, color = skin.bodyPrimary.copy(alpha = 0.85f))
    }

    drawSnakeEyes(headTopLeft, headSize, direction, skin)
}

private fun DrawScope.drawSegmentPattern(
    pattern: SnakePattern,
    topLeft: Offset,
    segSize: Float,
    isEven: Boolean,
) {
    val cx = topLeft.x + segSize * 0.5f
    val cy = topLeft.y + segSize * 0.5f

    when (pattern) {
        SnakePattern.CLASSIC -> {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.16f),
                topLeft = Offset(topLeft.x + segSize * 0.14f, topLeft.y + segSize * 0.12f),
                size = Size(segSize * 0.72f, segSize * 0.22f),
                cornerRadius = CornerRadius(segSize * 0.12f, segSize * 0.12f),
            )
        }
        SnakePattern.FROST -> {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.32f),
                topLeft = Offset(topLeft.x + segSize * 0.14f, topLeft.y + segSize * 0.14f),
                size = Size(segSize * 0.72f, segSize * 0.24f),
                cornerRadius = CornerRadius(segSize * 0.12f, segSize * 0.12f),
            )
            if (isEven) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.36f),
                    radius = segSize * 0.12f,
                    center = Offset(cx, cy + segSize * 0.14f),
                )
            }
        }
        SnakePattern.CHEVRON -> {
            val d = segSize * 0.22f
            val diamond = Path().apply {
                moveTo(cx, cy - d)
                lineTo(cx + d, cy)
                lineTo(cx, cy + d)
                lineTo(cx - d, cy)
                close()
            }
            drawPath(
                diamond,
                color = Color(0xFF78350F).copy(alpha = 0.26f),
            )
        }
        SnakePattern.CRYSTAL -> {
            drawCircle(
                color = Color.White.copy(alpha = if (isEven) 0.38f else 0.22f),
                radius = segSize * 0.18f,
                center = Offset(cx, cy),
            )
        }
        SnakePattern.METALLIC -> {
            drawRoundRect(
                color = Color.White.copy(alpha = 0.42f),
                topLeft = Offset(topLeft.x + segSize * 0.12f, topLeft.y + segSize * 0.16f),
                size = Size(segSize * 0.76f, segSize * 0.16f),
                cornerRadius = CornerRadius(segSize * 0.08f, segSize * 0.08f),
            )
            drawRoundRect(
                color = Color(0xFF1E293B).copy(alpha = 0.20f),
                topLeft = Offset(topLeft.x + segSize * 0.12f, topLeft.y + segSize * 0.66f),
                size = Size(segSize * 0.76f, segSize * 0.14f),
                cornerRadius = CornerRadius(segSize * 0.07f, segSize * 0.07f),
            )
        }
        SnakePattern.ROYAL_DIAMOND -> {
            val d = segSize * 0.24f
            val diamond = Path().apply {
                moveTo(cx, cy - d)
                lineTo(cx + d, cy)
                lineTo(cx, cy + d)
                lineTo(cx - d, cy)
                close()
            }
            drawPath(
                diamond,
                color = Color.White.copy(alpha = 0.40f),
            )
        }
    }
}

private fun DrawScope.drawSnakeEyes(
    headTopLeft: Offset,
    headSize: Float,
    direction: Direction,
    skin: SnakeSkin,
) {
    val eyeRadius = headSize * 0.14f
    val pupilRadius = headSize * 0.075f
    val nearEdge = 0.70f
    val farEdge = 0.30f
    val spreadLow = 0.28f
    val spreadHigh = 0.72f

    val (eye1, eye2, pupilShift) = when (direction) {
        Direction.RIGHT -> Triple(
            Offset(headTopLeft.x + headSize * nearEdge, headTopLeft.y + headSize * spreadLow),
            Offset(headTopLeft.x + headSize * nearEdge, headTopLeft.y + headSize * spreadHigh),
            Offset(pupilRadius * 0.4f, 0f),
        )
        Direction.LEFT -> Triple(
            Offset(headTopLeft.x + headSize * farEdge, headTopLeft.y + headSize * spreadLow),
            Offset(headTopLeft.x + headSize * farEdge, headTopLeft.y + headSize * spreadHigh),
            Offset(-pupilRadius * 0.4f, 0f),
        )
        Direction.UP -> Triple(
            Offset(headTopLeft.x + headSize * spreadLow, headTopLeft.y + headSize * farEdge),
            Offset(headTopLeft.x + headSize * spreadHigh, headTopLeft.y + headSize * farEdge),
            Offset(0f, -pupilRadius * 0.4f),
        )
        Direction.DOWN -> Triple(
            Offset(headTopLeft.x + headSize * spreadLow, headTopLeft.y + headSize * nearEdge),
            Offset(headTopLeft.x + headSize * spreadHigh, headTopLeft.y + headSize * nearEdge),
            Offset(0f, pupilRadius * 0.4f),
        )
    }

    drawCircle(color = skin.eyeWhiteColor, radius = eyeRadius, center = eye1)
    drawCircle(color = skin.eyeWhiteColor, radius = eyeRadius, center = eye2)
    drawCircle(color = skin.eyePupilColor, radius = pupilRadius, center = eye1 + pupilShift)
    drawCircle(color = skin.eyePupilColor, radius = pupilRadius, center = eye2 + pupilShift)
}
