package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import snakeplus.extension.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Integration test: Database Connection Failure (ITC-08)
 * A3 Section 19.3, page 122.
 * Owner: Yiorgio (Part 1 — DB Foundation)
 *
 * Flow: GameEngine.processGameOver() → GameDataManager.finalizeGameData()
 * → db.saveGameRecord() → SQLException
 * → app does NOT crash, game over screen still displays
 */

@DisplayName("ITC-08: Database Connection Failure")
class DBFailureFlowTest {

    private DatabaseManager db;
    private Path tempDbPath;

    @BeforeEach
    void setUp() throws Exception {
        // Use a temp file DB so reconnect works against a real file
        tempDbPath = Files.createTempFile("snakeplus-itc08-", ".db");
        db = new DatabaseManager(tempDbPath.toString());

        // Register a test user in the DB
        int userId = db.createUser("existinguser", "hash", "salt", UserRole.PLAYER);
        assertTrue(userId > 0, "Test user should be created successfully");

        // Log the user into the singleton SessionManager
        SessionManager.getInstance().login(userId, "existinguser", UserRole.PLAYER);
    }

    @AfterEach
    void tearDown() throws Exception {
        if (db != null) {
            try {
                db.close();
            } catch (Exception ignored) {
            }
        }

        SessionManager.getInstance().logout();

        if (tempDbPath != null) {
            Files.deleteIfExists(tempDbPath);
        }
    }

    @Test
    @DisplayName("ITC-08: DB failure during save → no crash")
    void itc08_noCrash() {
        GameDataManager gdm = new GameDataManager(db);
        GameEngine engine = new GameEngine(gdm);

        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);
        engine.initSession();

        db.close();
        assertFalse(db.checkConnection());

        assertDoesNotThrow(engine::processGameOver);
    }

    @Test
    @DisplayName("ITC-08: saveGameRecord returns false on failure")
    void itc08_saveReturnsFalse() {
        db.close();
        assertFalse(db.checkConnection());

        GameRecord record = new GameRecord(
                "run-test-001",
                SessionManager.getInstance().getCurrentUserID(),
                100,
                30,
                5,
                2,
                Difficulty.NORMAL,
                MazeType.EMPTY,
                LocalDateTime.now().minusSeconds(30),
                LocalDateTime.now(),
                "RIGHT,RIGHT,DOWN");

        assertFalse(db.saveGameRecord(record));
    }

    @Test
    @DisplayName("ITC-08 boundary: reconnect then save succeeds")
    void itc08_reconnectThenSave() {
        db.close();
        assertFalse(db.checkConnection());

        assertTrue(db.reconnect(), "Reconnect must succeed against temp file DB");
        assertTrue(db.checkConnection());

        GameRecord record = new GameRecord(
                "run-retry-001",
                SessionManager.getInstance().getCurrentUserID(),
                200, 60, 5, 3,
                Difficulty.NORMAL, MazeType.EMPTY,
                java.time.LocalDateTime.now().minusSeconds(60),
                java.time.LocalDateTime.now(),
                "UP,RIGHT,DOWN");

        assertTrue(db.saveGameRecord(record),
                "Save must succeed after reconnect");

        List<GameRecord> records = db.queryPlayerHistory(
                SessionManager.getInstance().getCurrentUserID());
        assertEquals(1, records.size(),
                "Record must be persisted after reconnect + save");
    }

    @Test
    @DisplayName("ITC-08: reconnect restores connection")
    void itc08_reconnect() {
        db.close();
        assertFalse(db.checkConnection());

        assertTrue(db.reconnect());
        assertTrue(db.checkConnection());
    }

    @Test
    @DisplayName("ITC-08 boundary: failed save leaves no partial records")
    void itc08_noPartialRecords() {
        // Insert one good record first
        GameRecord good = new GameRecord(
                "run-good", SessionManager.getInstance().getCurrentUserID(),
                100, 30, 5, 2, Difficulty.NORMAL, MazeType.EMPTY,
                LocalDateTime.now().minusSeconds(30), LocalDateTime.now(), "UP,RIGHT");
        assertTrue(db.saveGameRecord(good));

        int countBefore = db.queryPlayerHistory(
                SessionManager.getInstance().getCurrentUserID()).size();
        assertEquals(1, countBefore);

        // Kill connection, attempt save
        db.close();

        GameRecord bad = new GameRecord(
                "run-bad", SessionManager.getInstance().getCurrentUserID(),
                200, 60, 8, 4, Difficulty.HARD, MazeType.OBSTACLES,
                LocalDateTime.now().minusSeconds(60), LocalDateTime.now(), "DOWN,LEFT");
        assertFalse(db.saveGameRecord(bad));

        // Reconnect and verify count unchanged
        assertTrue(db.reconnect());
        int countAfter = db.queryPlayerHistory(
                SessionManager.getInstance().getCurrentUserID()).size();
        assertEquals(countBefore, countAfter,
                "Failed save must not leave partial records in DB");
    }
}
