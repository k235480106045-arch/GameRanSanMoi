package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DataStoreHighScoreRepository
import com.example.model.AppDestination
import com.example.ui.SnakeViewModel
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.SnakeGameTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            SnakeGameTheme {
                SnakeGameApp()
            }
        }
    }
}

@Composable
private fun SnakeGameApp() {
    val context = LocalContext.current
    val repository = remember(context) {
        DataStoreHighScoreRepository(context.applicationContext)
    }
    val viewModel: SnakeViewModel = viewModel(
        factory = SnakeViewModel.provideFactory(repository),
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Automatically pause gameplay when the app moves into the background
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE || event == Lifecycle.Event.ON_STOP) {
                viewModel.pauseIfPlaying()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    AnimatedContent(
        targetState = uiState.destination,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
        },
        label = "screen_transition",
    ) { destination ->
        when (destination) {
            AppDestination.HOME -> HomeScreen(
                uiState = uiState,
                onSelectDifficulty = viewModel::selectDifficulty,
                onSelectSkin = viewModel::selectSkin,
                onPlayClick = viewModel::startGame,
            )
            AppDestination.GAME -> GameScreen(
                uiState = uiState,
                onDirectionInput = viewModel::onDirectionInput,
                onTogglePause = viewModel::togglePause,
                onResume = viewModel::resumeGame,
                onRestart = viewModel::restartGame,
                onBackHome = viewModel::goHome,
            )
        }
    }
}
