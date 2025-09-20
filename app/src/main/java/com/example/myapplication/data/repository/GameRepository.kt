package com.example.myapplication.data.repository

import com.example.myapplication.data.dao.ScenarioDao
import com.example.myapplication.data.dao.ScoreDao
import com.example.myapplication.data.entities.ScenarioEntity
import com.example.myapplication.data.entities.ScoreEntity
import com.example.myapplication.ui.game.models.Scenario
import com.example.myapplication.ui.game.models.Category
import com.example.myapplication.ui.game.models.Difficulty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GameRepository(
    private val scenarioDao: ScenarioDao,
    private val scoreDao: ScoreDao
) {
    private val usedScenarioIds = mutableSetOf<Int>()

    suspend fun getRandomScenario(): Scenario? = withContext(Dispatchers.IO) {
        val entity = if (usedScenarioIds.isEmpty()) {
            scenarioDao.getRandomScenario()
        } else {
            scenarioDao.getRandomScenario(usedScenarioIds.toList())
        }

        entity?.let {
            usedScenarioIds.add(it.id)
            entityToScenario(it)
        }
    }

    suspend fun saveScore(score: Int, scenariosPlayed: Int) = withContext(Dispatchers.IO) {
        scoreDao.insertScore(ScoreEntity.create(score, scenariosPlayed))
    }

    suspend fun getTopScores(): List<ScoreEntity> = withContext(Dispatchers.IO) {
        scoreDao.getTopScores()
    }

    suspend fun getHighScore(): Int = withContext(Dispatchers.IO) {
        scoreDao.getHighScore() ?: 0
    }

    fun resetUsedScenarios() {
        usedScenarioIds.clear()
    }

    fun getUsedScenarioCount(): Int = usedScenarioIds.size

    private fun entityToScenario(entity: ScenarioEntity): Scenario {
        return Scenario(
            id = entity.id.toString(),
            description = entity.description,
            correctChoice = entity.correctChoice,
            positiveOutcome = entity.positiveOutcome,
            negativeOutcome = entity.negativeOutcome,
            category = categoryFromString(entity.category),
            difficulty = Difficulty.MEDIUM,
            points = entity.points
        )
    }

    private fun categoryFromString(category: String): Category {
        return when (category.lowercase()) {
            "everyday" -> Category.EVERYDAY
            "work" -> Category.WORK
            "social" -> Category.SOCIAL
            "absurd" -> Category.ABSURD
            "emergency" -> Category.EMERGENCY
            else -> Category.EVERYDAY
        }
    }
}