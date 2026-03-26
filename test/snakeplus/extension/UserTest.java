package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the User class (login, logout, register).
 * Covers: TC-01, TC-02, TC-03 from A3 Section 18.
 *
 * Owner: Amin (Part 3 — Session + Users)
 *
 * Actual signatures under test:
 *   User.login(String username, String password, DatabaseManager db) → boolean
 *   User.logout() → void (static, clears SessionManager)
 *   User.register(String username, String password, DatabaseManager db) → boolean
 *   User.createFromRole(int, String, String, UserRole) → User
 *
 * Setup: each test creates a fresh in-memory SQLite DB via
 *   new DatabaseManager(":memory:") or a temp file path.
 */
@DisplayName("User — Login, Logout, Register")
class UserTest {

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        // TODO: create fresh DB for each test
        //   db = new DatabaseManager(":memory:");
        //   or db = new DatabaseManager("test_" + System.nanoTime() + ".db");
        // TODO: reset SessionManager — may need a reset() helper or recreate singleton
        // TODO: seed a test user for login/logout tests:
        //   String salt = PasswordUtil.generateSalt();
        //   String hash = PasswordUtil.hash("Pass1234", salt);
        //   db.createUser("testUser", hash, salt, UserRole.PLAYER);
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close();
        // TODO: SessionManager.getInstance().logout();
    }

    // =========================================================================
    //  TC-01 — Test valid user login
    //  A3 Section 18, page 90
    // =========================================================================
    //
    //  User.login() calls db.verifyUser(), db.verifyStatus(), then
    //  User.createFromRole() and SessionManager.login().
    //
    //  Expected: returns true, SessionManager.isLoggedIn() == true
    // =========================================================================

    @Test
    @DisplayName("TC-01: Valid login returns true and sets session")
    @Disabled("Remove @Disabled once User.login() is implemented")
    void tc01_validLogin() {
        // TODO: boolean result = User.login("testUser", "Pass1234", db);
        // TODO: assertTrue(result);
        // TODO: assertTrue(SessionManager.getInstance().isLoggedIn());
        // TODO: assertEquals(UserRole.PLAYER, SessionManager.getInstance().getCurrentRole());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-01 path: invalid credentials return false")
    @Disabled("Remove @Disabled once User.login() is implemented")
    void tc01_invalidCredentials() {
        // TODO: boolean result = User.login("testUser", "wrongPass1", db);
        // TODO: assertFalse(result);
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-01 path: admin role creates Administrator instance")
    @Disabled("Remove @Disabled once User.login() is implemented")
    void tc01_adminRoleCreatesAdministrator() {
        // TODO: seed an admin user in DB with UserRole.ADMIN
        // TODO: User.login("adminUser", "AdminP1", db);
        // TODO: assertEquals(UserRole.ADMIN, SessionManager.getInstance().getCurrentRole());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-01 boundary: empty username returns false")
    @Disabled("Remove @Disabled once User.login() is implemented")
    void tc01_emptyUsername() {
        // TODO: assertFalse(User.login("", "Pass1234", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-01 boundary: empty password returns false")
    @Disabled("Remove @Disabled once User.login() is implemented")
    void tc01_emptyPassword() {
        // TODO: assertFalse(User.login("testUser", "", db));
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-02 — Test user logout
    //  A3 Section 18, page 91
    // =========================================================================
    //
    //  User.logout() is static, calls SessionManager.getInstance().logout()
    //
    //  Expected: SessionManager.isLoggedIn() == false after call
    // =========================================================================

    @Test
    @DisplayName("TC-02: Logout clears session state")
    @Disabled("Remove @Disabled once User.logout() is implemented")
    void tc02_logoutClearsSession() {
        // TODO: User.login("testUser", "Pass1234", db);
        // TODO: assertTrue(SessionManager.getInstance().isLoggedIn());
        // TODO: User.logout();
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn());
        // TODO: assertEquals(-1, SessionManager.getInstance().getCurrentUserID());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-02 path: logout when no session exists — no crash")
    @Disabled("Remove @Disabled once User.logout() is implemented")
    void tc02_logoutNoSession() {
        // TODO: User.logout();  // should not throw
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn());
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-03 — Test new user registration
    //  A3 Section 18, page 91
    // =========================================================================
    //
    //  User.register() calls InputValidator, PasswordUtil, then db.createUser()
    //
    //  Expected: returns true on success. User can then log in.
    // =========================================================================

    @Test
    @DisplayName("TC-03: Valid registration succeeds")
    @Disabled("Remove @Disabled once User.register() is implemented")
    void tc03_validRegistration() {
        // TODO: boolean result = User.register("newplayer", "SecureP1", db);
        // TODO: assertTrue(result);
        // TODO: assertTrue(User.login("newplayer", "SecureP1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-03 path: duplicate username fails")
    @Disabled("Remove @Disabled once User.register() is implemented")
    void tc03_duplicateUsername() {
        // TODO: User.register("testUser", "AnotherP1", db);  // already exists from setUp
        // TODO: assertFalse — should fail because username taken
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-03 path: password missing digit fails")
    @Disabled("Remove @Disabled once User.register() is implemented")
    void tc03_passwordMissingDigit() {
        // TODO: assertFalse(User.register("newuser", "NoDigitHere", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-03 path: password missing uppercase fails")
    @Disabled("Remove @Disabled once User.register() is implemented")
    void tc03_passwordMissingUppercase() {
        // TODO: assertFalse(User.register("newuser", "nouppercase1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-03 boundary: username exactly 3 chars succeeds")
    @Disabled("Remove @Disabled once User.register() is implemented")
    void tc03_usernameMin3Chars() {
        // TODO: assertTrue(User.register("abc", "SecureP1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-03 boundary: username exactly 20 chars succeeds")
    @Disabled("Remove @Disabled once User.register() is implemented")
    void tc03_usernameMax20Chars() {
        // TODO: assertTrue(User.register("abcdefghij1234567890", "SecureP1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-03 boundary: username with special chars fails")
    @Disabled("Remove @Disabled once User.register() is implemented")
    void tc03_usernameSpecialChars() {
        // TODO: assertFalse(User.register("bad!user", "SecureP1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-03 boundary: username 2 chars fails")
    @Disabled("Remove @Disabled once User.register() is implemented")
    void tc03_usernameTooShort() {
        // TODO: assertFalse(User.register("ab", "SecureP1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-03 boundary: username 21 chars fails")
    @Disabled("Remove @Disabled once User.register() is implemented")
    void tc03_usernameTooLong() {
        // TODO: assertFalse(User.register("abcdefghij12345678901", "SecureP1", db));
        fail("Not yet implemented");
    }
}
