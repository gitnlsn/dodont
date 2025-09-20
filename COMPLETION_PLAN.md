# Implementation Completion Plan

## Overview
This plan outlines the steps needed to complete the implementation according to the original specifications. The app is currently ~40% complete with working game mechanics but missing the database layer and containing unnecessary complexity.

## Time Estimate: 4-6 Hours Total

## Phase 1: Enable Room Database (30 minutes)

### 1.1 Uncomment Room Dependencies
**File:** `app/build.gradle.kts`
```kotlin
// Uncomment lines 74-77:
implementation(libs.androidx.room.runtime)
implementation(libs.androidx.room.ktx)
ksp(libs.androidx.room.compiler)
```

### 1.2 Add KSP Plugin
**File:** `app/build.gradle.kts`
```kotlin
// Add to plugins section:
id("com.google.devtools.ksp")
```

### 1.3 Sync Project
- Run Gradle sync
- Resolve any dependency conflicts

## Phase 2: Implement Database Layer (2 hours)

### 2.1 Create Entity Classes

**File:** `app/src/main/java/com/example/myapplication/data/entities/ScenarioEntity.kt`
```kotlin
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
)
```

**File:** `app/src/main/java/com/example/myapplication/data/entities/ScoreEntity.kt`
```kotlin
@Entity(tableName = "scores")
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @ColumnInfo(name = "score")
    val score: Int,

    @ColumnInfo(name = "timestamp")
    val timestamp: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "scenarios_played")
    val scenariosPlayed: Int
)
```

### 2.2 Create DAO Interfaces

**File:** `app/src/main/java/com/example/myapplication/data/dao/ScenarioDao.kt`
```kotlin
@Dao
interface ScenarioDao {
    @Query("SELECT * FROM scenarios WHERE id NOT IN (:usedIds) ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomScenario(usedIds: List<Int>): ScenarioEntity?

    @Query("SELECT * FROM scenarios")
    suspend fun getAllScenarios(): List<ScenarioEntity>

    @Insert
    suspend fun insertScenario(scenario: ScenarioEntity)

    @Insert
    suspend fun insertScenarios(scenarios: List<ScenarioEntity>)

    @Query("SELECT COUNT(*) FROM scenarios")
    suspend fun getScenarioCount(): Int

    @Query("DELETE FROM scenarios")
    suspend fun deleteAllScenarios()
}
```

**File:** `app/src/main/java/com/example/myapplication/data/dao/ScoreDao.kt`
```kotlin
@Dao
interface ScoreDao {
    @Insert
    suspend fun insertScore(score: ScoreEntity)

    @Query("SELECT * FROM scores ORDER BY score DESC LIMIT 10")
    suspend fun getTopScores(): List<ScoreEntity>

    @Query("SELECT * FROM scores ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastScore(): ScoreEntity?

    @Query("SELECT MAX(score) FROM scores")
    suspend fun getHighScore(): Int?

    @Query("DELETE FROM scores")
    suspend fun deleteAllScores()
}
```

### 2.3 Create Database Class

**File:** `app/src/main/java/com/example/myapplication/data/GameDatabase.kt`
```kotlin
@Database(
    entities = [ScenarioEntity::class, ScoreEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class GameDatabase : RoomDatabase() {

    abstract fun scenarioDao(): ScenarioDao
    abstract fun scoreDao(): ScoreDao

    companion object {
        @Volatile
        private var INSTANCE: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "game_database"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Populate database with initial scenarios
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(database.scenarioDao())
                }
            }
        }

        suspend fun populateDatabase(scenarioDao: ScenarioDao) {
            // Add all scenarios from current ScenarioRepository
            val scenarios = getInitialScenarios()
            scenarioDao.insertScenarios(scenarios)
        }
    }
}
```

### 2.4 Update ScenarioRepository to Use Database

**File:** `app/src/main/java/com/example/myapplication/ui/game/data/ScenarioRepository.kt`
- Modify to use ScenarioDao instead of in-memory list
- Convert between ScenarioEntity and Scenario model
- Implement database operations

### 2.5 Update GameViewModel

**File:** `app/src/main/java/com/example/myapplication/ui/game/GameViewModel.kt`
- Inject database through constructor
- Update repository initialization
- Add score saving functionality
- Handle database operations with coroutines

## Phase 3: Remove Navigation Complexity (1 hour)

### 3.1 Simplify MainActivity

**File:** `app/src/main/java/com/example/myapplication/MainActivity.kt`
```kotlin
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: GameViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize ViewModel with database
        val database = GameDatabase.getDatabase(this)
        viewModel = ViewModelProvider(
            this,
            GameViewModelFactory(application, database)
        ).get(GameViewModel::class.java)

        setupUI()
        observeViewModel()

        // Start new game
        viewModel.startNewGame()
    }

    private fun setupUI() {
        // Setup button listeners
        binding.btnDoIt.setOnClickListener {
            viewModel.makeDecision(true)
        }

        binding.btnDont.setOnClickListener {
            viewModel.makeDecision(false)
        }

        binding.btnScoreboard.setOnClickListener {
            showScoreboard()
        }
    }

    private fun observeViewModel() {
        // Observe game state, scenarios, etc.
    }

    private fun showScoreboard() {
        // Show scoreboard dialog
    }
}
```

### 3.2 Create Simplified Layout

**File:** `app/src/main/res/layout/activity_main_simple.xml`
- Single screen layout
- No navigation drawer
- No fragments
- Direct view binding

### 3.3 Update AndroidManifest

**File:** `app/src/main/AndroidManifest.xml`
- Ensure MainActivity uses NoActionBar theme
- Remove any fragment-related configurations

## Phase 4: Clean Up Unused Code (30 minutes)

### 4.1 Delete Unused Directories
```bash
rm -rf app/src/main/java/com/example/myapplication/ui/reflow/
rm -rf app/src/main/java/com/example/myapplication/ui/settings/
rm -rf app/src/main/java/com/example/myapplication/ui/transform/
rm -rf app/src/main/res/navigation/
rm -rf app/src/main/res/anim/
```

### 4.2 Delete Unused Layout Files
```bash
rm app/src/main/res/layout/fragment_reflow.xml
rm app/src/main/res/layout/fragment_settings.xml
rm app/src/main/res/layout/fragment_transform.xml
rm app/src/main/res/layout/nav_header_main.xml
```

### 4.3 Delete Navigation Menu Files
```bash
rm app/src/main/res/menu/navigation_drawer.xml
rm app/src/main/res/menu/bottom_navigation.xml
```

### 4.4 Clean Up Dependencies
- Remove Navigation Component dependencies from build.gradle
- Remove unused imports in remaining files

## Phase 5: Add Scoreboard Feature (1 hour)

### 5.1 Create Scoreboard Dialog Layout

**File:** `app/src/main/res/layout/dialog_scoreboard.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="16dp">

    <TextView
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="High Scores"
        android:textSize="24sp"
        android:textStyle="bold"
        android:gravity="center"
        android:layout_marginBottom="16dp"/>

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rvScores"
        android:layout_width="match_parent"
        android:layout_height="300dp"/>

    <Button
        android:id="@+id/btnClose"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Close"
        android:layout_marginTop="16dp"/>
</LinearLayout>
```

### 5.2 Create Score Adapter

**File:** `app/src/main/java/com/example/myapplication/ui/ScoreAdapter.kt`
- RecyclerView adapter for displaying scores
- Format timestamp to readable date
- Show rank, score, and date

### 5.3 Implement Scoreboard Dialog

**File:** `app/src/main/java/com/example/myapplication/ui/ScoreboardDialog.kt`
- Load scores from database
- Display in RecyclerView
- Handle dialog lifecycle

### 5.4 Integrate with MainActivity
- Add button to show scoreboard
- Load scores from database
- Update after each game

## Phase 6: Testing and Validation (30 minutes)

### 6.1 Database Tests

**File:** `app/src/androidTest/java/com/example/myapplication/DatabaseTest.kt`
- Test scenario insertion and retrieval
- Test score saving and querying
- Test database migration

### 6.2 Integration Tests
- Test complete game flow with database
- Test score persistence
- Test scoreboard display

### 6.3 Manual Testing Checklist
- [ ] App launches without crashes
- [ ] Database populates with scenarios on first launch
- [ ] Game plays through 20 scenarios
- [ ] Scenarios don't repeat in single game
- [ ] Score saves to database after game
- [ ] Scoreboard shows saved scores
- [ ] High score persists across app restarts
- [ ] No memory leaks
- [ ] APK size reduced

### 6.4 Build Validation
```bash
./gradlew clean
./gradlew assembleDebug
./gradlew test
./gradlew connectedAndroidTest
./gradlew lint
```

## Implementation Order

1. **Day 1 (2-3 hours)**
   - Phase 1: Enable Room Database
   - Phase 2: Implement Database Layer
   - Test database functionality

2. **Day 2 (2-3 hours)**
   - Phase 3: Remove Navigation Complexity
   - Phase 4: Clean Up Unused Code
   - Phase 5: Add Scoreboard Feature
   - Phase 6: Testing and Validation

## Risk Mitigation

1. **Database Migration Issues**
   - Solution: Start with version 1, clean install for testing

2. **Breaking Existing Functionality**
   - Solution: Create feature branch, test each phase thoroughly

3. **UI State Loss**
   - Solution: Implement proper ViewModel and SavedState

4. **Performance Issues**
   - Solution: Use coroutines for database operations, implement proper indexing

## Success Criteria

- [ ] Room database fully implemented and working
- [ ] All scenarios stored in and loaded from database
- [ ] Scores persist across app sessions
- [ ] Navigation simplified to single screen
- [ ] All unused code removed
- [ ] Scoreboard displays top 10 scores
- [ ] All tests passing
- [ ] APK size reduced by 30%+
- [ ] No crashes or memory leaks

## Rollback Plan

If issues arise:
1. Keep current working version in main branch
2. Implement changes in feature branch
3. Test thoroughly before merging
4. Keep backup of working APK
5. Document all changes for easy reversal

## Notes

- The current in-memory implementation works well, so we're adding persistence rather than replacing core logic
- Focus on incremental changes that can be tested at each step
- Maintain backward compatibility during transition
- Consider adding data migration for existing users (if any)