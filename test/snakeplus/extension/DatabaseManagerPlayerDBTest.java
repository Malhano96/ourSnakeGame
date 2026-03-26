package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DatabaseManager — PlayerDBLayer methods.
 * Covers: TC-09 (verify valid credentials), TC-10 (reject unknown username).
 * A3 reference: Section 18, pages 94-95.
 *
 * Owner: Yiorgio (Part 1 — DB Foundation), Steven (Part 2 — Auth Backend)
 *
 * These tests hit a real in-memory SQLite database. No mocking needed
 * since we are testing the DB layer itself.
 */
@DisplayName("DatabaseManager — PlayerDBLayer")
class DatabaseManagerPlayerDBTest {

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        // TODO: Initialize DatabaseManager with in-memory SQLite
        //       Option: create a test constructor or factory method that
        //       uses "jdbc:sqlite::memory:" instead of the file path.
        //       Then register a test user:
        //       db.registerUser("validUser", "SecureP1")
        db = DatabaseManager.getInstance();
    }

    @AfterEach
    void tearDown() {
        // TODO: Close DB connection or reset singleton
    }

    // =========================================================================
    //  TC-09 — Test valid credentials are verified successfully
    //  Component: PlayerDBLayer (DatabaseManager)
    //  A3 reference: Section 18, page 94
    // =========================================================================
    //
    //  Objective: Ensure DB layer returns success for matching user/password.
    //
    //  Steps:
    //    1. checkConnection() returns true
    //    2. Call verifyUser("validUser", "SecureP1")
    //    3. Verify return value
    //
    //  Expected: Returns non-null (String[] with role). No exceptions.
    //
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-09: Valid credentials return role array")
    @Disabled("Remove @Disabled once DB layer is testable")
    void tc09_validCredentials() {
        // TODO: Register user first if not done in setUp
        // TODO: String[] result = db.verifyUser("validUser", "SecureP1")
        // TODO: assertNotNull(result)
        // TODO: assertEquals("PLAYER", result[0])
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-09 path: valid user, wrong password returns null")
    @Disabled("Remove @Disabled once DB layer is testable")
    void tc09_wrongPassword() {
        // Independent path: query returns no match → null
        // TODO: String[] result = db.verifyUser("validUser", "wrongPass1")
        // TODO: assertNull(result)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-09 boundary: empty database returns null")
    @Disabled("Remove @Disabled once DB layer is testable")
    void tc09_emptyDatabase() {
        // Boundary: DB is empty → returns null
        // TODO: Use a fresh DB with no registered users (except admin seed)
        // TODO: String[] result = db.verifyUser("nobody", "Pass1234")
        // TODO: assertNull(result)
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-10 — Test verification fails for unknown username
    //  Component: PlayerDBLayer (DatabaseManager)
    //  A3 reference: Section 18, page 95
    // =========================================================================
    //
    //  Objective: Ensure the system rejects usernames not in the database.
    //
    //  Steps:
    //    1. checkConnection() returns true
    //    2. Call verifyUser("unknownUser", "anyPass")
    //    3. Verify return value is null
    //
    //  Expected: Returns null.
    //
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-10: Unknown username returns null")
    @Disabled("Remove @Disabled once DB layer is testable")
    void tc10_unknownUsername() {
        // TODO: String[] result = db.verifyUser("unknownUser", "anyPass1")
        // TODO: assertNull(result)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-10 boundary: empty username returns null")
    @Disabled("Remove @Disabled once DB layer is testable")
    void tc10_emptyUsername() {
        // Boundary: empty username → null
        // TODO: String[] result = db.verifyUser("", "anyPass1")
        // TODO: assertNull(result)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-10 boundary: empty password returns null")
    @Disabled("Remove @Disabled once DB layer is testable")
    void tc10_emptyPassword() {
        // Boundary: empty password → null
        // TODO: String[] result = db.verifyUser("validUser", "")
        // TODO: assertNull(result)
        fail("Not yet implemented");
    }

    // ── Additional: validation methods (used by register) ────────────────────

    @Test
    @DisplayName("validateUsername: null returns error")
    @Disabled("Remove @Disabled once validation is implemented")
    void validateUsername_null() {
        assertNotNull(DatabaseManager.validateUsername(null));
    }

    @Test
    @DisplayName("validateUsername: 3 chars valid")
    @Disabled("Remove @Disabled once validation is implemented")
    void validateUsername_minLength() {
        assertNull(DatabaseManager.validateUsername("abc"));
    }

    @Test
    @DisplayName("validateUsername: 2 chars invalid")
    @Disabled("Remove @Disabled once validation is implemented")
    void validateUsername_tooShort() {
        assertNotNull(DatabaseManager.validateUsername("ab"));
    }

    @Test
    @DisplayName("validatePassword: missing uppercase returns error")
    @Disabled("Remove @Disabled once validation is implemented")
    void validatePassword_missingUppercase() {
        assertNotNull(DatabaseManager.validatePassword("nouppercase1"));
    }

    @Test
    @DisplayName("validatePassword: valid password returns null")
    @Disabled("Remove @Disabled once validation is implemented")
    void validatePassword_valid() {
        assertNull(DatabaseManager.validatePassword("ValidP1x"));
    }

    @Test
    @DisplayName("hashPassword: same input produces same hash")
    @Disabled("Remove @Disabled once hashPassword is implemented")
    void hashPassword_deterministic() {
        String h1 = DatabaseManager.hashPassword("TestPassword1");
        String h2 = DatabaseManager.hashPassword("TestPassword1");
        assertEquals(h1, h2);
    }

    @Test
    @DisplayName("hashPassword: different input produces different hash")
    @Disabled("Remove @Disabled once hashPassword is implemented")
    void hashPassword_different() {
        String h1 = DatabaseManager.hashPassword("TestPassword1");
        String h2 = DatabaseManager.hashPassword("TestPassword2");
        assertNotEquals(h1, h2);
    }
}
