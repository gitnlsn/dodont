package com.example.myapplication

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.data.GameDatabase
import com.example.myapplication.data.repository.GameRepository
import com.example.myapplication.databinding.ActivityMainSimpleBinding
import com.example.myapplication.ui.ScoreAdapter
import com.example.myapplication.ui.game.GameViewModel
import com.example.myapplication.ui.game.GameViewModelFactory
import com.example.myapplication.ui.game.models.GameStatus
import com.example.myapplication.ui.game.models.Outcome
import com.example.myapplication.ui.game.utils.EventObserver
import com.example.myapplication.ui.game.utils.GameStats
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class SimplifiedMainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "SimplifiedMainActivity"
    }

    private lateinit var binding: ActivityMainSimpleBinding
    private var isInMenu = true
    private var currentSnackbar: Snackbar? = null
    private var isWaitingForNext = false
    private lateinit var viewModel: GameViewModel
    private lateinit var database: GameDatabase
    private lateinit var repository: GameRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainSimpleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupDatabase()
        setupViewModel()
        setupUI()
        setupObservers()
        setupMenu()
        setupBackPressHandler()

        // Show menu initially
        showMenu()
    }

    private fun setupDatabase() {
        database = GameDatabase.getDatabase(this)
        repository = GameRepository(database.scenarioDao(), database.scoreDao())
    }

    private fun setupViewModel() {
        val factory = GameViewModelFactory(application, database)
        viewModel = ViewModelProvider(this, factory)[GameViewModel::class.java]
    }

    private fun setupUI() {
        // Handle system window insets to avoid navigation bar overlap
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, windowInsets ->
            val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Apply padding to the game layout to account for system bars
            binding.gameLayout.updatePadding(bottom = insets.bottom)
            windowInsets
        }

        // Setup game button click listeners
        binding.btnDoIt.setOnClickListener {
            Log.d(TAG, "DO IT clicked")
            viewModel.makeDecision(true)
            animateButtonPress(binding.btnDoIt)
        }

        binding.btnDont.setOnClickListener {
            Log.d(TAG, "DON'T clicked")
            viewModel.makeDecision(false)
            animateButtonPress(binding.btnDont)
        }

        binding.fabScoreboard.setOnClickListener {
            Log.d(TAG, "Scoreboard FAB clicked")
            showScoreboard()
        }

        binding.btnViewScores.setOnClickListener {
            Log.d(TAG, "View scores button clicked")
            showScoreboard()
        }

        binding.fabQuitGame.setOnClickListener {
            Log.d(TAG, "Quit game clicked")
            quitGameConfirmation()
        }
    }

    private fun setupMenu() {
        // Setup menu button click listeners
        val menuLayout = findViewById<View>(R.id.menuLayout)
        menuLayout.findViewById<View>(R.id.btnStartGame).setOnClickListener {
            Log.d(TAG, "Start game clicked")
            startGame()
        }

        menuLayout.findViewById<View>(R.id.btnViewScoreboard).setOnClickListener {
            Log.d(TAG, "View scoreboard from menu clicked")
            showScoreboard()
        }

        // Update high score in menu
        lifecycleScope.launch {
            val highScore = repository.getHighScore()
            menuLayout.findViewById<TextView>(R.id.tvMenuHighScore).text = highScore.toString()
        }
    }

    private fun setupObservers() {
        // Observe current scenario
        viewModel.currentScenario.observe(this) { scenario ->
            if (scenario != null) {
                binding.tvScenario.text = scenario.description
                binding.tvCategory.text = scenario.category.name
                binding.tvCategory.visibility = View.VISIBLE

                // Clear any existing snackbar when new scenario loads
                currentSnackbar?.dismiss()
                currentSnackbar = null
                isWaitingForNext = false
                binding.scenarioCard.setOnClickListener(null)
            } else {
                binding.tvScenario.text = getString(R.string.game_loading)
                binding.tvCategory.visibility = View.GONE
            }
        }

        // Observe game state
        viewModel.gameState.observe(this) { gameState ->
            binding.tvScore.text = getString(R.string.game_score_display, gameState.currentScore)
            binding.tvProgress.text = getString(R.string.game_progress_format, gameState.scenariosPlayed + 1, 20)
            binding.tvHighScore.text = getString(R.string.game_high_score_display, gameState.highScore)
            binding.tvStreak.text = getString(R.string.game_streak_display, gameState.currentStreak)

            // Update button states
            val buttonsEnabled = gameState.gameStatus == GameStatus.PLAYING
            binding.btnDoIt.isEnabled = buttonsEnabled
            binding.btnDont.isEnabled = buttonsEnabled
        }

        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Observe outcome events
        viewModel.outcomeEvent.observe(this, EventObserver { outcome ->
            showOutcomeSnackbar(outcome)
        })

        // Observe game over events
        viewModel.gameOverEvent.observe(this, EventObserver { gameStats ->
            showGameOverDialog(gameStats)
        })

        // Observe error events
        viewModel.errorEvent.observe(this, EventObserver { error ->
            Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
        })
    }

    private fun animateButtonPress(button: View) {
        button.animate()
            .scaleX(0.95f)
            .scaleY(0.95f)
            .setDuration(100)
            .withEndAction {
                button.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()
    }

    private fun showOutcomeSnackbar(outcome: Outcome) {
        // Dismiss any existing snackbar
        currentSnackbar?.dismiss()

        val message = if (outcome.isCorrect) {
            "✓ ${outcome.message} • Tap to continue"
        } else {
            "✗ ${outcome.message} • Tap to continue"
        }

        val backgroundColor = if (outcome.isCorrect) {
            getColor(R.color.success)
        } else {
            getColor(R.color.danger)
        }

        currentSnackbar = Snackbar.make(binding.root, message, Snackbar.LENGTH_INDEFINITE)
            .setBackgroundTint(backgroundColor)
            .setTextColor(getColor(R.color.white))
            .setAction("NEXT") {
                // User tapped to continue
                viewModel.loadNextScenario()
                currentSnackbar = null
            }

        currentSnackbar?.show()

        // Also make the scenario card clickable to continue
        isWaitingForNext = true
        binding.scenarioCard.setOnClickListener {
            if (isWaitingForNext) {
                currentSnackbar?.dismiss()
                viewModel.loadNextScenario()
                isWaitingForNext = false
                binding.scenarioCard.setOnClickListener(null)
            }
        }
    }

    private fun showGameOverDialog(gameStats: GameStats) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_game_over, null)

        dialogView.findViewById<TextView>(R.id.tvFinalScore).text = gameStats.finalScore.toString()
        dialogView.findViewById<TextView>(R.id.tvCorrectAnswers).text = gameStats.correctCount.toString()
        dialogView.findViewById<TextView>(R.id.tvWrongAnswers).text = gameStats.wrongCount.toString()
        dialogView.findViewById<TextView>(R.id.tvBestStreak).text = gameStats.bestStreak.toString()

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        dialogView.findViewById<Button>(R.id.btnPlayAgain).setOnClickListener {
            dialog.dismiss()
            viewModel.startNewGame()
        }

        dialogView.findViewById<Button>(R.id.btnShare).setOnClickListener {
            shareScore(gameStats.finalScore)
            dialog.dismiss()
            showMenu()  // Return to menu after sharing
        }

        dialog.show()

        // Add a dialog dismiss listener to return to menu when closed
        dialog.setOnDismissListener {
            if (!viewModel.isGameInProgress()) {
                showMenu()
            }
        }
    }

    private fun showScoreboard() {
        Log.d(TAG, "Showing scoreboard")
        lifecycleScope.launch {
            try {
                val scores = repository.getTopScores()
                Log.d(TAG, "Retrieved ${scores.size} scores from database")

                val dialogView = layoutInflater.inflate(R.layout.dialog_scoreboard, null)
                val rvScores = dialogView.findViewById<RecyclerView>(R.id.rvScores)
                val tvEmpty = dialogView.findViewById<TextView>(R.id.tvEmpty)
                val btnClose = dialogView.findViewById<Button>(R.id.btnClose)

                if (scores.isEmpty()) {
                    Log.d(TAG, "No scores to display")
                    rvScores.visibility = View.GONE
                    tvEmpty.visibility = View.VISIBLE
                } else {
                    Log.d(TAG, "Displaying scores in RecyclerView")
                    rvScores.visibility = View.VISIBLE
                    tvEmpty.visibility = View.GONE

                    val adapter = ScoreAdapter()
                    rvScores.adapter = adapter
                    rvScores.layoutManager = LinearLayoutManager(this@SimplifiedMainActivity)
                    adapter.submitList(scores)
                }

                val dialog = AlertDialog.Builder(this@SimplifiedMainActivity)
                    .setView(dialogView)
                    .create()

                dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

                btnClose.setOnClickListener {
                    dialog.dismiss()
                }

                dialog.show()
            } catch (e: Exception) {
                Log.e(TAG, "Error showing scoreboard", e)
                Snackbar.make(binding.root, "Error loading scoreboard", Snackbar.LENGTH_LONG).show()
            }
        }
    }

    private fun shareScore(score: Int) {
        val shareText = getString(R.string.share_score_message, score)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_score_title)))
    }

    private fun showMenu() {
        isInMenu = true
        findViewById<View>(R.id.menuLayout).visibility = View.VISIBLE
        findViewById<View>(R.id.gameLayout).visibility = View.GONE

        // Update high score in menu
        lifecycleScope.launch {
            val highScore = repository.getHighScore()
            findViewById<TextView>(R.id.tvMenuHighScore).text = highScore.toString()
        }
    }

    private fun showGame() {
        isInMenu = false
        findViewById<View>(R.id.menuLayout).visibility = View.GONE
        findViewById<View>(R.id.gameLayout).visibility = View.VISIBLE
    }

    private fun startGame() {
        showGame()
        viewModel.startNewGame()
    }

    private fun quitGameConfirmation() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.menu_quit_title))
            .setMessage(getString(R.string.menu_quit_message))
            .setPositiveButton(getString(R.string.menu_yes)) { _, _ ->
                viewModel.quitGame()
                showMenu()
            }
            .setNegativeButton(getString(R.string.menu_no), null)
            .show()
    }

    private fun setupBackPressHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (!isInMenu && viewModel.isGameInProgress()) {
                    quitGameConfirmation()
                } else {
                    finish()
                }
            }
        })
    }
}