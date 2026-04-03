package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;
import java.time.LocalDateTime;

/**
 * Integration test: Database Connection Failure (ITC-08)
 * A3 Section 19.3, page 122.
 * Owner: Yiorgio (Part 1 — DB Foundation)
 *
 * Flow: GameEngine.processGameOver() → GameDataManager.finalizeGameData()
 *   → db.saveGameRecord() → SQLException
 *   → app does NOT crash, game over screen still displays
 */
@DisplayName("ITC-08: Database Connection Failure")
class DBFailureFlowTest {

    private DatabaseManager db;
    private int testUserID;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        String salt = PasswordUtil.generateSalt();
        testUserID = db.createUser("testUser", PasswordUtil.hash("testPassword", salt), salt, UserRole.PLAYER);
        SessionManager.getInstance().login(testUserID, "testUser", UserRole.PLAYER);
    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
        if (db != null) db.close();
    }

    @Test
    @DisplayName("ITC-08: DB failure during save → returns false in GameDataManager")
    void itc08_noCrash() {
        GameDataManager gdm = new GameDataManager(db);
        gdm.startTracking();
        db.close(); // simulate connection loss

        boolean saved = gdm.finalizeGameData(20, 4, 2, Difficulty.NORMAL, MazeType.EMPTY, 15);
        assertFalse(saved, "save should return false when the DB is closed");
    }

    @Test
    @DisplayName("ITC-08: saveGameRecord returns false on failure")
    void itc08_saveReturnsFalse() {
        db.close();
        GameRecord record = new GameRecord("r-fail", testUserID, 10, 5, 3, 1,
                Difficulty.EASY, MazeType.EMPTY,
                LocalDateTime.now(), LocalDateTime.now(), "UP");
        assertFalse(db.saveGameRecord(record));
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
    @DisplayName("ITC-08 boundary: mid-write failure rolls back — no partial records")
    void itc08_rollback() {
        GameDataManager gdm = new GameDataManager(db);
        gdm.startTracking();

        assertTrue(gdm.finalizeGameData(20, 4, 2, Difficulty.NORMAL, MazeType.EMPTY, 15));
        assertEquals(1, db.queryPlayerHistory(testUserID).size());

        db.close();
        assertFalse(gdm.finalizeGameData(30, 5, 3, Difficulty.HARD, MazeType.OBSTACLES, 20));

        // After reconnect, no partial record should have been left from failure scenario.
        assertTrue(db.reconnect());
        assertEquals(1, db.queryPlayerHistory(testUserID).size());
    }
}
