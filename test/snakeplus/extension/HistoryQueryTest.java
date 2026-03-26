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
 *   db.queryPlayerHistory(int userID) → List<GameRecord>
 *   db.queryGlobalHistory() → List<GameRecord>
 */
@DisplayName("History Queries — Player and Global")
class HistoryQueryTest {

    private DatabaseManager db;
    private int testUserID;
    private int otherUserID;

    @BeforeEach
    void setUp() {
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: create two users, store their IDs:
        //   testUserID = db.createUser("testUser", hash, salt, UserRole.PLAYER);
        //   otherUserID = db.createUser("otherUser", hash, salt, UserRole.PLAYER);
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close();
    }

    // =========================================================================
    //  TC-12 — Query player history with existing records
    //  A3 Section 18, page 97
    // =========================================================================

    @Test
    @DisplayName("TC-12: Player history returns matching records")
    @Disabled("Remove @Disabled once queryPlayerHistory is implemented")
    void tc12_playerHistoryWithRecords() {
        // TODO: insert 3 GameRecords for testUserID via db.saveGameRecord()
        // TODO: insert 2 GameRecords for otherUserID
        // TODO: List<GameRecord> records = db.queryPlayerHistory(testUserID);
        // TODO: assertEquals(3, records.size());
        // TODO: for each record: assertEquals(testUserID, record.getUserID());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-12 path: user with no history returns empty")
    @Disabled("Remove @Disabled once queryPlayerHistory is implemented")
    void tc12_noHistory() {
        // TODO: List<GameRecord> records = db.queryPlayerHistory(testUserID);
        // TODO: assertTrue(records.isEmpty());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-12 boundary: empty username ID (-1) returns empty")
    @Disabled("Remove @Disabled once queryPlayerHistory is implemented")
    void tc12_invalidUserID() {
        // TODO: List<GameRecord> records = db.queryPlayerHistory(-1);
        // TODO: assertTrue(records.isEmpty());
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-13 — Query player history with no existing records
    //  A3 Section 18, page 98
    // =========================================================================

    @Test
    @DisplayName("TC-13: No records returns empty list, no exceptions")
    @Disabled("Remove @Disabled once queryPlayerHistory is implemented")
    void tc13_noRecords() {
        // TODO: List<GameRecord> records = db.queryPlayerHistory(testUserID);
        // TODO: assertNotNull(records);
        // TODO: assertTrue(records.isEmpty());
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-14 — Query global history with existing records
    //  A3 Section 18, page 99
    // =========================================================================

    @Test
    @DisplayName("TC-14: Global history returns all users' records")
    @Disabled("Remove @Disabled once queryGlobalHistory is implemented")
    void tc14_globalHistoryWithRecords() {
        // TODO: insert records for testUserID and otherUserID
        // TODO: List<GameRecord> records = db.queryGlobalHistory();
        // TODO: assertFalse(records.isEmpty());
        // TODO: verify records from both users appear (check getUserID())
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-14 path: empty DB returns empty list")
    @Disabled("Remove @Disabled once queryGlobalHistory is implemented")
    void tc14_noRecords() {
        // TODO: List<GameRecord> records = db.queryGlobalHistory();
        // TODO: assertTrue(records.isEmpty());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-14 boundary: large history still returns")
    @Disabled("Remove @Disabled once queryGlobalHistory is implemented")
    void tc14_largeHistory() {
        // TODO: insert 100+ records
        // TODO: List<GameRecord> records = db.queryGlobalHistory();
        // TODO: assertFalse(records.isEmpty());
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-15 — queryGlobalHistory with empty result
    //  A3 Section 18, page 100
    // =========================================================================

    @Test
    @DisplayName("TC-15: Empty DB returns empty global history, no exceptions")
    @Disabled("Remove @Disabled once queryGlobalHistory is implemented")
    void tc15_emptyGlobalHistory() {
        // TODO: List<GameRecord> records = db.queryGlobalHistory();
        // TODO: assertNotNull(records);
        // TODO: assertTrue(records.isEmpty());
        fail("Not yet implemented");
    }
}
