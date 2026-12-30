package com.example

import com.example.game.SnakeGameEngine
import com.example.model.BIG_FOOD_SCORE
import com.example.model.Difficulty
import com.example.model.Direction
import com.example.model.FoodItem
import com.example.model.FoodType
import com.example.model.GRID_SIZE
import com.example.model.GameOverReason
import com.example.model.GridPoint
import com.example.model.INITIAL_SNAKE_LENGTH
import com.example.model.SMALL_FOOD_SCORE
import com.example.model.SnakeSkin
import com.example.model.TOTAL_CELLS
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SnakeGameEngineTest {

    private val engine = SnakeGameEngine(random = Random(42))

    @Test
    fun initialSnake_hasLengthThree_centered_movingRight() {
        val snake = engine.createInitialSnake()
        assertEquals(INITIAL_SNAKE_LENGTH, snake.size)
        assertEquals(GridPoint(GRID_SIZE / 2, GRID_SIZE / 2), snake[0])
        assertEquals(GridPoint(GRID_SIZE / 2 - 1, GRID_SIZE / 2), snake[1])
        assertEquals(GridPoint(GRID_SIZE / 2 - 2, GRID_SIZE / 2), snake[2])
    }

    @Test
    fun antiReverse_rejectsDirectOppositeAndRapidReversalChain() {
        assertFalse(engine.isValidNextDirection(Direction.RIGHT, emptyList(), Direction.LEFT))
        assertTrue(engine.isValidNextDirection(Direction.RIGHT, emptyList(), Direction.UP))
        assertTrue(engine.isValidNextDirection(Direction.RIGHT, listOf(Direction.UP), Direction.LEFT))
        assertFalse(engine.isValidNextDirection(Direction.RIGHT, listOf(Direction.UP), Direction.DOWN))
        assertFalse(engine.isValidNextDirection(Direction.RIGHT, emptyList(), Direction.RIGHT))
        assertFalse(engine.isValidNextDirection(Direction.RIGHT, listOf(Direction.UP), Direction.UP))
    }

    @Test
    fun step_eatingSmallFood_addsFivePointsAndIncrementsCounter() {
        val snake = listOf(GridPoint(5, 5), GridPoint(4, 5), GridPoint(3, 5))
        val food = FoodItem(GridPoint(6, 5), FoodType.SMALL)

        val result = engine.step(snake, Direction.RIGHT, food, smallFoodsSinceBig = 2)

        assertNull(result.endReason)
        assertEquals(FoodType.SMALL, result.ateFoodType)
        assertEquals(SMALL_FOOD_SCORE, result.scoreDelta)
        assertEquals(3, result.nextSmallFoodsSinceBig)
        assertEquals(4, result.snake.size)
        assertNotNull(result.food)
        assertEquals(FoodType.SMALL, result.food?.type)
        assertFalse(result.food?.position in result.snake)
    }

    @Test
    fun step_eatingFifthSmallFood_spawnsBigFoodAndResetsCounter() {
        val snake = listOf(GridPoint(5, 5), GridPoint(4, 5), GridPoint(3, 5))
        val fifthSmallFood = FoodItem(GridPoint(6, 5), FoodType.SMALL)

        val result = engine.step(snake, Direction.RIGHT, fifthSmallFood, smallFoodsSinceBig = 4)

        assertEquals(SMALL_FOOD_SCORE, result.scoreDelta)
        assertEquals(0, result.nextSmallFoodsSinceBig)
        assertEquals(FoodType.BIG, result.food?.type)
        assertFalse(result.food?.position in result.snake)
    }

    @Test
    fun step_eatingBigFood_addsTenPointsAndSpawnsSmallFood() {
        val snake = listOf(GridPoint(5, 5), GridPoint(4, 5), GridPoint(3, 5))
        val bigFood = FoodItem(GridPoint(6, 5), FoodType.BIG)

        val result = engine.step(snake, Direction.RIGHT, bigFood, smallFoodsSinceBig = 0)

        assertEquals(FoodType.BIG, result.ateFoodType)
        assertEquals(BIG_FOOD_SCORE, result.scoreDelta)
        assertEquals(0, result.nextSmallFoodsSinceBig)
        assertEquals(4, result.snake.size)
        assertEquals(FoodType.SMALL, result.food?.type)
        assertFalse(result.food?.position in result.snake)
    }

    @Test
    fun step_hittingWall_returnsWallGameOver() {
        val snake = listOf(
            GridPoint(GRID_SIZE - 1, 5),
            GridPoint(GRID_SIZE - 2, 5),
            GridPoint(GRID_SIZE - 3, 5),
        )
        val result = engine.step(snake, Direction.RIGHT, FoodItem(GridPoint(0, 0), FoodType.SMALL))
        assertEquals(GameOverReason.WALL, result.endReason)
    }

    @Test
    fun step_hittingSelf_returnsSelfGameOver() {
        val snake = listOf(
            GridPoint(5, 5),
            GridPoint(6, 5),
            GridPoint(6, 6),
            GridPoint(5, 6),
            GridPoint(4, 6),
        )
        val result = engine.step(snake, Direction.DOWN, FoodItem(GridPoint(0, 0), FoodType.SMALL))
        assertEquals(GameOverReason.SELF, result.endReason)
    }

    @Test
    fun step_movingIntoCurrentTailWithoutEating_isAllowed() {
        val snake = listOf(
            GridPoint(5, 5),
            GridPoint(6, 5),
            GridPoint(6, 6),
            GridPoint(5, 6),
        )
        val result = engine.step(snake, Direction.DOWN, FoodItem(GridPoint(0, 0), FoodType.SMALL))
        assertNull(result.endReason)
        assertEquals(GridPoint(5, 6), result.snake.first())
    }

    @Test
    fun step_fillingEntireBoard_returnsVictory() {
        val snake = mutableListOf<GridPoint>()
        for (y in 0 until GRID_SIZE) {
            val xs = if (y % 2 == 0) (0 until GRID_SIZE) else (GRID_SIZE - 1 downTo 0)
            for (x in xs) {
                snake.add(GridPoint(x, y))
            }
        }
        val ordered = snake.dropLast(1).reversed()
        val lastEmptyCell = snake.last()
        val head = ordered.first()
        val directionToLast = when {
            lastEmptyCell.x == head.x - 1 -> Direction.LEFT
            lastEmptyCell.x == head.x + 1 -> Direction.RIGHT
            lastEmptyCell.y == head.y - 1 -> Direction.UP
            else -> Direction.DOWN
        }

        val result = engine.step(ordered, directionToLast, FoodItem(lastEmptyCell, FoodType.BIG))

        assertEquals(TOTAL_CELLS, result.snake.size)
        assertEquals(GameOverReason.VICTORY, result.endReason)
        assertNull(result.food)
        assertEquals(BIG_FOOD_SCORE, result.scoreDelta)
    }

    @Test
    fun calculateStepDelayMs_followsDifficultyAndSpeedupRulesWithMinimumSeventy() {
        assertEquals(250L, engine.calculateStepDelayMs(Difficulty.EASY, 0))
        assertEquals(250L, engine.calculateStepDelayMs(Difficulty.EASY, 4))
        assertEquals(245L, engine.calculateStepDelayMs(Difficulty.EASY, 5))
        assertEquals(240L, engine.calculateStepDelayMs(Difficulty.EASY, 10))
        assertEquals(170L, engine.calculateStepDelayMs(Difficulty.MEDIUM, 0))
        assertEquals(165L, engine.calculateStepDelayMs(Difficulty.MEDIUM, 5))
        assertEquals(110L, engine.calculateStepDelayMs(Difficulty.HARD, 0))
        assertEquals(105L, engine.calculateStepDelayMs(Difficulty.HARD, 5))
        assertEquals(70L, engine.calculateStepDelayMs(Difficulty.HARD, 40))
        assertEquals(70L, engine.calculateStepDelayMs(Difficulty.HARD, 200))
    }

    @Test
    fun snakeSkin_unlocksAtUpdatedSingleRunThresholds() {
        assertTrue(SnakeSkin.CLASSIC.isUnlocked(0))
        assertFalse(SnakeSkin.ICE.isUnlocked(99))
        assertTrue(SnakeSkin.ICE.isUnlocked(100))
        assertFalse(SnakeSkin.AMBER.isUnlocked(199))
        assertTrue(SnakeSkin.AMBER.isUnlocked(200))
        assertFalse(SnakeSkin.VIOLET.isUnlocked(299))
        assertTrue(SnakeSkin.VIOLET.isUnlocked(300))
        assertFalse(SnakeSkin.PLATINUM.isUnlocked(399))
        assertTrue(SnakeSkin.PLATINUM.isUnlocked(400))
        assertFalse(SnakeSkin.GOLD.isUnlocked(599))
        assertTrue(SnakeSkin.GOLD.isUnlocked(600))
    }

    @Test
    fun snakeSkin_newlyUnlockedBetweenAndNextLocked_workProperly() {
        assertEquals(emptyList<SnakeSkin>(), SnakeSkin.newlyUnlockedBetween(0, 95))
        assertEquals(listOf(SnakeSkin.ICE), SnakeSkin.newlyUnlockedBetween(95, 100))
        assertEquals(
            listOf(SnakeSkin.ICE, SnakeSkin.AMBER),
            SnakeSkin.newlyUnlockedBetween(90, 210),
        )
        assertEquals(emptyList<SnakeSkin>(), SnakeSkin.newlyUnlockedBetween(200, 200))
        assertEquals(SnakeSkin.ICE, SnakeSkin.nextLockedSkin(0))
        assertEquals(SnakeSkin.AMBER, SnakeSkin.nextLockedSkin(100))
        assertNull(SnakeSkin.nextLockedSkin(600))
        assertEquals(SnakeSkin.CLASSIC, SnakeSkin.fromId("unknown_id"))
    }
}
