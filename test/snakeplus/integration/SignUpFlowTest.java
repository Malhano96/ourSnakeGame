package snakeplus.integration;

import snakeplus.extension.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test: New User Sign Up (ITC-01)
 * A3 reference: Section 19.3, page 115.
 *
 * Owner: Majed (Part 4 — Auth UI)
 *
 * Components under test:
 *   SignUpPanel → User.register() → DatabaseManager (validation + insert)
 *   → SessionManager → SQLite DB
 *
 * This is a top-down integration test. It verifies the full sign-up flow
 * from UI action through to database persistence.
 *
 * For headless testing, simulate the UI actions by calling the underlying
 * methods directly (User.register, DatabaseManager.registerUser) rather
 * than clicking Swing buttons.
 */
@DisplayName("ITC-01: New User Sign Up Flow")
class SignUpFlowTest {

    @BeforeEach
    void setUp() {
        // TODO: Initialize in-memory SQLite via DatabaseManager
        // TODO: Reset SessionManager
        // TODO: Create AppFrame (headless) if testing via UI layer
    }

    @AfterEach
    void tearDown() {
        // TODO: Close DB, dispose frame
    }

    // ── Main flow ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("ITC-01: Valid sign-up creates user in DB and redirects")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_validSignUp() {
        // Steps from A3:
        //   1. Enter "newplayer" as username, "SecurePass123" as password
        //   2. User.register() validates: username 3-20 alphanum, password 8+ with upper/lower/digit
        //   3. checkUsernameExists returns false
        //   4. Password is hashed, user inserted into DB
        //
        // TODO: String err = SnakePlus.User.register("newplayer", "SecurePass123", app)
        // TODO: assertNull(err) — success
        // TODO: Verify user exists in DB: db.checkUsernameExists("newplayer") == true
        // TODO: Verify user can now log in: db.verifyUser("newplayer", "SecurePass123") != null
        fail("Not yet implemented");
    }

    // ── Boundary cases ───────────────────────────────────────────────────────

    @Test
    @DisplayName("ITC-01 boundary: empty username shows error")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_emptyUsername() {
        // TODO: String err = SnakePlus.User.register("", "SecurePass123", app)
        //       OR: err = DatabaseManager.registerUser("", "SecurePass123")
        // TODO: assertNotNull(err)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-01 boundary: duplicate username shows error")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_duplicateUsername() {
        // TODO: Register "newplayer" first
        // TODO: String err = register again with "newplayer"
        // TODO: assertNotNull(err) — "Username already taken"
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-01 boundary: username < 3 chars shows error")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_usernameTooShort() {
        // TODO: assertNotNull(register("ab", "SecurePass123", app))
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-01 boundary: username with special chars shows error")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_usernameSpecialChars() {
        // TODO: assertNotNull(register("bad!user", "SecurePass123", app))
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-01 boundary: password missing complexity shows error")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_weakPassword() {
        // TODO: assertNotNull(register("newplayer", "nodigit", app))
        fail("Not yet implemented");
    }
}
