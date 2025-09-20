package com.example.myapplication.ui.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.GameRepository
import com.example.myapplication.ui.game.models.*
import com.example.myapplication.ui.game.utils.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GameViewModel(
    application: Application,
    private val repository: GameRepository
) : AndroidViewModel(application) {

    private val scoreManager = ScoreManager()
    private val preferences = GamePreferences(application)
    
    // Game state
    private val _currentScenario = MutableLiveData<Scenario?>()
    val currentScenario: LiveData<Scenario?> = _currentScenario
    
    private val _gameState = MutableLiveData<GameState>()
    val gameState: LiveData<GameState> = _gameState
    
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    // Events (one-time only)
    private val _outcomeEvent = MutableLiveData<Event<Outcome>>()
    val outcomeEvent: LiveData<Event<Outcome>> = _outcomeEvent
    
    private val _gameOverEvent = MutableLiveData<Event<GameStats>>()
    val gameOverEvent: LiveData<Event<GameStats>> = _gameOverEvent
    
    private val _errorEvent = MutableLiveData<Event<String>>()
    val errorEvent: LiveData<Event<String>> = _errorEvent

    private var isLoadingNext = false
    
    private val _scoreUpdateEvent = MutableLiveData<Event<Outcome>>()
    val scoreUpdateEvent: LiveData<Event<Outcome>> = _scoreUpdateEvent
    
    // Track response time
    private var scenarioStartTime: Long = 0L
    
    init {
        initializeGame()
    }
    
    private fun initializeGame() {
        // Load existing game state or create new one
        val savedState = preferences.loadGameState()
        if (savedState.gameStatus == GameStatus.PLAYING && savedState.scenariosPlayed > 0) {
            // Resume existing game
            _gameState.value = savedState
            // Repository will handle used scenarios internally
            loadNextScenario()
        } else {
            // Start fresh
            _gameState.value = GameState().apply {
                highScore = preferences.highScore
            }
        }
    }
    
    fun startNewGame() {
        viewModelScope.launch {
            _isLoading.value = true
            
            // Reset repository and preferences
            repository.resetUsedScenarios()
            preferences.clearCurrentGame()
            
            // Create new game state
            val newState = GameState().apply {
                reset()
                highScore = preferences.highScore
            }
            _gameState.value = newState
            
            // Load first scenario
            loadNextScenario()
        }
    }
    
    fun makeDecision(choice: Boolean) {
        val scenario = _currentScenario.value ?: return
        val currentState = _gameState.value ?: return
        
        if (currentState.gameStatus != GameStatus.PLAYING) return
        
        viewModelScope.launch {
            _isLoading.value = true
            
            // Calculate response time
            val responseTime = if (scenarioStartTime > 0) {
                System.currentTimeMillis() - scenarioStartTime
            } else 0L
            
            // Create outcome
            val outcome = scoreManager.createOutcome(
                scenario = scenario,
                userChoice = choice,
                currentState = currentState,
                responseTime = responseTime
            )
            
            // Update game state
            currentState.updateScore(
                pointsEarned = outcome.pointsEarned,
                isCorrect = outcome.isCorrect,
                responseTime = responseTime
            )
            
            // Mark scenario as used
            currentState.usedScenarioIds.add(scenario.id)
            
            // Update LiveData
            _gameState.value = currentState
            
            // Save state to preferences
            preferences.saveGameState(currentState)
            
            // Post outcome event
            _outcomeEvent.value = Event(outcome)
            _scoreUpdateEvent.value = Event(outcome)
            
            _isLoading.value = false
            
            // Check if game should continue or end
            if (shouldEndGame(currentState)) {
                endGame()
            } else {
                // Don't auto-load next scenario - let user tap to continue
                // This makes the game feel more interactive
                isLoadingNext = false
            }
        }
    }
    
    fun loadNextScenario() {
        // Prevent double-loading
        if (isLoadingNext) return
        isLoadingNext = true

        viewModelScope.launch {
            _isLoading.value = true
            
            val currentState = _gameState.value ?: GameState()
            
            // Try to get next scenario
            val scenario = repository.getRandomScenario()
            
            if (scenario != null) {
                _currentScenario.value = scenario
                currentState.gameStatus = GameStatus.PLAYING
                _gameState.value = currentState
                scenarioStartTime = System.currentTimeMillis()
            } else {
                // No more scenarios available
                _errorEvent.value = Event("No more scenarios available! Game will end.")
                endGame()
            }
            
            _isLoading.value = false
            isLoadingNext = false
        }
    }
    
    private fun shouldEndGame(gameState: GameState): Boolean {
        return when {
            gameState.scenariosPlayed >= GameConstants.MAX_SCENARIOS_PER_GAME -> true
            repository.getUsedScenarioCount() >= 50 -> true // No more unique scenarios
            gameState.currentScore < -50 -> true // Too many wrong answers
            else -> false
        }
    }
    
    private fun endGame() {
        viewModelScope.launch {
            val currentState = _gameState.value ?: return@launch
            
            currentState.gameStatus = GameStatus.GAME_OVER
            _gameState.value = currentState
            
            // Calculate final statistics
            val finalStats = scoreManager.calculateFinalStats(currentState)

            // Save score to database
            repository.saveScore(currentState.currentScore, currentState.scenariosPlayed)

            // Update high score if necessary
            val currentHighScore = repository.getHighScore()
            if (currentState.currentScore > currentHighScore) {
                currentState.highScore = currentState.currentScore
            }

            // Update preferences with final stats
            preferences.updateStatistics(
                finalScore = finalStats.finalScore,
                correctCount = finalStats.correctCount,
                wrongCount = finalStats.wrongCount,
                bestStreak = finalStats.bestStreak,
                totalScenarios = finalStats.totalScenarios
            )
            
            // Clear current game from preferences
            preferences.clearCurrentGame()
            
            // Post game over event
            _gameOverEvent.value = Event(finalStats)
            
            _currentScenario.value = null
        }
    }
    
    fun pauseGame() {
        val currentState = _gameState.value ?: return
        currentState.gameStatus = GameStatus.PAUSED
        _gameState.value = currentState
        preferences.saveGameState(currentState)
    }
    
    fun resumeGame() {
        val currentState = _gameState.value ?: return
        currentState.gameStatus = GameStatus.PLAYING
        _gameState.value = currentState
        scenarioStartTime = System.currentTimeMillis()
    }
    
    fun quitGame() {
        val currentState = _gameState.value ?: return
        
        // Save final stats if game was in progress
        if (currentState.gameStatus == GameStatus.PLAYING && currentState.scenariosPlayed > 0) {
            val finalStats = scoreManager.calculateFinalStats(currentState)
            preferences.updateStatistics(
                finalScore = finalStats.finalScore,
                correctCount = finalStats.correctCount,
                wrongCount = finalStats.wrongCount,
                bestStreak = finalStats.bestStreak,
                totalScenarios = finalStats.totalScenarios
            )
        }
        
        preferences.clearCurrentGame()
        
        currentState.gameStatus = GameStatus.MENU
        _gameState.value = currentState
        _currentScenario.value = null
    }
    
    fun getShareText(): String {
        val currentState = _gameState.value ?: return ""
        val stats = scoreManager.calculateFinalStats(currentState)
        
        return GameConstants.formatScoreForShare(
            score = stats.finalScore,
            accuracy = stats.accuracy,
            bestStreak = stats.bestStreak
        )
    }
    
    fun resetAllProgress() {
        viewModelScope.launch {
            preferences.resetAllData()
            repository.resetUsedScenarios()
            
            _gameState.value = GameState()
            _currentScenario.value = null
        }
    }
    
    // Getters for UI
    fun getCurrentScore(): Int = _gameState.value?.currentScore ?: 0
    fun getCurrentStreak(): Int = _gameState.value?.currentStreak ?: 0
    fun getHighScore(): Int = _gameState.value?.highScore ?: 0
    fun getScenariosPlayed(): Int = _gameState.value?.scenariosPlayed ?: 0
    fun getRemainingScenarios(): Int = 40 - repository.getUsedScenarioCount()
    fun getAccuracy(): Float = _gameState.value?.getAccuracy() ?: 0f
    fun isGameInProgress(): Boolean = _gameState.value?.gameStatus == GameStatus.PLAYING
    fun isGamePaused(): Boolean = _gameState.value?.gameStatus == GameStatus.PAUSED
    fun isGameOver(): Boolean = _gameState.value?.gameStatus == GameStatus.GAME_OVER
    
    override fun onCleared() {
        super.onCleared()
        // Save game state when ViewModel is cleared
        _gameState.value?.let { state ->
            if (state.gameStatus == GameStatus.PLAYING) {
                state.gameStatus = GameStatus.PAUSED
                preferences.saveGameState(state)
            }
        }
    }
}