package snakeplus.integration;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.DisplayName;
import snakeplus.extension.DatabaseManager;
import snakeplus.extension.SessionManager;
import snakeplus.extension.User;
import snakeplus.extension.UserRole;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ITC-02 — Valid User Login (Integration Test)
 *
 * Components under test:
 * LoginPanel → User.login() → DatabaseManager.verifyUser() →
 * DatabaseManager.verifyStatus() → User.createFromRole() →
 * SessionManager → SQLite DB (in-memory)
 *
 * Owner: Part 4 (Majed)
 *
 * A3 spec objective:
 * Ensure that a registered user with valid credentials can successfully
 * log into the system.
 *
 * Pre-conditions:
 * - A user with username "existinguser" and password "Pass123W" exists
 * (created via User.register() in @BeforeEach — mirrors ITC-01 result).
 * - DatabaseManager is connected (in-memory SQLite).
 *
 * Note on password: A3 spec says "Pass123" but that has no uppercase letter
 * (only 7 chars total if you count letters). We use "Pass123W" which meets
 * all InputValidator rules (≥8, upper, lower, digit). Tests document this.
 */
@DisplayName("ITC-02: Valid User Login Flow")
class LoginFlowTest {

    private static final String EXISTING_USER = "existinguser";
    private static final String VALID_PASS = "Pass123Word"; // meets all password rules

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        SessionManager.getInstance().logout();

        // Pre-condition: register the user that ITC-02 tests login for
        boolean registered = User.register(EXISTING_USER, VALID_PASS, db);
        assertTrue(registered,
                "Pre-condition failed: could not register '" + EXISTING_USER + "'");
    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
        db.close();
    }

    // =========================================================================
    // ITC-02 — Happy Path
    // =========================================================================

    /**
     * ITC-02 full happy path (Steps 1–9 from A3 spec).
     *
     * Steps replicated here:
     * 1. Call User.login("existinguser", VALID_PASS, db)
     * 2. DatabaseManager.verifyUser() checks hashed credentials → match
     * 3. DatabaseManager.verifyStatus() → UserRole.PLAYER
     * 4. User.createFromRole() instantiates a Player object
     * 5. SessionManager.login() stores userID, role, timestamp
     * 6. SessionManager.isLoggedIn() returns true
     *
     * Expected outcomes (from A3 ITC-02):
     * - login() returns true
     * - SessionManager.isLoggedIn() returns true
     * - SessionManager.getCurrentUserName() == "existinguser"
     * - SessionManager.getCurrentRole() == PLAYER
     * - SessionManager.getCurrentUserID() >= 0
     */
    @Test
    @DisplayName("ITC-02: Successful login sets session correctly for PLAYER")
    void testSuccessfulLoginSetsSession() {
        // Act
        boolean ok = User.login(EXISTING_USER, VALID_PASS, db);

        // Assert: login succeeds
        assertTrue(ok, "User.login() must return true for valid credentials");

        // Assert: session is authenticated (ITC-02 step 9)
        SessionManager session = SessionManager.getInstance();
        assertTrue(session.isLoggedIn(),
                "SessionManager.isLoggedIn() must return true after successful login");

        // Assert: correct username stored
        assertEquals(EXISTING_USER, session.getCurrentUserName(),
                "Session must store the correct username");

        // Assert: correct role (A3: "redirected to Main Menu Player view")
        assertEquals(UserRole.PLAYER, session.getCurrentRole(),
                "Session role must be PLAYER for a registered player account");

        // Assert: userID is valid (not -1)
        assertTrue(session.getCurrentUserID() >= 0,
                "SessionManager must store a valid userID (>= 0)");
    }

    /**
     * ITC-02: After successful login, a second login call (re-login) works
     * correctly — session is replaced, not stacked.
     */
    @Test
    @DisplayName("ITC-02: Re-login replaces existing session cleanly")
    void testReLoginReplacesSession() {
        // First login
        assertTrue(User.login(EXISTING_USER, VALID_PASS, db));

        // Logout
        User.logout();
        assertFalse(SessionManager.getInstance().isLoggedIn());

        // Second login
        assertTrue(User.login(EXISTING_USER, VALID_PASS, db),
                "Login must succeed after explicit logout");
        assertTrue(SessionManager.getInstance().isLoggedIn(),
                "Session must be active after second login");
    }

    // =========================================================================
    // ITC-02 — Boundary cases
    // =========================================================================

    /**
     * Boundary: empty username → login must fail.
     * A3: "Empty username or password → Should show error 'Invalid Credentials'"
     */
    @Test
    @DisplayName("ITC-02 Boundary: empty username returns false, session stays unauthenticated")
    void testEmptyUsernameFailsLogin() {
        boolean ok = User.login("", VALID_PASS, db);
        assertFalse(ok, "login() must return false when username is empty");
        assertFalse(SessionManager.getInstance().isLoggedIn(),
                "Session must remain unauthenticated after failed login");
    }

    /**
     * Boundary: empty password → login must fail.
     */
    @Test
    @DisplayName("ITC-02 Boundary: empty password returns false")
    void testEmptyPasswordFailsLogin() {
        boolean ok = User.login(EXISTING_USER, "", db);
        assertFalse(ok, "login() must return false when password is empty");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    /**
     * Boundary: non-existent username → login must fail.
     * A3: "Non-existing username → Should show error 'Invalid Credentials'"
     */
    @Test
    @DisplayName("ITC-02 Boundary: non-existent username returns false")
    void testNonExistentUsernameFailsLogin() {
        boolean ok = User.login("ghostuser", VALID_PASS, db);
        assertFalse(ok, "login() must return false for a username not in the database");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    /**
     * Boundary: incorrect password → login must fail.
     * A3: "Incorrect password → Should show error 'Invalid Credentials'"
     */
    @Test
    @DisplayName("ITC-02 Boundary: incorrect password returns false")
    void testIncorrectPasswordFailsLogin() {
        boolean ok = User.login(EXISTING_USER, "WrongPassword1", db);
        assertFalse(ok, "login() must return false for a wrong password");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    // =========================================================================
    // ITC-02 — Independent paths
    // =========================================================================

    /**
     * Verify that DatabaseManager.verifyUser() uses hashed comparison.
     * The stored hash must not equal the plaintext password.
     */
    @Test
    @DisplayName("ITC-02 IndPath: password is stored hashed, not plaintext")
    void testPasswordStoredHashed() {
        // The salt must exist for the user
        String salt = db.getSalt(EXISTING_USER);
        assertNotNull(salt, "Salt must be stored after registration");

        // verifyUser must succeed with the correct password
        assertTrue(db.verifyUser(EXISTING_USER,
                snakeplus.extension.PasswordUtil.hash(VALID_PASS, salt)),
                "verifyUser() must accept the correct hashed password");

        // verifyUser must fail with the plaintext password (not hashed)
        assertFalse(db.verifyUser(EXISTING_USER, VALID_PASS),
                "verifyUser() must NOT accept the plaintext password directly");
    }

    /**
     * Verify User.createFromRole() returns correct type.
     * A3 ITC-02 step 7: "User.createFromRole() instantiates Player or
     * Administrator"
     */
    @Test
    @DisplayName("ITC-02 IndPath: createFromRole returns Player for PLAYER role")
    void testCreateFromRoleReturnsPlayer() {
        int uid = db.getUserID(EXISTING_USER);
        String salt = db.getSalt(EXISTING_USER);
        String hash = snakeplus.extension.PasswordUtil.hash(VALID_PASS, salt);

        User u = User.createFromRole(uid, EXISTING_USER, hash, UserRole.PLAYER);
        assertNotNull(u, "createFromRole() must not return null");
        assertInstanceOf(snakeplus.extension.Player.class, u,
                "createFromRole(PLAYER) must return a Player instance");
    }

    /**
     * Verify User.createFromRole() returns Administrator for ADMIN role.
     */
    @Test
    @DisplayName("ITC-02 IndPath: createFromRole returns Administrator for ADMIN role")
    void testCreateFromRoleReturnsAdministrator() {
        User u = User.createFromRole(0, "adminuser", "hash", UserRole.ADMIN);
        assertNotNull(u, "createFromRole() must not return null");
        assertInstanceOf(snakeplus.extension.Administrator.class, u,
                "createFromRole(ADMIN) must return an Administrator instance");
    }

    /**
     * SessionManager state after logout is clean.
     */
    @Test
    @DisplayName("ITC-02 IndPath: logout clears session state")
    void testLogoutClearsSession() {
        User.login(EXISTING_USER, VALID_PASS, db);
        assertTrue(SessionManager.getInstance().isLoggedIn());

        User.logout();

        assertFalse(SessionManager.getInstance().isLoggedIn(),
                "isLoggedIn() must be false after logout");
        assertNull(SessionManager.getInstance().getCurrentUserName(),
                "getCurrentUserName() must be null after logout");
        assertNull(SessionManager.getInstance().getCurrentRole(),
                "getCurrentRole() must be null after logout");
    }
}
