package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Difficulty
import com.example.model.GameUiState
import com.example.model.SnakePattern
import com.example.model.SnakeSkin
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentGoldContainer
import com.example.ui.theme.BoardBg
import com.example.ui.theme.FoodHighlight
import com.example.ui.theme.FoodLeaf
import com.example.ui.theme.FoodRed
import com.example.ui.theme.HeroScoreStyle
import com.example.ui.theme.MonoBadgeStyle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianBgTop
import com.example.ui.theme.OnPrimaryDark
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.SnakeBody
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    uiState: GameUiState,
    onSelectDifficulty: (Difficulty) -> Unit,
    onSelectSkin: (SnakeSkin) -> Unit,
    onPlayClick: () -> Unit,
) {
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(ObsidianBgTop, ObsidianBg),
    )
    val bestOverall = uiState.overallBestScore
    val nextLockedSkin = SnakeSkin.nextLockedSkin(bestOverall)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SnakeEmblem(
                        skin = uiState.selectedSkin,
                        modifier = Modifier.size(92.dp),
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.displaySmall,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.game_subtitle),
                        style = MonoBadgeStyle,
                        color = uiState.selectedSkin.accentColor,
                        letterSpacing = MaterialTheme.typography.labelMedium.letterSpacing * 4f,
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceDark,
                        border = BorderStroke(1.2.dp, OutlineSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_high_score_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = AccentGold,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.high_score_label),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextSecondary,
                                    )
                                }
                                Text(
                                    text = stringResource(uiState.selectedDifficulty.labelRes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SnakeBody,
                                )
                            }
                            Text(
                                text = uiState.currentHighScore.toString(),
                                style = HeroScoreStyle,
                                color = TextPrimary,
                                modifier = Modifier.testTag("home_high_score_value"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.difficulty_section_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Difficulty.entries.forEach { difficulty ->
                            DifficultyCard(
                                difficulty = difficulty,
                                highScore = uiState.highScores.forDifficulty(difficulty),
                                selected = difficulty == uiState.selectedDifficulty,
                                onClick = { onSelectDifficulty(difficulty) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Snake Skin Section Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.skin_section_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, OutlineSubtle),
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.skin_unlocked_count_format,
                                    uiState.unlockedSkinCount,
                                    SnakeSkin.entries.size,
                                ),
                                style = MonoBadgeStyle,
                                color = uiState.selectedSkin.accentColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Progress to next unlock
                    if (nextLockedSkin != null) {
                        val remaining = (nextLockedSkin.requiredScore - bestOverall).coerceAtLeast(0)
                        val progress = (bestOverall.toFloat() / nextLockedSkin.requiredScore.toFloat())
                            .coerceIn(0f, 1f)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.skin_next_unlock_format,
                                    remaining,
                                    stringResource(nextLockedSkin.nameRes),
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                color = nextLockedSkin.accentColor,
                                trackColor = SurfaceElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50)),
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.skin_all_unlocked),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AccentGold,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.skin_single_run_note),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("skin_selector_row"),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(SnakeSkin.entries, key = { it.id }) { skin ->
                        val unlocked = skin.isUnlocked(bestOverall)
                        SnakeSkinCard(
                            skin = skin,
                            unlocked = unlocked,
                            selected = unlocked && skin == uiState.selectedSkin,
                            onClick = { onSelectSkin(skin) },
                        )
                    }
                }

                AnimatedVisibility(
                    visible = uiState.lockedSkinHint != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    val hintSkin = uiState.lockedSkinHint
                    if (hintSkin != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, OutlineSubtle),
                            modifier = Modifier
                                .padding(horizontal = 24.dp)
                                .padding(top = 8.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = AccentGold,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = stringResource(
                                        R.string.skin_locked_hint_format,
                                        hintSkin.requiredScore,
                                        stringResource(hintSkin.nameRes),
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Button(
                    onClick = onPlayClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = uiState.selectedSkin.accentColor,
                        contentColor = OnPrimaryDark,
                    ),
                    shape = RoundedCornerShape(20.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 4.dp,
                        pressedElevation = 1.dp,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("btn_play"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.button_play),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.offline_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun DifficultyCard(
    difficulty: Difficulty,
    highScore: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) SurfaceElevated else SurfaceCard,
        label = "diff_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) SnakeBody else OutlineSubtle,
        label = "diff_border",
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) SnakeBody else TextPrimary,
        label = "diff_title",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = borderColor,
        ),
        modifier = modifier
            .heightIn(min = 96.dp)
            .testTag("btn_difficulty_${difficulty.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = stringResource(difficulty.labelRes),
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Text(
                text = stringResource(R.string.difficulty_speed_format, difficulty.baseDelayMs),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (highScore > 0) AccentGoldContainer else ObsidianBg.copy(alpha = 0.6f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = if (highScore > 0) AccentGold else TextMuted,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = highScore.toString(),
                        style = MonoBadgeStyle,
                        color = if (highScore > 0) AccentGold else TextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun SnakeSkinCard(
    skin: SnakeSkin,
    unlocked: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            selected -> SurfaceElevated
            unlocked -> SurfaceCard
            else -> SurfaceDark
        },
        label = "skin_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            selected -> skin.accentColor
            unlocked -> OutlineSubtle
            else -> OutlineSubtle.copy(alpha = 0.55f)
        },
        label = "skin_border",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(width = if (selected) 2.dp else 1.dp, color = borderColor),
        modifier = Modifier
            .width(114.dp)
            .heightIn(min = 112.dp)
            .testTag("btn_skin_${skin.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BoardBg),
                contentAlignment = Alignment.Center,
            ) {
                MiniSnakePreview(
                    skin = skin,
                    modifier = Modifier
                        .size(width = 74.dp, height = 24.dp)
                        .alpha(if (unlocked) 1f else 0.42f),
                )
                if (!unlocked) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(ObsidianBg.copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = AccentGold,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }

            Text(
                text = stringResource(skin.nameRes),
                style = MaterialTheme.typography.labelLarge,
                color = if (unlocked) TextPrimary else TextMuted,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
            )

            when {
                selected -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = skin.accentColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = stringResource(R.string.skin_selected_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = skin.accentColor,
                            maxLines = 1,
                        )
                    }
                }
                unlocked -> {
                    Text(
                        text = if (skin.requiredScore == 0) {
                            stringResource(R.string.skin_unlock_score_format, 0)
                        } else {
                            stringResource(R.string.skin_unlock_score_format, skin.requiredScore)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                    )
                }
                else -> {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = AccentGoldContainer.copy(alpha = 0.65f),
                    ) {
                        Text(
                            text = stringResource(R.string.skin_unlock_score_format, skin.requiredScore),
                            style = MonoBadgeStyle,
                            color = AccentGold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniSnakePreview(
    skin: SnakeSkin,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val seg = size.height * 0.82f
        val gap = seg * 0.14f
        val totalW = seg * 3f + gap * 2f
        val startX = (size.width - totalW) * 0.5f
        val y = (size.height - seg) * 0.5f

        // Tail segment
        drawRoundRect(
            color = skin.bodyPrimary,
            topLeft = Offset(startX + seg * 0.08f, y + seg * 0.08f),
            size = Size(seg * 0.84f, seg * 0.84f),
            cornerRadius = CornerRadius(seg * 0.25f, seg * 0.25f),
        )
        // Middle segment
        drawRoundRect(
            color = skin.bodySecondary,
            topLeft = Offset(startX + seg + gap, y),
            size = Size(seg, seg),
            cornerRadius = CornerRadius(seg * 0.28f, seg * 0.28f),
        )
        // Darker head facing right
        val headX = startX + (seg + gap) * 2f
        drawRoundRect(
            color = skin.headColor,
            topLeft = Offset(headX, y),
            size = Size(seg, seg),
            cornerRadius = CornerRadius(seg * 0.34f, seg * 0.34f),
        )
        drawRoundRect(
            color = skin.headBorderColor,
            topLeft = Offset(headX, y),
            size = Size(seg, seg),
            cornerRadius = CornerRadius(seg * 0.34f, seg * 0.34f),
            style = Stroke(width = 1.4f),
        )
        // Eyes
        val eyeR = seg * 0.13f
        val pupilR = seg * 0.07f
        val e1 = Offset(headX + seg * 0.70f, y + seg * 0.29f)
        val e2 = Offset(headX + seg * 0.70f, y + seg * 0.71f)
        drawCircle(skin.eyeWhiteColor, eyeR, e1)
        drawCircle(skin.eyeWhiteColor, eyeR, e2)
        drawCircle(skin.eyePupilColor, pupilR, e1 + Offset(pupilR * 0.35f, 0f))
        drawCircle(skin.eyePupilColor, pupilR, e2 + Offset(pupilR * 0.35f, 0f))
    }
}

@Composable
private fun SnakeEmblem(
    skin: SnakeSkin,
    modifier: Modifier = Modifier,
) {
    val emblemDescription = stringResource(R.string.cd_app_emblem)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(skin.headColor.copy(alpha = 0.45f), BoardBg),
                )
            )
            .semantics { contentDescription = emblemDescription },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRoundRect(
                color = skin.accentColor.copy(alpha = 0.5f),
                topLeft = Offset(w * 0.06f, h * 0.06f),
                size = Size(w * 0.88f, h * 0.88f),
                cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                style = Stroke(width = w * 0.028f),
            )

            val bodyPath = Path().apply {
                moveTo(w * 0.26f, h * 0.72f)
                lineTo(w * 0.56f, h * 0.72f)
                lineTo(w * 0.56f, h * 0.52f)
                lineTo(w * 0.26f, h * 0.52f)
                lineTo(w * 0.26f, h * 0.32f)
                lineTo(w * 0.54f, h * 0.32f)
            }
            drawPath(
                path = bodyPath,
                color = skin.bodyPrimary,
                style = Stroke(
                    width = w * 0.13f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )

            drawRoundRect(
                color = skin.headColor,
                topLeft = Offset(w * 0.46f, h * 0.21f),
                size = Size(w * 0.26f, h * 0.22f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
            )
            drawRoundRect(
                color = skin.headBorderColor,
                topLeft = Offset(w * 0.46f, h * 0.21f),
                size = Size(w * 0.26f, h * 0.22f),
                cornerRadius = CornerRadius(w * 0.08f, w * 0.08f),
                style = Stroke(width = w * 0.018f),
            )

            if (skin.pattern == SnakePattern.ROYAL_DIAMOND) {
                val cx = w * 0.55f
                val cy = h * 0.32f
                val d = w * 0.036f
                val crest = Path().apply {
                    moveTo(cx, cy - d)
                    lineTo(cx + d, cy)
                    lineTo(cx, cy + d)
                    lineTo(cx - d, cy)
                    close()
                }
                drawPath(crest, color = skin.bodyPrimary)
            }

            drawCircle(
                color = skin.eyeWhiteColor,
                radius = w * 0.028f,
                center = Offset(w * 0.64f, h * 0.275f),
            )
            drawCircle(
                color = skin.eyeWhiteColor,
                radius = w * 0.028f,
                center = Offset(w * 0.64f, h * 0.365f),
            )
            drawCircle(
                color = skin.eyePupilColor,
                radius = w * 0.014f,
                center = Offset(w * 0.648f, h * 0.275f),
            )
            drawCircle(
                color = skin.eyePupilColor,
                radius = w * 0.014f,
                center = Offset(w * 0.648f, h * 0.365f),
            )

            val foodCenter = Offset(w * 0.74f, h * 0.69f)
            drawCircle(
                color = FoodRed.copy(alpha = 0.28f),
                radius = w * 0.13f,
                center = foodCenter,
            )
            drawCircle(
                color = FoodRed,
                radius = w * 0.088f,
                center = foodCenter,
            )
            drawCircle(
                color = FoodHighlight,
                radius = w * 0.026f,
                center = Offset(foodCenter.x - w * 0.028f, foodCenter.y - w * 0.028f),
            )
            val leafPath = Path().apply {
                moveTo(foodCenter.x, foodCenter.y - w * 0.08f)
                quadraticTo(
                    foodCenter.x + w * 0.04f,
                    foodCenter.y - w * 0.14f,
                    foodCenter.x + w * 0.07f,
                    foodCenter.y - w * 0.095f,
                )
                close()
            }
            drawPath(path = leafPath, color = FoodLeaf)
        }
    }
}
