package snakeplus.integration;

import snakeplus.extension.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test: Invalid Login Error Handling (ITC-07)
 * A3 reference: Section 19.3, page 121.
 *
 * Owner: Majed (Part 4 — Auth UI)
 *
 * Components: LoginPanel → User.login() → DatabaseManager.verifyUser()
 *             → SessionManager (should NOT be called on failure)
 *
 * Key requirement: error propagates back to LoginPanel, session stays
 * unauthenticated, user is not redirected.
 */
@DisplayName("ITC-07: Invalid Login Error Handling")
class InvalidLoginFlowTest {

    @BeforeEach
    void setUp() {
        // TODO: In-memory DB, register "existinguser" with "Pass1234"
        // TODO: Reset SessionManager
    }

    @AfterEach
    void tearDown() {
        // TODO: Cleanup
    }

    @Test
    @DisplayName("ITC-07: Wrong password → null, session unauthenticated")
    @Disabled("Remove @Disabled once login error handling is implemented")
    void itc07_wrongPassword() {
        // Steps from A3:
        //   1. Enter "existinguser" / "WrongPassword"
        //   2. verifyUser() returns null (failure)
        //   3. Error propagates to LoginPanel
        //   4. SessionManager.login() is NEVER called
        //
        // TODO: User u = SnakePlus.User.login("existinguser", "WrongPassword1", app)
        // TODO: assertNull(u)
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn())
        // TODO: assertEquals(-1, SessionManager.getInstance().getCurrentUserID())
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-07 boundary: empty fields rejected")
    @Disabled("Remove @Disabled once login error handling is implemented")
    void itc07_emptyFields() {
        // TODO: assertNull(SnakePlus.User.login("", "", app))
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn())
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-07 boundary: non-existent username rejected")
    @Disabled("Remove @Disabled once login error handling is implemented")
    void itc07_nonExistentUser() {
        // TODO: assertNull(SnakePlus.User.login("ghost", "Pass1234", app))
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn())
        fail("Not yet implemented");
    }
}
