package com.example.myapplication.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myapplication.data.entities.ScenarioEntity

@Dao
interface ScenarioDao {

    @Query("SELECT * FROM scenarios WHERE id NOT IN (:usedIds) ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomScenario(usedIds: List<Int>): ScenarioEntity?

    @Query("SELECT * FROM scenarios ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomScenario(): ScenarioEntity?

    @Query("SELECT * FROM scenarios")
    suspend fun getAllScenarios(): List<ScenarioEntity>

    @Query("SELECT * FROM scenarios WHERE id = :id")
    suspend fun getScenarioById(id: Int): ScenarioEntity?

    @Insert
    suspend fun insertScenario(scenario: ScenarioEntity)

    @Insert
    suspend fun insertScenarios(scenarios: List<ScenarioEntity>)

    @Query("SELECT COUNT(*) FROM scenarios")
    suspend fun getScenarioCount(): Int

    @Query("DELETE FROM scenarios")
    suspend fun deleteAllScenarios()
}