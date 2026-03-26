package snakeplus.integration;

import snakeplus.extension.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Integration test: Player Queries Own History (ITC-05)
 * A3 reference: Section 19.3, page 119.
 *
 * Owner: Olivier (Part 7 — History/Admin)
 *
 * Components: HistoryPanel → SessionManager.getCurrentUser()
 *             → Player.viewPersonalHistory() → DatabaseManager.queryPlayerHistory()
 *             → SQLite DB
 *
 * Key requirement: player sees ONLY their own records, not other players'.
 */
@DisplayName("ITC-05: Player Queries Own History")
class PlayerHistoryFlowTest {

    @BeforeEach
    void setUp() {
        // TODO: In-memory DB
        // TODO: Register "existinguser" and "otheruser"
        // TODO: Insert game records for both users
        // TODO: Login as "existinguser"
    }

    @AfterEach
    void tearDown() {
        // TODO: Cleanup
    }

    @Test
    @DisplayName("ITC-05: Player sees only own records")
    @Disabled("Remove @Disabled once history flow is implemented")
    void itc05_playerSeesOwnRecords() {
        // Steps from A3:
        //   1. HistoryPanel gets userID from SessionManager
        //   2. Calls queryPlayerHistory("existinguser")
        //   3. Returns only this player's records
        //
        // TODO: Insert 2 records for "existinguser", 3 for "otheruser"
        // TODO: List<String[]> records = db.queryPlayerHistory("existinguser")
        // TODO: assertEquals(2, records.size())
        // TODO: Verify no records from "otheruser" are present
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-05 boundary: no history shows empty message")
    @Disabled("Remove @Disabled once history flow is implemented")
    void itc05_noHistory() {
        // TODO: Register "freshuser" with no games
        // TODO: records = db.queryPlayerHistory("freshuser")
        // TODO: assertTrue(records.isEmpty())
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-05 boundary: 100+ records loads within 3 seconds")
    @Disabled("Remove @Disabled once history flow is implemented")
    void itc05_performanceCheck() {
        // NFR-04: load time under 3 seconds for 100+ records
        // TODO: Insert 100+ records for "existinguser"
        // TODO: long start = System.currentTimeMillis()
        // TODO: db.queryPlayerHistory("existinguser")
        // TODO: long elapsed = System.currentTimeMillis() - start
        // TODO: assertTrue(elapsed < 3000)
        fail("Not yet implemented");
    }
}
