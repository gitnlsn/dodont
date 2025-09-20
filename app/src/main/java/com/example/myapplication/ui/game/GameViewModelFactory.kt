package com.example.myapplication.ui.game

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.GameDatabase
import com.example.myapplication.data.repository.GameRepository

class GameViewModelFactory(
    private val application: Application,
    private val database: GameDatabase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            val repository = GameRepository(
                database.scenarioDao(),
                database.scoreDao()
            )
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}