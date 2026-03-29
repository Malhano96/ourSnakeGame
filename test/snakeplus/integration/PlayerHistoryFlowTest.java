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
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: register "existinguser" and "otheruser", store IDs
        // TODO: login as "existinguser"
        // TODO: player = new Player(playerID, "existinguser", "hash");
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close(); SessionManager.getInstance().logout();
    }

    @Test
    @DisplayName("ITC-05: Player sees only own records")
    @Disabled("Remove @Disabled once history flow is implemented")
    void itc05_ownRecordsOnly() {
        // TODO: insert 2 records for playerID, 3 for otherID
        // TODO: List<GameRecord> records = player.viewPersonalHistory(db);
        // TODO: assertEquals(2, records.size());
        // TODO: for each: assertEquals(playerID, record.getUserID());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-05 boundary: no history → empty list")
    @Disabled("Remove @Disabled once history flow is implemented")
    void itc05_noHistory() {
        // TODO: List<GameRecord> records = player.viewPersonalHistory(db);
        // TODO: assertTrue(records.isEmpty());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-05 boundary: 100+ records loads under 3 seconds")
    @Disabled("Remove @Disabled once history flow is implemented")
    void itc05_performance() {
        // TODO: insert 100+ records for playerID
        // TODO: long start = System.currentTimeMillis();
        // TODO: player.viewPersonalHistory(db);
        // TODO: assertTrue(System.currentTimeMillis() - start < 3000);
        fail("Not yet implemented");
    }
}
