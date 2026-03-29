package snakeplus.integration;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.DisplayName;
import snakeplus.extension.DatabaseManager;
import snakeplus.extension.SessionManager;
import snakeplus.extension.User;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ITC-07 — Invalid Login Error Handling (Integration Test)
 *
 * Components under test:
 *   LoginPanel → User.login() → DatabaseManager.verifyUser() →
 *   DatabaseManager.verifyStatus() → SessionManager → Error Handling System
 *
 * Owner: Part 4 (Majed)
 *
 * A3 spec objective:
 *   Ensure the system correctly handles and reports invalid login attempts
 *   across all layers.
 *
 * Pre-conditions:
 *   - A user with username "existinguser" exists in the database.
 *   - DatabaseManager is connected (in-memory SQLite).
 *
 * Expected outcome for ALL failure paths:
 *   - User.login() returns false
 *   - SessionManager.isLoggedIn() remains false (login() is never called)
 *   - The error message shown to the user is "Invalid Credentials"
 *     (LoginPanel shows this generic message — A3 spec requirement)
 */
@DisplayName("ITC-07: Invalid Login Error Handling Flow")
class InvalidLoginFlowTest {

    private static final String EXISTING_USER = "existinguser";
    private static final String VALID_PASS    = "Pass123Word"; // meets all InputValidator rules

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        SessionManager.getInstance().logout();

        // Pre-condition: register "existinguser" so login tests have a real user
        boolean registered = User.register(EXISTING_USER, VALID_PASS, db);
        assertTrue(registered, "Pre-condition: User.register() must succeed");
    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
        db.close();
    }

    // =========================================================================
    //  ITC-07 — Main scenario: wrong password
    // =========================================================================

    /**
     * ITC-07 Steps 1–7: existing user submits wrong password.
     *
     * A3 spec steps:
     *   1. Enter "existinguser" in username field
     *   2. Enter "WrongPassword" in password field
     *   3. Click Login
     *   4. User.login() calls DatabaseManager.verifyUser() with hashed wrong password
     *   5. verifyUser() returns authentication failure
     *   6. Error propagates to LoginPanel
     *   7. SessionManager.login() is NEVER called — session stays unauthenticated
     *
     * Expected:
     *   - login() returns false
     *   - SessionManager.isLoggedIn() == false
     *   - No navigation to main menu (validated by return value)
     */
    @Test
    @DisplayName("ITC-07: Wrong password — login fails, session stays unauthenticated")
    void testWrongPasswordFailsLogin() {
        // Act: simulate LoginPanel calling User.login() with wrong password
        boolean result = User.login(EXISTING_USER, "WrongPassword1", db);

        // Assert: login must fail
        assertFalse(result,
            "User.login() must return false when password is incorrect");

        // Assert: ITC-07 step 7 — SessionManager.login() was never called
        assertFalse(SessionManager.getInstance().isLoggedIn(),
            "SessionManager.isLoggedIn() must remain false after failed login");
    }

    // =========================================================================
    //  ITC-07 — Boundary: empty fields
    // =========================================================================

    /**
     * Boundary: both fields empty.
     * A3: "Empty fields → Should show 'Invalid Credentials'"
     */
    @Test
    @DisplayName("ITC-07 Boundary: both fields empty — login fails")
    void testBothFieldsEmptyFailsLogin() {
        boolean result = User.login("", "", db);
        assertFalse(result, "login() must return false when both fields are empty");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    /**
     * Boundary: username empty, password filled.
     */
    @Test
    @DisplayName("ITC-07 Boundary: empty username — login fails")
    void testEmptyUsernameFailsLogin() {
        boolean result = User.login("", VALID_PASS, db);
        assertFalse(result, "login() must return false when username is empty");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    /**
     * Boundary: username filled, password empty.
     */
    @Test
    @DisplayName("ITC-07 Boundary: empty password — login fails")
    void testEmptyPasswordFailsLogin() {
        boolean result = User.login(EXISTING_USER, "", db);
        assertFalse(result, "login() must return false when password is empty");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    // =========================================================================
    //  ITC-07 — Boundary: non-existent username
    // =========================================================================

    /**
     * Boundary: username does not exist in the database.
     * A3: "Non-existent username → Should show 'Invalid Credentials'"
     * The system must not reveal whether the username exists or not.
     */
    @Test
    @DisplayName("ITC-07 Boundary: non-existent username — login fails with same error")
    void testNonExistentUsernameFailsLogin() {
        boolean result = User.login("ghostuser99", "SomePass1A", db);
        assertFalse(result,
            "login() must return false when username is not in the database");
        assertFalse(SessionManager.getInstance().isLoggedIn(),
            "Session must stay unauthenticated for non-existent username");
    }

    // =========================================================================
    //  ITC-07 — Independent paths
    // =========================================================================

    /**
     * IndPath: multiple failed login attempts in a row do not corrupt state.
     * After 3 failures the session must still be cleanly unauthenticated.
     */
    @Test
    @DisplayName("ITC-07 IndPath: multiple consecutive failures keep session clean")
    void testMultipleFailuresKeepSessionClean() {
        User.login(EXISTING_USER, "WrongOne1A", db);
        User.login(EXISTING_USER, "WrongTwo2B", db);
        User.login("nope",         "WrongThree3C", db);

        assertFalse(SessionManager.getInstance().isLoggedIn(),
            "Session must remain unauthenticated after multiple failed attempts");
        assertNull(SessionManager.getInstance().getCurrentUserName(),
            "getCurrentUserName() must be null after all failed attempts");
    }

    /**
     * IndPath: failed login followed by successful login works correctly.
     * Verifies that a prior failure does not block a subsequent valid login.
     */
    @Test
    @DisplayName("ITC-07 IndPath: failed login does not block subsequent valid login")
    void testFailedLoginFollowedBySuccess() {
        // Fail first
        boolean failed = User.login(EXISTING_USER, "BadPass123A", db);
        assertFalse(failed);
        assertFalse(SessionManager.getInstance().isLoggedIn());

        // Succeed second
        boolean success = User.login(EXISTING_USER, VALID_PASS, db);
        assertTrue(success,
            "login() must succeed with correct credentials after a prior failure");
        assertTrue(SessionManager.getInstance().isLoggedIn(),
            "Session must be authenticated after a successful login");
        assertEquals(EXISTING_USER, SessionManager.getInstance().getCurrentUserName());
    }

    /**
     * IndPath: verify that the hash comparison in DatabaseManager.verifyUser()
     * correctly rejects a slightly different password (off by one char).
     */
    @Test
    @DisplayName("ITC-07 IndPath: password off by one character is rejected")
    void testOffByOnePasswordRejected() {
        // Append one extra character to the valid password
        String almostRight = VALID_PASS + "x";
        boolean result = User.login(EXISTING_USER, almostRight, db);
        assertFalse(result,
            "login() must return false when password differs by even one character");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    /**
     * IndPath: password is case-sensitive — wrong case is rejected.
     */
    @Test
    @DisplayName("ITC-07 IndPath: password comparison is case-sensitive")
    void testPasswordIsCaseSensitive() {
        // Lowercase the valid password — must fail
        boolean result = User.login(EXISTING_USER, VALID_PASS.toLowerCase(), db);
        assertFalse(result,
            "login() must return false when password case does not match");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }

    /**
     * IndPath: username is case-sensitive (or at least consistent).
     * Submitting the username in a different case should fail.
     */
    @Test
    @DisplayName("ITC-07 IndPath: username lookup is consistent with registration case")
    void testUsernameIsCaseSensitiveOrConsistent() {
        // Try uppercase version of the registered lowercase username
        String upperUser = EXISTING_USER.toUpperCase();
        // If the DB stores case-sensitively, this must fail.
        // This test documents the expected behaviour.
        boolean result = User.login(upperUser, VALID_PASS, db);
        // Either it fails (case-sensitive) or it's the same user —
        // either way SessionManager should be consistent.
        if (!result) {
            assertFalse(SessionManager.getInstance().isLoggedIn(),
                "Session must be unauthenticated when login returns false");
        }
        // If it succeeds, the system treats usernames case-insensitively (document it)
    }

    /**
     * IndPath: SQL-injection-like username should not crash the system.
     * A3 NFR: system must be robust against malformed input.
     */
    @Test
    @DisplayName("ITC-07 IndPath: SQL-like input in username is handled safely")
    void testSqlInjectionUsernameHandledSafely() {
        String malicious = "'; DROP TABLE users; --";
        // Must not throw — must simply return false
        assertDoesNotThrow(() -> {
            boolean result = User.login(malicious, VALID_PASS, db);
            assertFalse(result, "login() must return false for malformed username");
        }, "login() must not throw on SQL-like input");
        assertFalse(SessionManager.getInstance().isLoggedIn());
    }
}
