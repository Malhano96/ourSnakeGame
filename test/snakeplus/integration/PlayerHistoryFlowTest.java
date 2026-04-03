package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;
import java.util.List;

/**
 * Integration test: Player Queries Own History (ITC-05)
 * A3 Section 19.3, page 119.
 * Owner: Olivier (Part 7 — History/Admin)
 *
 * Flow: HistoryPanel → SessionManager.getCurrentUserID()
 *   → Player.viewPersonalHistory(db) → db.queryPlayerHistory(userID)
 *
 * Key: player sees ONLY own records.
 */
@DisplayName("ITC-05: Player Queries Own History")
class PlayerHistoryFlowTest {

    private DatabaseManager db;
    private Player player;
    private int playerID;
    private int otherID;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("Pass1234", salt);
        int uid = db.createUser("player1", hash, salt, UserRole.PLAYER);
        SessionManager.getInstance().login(uid, "player1", UserRole.PLAYER);
        // Seed 2 records for player1, 1 for someone else
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        db.saveGameRecord(new GameRecord("r1", uid, 100, 60, 5, 10, Difficulty.NORMAL, MazeType.EMPTY, now, now, ""));
        db.saveGameRecord(new GameRecord("r2", uid, 200, 90, 8, 20, Difficulty.HARD, MazeType.OBSTACLES, now, now, ""));
        String salt2 = PasswordUtil.generateSalt();
        int other = db.createUser("other", PasswordUtil.hash("Other123", salt2), salt2, UserRole.PLAYER);
        db.saveGameRecord(new GameRecord("r3", other, 300, 120, 10, 30, Difficulty.EASY, MazeType.EMPTY, now, now, ""));
    }

    @AfterEach
    void tearDown() { 
        SessionManager.getInstance().logout(); 
        db.close(); 
    }

    @Test
    @DisplayName("ITC-05: Player sees only own records")
    void itc05_playerSeesOwn() {
        int uid = SessionManager.getInstance().getCurrentUserID();
        List<GameRecord> records = db.queryPlayerHistory(uid);
        assertEquals(2, records.size());
        for (GameRecord r : records) assertEquals(uid, r.getUserID());
    }

    @Test
    @DisplayName("ITC-05: Player with no games gets empty list")
    void itc05_noGames() {
        String salt = PasswordUtil.generateSalt();
        int fresh = db.createUser("fresh", PasswordUtil.hash("Fresh123", salt), salt, UserRole.PLAYER);
        assertTrue(db.queryPlayerHistory(fresh).isEmpty());
    }

    @Test
    @DisplayName("ITC-05 boundary: 100+ records loads under 3 seconds")
    void itc05_performance() {
        int testPlayerID = SessionManager.getInstance().getCurrentUserID();
        // Insert 100+ records for the test player
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (int i = 0; i < 150; i++) {
            db.saveGameRecord(new GameRecord("perf-p" + i, testPlayerID, 100 + i, 60 + (i % 60), 5, 10, Difficulty.NORMAL, MazeType.EMPTY, now, now, ""));
        }

        // Measure query performance
        long start = System.currentTimeMillis();
        List<GameRecord> records = db.queryPlayerHistory(testPlayerID);
        long duration = System.currentTimeMillis() - start;

        assertTrue(records.size() >= 150, "Should have at least 150 records for player");
        assertTrue(duration < 3000, "Query should complete in under 3 seconds, took " + duration + "ms");
    }
}
