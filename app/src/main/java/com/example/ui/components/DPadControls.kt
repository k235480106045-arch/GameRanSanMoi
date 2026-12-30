package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Direction
import com.example.ui.theme.OutlineStrong
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SnakeBody
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary

@Composable
fun DPadControls(
    onDirectionPress: (Direction) -> Unit,
    enabled: Boolean,
    buttonSize: Dp = 68.dp,
    modifier: Modifier = Modifier,
) {
    val gap = 10.dp
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        DPadArrowButton(
            icon = Icons.Rounded.KeyboardArrowUp,
            contentDescription = stringResource(R.string.cd_direction_up),
            testTag = "btn_direction_up",
            buttonSize = buttonSize,
            enabled = enabled,
            onClick = { onDirectionPress(Direction.UP) },
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DPadArrowButton(
                icon = Icons.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.cd_direction_left),
                testTag = "btn_direction_left",
                buttonSize = buttonSize,
                enabled = enabled,
                onClick = { onDirectionPress(Direction.LEFT) },
            )
            Spacer(modifier = Modifier.size(buttonSize * 0.72f))
            DPadArrowButton(
                icon = Icons.Rounded.KeyboardArrowRight,
                contentDescription = stringResource(R.string.cd_direction_right),
                testTag = "btn_direction_right",
                buttonSize = buttonSize,
                enabled = enabled,
                onClick = { onDirectionPress(Direction.RIGHT) },
            )
        }
        DPadArrowButton(
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDescription = stringResource(R.string.cd_direction_down),
            testTag = "btn_direction_down",
            buttonSize = buttonSize,
            enabled = enabled,
            onClick = { onDirectionPress(Direction.DOWN) },
        )
    }
}

@Composable
private fun DPadArrowButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    buttonSize: Dp,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "dpad_scale",
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            !enabled -> SurfaceCard.copy(alpha = 0.6f)
            isPressed -> SurfaceElevated
            else -> SurfaceCard
        },
        label = "dpad_container",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed && enabled) SnakeBody else OutlineStrong,
        label = "dpad_border",
    )
    val iconTint by animateColorAsState(
        targetValue = when {
            !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
            isPressed -> SnakeBody
            else -> TextPrimary
        },
        label = "dpad_icon",
    )

    val safeButtonSize = if (buttonSize < 56.dp) 56.dp else buttonSize
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(
            width = if (isPressed) 2.dp else 1.5.dp,
            color = if (enabled) borderColor else OutlineSubtle,
        ),
        tonalElevation = if (isPressed) 0.dp else 3.dp,
        shadowElevation = if (isPressed) 0.dp else 4.dp,
        modifier = Modifier
            .size(safeButtonSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(testTag),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(safeButtonSize * 0.54f),
            )
        }
    }
}
