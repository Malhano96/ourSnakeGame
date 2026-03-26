package snakeplus.integration;

import snakeplus.extension.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Integration test: Gameplay to Game Over and Data Persistence (ITC-04)
 * A3 reference: Section 19.3, page 118.
 *
 * Owner: Rémi (Part 6 — Data Pipeline)
 *
 * Components: GameEngine.processGameOver() → GameDataManager.finalizeGameData()
 *             → DatabaseManager.saveGameResult() → SQLite DB
 *
 * Score formula: base = food * 10, final = base * difficulty multiplier
 *   Easy=1.0, Medium=1.5, Hard=2.0
 */
@DisplayName("ITC-04: Gameplay to Game Over Data Persistence")
class GameOverDataTest {

    @BeforeEach
    void setUp() {
        // TODO: In-memory DB, register + login "existinguser"
        // TODO: Create AppFrame (headless)
    }

    @AfterEach
    void tearDown() {
        // TODO: Stop timers, dispose, cleanup
    }

    @Test
    @DisplayName("ITC-04: Game over saves correct record to DB")
    @Disabled("Remove @Disabled once game over flow is implemented")
    void itc04_gameOverSavesRecord() {
        // Steps from A3:
        //   1. Start game (Hard, Obstacles) — initSession()
        //   2. Play until collision → processGameOver()
        //   3. GameDataManager.finalizeGameData() creates GameRecord
        //   4. Score = (food * 10) * 2.0 (hard multiplier)
        //   5. saveGameResult() writes to DB
        //
        // TODO: app.gameDifficulty = "hard"; app.mazeType = "obstacles"
        // TODO: engine.initSession()
        // TODO: Simulate eating 5 food items (or set foodEaten = 5, currentScore = 100)
        // TODO: engine.processGameOver()
        // TODO: List<String[]> records = db.queryPlayerHistory("existinguser")
        // TODO: assertEquals(1, records.size())
        // TODO: assertEquals("100", records.get(0)[1]) — score = 5*10*2.0
        // TODO: assertEquals("hard", records.get(0)[2]) — difficulty
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-04 boundary: score 0 game still saved")
    @Disabled("Remove @Disabled once game over flow is implemented")
    void itc04_zeroScoreSaved() {
        // Boundary: game ends immediately → score=0, still saved
        // TODO: engine.initSession()
        // TODO: engine.processGameOver() — no food eaten
        // TODO: records = db.queryPlayerHistory("existinguser")
        // TODO: assertEquals(1, records.size())
        // TODO: assertEquals("0", records.get(0)[1])
        fail("Not yet implemented");
    }
}
