package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the User class (login, logout, register).
 * Covers: TC-01, TC-02, TC-03 from A3 Section 18.
 * Owner: Amin (Part 3)
 *
 * Assertions based on A3 SPEC, not implementation.
 * If a test fails, the implementation does not match the design.
 *
 * DEPENDENCY: DatabaseManager (Part 1/2) must be functional for
 * login/register tests. createFromRole and logout are pure logic.
 */
@DisplayName("User — Login, Logout, Register")
class UserTest {

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        // Seed a player
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("Pass1234", salt);
        db.createUser("testUser", hash, salt, UserRole.PLAYER);
        // Seed an admin
        String adminSalt = PasswordUtil.generateSalt();
        String adminHash = PasswordUtil.hash("AdminP1", adminSalt);
        db.createUser("adminUser", adminHash, adminSalt, UserRole.ADMIN);
        // Clean session
        SessionManager.getInstance().logout();
    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
        db.close();
    }

    // =========================================================================
    // TC-01 — Valid user login
    // A3 Section 18, page 90
    // Spec: returns true, SessionManager updated, correct subclass.
    // =========================================================================

    @Test
    @DisplayName("TC-01 error: DB closed during login — no crash, returns false")
    void tc01_dbFailure() {
        db.close();
        assertDoesNotThrow(() -> {
            boolean result = User.login("testUser", "Pass1234", db);
            assertFalse(result, "Login must return false when DB is closed");
        });
        assertFalse(SessionManager.getInstance().isLoggedIn(),
                "Session must stay unauthenticated on DB failure");
    }

    @Test
    @DisplayName("TC-01: Valid login returns true and sets session")
    void tc01_validLogin() {
        boolean result = User.login("testUser", "Pass1234", db);
        assertTrue(result, "Login with valid credentials must return true");
        assertTrue(SessionManager.getInstance().isLoggedIn(),
                "Session must be authenticated after login");
        assertEquals(UserRole.PLAYER, SessionManager.getInstance().getCurrentRole(),
                "Role must be PLAYER");
        assertTrue(SessionManager.getInstance().getCurrentUserID() > 0,
                "UserID must be positive after login");
        assertEquals("testUser", SessionManager.getInstance().getCurrentUserName(),
                "Session must store correct username");
    }

    @Test
    @DisplayName("TC-01 path: wrong password returns false")
    void tc01_wrongPassword() {
        assertFalse(User.login("testUser", "wrongPass1", db),
                "Wrong password must return false");
        assertFalse(SessionManager.getInstance().isLoggedIn(),
                "Session must stay unauthenticated");
    }

    @Test
    @DisplayName("TC-01 path: admin login sets role ADMIN")
    void tc01_adminLogin() {
        assertTrue(User.login("adminUser", "AdminP1", db),
                "Admin login must succeed");
        assertEquals(UserRole.ADMIN, SessionManager.getInstance().getCurrentRole(),
                "Role must be ADMIN");
    }

    @Test
    @DisplayName("TC-01 boundary: empty username returns false")
    void tc01_emptyUsername() {
        assertFalse(User.login("", "Pass1234", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("TC-01 boundary: empty password returns false")
    void tc01_emptyPassword() {
        assertFalse(User.login("testUser", "", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("TC-01 boundary: null username — no crash, returns false")
    void tc01_nullUsername() {
        assertDoesNotThrow(() -> User.login(null, "Pass1234", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("TC-01 boundary: null password — no crash, returns false")
    void tc01_nullPassword() {
        assertDoesNotThrow(() -> User.login("testUser", null, db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    @Test
    @DisplayName("TC-01 boundary: nonexistent username returns false")
    void tc01_nonexistentUser() {
        assertFalse(User.login("ghost", "Pass1234", db));
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    // =========================================================================
    // TC-02 — User logout
    // A3 Section 18, page 91
    // Spec: terminates session, isLoggedIn() becomes false.
    // =========================================================================

    @Test
    @DisplayName("TC-02: Logout clears all session state")
    void tc02_logoutClears() {
        User.login("testUser", "Pass1234", db);
        assertTrue(SessionManager.getInstance().isLoggedIn(), "Precondition: logged in");

        User.logout();
        assertFalse(SessionManager.getInstance().isLoggedIn(),
                "isLoggedIn must be false after logout");
        assertEquals(-1, SessionManager.getInstance().getCurrentUserID(),
                "UserID must reset to -1");
        assertNull(SessionManager.getInstance().getCurrentRole(),
                "Role must be null after logout");
        assertNull(SessionManager.getInstance().getCurrentUserName(),
                "Username must be null after logout");
    }

    @Test
    @DisplayName("TC-02 path: logout with no active session — no crash")
    void tc02_logoutNoSession() {
        assertDoesNotThrow(() -> User.logout(),
                "Logout without session must not throw");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    // =========================================================================
    // TC-03 — New user registration
    // A3 Section 18, page 91
    // Spec: 3-20 alphanumeric username, 8+ password with upper/lower/digit.
    // Returns true. User can then log in.
    // =========================================================================

    @Test
    @DisplayName("TC-03: Valid registration succeeds and user can log in")
    void tc03_validRegistration() {
        assertTrue(User.register("newplayer", "SecureP1", db),
                "Valid registration must return true");
        SessionManager.getInstance().logout();
        assertTrue(User.login("newplayer", "SecureP1", db),
                "Newly registered user must be able to log in");
    }

    @Test
    @DisplayName("TC-03 path: duplicate username fails")
    void tc03_duplicate() {
        assertFalse(User.register("testUser", "AnotherP1", db),
                "Duplicate username must be rejected");
    }

    @Test
    @DisplayName("TC-03 path: password missing digit fails")
    void tc03_noDigit() {
        assertFalse(User.register("newuser1", "NoDigitHere", db));
    }

    @Test
    @DisplayName("TC-03 path: password missing uppercase fails")
    void tc03_noUppercase() {
        assertFalse(User.register("newuser2", "nouppercase1", db));
    }

    @Test
    @DisplayName("TC-03 path: password missing lowercase fails")
    void tc03_noLowercase() {
        assertFalse(User.register("newuser3", "NOLOWERCASE1", db));
    }

    @Test
    @DisplayName("TC-03 boundary: username 3 chars — minimum valid")
    void tc03_usernameMin3() {
        assertTrue(User.register("abc", "SecureP1", db));
    }

    @Test
    @DisplayName("TC-03 boundary: username 20 chars — maximum valid")
    void tc03_usernameMax20() {
        assertTrue(User.register("abcdefghij1234567890", "SecureP1", db));
    }

    @Test
    @DisplayName("TC-03 boundary: username 2 chars — rejected")
    void tc03_usernameTooShort() {
        assertFalse(User.register("ab", "SecureP1", db));
    }

    @Test
    @DisplayName("TC-03 boundary: username 21 chars — rejected")
    void tc03_usernameTooLong() {
        assertFalse(User.register("abcdefghij12345678901", "SecureP1", db));
    }

    @Test
    @DisplayName("TC-03 boundary: username with special chars — rejected")
    void tc03_specialChars() {
        assertFalse(User.register("bad!user", "SecureP1", db));
    }

    @Test
    @DisplayName("TC-03 boundary: password 7 chars — rejected")
    void tc03_passwordTooShort() {
        assertFalse(User.register("newuser4", "Short1A", db));
    }

    @Test
    @DisplayName("TC-03 boundary: password 8 chars — minimum valid")
    void tc03_passwordMin8() {
        assertTrue(User.register("newuser5", "Secure1x", db));
    }
}
