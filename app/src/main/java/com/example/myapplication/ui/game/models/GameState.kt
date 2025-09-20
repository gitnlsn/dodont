package com.example.myapplication.ui.game.models

data class GameState(
    var currentScore: Int = 0,
    var currentStreak: Int = 0,
    var highScore: Int = 0,
    var scenariosPlayed: Int = 0,
    var correctAnswers: Int = 0,
    var wrongAnswers: Int = 0,
    val usedScenarioIds: MutableSet<String> = mutableSetOf(),
    var gameStatus: GameStatus = GameStatus.MENU,
    var bestStreak: Int = 0,
    var responseTimeTotal: Long = 0L
) {
    fun reset() {
        currentScore = 0
        currentStreak = 0
        scenariosPlayed = 0
        correctAnswers = 0
        wrongAnswers = 0
        usedScenarioIds.clear()
        gameStatus = GameStatus.PLAYING
        responseTimeTotal = 0L
    }
    
    fun updateScore(pointsEarned: Int, isCorrect: Boolean, responseTime: Long = 0L) {
        currentScore = maxOf(0, currentScore + pointsEarned)
        scenariosPlayed++
        responseTimeTotal += responseTime
        
        if (isCorrect) {
            correctAnswers++
            currentStreak++
            if (currentStreak > bestStreak) {
                bestStreak = currentStreak
            }
        } else {
            wrongAnswers++
            currentStreak = 0
        }
        
        if (currentScore > highScore) {
            highScore = currentScore
        }
    }
    
    fun getAccuracy(): Float {
        return if (scenariosPlayed > 0) {
            (correctAnswers.toFloat() / scenariosPlayed) * 100
        } else {
            0f
        }
    }
    
    fun getAverageResponseTime(): Long {
        return if (scenariosPlayed > 0) {
            responseTimeTotal / scenariosPlayed
        } else {
            0L
        }
    }
}

enum class GameStatus {
    MENU,
    PLAYING,
    PAUSED,
    GAME_OVER
}