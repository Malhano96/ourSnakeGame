package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;

/**
 * Integration test: New User Sign Up (ITC-01)
 * A3 Section 19.3, page 115.
 * Owner: Majed (Part 4 — Auth UI)
 *
 * Flow: SignUpPanel → User.register(username, password, db)
 *   → InputValidator → PasswordUtil → db.createUser() → SQLite
 */
@DisplayName("ITC-01: New User Sign Up Flow")
class SignUpFlowTest {

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        SessionManager.getInstance().logout();
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    @Test
    @DisplayName("ITC-01: Valid sign-up creates user and allows login")
    void itc01_validSignUp() {
        assertTrue(User.register("newplayer", "SecurePass1", db));
        assertTrue(db.checkUsernameExists("newplayer"));
        assertTrue(User.login("newplayer", "SecurePass1", db));
    }

    @Test
    @DisplayName("ITC-01 boundary: empty username rejected")
    void itc01_emptyUsername() {
        assertFalse(User.login("", "SecurePass3", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("ITC-01 boundary: duplicate username rejected")
    void itc01_duplicate() {
        User.register("newplayer", "SecurePass1", db);
        assertFalse(User.register("newplayer", "OtherPass1", db));
    }

    @Test
    @DisplayName("ITC-01 boundary: username < 3 chars rejected")
    void itc01_shortUsername() {
        assertFalse(User.register("ab", "SecurePass1", db));
    }

    @Test
    @DisplayName("ITC-01 boundary: weak password rejected")
    void itc01_weakPassword() {
        assertFalse(User.register("weakpassword", "nodigit", db));
    }
}
