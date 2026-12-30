package com.example.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

const val GRID_SIZE = 20
const val TOTAL_CELLS = GRID_SIZE * GRID_SIZE
const val INITIAL_SNAKE_LENGTH = 3
const val SMALL_FOOD_SCORE = 5
const val BIG_FOOD_SCORE = 10
const val SMALL_FOODS_PER_BIG = 5
const val FOOD_PER_SPEEDUP = 5
const val SPEEDUP_STEP_MS = 5L
const val MIN_STEP_DELAY_MS = 70L

enum class FoodType(val points: Int) {
    SMALL(SMALL_FOOD_SCORE),
    BIG(BIG_FOOD_SCORE),
}

data class FoodItem(
    val position: GridPoint,
    val type: FoodType = FoodType.SMALL,
)

enum class Difficulty(
    @param:StringRes val labelRes: Int,
    val baseDelayMs: Long,
    val storageKey: String,
) {
    EASY(R.string.difficulty_easy, 250L, "high_score_easy"),
    MEDIUM(R.string.difficulty_medium, 170L, "high_score_medium"),
    HARD(R.string.difficulty_hard, 110L, "high_score_hard"),
}

enum class SnakePattern {
    CLASSIC,
    FROST,
    CHEVRON,
    CRYSTAL,
    METALLIC,
    ROYAL_DIAMOND,
}

enum class SnakeSkin(
    val id: String,
    @param:StringRes val nameRes: Int,
    val requiredScore: Int,
    val bodyPrimary: Color,
    val bodySecondary: Color,
    val headColor: Color,
    val headBorderColor: Color,
    val eyeWhiteColor: Color,
    val eyePupilColor: Color,
    val accentColor: Color,
    val pattern: SnakePattern,
) {
    CLASSIC(
        id = "classic",
        nameRes = R.string.skin_classic_name,
        requiredScore = 0,
        bodyPrimary = Color(0xFF4ADE80),
        bodySecondary = Color(0xFF22C55E),
        headColor = Color(0xFF146C34),
        headBorderColor = Color(0xFF0B4620),
        eyeWhiteColor = Color(0xFFF0FDF4),
        eyePupilColor = Color(0xFF07110B),
        accentColor = Color(0xFF4ADE80),
        pattern = SnakePattern.CLASSIC,
    ),
    ICE(
        id = "ice",
        nameRes = R.string.skin_ice_name,
        requiredScore = 100,
        bodyPrimary = Color(0xFF38BDF8),
        bodySecondary = Color(0xFF0EA5E9),
        headColor = Color(0xFF0369A1),
        headBorderColor = Color(0xFF0C4A6E),
        eyeWhiteColor = Color(0xFFF0F9FF),
        eyePupilColor = Color(0xFF082F49),
        accentColor = Color(0xFF38BDF8),
        pattern = SnakePattern.FROST,
    ),
    AMBER(
        id = "amber",
        nameRes = R.string.skin_amber_name,
        requiredScore = 200,
        bodyPrimary = Color(0xFFFBBF24),
        bodySecondary = Color(0xFFF59E0B),
        headColor = Color(0xFFB45309),
        headBorderColor = Color(0xFF78350F),
        eyeWhiteColor = Color(0xFFFFFBEB),
        eyePupilColor = Color(0xFF451A03),
        accentColor = Color(0xFFFBBF24),
        pattern = SnakePattern.CHEVRON,
    ),
    VIOLET(
        id = "violet",
        nameRes = R.string.skin_violet_name,
        requiredScore = 300,
        bodyPrimary = Color(0xFFC084FC),
        bodySecondary = Color(0xFFA855F7),
        headColor = Color(0xFF6B21A8),
        headBorderColor = Color(0xFF4C1D95),
        eyeWhiteColor = Color(0xFFFAF5FF),
        eyePupilColor = Color(0xFF2E1065),
        accentColor = Color(0xFFC084FC),
        pattern = SnakePattern.CRYSTAL,
    ),
    PLATINUM(
        id = "platinum",
        nameRes = R.string.skin_platinum_name,
        requiredScore = 400,
        bodyPrimary = Color(0xFFE2E8F0),
        bodySecondary = Color(0xFF94A3B8),
        headColor = Color(0xFF334155),
        headBorderColor = Color(0xFF1E293B),
        eyeWhiteColor = Color(0xFFFFFFFF),
        eyePupilColor = Color(0xFF0F172A),
        accentColor = Color(0xFFCBD5E1),
        pattern = SnakePattern.METALLIC,
    ),
    GOLD(
        id = "gold",
        nameRes = R.string.skin_gold_name,
        requiredScore = 600,
        bodyPrimary = Color(0xFFFDE047),
        bodySecondary = Color(0xFFEAB308),
        headColor = Color(0xFF854D0E),
        headBorderColor = Color(0xFF713F12),
        eyeWhiteColor = Color(0xFFFFFFFF),
        eyePupilColor = Color(0xFF1C1917),
        accentColor = Color(0xFFFDE047),
        pattern = SnakePattern.ROYAL_DIAMOND,
    );

    fun isUnlocked(bestScore: Int): Boolean = bestScore >= requiredScore

    companion object {
        fun fromId(id: String?): SnakeSkin =
            entries.firstOrNull { it.id == id } ?: CLASSIC

        fun newlyUnlockedBetween(previousBest: Int, newScore: Int): List<SnakeSkin> {
            if (newScore <= previousBest) return emptyList()
            return entries.filter { skin ->
                skin.requiredScore in (previousBest + 1)..newScore
            }
        }

        fun nextLockedSkin(bestScore: Int): SnakeSkin? =
            entries.firstOrNull { !it.isUnlocked(bestScore) }
    }
}

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun opposite(): Direction = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }

    fun isOppositeOf(other: Direction): Boolean = opposite() == other
}

data class GridPoint(val x: Int, val y: Int) {
    fun move(direction: Direction): GridPoint = GridPoint(x + direction.dx, y + direction.dy)
}

enum class GameOverReason {
    WALL,
    SELF,
    VICTORY,
}

enum class GameStatus {
    PLAYING,
    PAUSED,
    GAME_OVER,
    VICTORY,
}

enum class AppDestination {
    HOME,
    GAME,
}

data class HighScores(
    val easy: Int = 0,
    val medium: Int = 0,
    val hard: Int = 0,
) {
    val overallBest: Int
        get() = maxOf(easy, medium, hard)

    fun forDifficulty(difficulty: Difficulty): Int = when (difficulty) {
        Difficulty.EASY -> easy
        Difficulty.MEDIUM -> medium
        Difficulty.HARD -> hard
    }

    fun withUpdated(difficulty: Difficulty, score: Int): HighScores = when (difficulty) {
        Difficulty.EASY -> copy(easy = maxOf(easy, score))
        Difficulty.MEDIUM -> copy(medium = maxOf(medium, score))
        Difficulty.HARD -> copy(hard = maxOf(hard, score))
    }
}

data class GameUiState(
    val destination: AppDestination = AppDestination.HOME,
    val selectedDifficulty: Difficulty = Difficulty.MEDIUM,
    val selectedSkin: SnakeSkin = SnakeSkin.CLASSIC,
    val highScores: HighScores = HighScores(),
    val snake: List<GridPoint> = emptyList(),
    val direction: Direction = Direction.RIGHT,
    val food: FoodItem? = null,
    val score: Int = 0,
    val foodEaten: Int = 0,
    val smallFoodsSinceBig: Int = 0,
    val stepDelayMs: Long = Difficulty.MEDIUM.baseDelayMs,
    val status: GameStatus = GameStatus.PAUSED,
    val gameOverReason: GameOverReason? = null,
    val isNewHighScore: Boolean = false,
    val pausedByLifecycle: Boolean = false,
    val newlyUnlockedSkins: List<SnakeSkin> = emptyList(),
    val unlockBannerSkin: SnakeSkin? = null,
    val lockedSkinHint: SnakeSkin? = null,
) {
    val currentHighScore: Int
        get() = highScores.forDifficulty(selectedDifficulty)

    val overallBestScore: Int
        get() = maxOf(highScores.overallBest, score)

    val unlockedSkinCount: Int
        get() = SnakeSkin.entries.count { it.isUnlocked(overallBestScore) }
}
