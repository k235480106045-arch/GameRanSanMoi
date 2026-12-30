package com.example.game

import com.example.model.Difficulty
import com.example.model.Direction
import com.example.model.FOOD_PER_SPEEDUP
import com.example.model.FoodItem
import com.example.model.FoodType
import com.example.model.GRID_SIZE
import com.example.model.GameOverReason
import com.example.model.GridPoint
import com.example.model.INITIAL_SNAKE_LENGTH
import com.example.model.MIN_STEP_DELAY_MS
import com.example.model.SMALL_FOODS_PER_BIG
import com.example.model.SPEEDUP_STEP_MS
import com.example.model.TOTAL_CELLS
import kotlin.random.Random

data class StepResult(
    val snake: List<GridPoint>,
    val direction: Direction,
    val food: FoodItem?,
    val ateFoodType: FoodType?,
    val nextSmallFoodsSinceBig: Int,
    val scoreDelta: Int,
    val endReason: GameOverReason? = null,
)

class SnakeGameEngine(
    private val random: Random = Random.Default,
) {
    fun createInitialSnake(): List<GridPoint> {
        val centerX = GRID_SIZE / 2
        val centerY = GRID_SIZE / 2
        return List(INITIAL_SNAKE_LENGTH) { index ->
            GridPoint(x = centerX - index, y = centerY)
        }
    }

    fun calculateStepDelayMs(difficulty: Difficulty, foodEaten: Int): Long {
        val speedupTiers = foodEaten / FOOD_PER_SPEEDUP
        return maxOf(MIN_STEP_DELAY_MS, difficulty.baseDelayMs - speedupTiers * SPEEDUP_STEP_MS)
    }

    fun isValidNextDirection(
        currentDirection: Direction,
        queuedDirections: List<Direction>,
        candidate: Direction,
    ): Boolean {
        val reference = queuedDirections.lastOrNull() ?: currentDirection
        return candidate != reference && !candidate.isOppositeOf(reference)
    }

    fun spawnFood(
        snake: List<GridPoint>,
        type: FoodType = FoodType.SMALL,
    ): FoodItem? {
        if (snake.size >= TOTAL_CELLS) return null
        val occupied = snake.toHashSet()
        val emptyCells = ArrayList<GridPoint>(TOTAL_CELLS - occupied.size)
        for (y in 0 until GRID_SIZE) {
            for (x in 0 until GRID_SIZE) {
                val cell = GridPoint(x, y)
                if (cell !in occupied) {
                    emptyCells.add(cell)
                }
            }
        }
        if (emptyCells.isEmpty()) return null
        return FoodItem(
            position = emptyCells[random.nextInt(emptyCells.size)],
            type = type,
        )
    }

    fun step(
        snake: List<GridPoint>,
        direction: Direction,
        food: FoodItem?,
        smallFoodsSinceBig: Int = 0,
    ): StepResult {
        val currentHead = snake.first()
        val nextHead = currentHead.move(direction)

        if (nextHead.x !in 0 until GRID_SIZE || nextHead.y !in 0 until GRID_SIZE) {
            return StepResult(
                snake = snake,
                direction = direction,
                food = food,
                ateFoodType = null,
                nextSmallFoodsSinceBig = smallFoodsSinceBig,
                scoreDelta = 0,
                endReason = GameOverReason.WALL,
            )
        }

        val willEat = food != null && nextHead == food.position
        val bodyToCheck = if (willEat) snake else snake.dropLast(1)
        if (nextHead in bodyToCheck) {
            return StepResult(
                snake = snake,
                direction = direction,
                food = food,
                ateFoodType = null,
                nextSmallFoodsSinceBig = smallFoodsSinceBig,
                scoreDelta = 0,
                endReason = GameOverReason.SELF,
            )
        }

        val nextSnake = if (willEat) {
            listOf(nextHead) + snake
        } else {
            listOf(nextHead) + snake.dropLast(1)
        }

        val eatenType = if (willEat) food?.type else null
        val scoreDelta = eatenType?.points ?: 0

        val (nextFoodType, nextSmallCounter) = when (eatenType) {
            FoodType.SMALL -> {
                val incremented = smallFoodsSinceBig + 1
                if (incremented >= SMALL_FOODS_PER_BIG) {
                    FoodType.BIG to 0
                } else {
                    FoodType.SMALL to incremented
                }
            }
            FoodType.BIG -> FoodType.SMALL to 0
            null -> (food?.type ?: FoodType.SMALL) to smallFoodsSinceBig
        }

        if (nextSnake.size >= TOTAL_CELLS) {
            return StepResult(
                snake = nextSnake,
                direction = direction,
                food = null,
                ateFoodType = eatenType,
                nextSmallFoodsSinceBig = nextSmallCounter,
                scoreDelta = scoreDelta,
                endReason = GameOverReason.VICTORY,
            )
        }

        val nextFood = if (willEat) spawnFood(nextSnake, nextFoodType) else food
        return StepResult(
            snake = nextSnake,
            direction = direction,
            food = nextFood,
            ateFoodType = eatenType,
            nextSmallFoodsSinceBig = nextSmallCounter,
            scoreDelta = scoreDelta,
            endReason = null,
        )
    }
}
