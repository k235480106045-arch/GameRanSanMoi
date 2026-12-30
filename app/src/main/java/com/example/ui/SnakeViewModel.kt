package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.HighScoreRepository
import com.example.game.SnakeGameEngine
import com.example.model.AppDestination
import com.example.model.Difficulty
import com.example.model.Direction
import com.example.model.GameOverReason
import com.example.model.GameStatus
import com.example.model.GameUiState
import com.example.model.SnakeSkin
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SnakeViewModel(
    private val highScoreRepository: HighScoreRepository,
    private val engine: SnakeGameEngine = SnakeGameEngine(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GameUiState(
            snake = engine.createInitialSnake(),
            direction = Direction.RIGHT,
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val directionQueue = ArrayDeque<Direction>()
    private var gameLoopJob: Job? = null
    private var bannerJob: Job? = null
    private var lockedHintJob: Job? = null
    private var roundStartBestScore: Int = 0

    init {
        viewModelScope.launch {
            highScoreRepository.highScores.collect { stored ->
                _uiState.update { current ->
                    val merged = if (current.destination == AppDestination.GAME) {
                        stored.withUpdated(current.selectedDifficulty, current.score)
                    } else {
                        stored
                    }
                    val validSkin = if (current.selectedSkin.isUnlocked(merged.overallBest)) {
                        current.selectedSkin
                    } else {
                        SnakeSkin.CLASSIC
                    }
                    current.copy(
                        highScores = merged,
                        selectedSkin = validSkin,
                    )
                }
            }
        }
        viewModelScope.launch {
            highScoreRepository.selectedSkin.collect { storedSkin ->
                _uiState.update { current ->
                    val nextSkin = if (storedSkin.isUnlocked(current.overallBestScore)) {
                        storedSkin
                    } else {
                        SnakeSkin.CLASSIC
                    }
                    current.copy(selectedSkin = nextSkin)
                }
            }
        }
    }

    fun selectDifficulty(difficulty: Difficulty) {
        _uiState.update { it.copy(selectedDifficulty = difficulty) }
    }

    fun selectSkin(skin: SnakeSkin) {
        val bestScore = _uiState.value.overallBestScore
        if (skin.isUnlocked(bestScore)) {
            lockedHintJob?.cancel()
            _uiState.update {
                it.copy(
                    selectedSkin = skin,
                    lockedSkinHint = null,
                )
            }
            viewModelScope.launch {
                highScoreRepository.saveSelectedSkin(skin)
            }
        } else {
            lockedHintJob?.cancel()
            _uiState.update { it.copy(lockedSkinHint = skin) }
            lockedHintJob = viewModelScope.launch {
                delay(LOCKED_HINT_DURATION_MS)
                _uiState.update { current ->
                    if (current.lockedSkinHint == skin) {
                        current.copy(lockedSkinHint = null)
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun startGame() {
        directionQueue.clear()
        bannerJob?.cancel()
        lockedHintJob?.cancel()
        val difficulty = _uiState.value.selectedDifficulty
        val initialSnake = engine.createInitialSnake()
        val initialFood = engine.spawnFood(initialSnake)
        roundStartBestScore = _uiState.value.highScores.forDifficulty(difficulty)

        _uiState.update { current ->
            current.copy(
                destination = AppDestination.GAME,
                snake = initialSnake,
                direction = Direction.RIGHT,
                food = initialFood,
                score = 0,
                foodEaten = 0,
                smallFoodsSinceBig = 0,
                stepDelayMs = engine.calculateStepDelayMs(difficulty, 0),
                status = GameStatus.PLAYING,
                gameOverReason = null,
                isNewHighScore = false,
                pausedByLifecycle = false,
                newlyUnlockedSkins = emptyList(),
                unlockBannerSkin = null,
                lockedSkinHint = null,
            )
        }
        startGameLoop()
    }

    fun restartGame() {
        startGame()
    }

    fun goHome() {
        stopGameLoop()
        bannerJob?.cancel()
        directionQueue.clear()
        _uiState.update { current ->
            current.copy(
                destination = AppDestination.HOME,
                score = 0,
                foodEaten = 0,
                smallFoodsSinceBig = 0,
                status = GameStatus.PAUSED,
                gameOverReason = null,
                pausedByLifecycle = false,
                newlyUnlockedSkins = emptyList(),
                unlockBannerSkin = null,
            )
        }
    }

    fun togglePause() {
        val current = _uiState.value
        if (current.destination != AppDestination.GAME) return
        when (current.status) {
            GameStatus.PLAYING -> pauseGame(byLifecycle = false)
            GameStatus.PAUSED -> resumeGame()
            GameStatus.GAME_OVER, GameStatus.VICTORY -> Unit
        }
    }

    fun pauseIfPlaying() {
        val current = _uiState.value
        if (current.destination == AppDestination.GAME && current.status == GameStatus.PLAYING) {
            pauseGame(byLifecycle = true)
        }
    }

    fun resumeGame() {
        val current = _uiState.value
        if (current.destination != AppDestination.GAME || current.status != GameStatus.PAUSED) {
            return
        }
        _uiState.update {
            it.copy(
                status = GameStatus.PLAYING,
                pausedByLifecycle = false,
            )
        }
        startGameLoop()
    }

    fun onDirectionInput(requestedDirection: Direction) {
        val current = _uiState.value
        if (current.destination != AppDestination.GAME || current.status != GameStatus.PLAYING) {
            return
        }
        if (directionQueue.size >= MAX_QUEUED_DIRECTIONS) return
        val isValid = engine.isValidNextDirection(
            currentDirection = current.direction,
            queuedDirections = directionQueue.toList(),
            candidate = requestedDirection,
        )
        if (isValid) {
            directionQueue.addLast(requestedDirection)
        }
    }

    private fun pauseGame(byLifecycle: Boolean) {
        stopGameLoop()
        _uiState.update {
            it.copy(
                status = GameStatus.PAUSED,
                pausedByLifecycle = byLifecycle,
            )
        }
    }

    private fun showUnlockBanner(skin: SnakeSkin) {
        bannerJob?.cancel()
        _uiState.update { it.copy(unlockBannerSkin = skin) }
        bannerJob = viewModelScope.launch {
            delay(UNLOCK_BANNER_DURATION_MS)
            _uiState.update { current ->
                if (current.unlockBannerSkin == skin) {
                    current.copy(unlockBannerSkin = null)
                } else {
                    current
                }
            }
        }
    }

    private fun startGameLoop() {
        stopGameLoop()
        gameLoopJob = viewModelScope.launch {
            while (true) {
                val delayMs = _uiState.value.stepDelayMs
                delay(delayMs)
                val current = _uiState.value
                if (current.destination != AppDestination.GAME || current.status != GameStatus.PLAYING) {
                    break
                }
                val activeDirection = if (directionQueue.isNotEmpty()) {
                    directionQueue.removeFirst()
                } else {
                    current.direction
                }
                val result = engine.step(
                    snake = current.snake,
                    direction = activeDirection,
                    food = current.food,
                    smallFoodsSinceBig = current.smallFoodsSinceBig,
                )

                val previousOverallBest = current.overallBestScore
                val updatedScore = current.score + result.scoreDelta
                val updatedFoodEaten = current.foodEaten + if (result.ateFoodType != null) 1 else 0
                val updatedDelay = engine.calculateStepDelayMs(
                    difficulty = current.selectedDifficulty,
                    foodEaten = updatedFoodEaten,
                )
                val updatedHighScores = current.highScores.withUpdated(
                    difficulty = current.selectedDifficulty,
                    score = updatedScore,
                )
                val isNewRecord = updatedScore > roundStartBestScore && updatedScore > 0

                val unlockedNow = SnakeSkin.newlyUnlockedBetween(
                    previousBest = previousOverallBest,
                    newScore = updatedScore,
                )
                val allRoundUnlocks = if (unlockedNow.isNotEmpty()) {
                    (current.newlyUnlockedSkins + unlockedNow).distinct()
                } else {
                    current.newlyUnlockedSkins
                }

                if (result.scoreDelta > 0 && updatedScore > current.currentHighScore) {
                    viewModelScope.launch {
                        highScoreRepository.saveHighScoreIfGreater(
                            difficulty = current.selectedDifficulty,
                            score = updatedScore,
                        )
                    }
                }

                when (result.endReason) {
                    GameOverReason.VICTORY -> {
                        _uiState.update {
                            it.copy(
                                snake = result.snake,
                                direction = result.direction,
                                food = null,
                                score = updatedScore,
                                foodEaten = updatedFoodEaten,
                                smallFoodsSinceBig = result.nextSmallFoodsSinceBig,
                                stepDelayMs = updatedDelay,
                                highScores = updatedHighScores,
                                status = GameStatus.VICTORY,
                                gameOverReason = GameOverReason.VICTORY,
                                isNewHighScore = isNewRecord,
                                newlyUnlockedSkins = allRoundUnlocks,
                            )
                        }
                        break
                    }
                    GameOverReason.WALL, GameOverReason.SELF -> {
                        _uiState.update {
                            it.copy(
                                direction = result.direction,
                                status = GameStatus.GAME_OVER,
                                gameOverReason = result.endReason,
                                isNewHighScore = isNewRecord,
                            )
                        }
                        break
                    }
                    null -> {
                        _uiState.update {
                            it.copy(
                                snake = result.snake,
                                direction = result.direction,
                                food = result.food,
                                score = updatedScore,
                                foodEaten = updatedFoodEaten,
                                smallFoodsSinceBig = result.nextSmallFoodsSinceBig,
                                stepDelayMs = updatedDelay,
                                highScores = updatedHighScores,
                                newlyUnlockedSkins = allRoundUnlocks,
                            )
                        }
                        if (unlockedNow.isNotEmpty()) {
                            showUnlockBanner(unlockedNow.last())
                        }
                    }
                }
            }
        }
    }

    private fun stopGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = null
    }

    override fun onCleared() {
        stopGameLoop()
        bannerJob?.cancel()
        lockedHintJob?.cancel()
        super.onCleared()
    }

    companion object {
        private const val MAX_QUEUED_DIRECTIONS = 3
        private const val UNLOCK_BANNER_DURATION_MS = 2400L
        private const val LOCKED_HINT_DURATION_MS = 2600L

        fun provideFactory(repository: HighScoreRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SnakeViewModel(repository) as T
                }
            }
    }
}
