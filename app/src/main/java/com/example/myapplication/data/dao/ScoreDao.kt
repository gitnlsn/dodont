package com.example.myapplication.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myapplication.data.entities.ScoreEntity

@Dao
interface ScoreDao {

    @Insert
    suspend fun insertScore(score: ScoreEntity)

    @Query("SELECT * FROM scores ORDER BY score DESC LIMIT 10")
    suspend fun getTopScores(): List<ScoreEntity>

    @Query("SELECT * FROM scores ORDER BY score DESC")
    suspend fun getAllScores(): List<ScoreEntity>

    @Query("SELECT * FROM scores ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastScore(): ScoreEntity?

    @Query("SELECT MAX(score) FROM scores")
    suspend fun getHighScore(): Int?

    @Query("SELECT COUNT(*) FROM scores")
    suspend fun getScoreCount(): Int

    @Query("DELETE FROM scores")
    suspend fun deleteAllScores()

    @Query("DELETE FROM scores WHERE id = :id")
    suspend fun deleteScore(id: Int)
}