package com.example.myapplication.ui.game

import com.example.myapplication.ui.game.models.*
import org.junit.Test
import org.junit.Assert.*

class ScenarioTest {

    @Test
    fun `scenario isCorrect returns true when user choice matches correct choice`() {
        val scenario = Scenario(
            id = "test_001",
            description = "Test scenario",
            correctChoice = true,
            positiveOutcome = "Good choice!",
            negativeOutcome = "Wrong choice!",
            category = Category.EVERYDAY,
            difficulty = Difficulty.EASY
        )

        assertTrue(scenario.isCorrect(true))
        assertFalse(scenario.isCorrect(false))
    }

    @Test
    fun `scenario getOutcomeMessage returns correct message based on user choice`() {
        val scenario = Scenario(
            id = "test_002",
            description = "Test scenario",
            correctChoice = false,
            positiveOutcome = "Correct! You chose wisely.",
            negativeOutcome = "Incorrect! Bad choice.",
            category = Category.SOCIAL,
            difficulty = Difficulty.MEDIUM
        )

        assertEquals("Correct! You chose wisely.", scenario.getOutcomeMessage(false))
        assertEquals("Incorrect! Bad choice.", scenario.getOutcomeMessage(true))
    }

    @Test
    fun `scenario with default values has expected defaults`() {
        val scenario = Scenario(
            id = "test_003",
            description = "Test scenario",
            correctChoice = true,
            positiveOutcome = "Good!",
            negativeOutcome = "Bad!"
        )

        assertEquals(Category.EVERYDAY, scenario.category)
        assertEquals(Difficulty.MEDIUM, scenario.difficulty)
        assertEquals(10, scenario.points)
    }

    @Test
    fun `category enum has all expected values`() {
        val categories = Category.values()
        assertEquals(5, categories.size)
        assertTrue(categories.contains(Category.EVERYDAY))
        assertTrue(categories.contains(Category.SOCIAL))
        assertTrue(categories.contains(Category.WORK))
        assertTrue(categories.contains(Category.ABSURD))
        assertTrue(categories.contains(Category.EMERGENCY))
    }

    @Test
    fun `difficulty enum has all expected values`() {
        val difficulties = Difficulty.values()
        assertEquals(3, difficulties.size)
        assertTrue(difficulties.contains(Difficulty.EASY))
        assertTrue(difficulties.contains(Difficulty.MEDIUM))
        assertTrue(difficulties.contains(Difficulty.HARD))
    }
}