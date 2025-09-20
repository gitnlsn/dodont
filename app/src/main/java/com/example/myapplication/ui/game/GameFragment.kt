package com.example.myapplication.ui.game

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.myapplication.R
import com.example.myapplication.databinding.FragmentGameBinding
import com.example.myapplication.ui.game.models.GameState
import com.example.myapplication.ui.game.models.GameStatus
import com.example.myapplication.ui.game.models.Outcome
import com.example.myapplication.ui.game.models.Scenario
import com.example.myapplication.ui.game.utils.Event
import com.example.myapplication.ui.game.utils.EventObserver
import com.example.myapplication.ui.game.utils.GameConstants
import com.example.myapplication.ui.game.utils.GamePreferences
import com.example.myapplication.ui.game.utils.GameStats
import android.util.Log

class GameFragment : Fragment() {

    companion object {
        private const val TAG = "GameFragment"
    }

    private var _binding: FragmentGameBinding? = null
    private val binding get() = _binding!!
    
    private lateinit var viewModel: GameViewModel
    private lateinit var preferences: GamePreferences
    private lateinit var vibrator: Vibrator
    
    private var currentOutcomeDialog: AlertDialog? = null
    private var currentGameOverDialog: AlertDialog? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView called")
        _binding = FragmentGameBinding.inflate(inflater, container, false)

        // Initialize dependencies
        val database = com.example.myapplication.data.GameDatabase.getDatabase(requireContext())
        val factory = GameViewModelFactory(requireActivity().application, database)
        viewModel = ViewModelProvider(this, factory)
            .get(GameViewModel::class.java)
        preferences = GamePreferences(requireContext())
        Log.d(TAG, "Dependencies initialized")
        
        // Initialize vibrator
        vibrator = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            val vibratorManager = requireContext().getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        
        setupUI()
        setupObservers()
        
        return binding.root
    }
    
    private fun setupUI() {
        Log.d(TAG, "setupUI called")

        // Log initial button states
        Log.d(TAG, "Initial button states - DoIt enabled: ${binding.btnDoIt.isEnabled}, Don't enabled: ${binding.btnDont.isEnabled}")
        Log.d(TAG, "Initial button clickable - DoIt: ${binding.btnDoIt.isClickable}, Don't: ${binding.btnDont.isClickable}")

        // Set up button click listeners
        binding.btnDoIt.setOnClickListener {
            Log.d(TAG, "DO IT button clicked")
            onButtonPressed(binding.btnDoIt, true)
        }

        binding.btnDont.setOnClickListener {
            Log.d(TAG, "DON'T button clicked")
            onButtonPressed(binding.btnDont, false)
        }

        // Scoreboard button
        binding.fabScoreboard?.setOnClickListener {
            showScoreboard()
        }

        // Start game if not already started
        if (!viewModel.isGameInProgress() && !viewModel.isGamePaused()) {
            Log.d(TAG, "Starting new game from setupUI")
            viewModel.startNewGame()
        } else {
            Log.d(TAG, "Game already in progress or paused")
        }
    }
    
    private fun setupObservers() {
        // Current scenario observer
        viewModel.currentScenario.observe(viewLifecycleOwner) { scenario ->
            updateScenarioUI(scenario)
        }
        
        // Game state observer
        viewModel.gameState.observe(viewLifecycleOwner) { gameState ->
            updateGameStateUI(gameState)
        }
        
        // Loading state observer
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            updateLoadingState(isLoading)
        }
        
        // Outcome event observer (one-time events)
        viewModel.outcomeEvent.observe(viewLifecycleOwner, EventObserver { outcome ->
            showOutcomeDialog(outcome)
        })
        
        // Score update event observer (for animations)
        viewModel.scoreUpdateEvent.observe(viewLifecycleOwner, EventObserver { outcome ->
            animateScoreUpdate(outcome)
        })
        
        // Game over event observer
        viewModel.gameOverEvent.observe(viewLifecycleOwner, EventObserver { gameStats ->
            showGameOverDialog(gameStats)
        })
        
        // Error event observer
        viewModel.errorEvent.observe(viewLifecycleOwner, EventObserver { errorMessage ->
            Toast.makeText(requireContext(), errorMessage, Toast.LENGTH_LONG).show()
        })
    }
    
    private fun onButtonPressed(button: View, choice: Boolean) {
        if (!viewModel.isGameInProgress()) return
        
        // Animate button press
        animateButtonPress(button)
        
        // Provide haptic feedback
        provideHapticFeedback()
        
        // Make decision
        viewModel.makeDecision(choice)
    }
    
    private fun updateScenarioUI(scenario: Scenario?) {
        Log.d(TAG, "updateScenarioUI called with scenario: ${scenario?.id}")
        if (scenario != null) {
            binding.tvScenario.text = scenario.description

            // Show category if desired (currently hidden in layout)
            binding.tvScenarioCategory.text = scenario.category.name

            // Enable buttons
            Log.d(TAG, "Enabling buttons for scenario ${scenario.id}")
            binding.btnDoIt.isEnabled = true
            binding.btnDont.isEnabled = true
            Log.d(TAG, "Buttons enabled state - DoIt: ${binding.btnDoIt.isEnabled}, Don't: ${binding.btnDont.isEnabled}")
        } else {
            Log.d(TAG, "No scenario, disabling buttons")
            binding.tvScenario.text = "Ready to start your next decision?"
            binding.btnDoIt.isEnabled = false
            binding.btnDont.isEnabled = false
        }
    }
    
    private fun updateGameStateUI(gameState: GameState) {
        // Update score displays
        binding.tvScore.text = "Score: ${gameState.currentScore}"
        binding.tvStreak.text = "Streak: ${gameState.currentStreak}"
        binding.tvHighScore.text = "Best: ${gameState.highScore}"
        
        // Update background color based on streak
        updateBackgroundForStreak(gameState.currentStreak)
        
        // Disable buttons if game is not playing
        val isPlaying = gameState.gameStatus == GameStatus.PLAYING
        binding.btnDoIt.isEnabled = isPlaying && viewModel.currentScenario.value != null
        binding.btnDont.isEnabled = isPlaying && viewModel.currentScenario.value != null
    }
    
    private fun updateLoadingState(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnDoIt.isEnabled = !isLoading && viewModel.isGameInProgress()
        binding.btnDont.isEnabled = !isLoading && viewModel.isGameInProgress()
    }
    
    private fun animateButtonPress(button: View) {
        val scaleX = ObjectAnimator.ofFloat(button, "scaleX", 1.0f, GameConstants.BUTTON_PRESS_SCALE, 1.0f)
        val scaleY = ObjectAnimator.ofFloat(button, "scaleY", 1.0f, GameConstants.BUTTON_PRESS_SCALE, 1.0f)
        
        scaleX.duration = GameConstants.ANIMATION_DURATION_SHORT
        scaleY.duration = GameConstants.ANIMATION_DURATION_SHORT
        
        scaleX.start()
        scaleY.start()
    }
    
    private fun animateScoreUpdate(outcome: Outcome) {
        // Animate score text
        val scoreAnimator = ValueAnimator.ofInt(
            viewModel.getCurrentScore() - outcome.pointsEarned,
            viewModel.getCurrentScore()
        )
        scoreAnimator.duration = GameConstants.SCORE_ANIMATION_DURATION
        scoreAnimator.interpolator = DecelerateInterpolator()
        
        scoreAnimator.addUpdateListener { animator ->
            val animatedValue = animator.animatedValue as Int
            _binding?.tvScore?.text = "Score: $animatedValue"
        }
        
        scoreAnimator.start()
        
        // Flash background for correct/incorrect
        val backgroundColor = if (outcome.isCorrect) {
            Color.parseColor(GameConstants.CORRECT_ANSWER_COLOR)
        } else {
            Color.parseColor(GameConstants.WRONG_ANSWER_COLOR)
        }
        
        flashBackground(backgroundColor)
    }
    
    private fun flashBackground(color: Int) {
        val originalColor = ContextCompat.getColor(requireContext(), R.color.background)
        
        val colorAnimator = ValueAnimator.ofArgb(originalColor, color, originalColor)
        colorAnimator.duration = GameConstants.ANIMATION_DURATION_MEDIUM
        
        colorAnimator.addUpdateListener { animator ->
            _binding?.root?.setBackgroundColor(animator.animatedValue as Int)
        }
        
        colorAnimator.start()
    }
    
    private fun updateBackgroundForStreak(streak: Int) {
        // Change UI slightly for high streaks
        when {
            streak >= 10 -> {
                // Epic streak - subtle golden tint or glow effect could be added here
            }
            streak >= 5 -> {
                // Good streak - maybe subtle color change
            }
            else -> {
                // Normal state
            }
        }
    }
    
    private fun provideHapticFeedback() {
        if (!preferences.vibrationEnabled) return
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(
                    GameConstants.VIBRATION_DURATION_SHORT,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(GameConstants.VIBRATION_DURATION_SHORT)
        }
    }
    
    private fun showOutcomeDialog(outcome: Outcome) {
        // Dismiss previous dialog if exists
        currentOutcomeDialog?.dismiss()
        
        val builder = AlertDialog.Builder(requireContext())
            .setTitle(outcome.getTitle())
            .setMessage(buildOutcomeMessage(outcome))
            .setPositiveButton("Next") { dialog, _ ->
                dialog.dismiss()
                if (!preferences.autoAdvance) {
                    viewModel.loadNextScenario()
                }
            }
            .setOnDismissListener {
                currentOutcomeDialog = null
            }
        
        currentOutcomeDialog = builder.create()
        currentOutcomeDialog?.show()
        
        // Auto-dismiss if auto-advance is enabled
        if (preferences.autoAdvance) {
            _binding?.root?.postDelayed({
                currentOutcomeDialog?.dismiss()
            }, GameConstants.OUTCOME_DISPLAY_DURATION_MS)
        }
    }
    
    private fun buildOutcomeMessage(outcome: Outcome): String {
        val messageBuilder = StringBuilder()
        
        messageBuilder.append(outcome.message)
        messageBuilder.append("\n\n")
        messageBuilder.append(outcome.getPointsText())
        
        if (outcome.newStreak > 0) {
            val streakText = outcome.getStreakText()
            if (streakText.isNotEmpty()) {
                messageBuilder.append("\n")
                messageBuilder.append(streakText)
            }
        }
        
        if (outcome.responseTime > 0) {
            messageBuilder.append("\n")
            messageBuilder.append(outcome.getResponseTimeText())
        }
        
        messageBuilder.append("\n")
        messageBuilder.append("Total Score: ${outcome.totalScore}")
        
        return messageBuilder.toString()
    }
    
    private fun showGameOverDialog(gameStats: GameStats) {
        // Dismiss any existing dialogs
        currentOutcomeDialog?.dismiss()
        currentGameOverDialog?.dismiss()
        
        val builder = AlertDialog.Builder(requireContext())
            .setTitle("Game Over!")
            .setMessage(buildGameOverMessage(gameStats))
            .setPositiveButton("Play Again") { dialog, _ ->
                dialog.dismiss()
                viewModel.startNewGame()
            }
            .setNegativeButton("Share Score") { dialog, _ ->
                shareScore()
                dialog.dismiss()
                viewModel.startNewGame()
            }
            .setNeutralButton("Menu") { dialog, _ ->
                dialog.dismiss()
                // Navigate back or handle menu action
                // This would typically navigate back to a main menu
            }
            .setOnDismissListener {
                currentGameOverDialog = null
            }
            .setCancelable(false)
        
        currentGameOverDialog = builder.create()
        currentGameOverDialog?.show()
    }
    
    private fun buildGameOverMessage(gameStats: GameStats): String {
        val messageBuilder = StringBuilder()
        
        messageBuilder.append("Final Score: ${gameStats.finalScore}")
        
        if (gameStats.isNewHighScore) {
            messageBuilder.append("\n🎉 NEW HIGH SCORE! 🎉")
        }
        
        messageBuilder.append("\n\nStatistics:")
        messageBuilder.append("\n• Scenarios Played: ${gameStats.totalScenarios}")
        messageBuilder.append("\n• Correct: ${gameStats.correctCount}")
        messageBuilder.append("\n• Wrong: ${gameStats.wrongCount}")
        messageBuilder.append("\n• Accuracy: ${String.format("%.1f", gameStats.accuracy)}%")
        messageBuilder.append("\n• Best Streak: ${gameStats.bestStreak}")
        messageBuilder.append("\n• Grade: ${gameStats.getGrade()}")
        
        if (gameStats.averageResponseTime > 0) {
            messageBuilder.append("\n• ${gameStats.getAverageResponseTimeText()}")
        }
        
        messageBuilder.append("\n\n${gameStats.getPerformanceMessage()}")
        
        return messageBuilder.toString()
    }
    
    private fun shareScore() {
        val shareText = viewModel.getShareText()
        if (shareText.isNotEmpty()) {
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            
            startActivity(Intent.createChooser(shareIntent, "Share your score"))
        }
    }
    
    private fun showScoreboard() {
        viewLifecycleOwner.lifecycleScope.launch {
            val database = com.example.myapplication.data.GameDatabase.getDatabase(requireContext())
            val repository = com.example.myapplication.data.repository.GameRepository(
                database.scenarioDao(),
                database.scoreDao()
            )

            val scores = repository.getTopScores()

            val dialogView = layoutInflater.inflate(R.layout.dialog_scoreboard, null)
            val rvScores = dialogView.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvScores)
            val tvEmpty = dialogView.findViewById<android.widget.TextView>(R.id.tvEmpty)
            val btnClose = dialogView.findViewById<android.widget.Button>(R.id.btnClose)

            if (scores.isEmpty()) {
                rvScores.visibility = android.view.View.GONE
                tvEmpty.visibility = android.view.View.VISIBLE
            } else {
                rvScores.visibility = android.view.View.VISIBLE
                tvEmpty.visibility = android.view.View.GONE

                val adapter = com.example.myapplication.ui.ScoreAdapter()
                rvScores.adapter = adapter
                rvScores.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
                adapter.submitList(scores)
            }

            val dialog = AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create()

            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

            btnClose.setOnClickListener {
                dialog.dismiss()
            }

            dialog.show()
        }
    }

    override fun onPause() {
        super.onPause()
        if (viewModel.isGameInProgress()) {
            viewModel.pauseGame()
        }
    }
    
    override fun onResume() {
        super.onResume()
        if (viewModel.isGamePaused()) {
            viewModel.resumeGame()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        
        // Dismiss any open dialogs
        currentOutcomeDialog?.dismiss()
        currentGameOverDialog?.dismiss()
        
        _binding = null
    }
}