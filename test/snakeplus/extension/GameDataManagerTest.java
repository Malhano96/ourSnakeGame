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
 *   recordFoodEaten() → void
 *   finalizeGameData(int finalScore, int snakeLength) → void
 */
@DisplayName("GameDataManager — Tracking, Timestamp, Finalize")
class GameDataManagerTest {

    private DatabaseManager db;
    private GameDataManager gdm;
    private int testUserID;

    @BeforeEach
    void setUp() {
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: seed a test user, store testUserID
        // TODO: SessionManager.getInstance().login(testUserID, "TestPlayer", UserRole.PLAYER);
        // TODO: gdm = new GameDataManager(db);
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close(); SessionManager.getInstance().logout();
    }

    // =========================================================================
    //  TC-25 — startTracking initializes runtime data collection
    //  A3 Section 18, pages 110-111
    // =========================================================================

    @Test
    @DisplayName("TC-25: startTracking initializes without DB write")
    @Disabled("Remove @Disabled once startTracking is implemented")
    void tc25_startTrackingNoDB() {
        // TODO: List<GameRecord> before = db.queryPlayerHistory(testUserID);
        // TODO: gdm.startTracking();
        // TODO: List<GameRecord> after = db.queryPlayerHistory(testUserID);
        // TODO: assertEquals(before.size(), after.size()); // no new records
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-25 path: double startTracking resets")
    @Disabled("Remove @Disabled once startTracking is implemented")
    void tc25_doubleStart() {
        // TODO: gdm.startTracking();
        // TODO: gdm.startTracking(); // should reset, not crash
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-25 error: no session → fails safely")
    @Disabled("Remove @Disabled once startTracking is implemented")
    void tc25_noSession() {
        // TODO: SessionManager.getInstance().logout();
        // TODO: gdm.startTracking(); // should not crash
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-26 — getTimeStamp generates unique run identifier
    //  A3 Section 18, pages 111-112
    // =========================================================================

    @Test
    @DisplayName("TC-26: getTimeStamp returns non-null")
    @Disabled("Remove @Disabled once getTimeStamp is implemented")
    void tc26_notNull() {
        // TODO: String ts = gdm.getTimeStamp();
        // TODO: assertNotNull(ts);
        // TODO: assertFalse(ts.isEmpty());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-26: Two timestamps are different")
    @Disabled("Remove @Disabled once getTimeStamp is implemented")
    void tc26_unique() {
        // TODO: String ts1 = gdm.getTimeStamp();
        // TODO: Thread.sleep(10);
        // TODO: String ts2 = gdm.getTimeStamp();
        // TODO: assertNotEquals(ts1, ts2);
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-27 — finalizeGameData assembles and persists GameRecord
    //  A3 Section 18, pages 112-113
    // =========================================================================

    @Test
    @DisplayName("TC-27: finalizeGameData saves record to DB")
    @Disabled("Remove @Disabled once finalizeGameData is implemented")
    void tc27_savesRecord() {
        // TODO: gdm.startTracking();
        // TODO: gdm.recordFoodEaten(); // simulate 5 food
        // TODO: gdm.recordFoodEaten();
        // TODO: gdm.recordFoodEaten();
        // TODO: gdm.recordFoodEaten();
        // TODO: gdm.recordFoodEaten();
        // TODO: gdm.recordMove(Direction.UP);
        // TODO: gdm.finalizeGameData(120, 7);
        // TODO: List<GameRecord> records = db.queryPlayerHistory(testUserID);
        // TODO: assertEquals(1, records.size());
        // TODO: assertEquals(120, records.get(0).getScore());
        // TODO: assertEquals(7, records.get(0).getSnakeLength());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-27 path: finalize without startTracking — no crash")
    @Disabled("Remove @Disabled once finalizeGameData is implemented")
    void tc27_finalizeWithoutStart() {
        // TODO: gdm.finalizeGameData(0, 1); // should not crash
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-27 boundary: zero score still persists")
    @Disabled("Remove @Disabled once finalizeGameData is implemented")
    void tc27_zeroScore() {
        // TODO: gdm.startTracking();
        // TODO: gdm.finalizeGameData(0, 1);
        // TODO: List<GameRecord> records = db.queryPlayerHistory(testUserID);
        // TODO: assertEquals(1, records.size());
        // TODO: assertEquals(0, records.get(0).getScore());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-27 error: DB failure — no crash")
    @Disabled("Remove @Disabled once finalizeGameData is implemented")
    void tc27_dbFailure() {
        // TODO: gdm.startTracking();
        // TODO: db.close(); // simulate failure
        // TODO: assertDoesNotThrow(() -> gdm.finalizeGameData(50, 5));
        fail("Not yet implemented");
    }
}
