package com.example.myapplication.ui.game.models

data class Outcome(
    val isCorrect: Boolean,
    val pointsEarned: Int,
    val message: String,
    val newStreak: Int,
    val totalScore: Int,
    val streakBonus: Int = 0,
    val responseTime: Long = 0L
) {
    fun getTitle(): String {
        return if (isCorrect) "Correct!" else "Wrong!"
    }
    
    fun getPointsText(): String {
        val points = if (pointsEarned >= 0) "+$pointsEarned" else "$pointsEarned"
        return if (streakBonus > 0) {
            "$points points (+$streakBonus streak bonus)"
        } else {
            "$points points"
        }
    }
    
    fun getStreakText(): String {
        return when {
            newStreak == 0 -> "Streak broken!"
            newStreak >= 10 -> "🔥 Amazing streak: $newStreak!"
            newStreak >= 5 -> "🔥 Great streak: $newStreak!"
            newStreak >= 3 -> "🔥 Streak: $newStreak"
            else -> ""
        }
    }
    
    fun getResponseTimeText(): String {
        return if (responseTime > 0) {
            val seconds = responseTime / 1000.0
            String.format("Response time: %.1fs", seconds)
        } else {
            ""
        }
    }
}