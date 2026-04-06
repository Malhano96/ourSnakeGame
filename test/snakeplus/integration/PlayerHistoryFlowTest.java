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
 * → Player.viewPersonalHistory(db) → db.queryPlayerHistory(userID)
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

        playerID = uid;
        player = new Player(playerID, "player1", hash);

        SessionManager.getInstance().login(uid, "player1", UserRole.PLAYER);

        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        db.saveGameRecord(new GameRecord("r1", uid, 100, 60, 5, 10, Difficulty.NORMAL, MazeType.EMPTY, now, now, ""));
        db.saveGameRecord(new GameRecord("r2", uid, 200, 90, 8, 20, Difficulty.HARD, MazeType.OBSTACLES, now, now, ""));

        String salt2 = PasswordUtil.generateSalt();
        int other = db.createUser("other", PasswordUtil.hash("Other123", salt2), salt2, UserRole.PLAYER);
        otherID = other;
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
        List<GameRecord> records = player.viewPersonalHistory(db);
        assertEquals(2, records.size());
        for (GameRecord r : records) {
            assertEquals(playerID, r.getUserID());
        }
    }

    @Test
    @DisplayName("ITC-05: Player with no games gets empty list")
    void itc05_noGames() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("Fresh123", salt);
        int fresh = db.createUser("fresh", hash, salt, UserRole.PLAYER);

        Player freshPlayer = new Player(fresh, "fresh", hash);

        assertTrue(freshPlayer.viewPersonalHistory(db).isEmpty());
    }

    @Test
    @DisplayName("ITC-05 boundary: 100+ records loads under 3 seconds")
    void itc05_performance() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        // Add enough records so player has well over 100 total
        for (int i = 0; i < 110; i++) {
            db.saveGameRecord(new GameRecord(
                    "perf_" + i,
                    playerID,
                    50 + i,
                    30 + i,
                    5 + (i % 10),
                    10 + (i % 20),
                    Difficulty.NORMAL,
                    MazeType.EMPTY,
                    now,
                    now,
                    ""));
        }

        long start = System.currentTimeMillis();
        List<GameRecord> records = player.viewPersonalHistory(db);
        long elapsed = System.currentTimeMillis() - start;

        assertTrue(records.size() >= 112, "Player should have at least 112 records total");
        for (GameRecord r : records) {
            assertEquals(playerID, r.getUserID(), "Only the player's own records should be returned");
        }
        assertTrue(elapsed < 3000, "History query should complete under 3 seconds");
    }
}
