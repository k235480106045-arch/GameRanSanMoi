package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.Difficulty
import com.example.model.HighScores
import com.example.model.SnakeSkin
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.highScoreDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "snake_high_scores",
)

interface HighScoreRepository {
    val highScores: Flow<HighScores>
    val selectedSkin: Flow<SnakeSkin>
    suspend fun saveHighScoreIfGreater(difficulty: Difficulty, score: Int)
    suspend fun saveSelectedSkin(skin: SnakeSkin)
}

class DataStoreHighScoreRepository(
    context: Context,
) : HighScoreRepository {

    private val dataStore = context.applicationContext.highScoreDataStore

    private val easyKey = intPreferencesKey(Difficulty.EASY.storageKey)
    private val mediumKey = intPreferencesKey(Difficulty.MEDIUM.storageKey)
    private val hardKey = intPreferencesKey(Difficulty.HARD.storageKey)
    private val selectedSkinKey = stringPreferencesKey("selected_snake_skin")

    override val highScores: Flow<HighScores> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            HighScores(
                easy = prefs[easyKey] ?: 0,
                medium = prefs[mediumKey] ?: 0,
                hard = prefs[hardKey] ?: 0,
            )
        }

    override val selectedSkin: Flow<SnakeSkin> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            SnakeSkin.fromId(prefs[selectedSkinKey])
        }

    override suspend fun saveHighScoreIfGreater(difficulty: Difficulty, score: Int) {
        val key = when (difficulty) {
            Difficulty.EASY -> easyKey
            Difficulty.MEDIUM -> mediumKey
            Difficulty.HARD -> hardKey
        }
        dataStore.edit { prefs ->
            val current = prefs[key] ?: 0
            if (score > current) {
                prefs[key] = score
            }
        }
    }

    override suspend fun saveSelectedSkin(skin: SnakeSkin) {
        dataStore.edit { prefs ->
            prefs[selectedSkinKey] = skin.id
        }
    }
}
