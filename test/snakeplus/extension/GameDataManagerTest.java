package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Unit tests for GameDataManager.
 * Covers: TC-25 (startTracking), TC-26 (getTimeStamp), TC-27 (finalizeGameData).
 * A3 Section 18, pages 110-113.
 *
 * Owner: Rémi (Part 6 — Data Pipeline)
 *
 * Actual signatures:
 *   GameDataManager(DatabaseManager db)   — constructor
 *   startTracking() → void
 *   getTimeStamp() → String
 *   recordMove(Direction) → void
 *   finalizeGameData(int finalScore, int snakeLength, int foodConsumed, Difficulty difficulty, MazeType mazeType, int durationSeconds) → void
 */
@DisplayName("GameDataManager — Tracking, Timestamp, Finalize")
class GameDataManagerTest {

    private DatabaseManager db;
    private GameDataManager gdm;
    private int testUserID;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("Pass1234", salt);
        testUserID = db.createUser("TestPlayer", hash, salt, UserRole.PLAYER);
        SessionManager.getInstance().login(testUserID, "TestPlayer", UserRole.PLAYER);
        gdm = new GameDataManager(db);
    }

    @AfterEach
    void tearDown() {
        db.close();
        SessionManager.getInstance().logout();
    }

    // =========================================================================
    //  TC-25 — startTracking initializes runtime data collection
    //  A3 Section 18, pages 110-111
    // =========================================================================

    @Test
    @DisplayName("TC-25: startTracking initializes without DB write")
    void tc25_startTrackingNoDB() {
        List<GameRecord> before = db.queryPlayerHistory(testUserID);
        gdm.startTracking();
        List<GameRecord> after = db.queryPlayerHistory(testUserID);
        assertEquals(before.size(), after.size());
    }

    @Test
    @DisplayName("TC-25 path: double startTracking resets")
    void tc25_doubleStart() {
        gdm.startTracking();
        assertDoesNotThrow(() -> gdm.startTracking());
    }

    @Test
    @DisplayName("TC-25 error: no session fails safely")
    void tc25_noSession() {
        SessionManager.getInstance().logout();
        assertDoesNotThrow(() -> gdm.startTracking());
    }

    // =========================================================================
    //  TC-26 — getTimeStamp generates unique run identifier
    //  A3 Section 18, pages 111-112
    // =========================================================================

    @Test
    @DisplayName("TC-26: getTimeStamp returns non-null")
    void tc26_notNull() {
        String ts = gdm.getTimeStamp();
        assertNotNull(ts);
        assertFalse(ts.isEmpty());
    }

    @Test
    @DisplayName("TC-26: Two timestamps are different")
    void tc26_unique() throws InterruptedException {
        String ts1 = gdm.getTimeStamp();
        Thread.sleep(10);
        String ts2 = gdm.getTimeStamp();
        assertNotEquals(ts1, ts2);
    }

    // =========================================================================
    //  TC-27 — finalizeGameData assembles and persists GameRecord
    //  A3 Section 18, pages 112-113
    // =========================================================================

    @Test
    @DisplayName("TC-27: finalizeGameData saves record to DB")
    void tc27_savesRecord() {
        gdm.startTracking();
        gdm.recordMove(Direction.UP);
        gdm.recordMove(Direction.RIGHT);
        assertTrue(gdm.finalizeGameData(120, 7, 5, Difficulty.HARD, MazeType.OBSTACLES, 60));
        List<GameRecord> records = db.queryPlayerHistory(testUserID);
        assertEquals(1, records.size());
        assertEquals(120, records.get(0).getScore());
        assertEquals(7, records.get(0).getSnakeLength());
    }

   

    @Test
    @DisplayName("TC-27 path: finalize without startTracking no crash")
    void tc27_finalizeWithoutStart() {

        assertTrue(gdm.finalizeGameData(0, 1, 0, Difficulty.NORMAL, MazeType.EMPTY, 0));

        // check if unnecessary data was created (extra records):
        List<GameRecord> records = db.queryPlayerHistory(testUserID);
        assertTrue(records.size() <= 1);

    }

    @Test
    @DisplayName("TC-27 boundary: zero score still persists")
    void tc27_zeroScore() {
        gdm.startTracking();
        assertTrue(gdm.finalizeGameData(0, 1, 0, Difficulty.NORMAL, MazeType.EMPTY, 0));
        List<GameRecord> records = db.queryPlayerHistory(testUserID);
        assertEquals(1, records.size());
        assertEquals(0, records.get(0).getScore());
    }

    @Test
    @DisplayName("TC-27 error: DB failure no crash")
    void tc27_dbFailure() {
        gdm.startTracking();
        db.close();
        assertFalse(gdm.finalizeGameData(50, 5, 3, Difficulty.EASY, MazeType.EMPTY, 30));
    }
}
