package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Unit tests for history query operations.
 * Covers: TC-12 to TC-15.
 * A3 Section 18, pages 97-100.
 *
 * Owner: Olivier (Part 7 — History/Admin)
 *
 * Actual signatures:
 * db.queryPlayerHistory(int userID) → List<GameRecord>
 * db.queryGlobalHistory() → List<GameRecord>
 */
@DisplayName("History Queries — Player and Global")
class HistoryQueryTest {

    private DatabaseManager db;
    private int testUserID;
    private int otherUserID;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        String salt1 = PasswordUtil.generateSalt();
        String hash1 = PasswordUtil.hash("Pass1234", salt1);
        testUserID = db.createUser("testUser", hash1, salt1, UserRole.PLAYER);
        String salt2 = PasswordUtil.generateSalt();
        String hash2 = PasswordUtil.hash("Other123", salt2);
        otherUserID = db.createUser("otherUser", hash2, salt2, UserRole.PLAYER);

        // Seed game records for tests that need data
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        db.saveGameRecord(
                new GameRecord("s1", testUserID, 150, 120, 8, 15, Difficulty.NORMAL, MazeType.EMPTY, now, now, ""));
        db.saveGameRecord(
                new GameRecord("s2", testUserID, 320, 200, 14, 32, Difficulty.HARD, MazeType.OBSTACLES, now, now, ""));
        db.saveGameRecord(new GameRecord("s3", otherUserID, 200, 90, 10, 20, Difficulty.NORMAL, MazeType.OBSTACLES, now,
                now, ""));
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    // =========================================================================
    // TC-12 — Query player history with existing records
    // A3 Section 18, page 97
    // =========================================================================

    @Test
    @DisplayName("TC-12: Player history returns matching records")
    void tc12_playerHistoryWithRecords() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        db.saveGameRecord(
                new GameRecord("r1", testUserID, 100, 60, 5, 10, Difficulty.NORMAL, MazeType.EMPTY, now, now, ""));
        db.saveGameRecord(
                new GameRecord("r2", testUserID, 200, 90, 8, 20, Difficulty.HARD, MazeType.OBSTACLES, now, now, ""));
        db.saveGameRecord(
                new GameRecord("r3", testUserID, 50, 30, 3, 5, Difficulty.EASY, MazeType.EMPTY, now, now, ""));
        db.saveGameRecord(
                new GameRecord("r4", otherUserID, 300, 120, 10, 30, Difficulty.HARD, MazeType.OBSTACLES, now, now, ""));
        db.saveGameRecord(
                new GameRecord("r5", otherUserID, 150, 60, 6, 15, Difficulty.NORMAL, MazeType.EMPTY, now, now, ""));
        java.util.List<GameRecord> records = db.queryPlayerHistory(testUserID);
        assertEquals(5, records.size()); // the 3 new testUserID + 2 from setUp
        for (GameRecord r : records) {
            assertEquals(testUserID, r.getUserID());
        }
    }

    @Test
    @DisplayName("TC-12 path: user with no history returns empty")
    void tc12_noHistory() {
        String salt = PasswordUtil.generateSalt();
        int freshID = db.createUser("freshUser", PasswordUtil.hash("Fresh123", salt), salt, UserRole.PLAYER);
        assertTrue(db.queryPlayerHistory(freshID).isEmpty());
    }

    @Test
    @DisplayName("TC-12 boundary: empty username ID (-1) returns empty")
    void tc12_invalidUserID() {
        assertTrue(db.queryPlayerHistory(-1).isEmpty());
    }

    // =========================================================================
    // TC-13 — Query player history with no existing records
    // A3 Section 18, page 98
    // =========================================================================

    @Test
    @DisplayName("TC-13: No records returns empty list, no exceptions")
    void tc13_noRecords() {
        String salt = PasswordUtil.generateSalt();
        int otherFreshID = db.createUser("freshUser", PasswordUtil.hash("OtherFresh123", salt), salt, UserRole.PLAYER);
        assertTrue(db.queryPlayerHistory(otherFreshID).isEmpty());
        java.util.List<GameRecord> records = db.queryPlayerHistory(otherFreshID);
        assertNotNull(records);
        assertTrue(records.isEmpty());
    }

    // =========================================================================
    // TC-14 — Query global history with existing records
    // A3 Section 18, page 99
    // =========================================================================

    @Test
    @DisplayName("TC-14: Global history returns all users' records")
    void tc14_globalHistoryWithRecords() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        db.saveGameRecord(
                new GameRecord("g1", testUserID, 100, 60, 5, 10, Difficulty.NORMAL, MazeType.EMPTY, now, now, ""));
        db.saveGameRecord(
                new GameRecord("g2", otherUserID, 200, 90, 8, 20, Difficulty.HARD, MazeType.OBSTACLES, now, now, ""));
        java.util.List<GameRecord> records = db.queryGlobalHistory();
        assertEquals(5, records.size()); // 2 from here, 3 from setUp
    }

    @Test
    @DisplayName("TC-14 path: empty DB returns empty list")
    void tc14_noRecords() {
        DatabaseManager emptyDb = new DatabaseManager(":memory:");
        assertTrue(emptyDb.queryGlobalHistory().isEmpty());
        emptyDb.close();
    }

    @Test
    @DisplayName("TC-14 boundary: large history still returns")
    void tc14_largeHistory() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (int i = 0; i < 110; i++) {
            db.saveGameRecord(new GameRecord("r" + i, testUserID, i * 10, 60, 5, i, Difficulty.NORMAL, MazeType.EMPTY,
                    now, now, ""));
        }
        assertFalse(db.queryGlobalHistory().isEmpty());
        assertTrue(db.queryGlobalHistory().size() >= 110);
    }

    // =========================================================================
    // TC-15 — queryGlobalHistory with empty result
    // A3 Section 18, page 100
    // =========================================================================

    @Test
    @DisplayName("TC-15: Empty DB returns empty global history, no exceptions")
    void tc15_emptyGlobalHistory() {
        DatabaseManager emptyDb = new DatabaseManager(":memory:");
        java.util.List<GameRecord> records = emptyDb.queryGlobalHistory();
        assertNotNull(records);
        assertTrue(records.isEmpty());
        emptyDb.close();
    }
}
