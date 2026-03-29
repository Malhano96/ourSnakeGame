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
        db = new DatabaseManager(":memory:");
        User.register("existinguser", "Pass1234", db);
        SessionManager.getInstance().logout();
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    @Test
    @DisplayName("ITC-07: Wrong password → false, session unauthenticated")
    void itc07_wrongPassword() {
        assertFalse(User.login("existinguser", "WrongPass1", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
        assertEquals(-1, SessionManager.getInstance().getCurrentUserID());
    }

    @Test
    @DisplayName("ITC-07 boundary: empty fields rejected")
    void itc07_emptyFields() {
        assertFalse(User.login("", "", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("ITC-07 boundary: non-existent username rejected")
    void itc07_nonExistent() {
        assertFalse(User.login("ghost", "Pass1234", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }
}
