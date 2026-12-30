package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.example.R
import com.example.model.Direction
import com.example.model.FoodType
import com.example.model.GameStatus
import com.example.model.GameUiState
import com.example.model.SMALL_FOODS_PER_BIG
import com.example.ui.components.DPadControls
import com.example.ui.components.GameBoard
import com.example.ui.components.GameOverDialog
import com.example.ui.components.PauseDialog
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentGoldContainer
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBgTop
import com.example.ui.theme.OutlineStrong
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.ScoreNumberStyle
import com.example.ui.theme.SnakeBody
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GameScreen(
    uiState: GameUiState,
    onDirectionInput: (Direction) -> Unit,
    onTogglePause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onBackHome: () -> Unit,
) {
    BackHandler {
        when (uiState.status) {
            GameStatus.PLAYING -> onTogglePause()
            GameStatus.PAUSED -> onBackHome()
            GameStatus.GAME_OVER, GameStatus.VICTORY -> onBackHome()
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(ObsidianBgTop, ObsidianBg),
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
        ) {
            val topBarEstimate = 62.dp
            val statusStripEstimate = 34.dp
            val hintEstimate = 26.dp
            val spacingEstimate = 38.dp
            val remainingHeight = (maxHeight - topBarEstimate - statusStripEstimate - hintEstimate - spacingEstimate)
                .coerceAtLeast(240.dp)

            val idealBoardSize = min(maxWidth, remainingHeight * 0.58f)
            val spaceForDPad = (remainingHeight - idealBoardSize).coerceAtLeast(156.dp)
            val dPadButtonSize = ((spaceForDPad - 20.dp) / 3f).coerceIn(56.dp, 74.dp)
            val actualDPadHeight = dPadButtonSize * 3 + 20.dp
            val boardSize = min(maxWidth, (remainingHeight - actualDPadHeight).coerceAtLeast(180.dp))

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                TopGameBar(
                    score = uiState.score,
                    highScore = uiState.currentHighScore,
                    isPaused = uiState.status == GameStatus.PAUSED,
                    onTogglePause = onTogglePause,
                )

                GameStatusStrip(
                    difficultyLabel = stringResource(uiState.selectedDifficulty.labelRes),
                    speedMs = uiState.stepDelayMs,
                    smallFoodsSinceBig = uiState.smallFoodsSinceBig,
                    isBigFoodActive = uiState.food?.type == FoodType.BIG,
                    snakeLength = uiState.snake.size,
                )

                GameBoard(
                    snake = uiState.snake,
                    direction = uiState.direction,
                    food = uiState.food,
                    skin = uiState.selectedSkin,
                    onSwipeDirection = onDirectionInput,
                    modifier = Modifier.size(boardSize),
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DPadControls(
                        onDirectionPress = onDirectionInput,
                        enabled = uiState.status == GameStatus.PLAYING,
                        buttonSize = dPadButtonSize,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Swipe,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.control_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        AnimatedVisibility(
            visible = uiState.unlockBannerSkin != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 66.dp),
        ) {
            val unlockedSkin = uiState.unlockBannerSkin
            if (unlockedSkin != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AccentGoldContainer,
                    border = BorderStroke(1.5.dp, AccentGold),
                    shadowElevation = 6.dp,
                    modifier = Modifier.testTag("unlock_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(
                                R.string.skin_unlocked_banner_format,
                                stringResource(unlockedSkin.nameRes),
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    if (uiState.status == GameStatus.PAUSED) {
        PauseDialog(
            score = uiState.score,
            pausedByLifecycle = uiState.pausedByLifecycle,
            onResume = onResume,
            onRestart = onRestart,
            onBackHome = onBackHome,
        )
    }

    val endReason = uiState.gameOverReason
    if ((uiState.status == GameStatus.GAME_OVER || uiState.status == GameStatus.VICTORY) && endReason != null) {
        GameOverDialog(
            score = uiState.score,
            highScore = uiState.currentHighScore,
            isNewHighScore = uiState.isNewHighScore,
            newlyUnlockedSkins = uiState.newlyUnlockedSkins,
            reason = endReason,
            onPlayAgain = onRestart,
            onBackHome = onBackHome,
        )
    }
}

@Composable
private fun TopGameBar(
    score: Int,
    highScore: Int,
    isPaused: Boolean,
    onTogglePause: () -> Unit,
) {
    val pauseCd = stringResource(
        if (isPaused) R.string.cd_resume_game else R.string.cd_pause_game,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HudScoreChip(
            label = stringResource(R.string.score_label),
            value = score.toString(),
            isHighScore = false,
            modifier = Modifier
                .weight(1f)
                .testTag("hud_score"),
        )
        HudScoreChip(
            label = stringResource(R.string.best_score_short),
            value = highScore.toString(),
            isHighScore = true,
            modifier = Modifier
                .weight(1f)
                .testTag("hud_high_score"),
        )
        FilledTonalButton(
            onClick = onTogglePause,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = SurfaceElevated,
                contentColor = TextPrimary,
            ),
            border = BorderStroke(1.2.dp, OutlineStrong),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
                .heightIn(min = 54.dp)
                .semantics { contentDescription = pauseCd }
                .testTag("btn_pause"),
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = null,
                tint = SnakeBody,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(
                    if (isPaused) R.string.button_resume else R.string.button_pause,
                ),
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun HudScoreChip(
    label: String,
    value: String,
    isHighScore: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, OutlineSubtle),
        modifier = modifier.heightIn(min = 54.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                if (isHighScore) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = AccentGold,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isHighScore) AccentGold else TextSecondary,
                    maxLines = 1,
                )
            }
            Text(
                text = value,
                style = ScoreNumberStyle,
                color = if (isHighScore) AccentGold else TextPrimary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun GameStatusStrip(
    difficultyLabel: String,
    speedMs: Long,
    smallFoodsSinceBig: Int,
    isBigFoodActive: Boolean,
    snakeLength: Int,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = SurfaceCard,
            border = BorderStroke(1.dp, OutlineSubtle),
        ) {
            Text(
                text = difficultyLabel,
                style = MaterialTheme.typography.labelMedium,
                color = SnakeBody,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }

        if (isBigFoodActive) {
            Surface(
                shape = RoundedCornerShape(50),
                color = AccentGoldContainer,
                border = BorderStroke(1.dp, AccentGold),
            ) {
                Text(
                    text = stringResource(R.string.big_food_active_badge),
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                )
            }
        } else {
            Text(
                text = stringResource(
                    R.string.small_food_progress_format,
                    smallFoodsSinceBig,
                    SMALL_FOODS_PER_BIG,
                ),
                style = MonoBadgeStyle,
                color = TextSecondary,
            )
        }

        Text(
            text = "${stringResource(R.string.speed_badge_format, speedMs)} • ${
                stringResource(R.string.length_format, snakeLength)
            }",
            style = MonoBadgeStyle,
            color = TextSecondary,
        )
    }
}
