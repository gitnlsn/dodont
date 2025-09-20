package com.example.myapplication.ui.game.models

data class Scenario(
    val id: String,
    val description: String,
    val correctChoice: Boolean, // true = "Do It", false = "Don't"
    val positiveOutcome: String, // Message shown when correct
    val negativeOutcome: String, // Message shown when wrong
    val category: Category = Category.EVERYDAY,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val points: Int = 10
) {
    fun getOutcomeMessage(userChoice: Boolean): String {
        return if (userChoice == correctChoice) {
            positiveOutcome
        } else {
            negativeOutcome
        }
    }
    
    fun isCorrect(userChoice: Boolean): Boolean {
        return userChoice == correctChoice
    }
}

enum class Category {
    EVERYDAY,    // Daily life scenarios
    SOCIAL,      // Social situations
    WORK,        // Workplace scenarios
    ABSURD,      // Funny/absurd situations
    EMERGENCY    // Time-sensitive decisions
}

enum class Difficulty {
    EASY,        // Obvious choice
    MEDIUM,      // Requires thought
    HARD         // Tricky or ambiguous
}