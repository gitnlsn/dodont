package com.example.myapplication.ui.game.utils

object GameConstants {
    
    // Game Configuration
    const val MAX_SCENARIOS_PER_GAME = 20
    const val MIN_SCENARIOS_FOR_STATS = 3
    const val AUTO_ADVANCE_DELAY_MS = 3000L
    const val SCENARIO_TRANSITION_DURATION_MS = 300L
    const val OUTCOME_DISPLAY_DURATION_MS = 2500L
    
    // Scoring Constants
    const val PERFECT_GAME_BONUS = 100
    const val COMEBACK_THRESHOLD = -20  // Points below which comeback bonus applies
    const val COMEBACK_BONUS = 25
    const val SPEED_BONUS_THRESHOLD_MS = 1500L
    const val CONSISTENCY_BONUS_MIN_STREAK = 5
    
    // UI Constants
    const val ANIMATION_DURATION_SHORT = 150L
    const val ANIMATION_DURATION_MEDIUM = 300L
    const val ANIMATION_DURATION_LONG = 500L
    const val BUTTON_PRESS_SCALE = 0.95f
    const val SCORE_ANIMATION_DURATION = 1000L
    
    // Sound and Haptic Constants
    const val VIBRATION_DURATION_SHORT = 50L
    const val VIBRATION_DURATION_MEDIUM = 100L
    const val VIBRATION_DURATION_LONG = 200L
    
    // Statistics Thresholds
    const val BEGINNER_GAMES_THRESHOLD = 5
    const val INTERMEDIATE_GAMES_THRESHOLD = 20
    const val EXPERT_GAMES_THRESHOLD = 50
    const val MASTER_GAMES_THRESHOLD = 100
    
    const val NOVICE_ACCURACY_THRESHOLD = 50.0f
    const val GOOD_ACCURACY_THRESHOLD = 70.0f
    const val GREAT_ACCURACY_THRESHOLD = 85.0f
    const val EXCELLENT_ACCURACY_THRESHOLD = 95.0f
    
    // Performance Levels
    enum class PerformanceLevel {
        NOVICE,
        GOOD,
        GREAT,
        EXCELLENT,
        LEGENDARY
    }
    
    enum class PlayerTier {
        BEGINNER,
        INTERMEDIATE,
        EXPERT,
        MASTER,
        LEGEND
    }
    
    // Achievement Constants
    const val ACHIEVEMENT_FIRST_WIN = "first_win"
    const val ACHIEVEMENT_PERFECT_GAME = "perfect_game"
    const val ACHIEVEMENT_COMEBACK_KID = "comeback_kid"
    const val ACHIEVEMENT_SPEED_DEMON = "speed_demon"
    const val ACHIEVEMENT_CONSISTENCY_KING = "consistency_king"
    const val ACHIEVEMENT_SOCIAL_BUTTERFLY = "social_butterfly"
    const val ACHIEVEMENT_WORK_HERO = "work_hero"
    const val ACHIEVEMENT_ABSURD_MASTER = "absurd_master"
    const val ACHIEVEMENT_EMERGENCY_RESPONDER = "emergency_responder"
    const val ACHIEVEMENT_DAILY_DRIVER = "daily_driver"
    const val ACHIEVEMENT_STREAK_MASTER = "streak_master"
    const val ACHIEVEMENT_HIGH_SCORER = "high_scorer"
    const val ACHIEVEMENT_VETERAN_PLAYER = "veteran_player"
    
    // Share Constants
    const val SHARE_SCORE_TEMPLATE = "I just scored %d points in 'Do It or Don't'! 🎯\nAccuracy: %.1f%% ⭐\nBest Streak: %d 🔥\n\nCan you beat my score? 🤔"
    const val SHARE_ACHIEVEMENT_TEMPLATE = "🏆 Achievement Unlocked in 'Do It or Don't'!\n%s\n\nJoin me in making split-second decisions! 🤯"
    const val SHARE_FUNNY_OUTCOME_TEMPLATE = "Just played 'Do It or Don't' and... 😂\n\n'%s'\n\n%s\n\nThis game is hilarious! 🎮"
    
    // Category Display Names
    val CATEGORY_DISPLAY_NAMES = mapOf(
        "EVERYDAY" to "Daily Life",
        "SOCIAL" to "Social Situations",
        "WORK" to "Workplace",
        "ABSURD" to "Absurd & Fun",
        "EMERGENCY" to "Emergencies"
    )
    
    // Difficulty Display Names
    val DIFFICULTY_DISPLAY_NAMES = mapOf(
        "EASY" to "Easy",
        "MEDIUM" to "Medium",
        "HARD" to "Hard"
    )
    
    // Color Constants (for use in animations and UI)
    const val CORRECT_ANSWER_COLOR = "#4CAF50"    // Green
    const val WRONG_ANSWER_COLOR = "#F44336"      // Red
    const val NEUTRAL_COLOR = "#9E9E9E"           // Grey
    const val STREAK_COLOR = "#FF5722"            // Orange
    const val HIGH_SCORE_COLOR = "#3F51B5"        // Indigo
    const val CATEGORY_EVERYDAY_COLOR = "#2196F3" // Blue
    const val CATEGORY_SOCIAL_COLOR = "#9C27B0"   // Purple
    const val CATEGORY_WORK_COLOR = "#607D8B"     // Blue Grey
    const val CATEGORY_ABSURD_COLOR = "#FF9800"   // Orange
    const val CATEGORY_EMERGENCY_COLOR = "#F44336" // Red
    
    // Utility Functions
    fun getPerformanceLevel(accuracy: Float): PerformanceLevel {
        return when {
            accuracy >= EXCELLENT_ACCURACY_THRESHOLD -> PerformanceLevel.EXCELLENT
            accuracy >= GREAT_ACCURACY_THRESHOLD -> PerformanceLevel.GREAT
            accuracy >= GOOD_ACCURACY_THRESHOLD -> PerformanceLevel.GOOD
            accuracy >= NOVICE_ACCURACY_THRESHOLD -> PerformanceLevel.NOVICE
            else -> PerformanceLevel.NOVICE
        }
    }
    
    fun getPlayerTier(gamesPlayed: Int): PlayerTier {
        return when {
            gamesPlayed >= MASTER_GAMES_THRESHOLD -> PlayerTier.MASTER
            gamesPlayed >= EXPERT_GAMES_THRESHOLD -> PlayerTier.EXPERT
            gamesPlayed >= INTERMEDIATE_GAMES_THRESHOLD -> PlayerTier.INTERMEDIATE
            gamesPlayed >= BEGINNER_GAMES_THRESHOLD -> PlayerTier.BEGINNER
            else -> PlayerTier.BEGINNER
        }
    }
    
    fun isSpeedBonus(responseTime: Long): Boolean {
        return responseTime > 0 && responseTime <= SPEED_BONUS_THRESHOLD_MS
    }
    
    fun isPerfectGame(correct: Int, wrong: Int): Boolean {
        return wrong == 0 && correct >= MIN_SCENARIOS_FOR_STATS
    }
    
    fun isComeback(lowestScore: Int, finalScore: Int): Boolean {
        return lowestScore <= COMEBACK_THRESHOLD && finalScore > lowestScore + COMEBACK_BONUS
    }
    
    fun formatScoreForShare(score: Int, accuracy: Float, bestStreak: Int): String {
        return SHARE_SCORE_TEMPLATE.format(score, accuracy, bestStreak)
    }
    
    fun formatAchievementForShare(achievementName: String): String {
        return SHARE_ACHIEVEMENT_TEMPLATE.format(achievementName)
    }
    
    fun formatFunnyOutcomeForShare(scenario: String, outcome: String): String {
        return SHARE_FUNNY_OUTCOME_TEMPLATE.format(scenario, outcome)
    }
}