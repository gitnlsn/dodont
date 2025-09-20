package com.example.myapplication.ui.game.utils

import com.example.myapplication.ui.game.models.*

class ScoreManager {
    
    companion object {
        const val BASE_CORRECT_POINTS = 10
        const val BASE_WRONG_POINTS = -5
        const val STREAK_3_BONUS = 5
        const val STREAK_5_BONUS = 10
        const val STREAK_10_BONUS = 20
        const val QUICK_RESPONSE_BONUS = 2
        const val QUICK_RESPONSE_TIME = 2000L // 2 seconds
        
        // Difficulty multipliers
        const val EASY_MULTIPLIER = 0.8f
        const val MEDIUM_MULTIPLIER = 1.0f
        const val HARD_MULTIPLIER = 1.5f
    }
    
    fun calculatePoints(
        isCorrect: Boolean,
        currentStreak: Int,
        responseTime: Long = 0L,
        difficulty: Difficulty = Difficulty.MEDIUM
    ): Int {
        var points = if (isCorrect) BASE_CORRECT_POINTS else BASE_WRONG_POINTS
        
        // Apply difficulty multiplier
        points = when (difficulty) {
            Difficulty.EASY -> (points * EASY_MULTIPLIER).toInt()
            Difficulty.MEDIUM -> (points * MEDIUM_MULTIPLIER).toInt()
            Difficulty.HARD -> (points * HARD_MULTIPLIER).toInt()
        }
        
        // Add streak bonus (only for correct answers)
        if (isCorrect) {
            points += calculateStreakBonus(currentStreak + 1) // +1 because we're calculating for the new streak
            
            // Add quick response bonus
            if (responseTime in 1..QUICK_RESPONSE_TIME) {
                points += QUICK_RESPONSE_BONUS
            }
        }
        
        return points
    }
    
    fun calculateStreakBonus(streakCount: Int): Int {
        return when {
            streakCount >= 10 -> STREAK_10_BONUS
            streakCount >= 5 -> STREAK_5_BONUS
            streakCount >= 3 -> STREAK_3_BONUS
            else -> 0
        }
    }
    
    fun createOutcome(
        scenario: Scenario,
        userChoice: Boolean,
        currentState: GameState,
        responseTime: Long = 0L
    ): Outcome {
        val isCorrect = scenario.isCorrect(userChoice)
        val previousStreak = currentState.currentStreak
        
        val newStreak = if (isCorrect) {
            previousStreak + 1
        } else {
            0
        }
        
        val streakBonus = if (isCorrect) {
            calculateStreakBonus(newStreak)
        } else {
            0
        }
        
        val totalPoints = calculatePoints(
            isCorrect = isCorrect,
            currentStreak = previousStreak,
            responseTime = responseTime,
            difficulty = scenario.difficulty
        )
        
        val newScore = maxOf(0, currentState.currentScore + totalPoints)
        
        return Outcome(
            isCorrect = isCorrect,
            pointsEarned = totalPoints,
            message = scenario.getOutcomeMessage(userChoice),
            newStreak = newStreak,
            totalScore = newScore,
            streakBonus = streakBonus,
            responseTime = responseTime
        )
    }
    
    fun calculateFinalStats(gameState: GameState): GameStats {
        return GameStats(
            finalScore = gameState.currentScore,
            correctCount = gameState.correctAnswers,
            wrongCount = gameState.wrongAnswers,
            bestStreak = gameState.bestStreak,
            averageResponseTime = gameState.getAverageResponseTime(),
            isNewHighScore = gameState.currentScore > gameState.highScore,
            totalScenarios = gameState.scenariosPlayed,
            accuracy = gameState.getAccuracy()
        )
    }
}

data class GameStats(
    val finalScore: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val bestStreak: Int,
    val averageResponseTime: Long,
    val isNewHighScore: Boolean,
    val totalScenarios: Int,
    val accuracy: Float
) {
    fun getGrade(): String {
        return when {
            accuracy >= 90 -> "A+"
            accuracy >= 80 -> "A"
            accuracy >= 70 -> "B+"
            accuracy >= 60 -> "B"
            accuracy >= 50 -> "C"
            else -> "D"
        }
    }
    
    fun getPerformanceMessage(): String {
        return when {
            accuracy >= 90 && bestStreak >= 10 -> "Legendary Performance! You're a decision-making master!"
            accuracy >= 80 && bestStreak >= 5 -> "Excellent work! Your judgment is impressive!"
            accuracy >= 70 -> "Great job! You're making solid choices!"
            accuracy >= 60 -> "Good effort! Room for improvement, but you're on the right track!"
            accuracy >= 50 -> "Not bad! Practice makes perfect in decision making!"
            else -> "Keep trying! Every choice is a learning opportunity!"
        }
    }
    
    fun getAverageResponseTimeText(): String {
        val seconds = averageResponseTime / 1000.0
        return when {
            seconds < 2.0 -> "Lightning fast! ⚡"
            seconds < 5.0 -> "Quick thinker! 🚀"
            seconds < 10.0 -> "Thoughtful pace 🤔"
            else -> "Careful deliberation 🧐"
        }
    }
}