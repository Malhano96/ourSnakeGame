package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;

/**
 * Integration test: Invalid Login Error Handling (ITC-07)
 * A3 Section 19.3, page 121.
 * Owner: Majed (Part 4 — Auth UI)
 *
 * Key: SessionManager.login() is NEVER called on failure.
 */
@DisplayName("ITC-07: Invalid Login Error Handling")
class InvalidLoginFlowTest {

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: User.register("existinguser", "Pass1234", db);
        // TODO: SessionManager.getInstance().logout();
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close();
    }

    @Test
    @DisplayName("ITC-07: Wrong password → false, session unauthenticated")
    @Disabled("Remove @Disabled once login error handling is implemented")
    void itc07_wrongPassword() {
        // TODO: assertFalse(User.login("existinguser", "WrongPass1", db));
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn());
        // TODO: assertEquals(-1, SessionManager.getInstance().getCurrentUserID());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-07 boundary: empty fields rejected")
    @Disabled("Remove @Disabled once login error handling is implemented")
    void itc07_emptyFields() {
        // TODO: assertFalse(User.login("", "", db));
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-07 boundary: non-existent username rejected")
    @Disabled("Remove @Disabled once login error handling is implemented")
    void itc07_nonExistent() {
        // TODO: assertFalse(User.login("ghost", "Pass1234", db));
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn());
        fail("Not yet implemented");
    }
}
