package com.example.myapplication.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scenarios")
data class ScenarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "correct_choice")
    val correctChoice: Boolean, // true = "Do It", false = "Don't"

    @ColumnInfo(name = "positive_outcome")
    val positiveOutcome: String,

    @ColumnInfo(name = "negative_outcome")
    val negativeOutcome: String,

    @ColumnInfo(name = "points")
    val points: Int = 10,

    @ColumnInfo(name = "category")
    val category: String = "general"
) {
    fun getOutcomeMessage(playerChoice: Boolean): String {
        return if (playerChoice == correctChoice) positiveOutcome else negativeOutcome
    }

    fun isCorrect(playerChoice: Boolean): Boolean {
        return playerChoice == correctChoice
    }

    fun calculatePoints(playerChoice: Boolean): Int {
        return if (isCorrect(playerChoice)) points else -5
    }
}