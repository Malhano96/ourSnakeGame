package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;

/**
 * Integration test: Valid User Login (ITC-02)
 * A3 Section 19.3, page 116.
 * Owner: Majed (Part 4 — Auth UI)
 *
 * Flow: LoginPanel → User.login(username, password, db)
 *   → db.getSalt() → PasswordUtil.hash() → db.verifyUser()
 *   → db.verifyStatus() → User.createFromRole()
 *   → SessionManager.login()
 */
@DisplayName("ITC-02: Valid User Login Flow")
class LoginFlowTest {

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        User.register("existinguser", "Pass1234", db);
        SessionManager.getInstance().logout();
    }

    @AfterEach
    void tearDown() {
        db.close(); SessionManager.getInstance().logout();
    }

    @Test
    @DisplayName("ITC-02: Valid credentials → session active, role set")
    void itc02_validLogin() {
        assertTrue(User.login("existinguser", "Pass1234", db));
        assertTrue(SessionManager.getInstance().isLoggedIn());
        assertEquals(UserRole.PLAYER, SessionManager.getInstance().getCurrentRole());
        assertTrue(SessionManager.getInstance().getCurrentUserID() > 0);
    }

    @Test
    @DisplayName("ITC-02 boundary: wrong password rejected")
    void itc02_wrongPassword() {
        assertFalse(User.login("existinguser", "Wrong1234", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("ITC-02 boundary: non-existing username rejected")
    void itc02_nonExistent() {
        assertFalse(User.login("ghost", "Pass1234", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("ITC-02 boundary: empty fields rejected")
    void itc02_emptyFields() {
        assertFalse(User.login("", "Pass1234", db));
        assertFalse(User.login("existinguser", "", db));
    }
}
