package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;
import java.util.List;

/**
 * Integration test: Gameplay to Game Over and Data Persistence (ITC-04)
 * A3 Section 19.3, page 118.
 * Owner: Rémi (Part 6 — Data Pipeline)
 *
 * Flow: GameEngine.processGameOver()
 *   → GameDataManager.finalizeGameData(score, length)
 *   → db.saveGameRecord(GameRecord) → SQLite
 *
 * Score formula: (foodConsumed * 10) * difficulty.getMultiplier()
 */
@DisplayName("ITC-04: Gameplay to Game Over Data Persistence")
class GameOverDataTest {

    private DatabaseManager db;
    private int testUserID;

    @BeforeEach
    void setUp() {
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: register + login user, store testUserID
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close(); SessionManager.getInstance().logout();
    }

    @Test
    @DisplayName("ITC-04: Game over saves correct record to DB")
    @Disabled("Remove @Disabled once game over flow is implemented")
    void itc04_gameOverSaves() {
        // TODO: set up GameEngine with HARD difficulty
        // TODO: initSession, simulate food eating, trigger processGameOver()
        // TODO: List<GameRecord> records = db.queryPlayerHistory(testUserID);
        // TODO: assertEquals(1, records.size());
        // TODO: verify score = (food * 10) * 2.0
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-04 boundary: score 0 still saved")
    @Disabled("Remove @Disabled once game over flow is implemented")
    void itc04_zeroScore() {
        // TODO: initSession, immediate processGameOver()
        // TODO: List<GameRecord> records = db.queryPlayerHistory(testUserID);
        // TODO: assertEquals(1, records.size());
        // TODO: assertEquals(0, records.get(0).getScore());
        fail("Not yet implemented");
    }
}
