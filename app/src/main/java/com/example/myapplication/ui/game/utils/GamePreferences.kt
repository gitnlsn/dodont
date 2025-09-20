package com.example.myapplication.ui.game.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.example.myapplication.ui.game.models.GameState
import com.example.myapplication.ui.game.models.GameStatus

class GamePreferences(context: Context) {
    
    private val prefs: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val PREFS_NAME = "game_prefs"
        
        // Game State Keys
        const val KEY_HIGH_SCORE = "high_score"
        const val KEY_TOTAL_GAMES = "total_games"
        const val KEY_TOTAL_CORRECT = "total_correct"
        const val KEY_TOTAL_WRONG = "total_wrong"
        const val KEY_BEST_STREAK = "best_streak"
        const val KEY_CURRENT_SCORE = "current_score"
        const val KEY_CURRENT_STREAK = "current_streak"
        const val KEY_SCENARIOS_PLAYED = "scenarios_played"
        const val KEY_GAME_IN_PROGRESS = "game_in_progress"
        const val KEY_USED_SCENARIOS = "used_scenarios"
        const val KEY_RESPONSE_TIME_TOTAL = "response_time_total"
        
        // Settings Keys
        const val KEY_SOUND_ENABLED = "sound_enabled"
        const val KEY_VIBRATION_ENABLED = "vibration_enabled"
        const val KEY_DARK_MODE = "dark_mode"
        const val KEY_SHOW_HINTS = "show_hints"
        const val KEY_AUTO_ADVANCE = "auto_advance"
        
        // Statistics Keys
        const val KEY_LIFETIME_GAMES = "lifetime_games"
        const val KEY_LIFETIME_SCORE = "lifetime_score"
        const val KEY_AVERAGE_ACCURACY = "average_accuracy"
        const val KEY_FAVORITE_CATEGORY = "favorite_category"
        const val KEY_FIRST_PLAY_DATE = "first_play_date"
        const val KEY_LAST_PLAY_DATE = "last_play_date"
    }
    
    // High Score Management
    var highScore: Int
        get() = prefs.getInt(KEY_HIGH_SCORE, 0)
        set(value) = prefs.edit().putInt(KEY_HIGH_SCORE, value).apply()
    
    // Lifetime Statistics
    var totalGames: Int
        get() = prefs.getInt(KEY_TOTAL_GAMES, 0)
        set(value) = prefs.edit().putInt(KEY_TOTAL_GAMES, value).apply()
    
    var totalCorrect: Int
        get() = prefs.getInt(KEY_TOTAL_CORRECT, 0)
        set(value) = prefs.edit().putInt(KEY_TOTAL_CORRECT, value).apply()
    
    var totalWrong: Int
        get() = prefs.getInt(KEY_TOTAL_WRONG, 0)
        set(value) = prefs.edit().putInt(KEY_TOTAL_WRONG, value).apply()
    
    var bestStreak: Int
        get() = prefs.getInt(KEY_BEST_STREAK, 0)
        set(value) = prefs.edit().putInt(KEY_BEST_STREAK, value).apply()
    
    var lifetimeGames: Int
        get() = prefs.getInt(KEY_LIFETIME_GAMES, 0)
        set(value) = prefs.edit().putInt(KEY_LIFETIME_GAMES, value).apply()
    
    var lifetimeScore: Long
        get() = prefs.getLong(KEY_LIFETIME_SCORE, 0L)
        set(value) = prefs.edit().putLong(KEY_LIFETIME_SCORE, value).apply()
    
    // Current Game State
    var currentScore: Int
        get() = prefs.getInt(KEY_CURRENT_SCORE, 0)
        set(value) = prefs.edit().putInt(KEY_CURRENT_SCORE, value).apply()
    
    var currentStreak: Int
        get() = prefs.getInt(KEY_CURRENT_STREAK, 0)
        set(value) = prefs.edit().putInt(KEY_CURRENT_STREAK, value).apply()
    
    var scenariosPlayed: Int
        get() = prefs.getInt(KEY_SCENARIOS_PLAYED, 0)
        set(value) = prefs.edit().putInt(KEY_SCENARIOS_PLAYED, value).apply()
    
    var responseTimeTotal: Long
        get() = prefs.getLong(KEY_RESPONSE_TIME_TOTAL, 0L)
        set(value) = prefs.edit().putLong(KEY_RESPONSE_TIME_TOTAL, value).apply()
    
    var gameInProgress: Boolean
        get() = prefs.getBoolean(KEY_GAME_IN_PROGRESS, false)
        set(value) = prefs.edit().putBoolean(KEY_GAME_IN_PROGRESS, value).apply()
    
    var usedScenarios: Set<String>
        get() {
            val json = prefs.getString(KEY_USED_SCENARIOS, "[]")
            val type = object : TypeToken<Set<String>>() {}.type
            return try {
                gson.fromJson(json, type) ?: emptySet()
            } catch (e: Exception) {
                emptySet()
            }
        }
        set(value) {
            val json = gson.toJson(value)
            prefs.edit().putString(KEY_USED_SCENARIOS, json).apply()
        }
    
    // Settings
    var soundEnabled: Boolean
        get() = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_SOUND_ENABLED, value).apply()
    
    var vibrationEnabled: Boolean
        get() = prefs.getBoolean(KEY_VIBRATION_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, value).apply()
    
    var darkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()
    
    var showHints: Boolean
        get() = prefs.getBoolean(KEY_SHOW_HINTS, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_HINTS, value).apply()
    
    var autoAdvance: Boolean
        get() = prefs.getBoolean(KEY_AUTO_ADVANCE, false)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_ADVANCE, value).apply()
    
    // Date tracking
    var firstPlayDate: Long
        get() = prefs.getLong(KEY_FIRST_PLAY_DATE, 0L)
        set(value) = prefs.edit().putLong(KEY_FIRST_PLAY_DATE, value).apply()
    
    var lastPlayDate: Long
        get() = prefs.getLong(KEY_LAST_PLAY_DATE, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_PLAY_DATE, value).apply()
    
    // Complex operations
    fun saveGameState(gameState: GameState) {
        prefs.edit().apply {
            putInt(KEY_CURRENT_SCORE, gameState.currentScore)
            putInt(KEY_CURRENT_STREAK, gameState.currentStreak)
            putInt(KEY_SCENARIOS_PLAYED, gameState.scenariosPlayed)
            putLong(KEY_RESPONSE_TIME_TOTAL, gameState.responseTimeTotal)
            putBoolean(KEY_GAME_IN_PROGRESS, gameState.gameStatus == GameStatus.PLAYING)
            putString(KEY_USED_SCENARIOS, gson.toJson(gameState.usedScenarioIds))
            apply()
        }
    }
    
    fun loadGameState(): GameState {
        val usedIds = usedScenarios.toMutableSet()
        return GameState(
            currentScore = currentScore,
            currentStreak = currentStreak,
            highScore = highScore,
            scenariosPlayed = scenariosPlayed,
            correctAnswers = totalCorrect,
            wrongAnswers = totalWrong,
            usedScenarioIds = usedIds,
            gameStatus = if (gameInProgress) GameStatus.PLAYING else GameStatus.MENU,
            bestStreak = bestStreak,
            responseTimeTotal = responseTimeTotal
        )
    }
    
    fun clearCurrentGame() {
        prefs.edit().apply {
            putInt(KEY_CURRENT_SCORE, 0)
            putInt(KEY_CURRENT_STREAK, 0)
            putInt(KEY_SCENARIOS_PLAYED, 0)
            putLong(KEY_RESPONSE_TIME_TOTAL, 0L)
            putBoolean(KEY_GAME_IN_PROGRESS, false)
            putString(KEY_USED_SCENARIOS, "[]")
            apply()
        }
    }
    
    fun updateStatistics(finalScore: Int, correctCount: Int, wrongCount: Int, bestStreak: Int, totalScenarios: Int) {
        prefs.edit().apply {
            putInt(KEY_TOTAL_GAMES, totalGames + 1)
            putInt(KEY_TOTAL_CORRECT, totalCorrect + correctCount)
            putInt(KEY_TOTAL_WRONG, totalWrong + wrongCount)
            putInt(KEY_LIFETIME_GAMES, lifetimeGames + 1)
            putLong(KEY_LIFETIME_SCORE, lifetimeScore + finalScore)
            putLong(KEY_LAST_PLAY_DATE, System.currentTimeMillis())
            
            // Update bests
            if (bestStreak > this@GamePreferences.bestStreak) {
                putInt(KEY_BEST_STREAK, bestStreak)
            }
            if (finalScore > highScore) {
                putInt(KEY_HIGH_SCORE, finalScore)
            }
            
            // First play date
            if (firstPlayDate == 0L) {
                putLong(KEY_FIRST_PLAY_DATE, System.currentTimeMillis())
            }
            
            apply()
        }
    }
    
    fun getOverallAccuracy(): Float {
        val total = totalCorrect + totalWrong
        return if (total > 0) {
            (totalCorrect.toFloat() / total) * 100
        } else {
            0f
        }
    }
    
    fun getAverageScore(): Float {
        return if (lifetimeGames > 0) {
            lifetimeScore.toFloat() / lifetimeGames
        } else {
            0f
        }
    }
    
    fun getDaysPlaying(): Int {
        return if (firstPlayDate > 0) {
            val daysDiff = (System.currentTimeMillis() - firstPlayDate) / (1000 * 60 * 60 * 24)
            maxOf(1, daysDiff.toInt())
        } else {
            0
        }
    }
    
    fun resetAllData() {
        prefs.edit().clear().apply()
    }
    
    fun exportData(): Map<String, Any?> {
        return prefs.all
    }
}