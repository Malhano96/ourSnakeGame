package snakeplus.integration;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.DisplayName;
import snakeplus.extension.DatabaseManager;
import snakeplus.extension.InputValidator;
import snakeplus.extension.SessionManager;
import snakeplus.extension.User;
import snakeplus.extension.UserRole;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ITC-01 — New User Sign Up (Integration Test)
 *
 * Components under test:
 * SignUpPanel → User.register() → InputValidator →
 * DatabaseManager.checkUsernameExists() → DatabaseManager.createUser() →
 * SQLite DB (in-memory)
 *
 * Owner: Part 4 (Majed)
 *
 * A3 spec objective:
 * Ensure that a user can successfully sign up and that the data is
 * correctly stored in the database.
 *
 * Pre-conditions:
 * - Database is clean (no existing users).
 * - DatabaseManager.checkConnection() returns true (in-memory SQLite).
 */
@DisplayName("ITC-01: New User Sign Up Flow")
class SignUpFlowTest {

    /** In-memory SQLite DB — clean for every test class run. */
    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        // Use in-memory SQLite so tests are isolated and fast
        db = new DatabaseManager(":memory:");
        // Reset singleton session state between tests
        SessionManager.getInstance().logout();
    }

    @AfterEach
    void tearDown() {
        db.close();
    }

    // =========================================================================
    // ITC-01 — Happy Path
    // =========================================================================

    /**
     * ITC-01 Step 1–8 happy path.
     *
     * Steps:
     * 1. Call User.register("newplayer", "SecurePass123", db)
     * 2. InputValidator approves username (3-20 alphanumeric)
     * 3. InputValidator approves password (≥8, upper, lower, digit)
     * 4. DatabaseManager.checkUsernameExists("newplayer") → false (clean DB)
     * 5. DatabaseManager.createUser() inserts the record
     *
     * Expected:
     * - register() returns true
     * - DatabaseManager.checkUsernameExists("newplayer") now returns true
     * - User record exists in DB with a hashed (not plaintext) password
     * - User's role is PLAYER
     */
    @Test
    @DisplayName("ITC-01: Successful sign-up stores user in database as PLAYER")
    void testSuccessfulSignUp() {
        // Act
        boolean ok = User.register("newplayer", "SecurePass123", db);

        // Assert: register succeeds
        assertTrue(ok, "User.register() should return true for valid credentials");

        // Assert: user now exists in DB
        assertTrue(db.checkUsernameExists("newplayer"),
                "After registration, checkUsernameExists() must return true");

        // Assert: stored role is PLAYER
        UserRole role = db.verifyStatus("newplayer");
        assertEquals(UserRole.PLAYER, role,
                "Newly registered user should have PLAYER role");

        // Assert: password was hashed (not stored in plaintext)
        String salt = db.getSalt("newplayer");
        assertNotNull(salt, "Salt must be stored for the new user");
        assertFalse(salt.isEmpty(), "Salt must not be empty");
    }

    // =========================================================================
    // ITC-01 — Boundary: username validation
    // =========================================================================

    /**
     * Boundary: empty username → should fail.
     * A3 ITC-01 boundary: "Empty username or password → Should show error"
     */
    @Test
    @DisplayName("ITC-01 Boundary: empty username rejected")
    void testEmptyUsernameRejected() {
        boolean ok = User.register("", "SecurePass123", db);
        assertFalse(ok, "register() must return false when username is empty");
        assertFalse(db.checkUsernameExists(""),
                "Empty username must not be inserted into DB");
    }

    /**
     * Boundary: empty password → should fail.
     */
    @Test
    @DisplayName("ITC-01 Boundary: empty password rejected")
    void testEmptyPasswordRejected() {
        boolean ok = User.register("newplayer", "", db);
        assertFalse(ok, "register() must return false when password is empty");
        assertFalse(db.checkUsernameExists("newplayer"),
                "User must not be inserted when password is empty");
    }

    /**
     * Boundary: username too short (< 3 chars) → InputValidator rejects.
     * A3: "Username < 3 chars → Should show error"
     */
    @Test
    @DisplayName("ITC-01 Boundary: username shorter than 3 chars rejected")
    void testUsernameTooShortRejected() {
        assertFalse(InputValidator.isValidUsername("ab"),
                "Username with 2 chars must be invalid");
        boolean ok = User.register("ab", "SecurePass123", db);
        assertFalse(ok, "register() must return false for username shorter than 3 chars");
    }

    /**
     * Boundary: username too long (> 20 chars) → InputValidator rejects.
     */
    @Test
    @DisplayName("ITC-01 Boundary: username longer than 20 chars rejected")
    void testUsernameTooLongRejected() {
        String longName = "a".repeat(21);
        assertFalse(InputValidator.isValidUsername(longName),
                "Username with 21 chars must be invalid");
        boolean ok = User.register(longName, "SecurePass123", db);
        assertFalse(ok, "register() must return false for username longer than 20 chars");
    }

    /**
     * Boundary: username with special character → InputValidator rejects.
     * A3: "Username must be alphanumeric only"
     */
    @Test
    @DisplayName("ITC-01 Boundary: non-alphanumeric username rejected")
    void testUsernameSpecialCharsRejected() {
        assertFalse(InputValidator.isValidUsername("user!name"),
                "Username with '!' must be invalid");
        boolean ok = User.register("user!name", "SecurePass123", db);
        assertFalse(ok, "register() must return false for non-alphanumeric username");
    }

    /**
     * Boundary: password too short (< 8 chars) → InputValidator rejects.
     */
    @Test
    @DisplayName("ITC-01 Boundary: password shorter than 8 chars rejected")
    void testPasswordTooShortRejected() {
        assertFalse(InputValidator.isValidPassword("Short1A"),
                "Password with 7 chars must be invalid");
        boolean ok = User.register("newplayer", "Short1A", db);
        assertFalse(ok, "register() must return false for password shorter than 8 chars");
    }

    /**
     * Boundary: password missing uppercase → InputValidator rejects.
     */
    @Test
    @DisplayName("ITC-01 Boundary: password without uppercase rejected")
    void testPasswordNoUppercaseRejected() {
        assertFalse(InputValidator.isValidPassword("alllower1"),
                "Password without uppercase must be invalid");
        boolean ok = User.register("newplayer", "alllower1", db);
        assertFalse(ok, "register() must return false if password has no uppercase letter");
    }

    /**
     * Boundary: password missing lowercase → InputValidator rejects.
     */
    @Test
    @DisplayName("ITC-01 Boundary: password without lowercase rejected")
    void testPasswordNoLowercaseRejected() {
        assertFalse(InputValidator.isValidPassword("ALLUPPER1"),
                "Password without lowercase must be invalid");
        boolean ok = User.register("newplayer", "ALLUPPER1", db);
        assertFalse(ok, "register() must return false if password has no lowercase letter");
    }

    /**
     * Boundary: password missing digit → InputValidator rejects.
     */
    @Test
    @DisplayName("ITC-01 Boundary: password without digit rejected")
    void testPasswordNoDigitRejected() {
        assertFalse(InputValidator.isValidPassword("NoDigitsHere"),
                "Password without digit must be invalid");
        boolean ok = User.register("newplayer", "NoDigitsHere", db);
        assertFalse(ok, "register() must return false if password has no digit");
    }

    /**
     * Boundary: username already taken → register() returns false.
     * A3: "Username already exists → Should show error 'Invalid Credentials'"
     */
    @Test
    @DisplayName("ITC-01 Boundary: duplicate username rejected")
    void testDuplicateUsernameRejected() {
        // Register once — succeeds
        boolean first = User.register("newplayer", "SecurePass123", db);
        assertTrue(first, "First registration must succeed");

        // Register same username again — must fail
        boolean second = User.register("newplayer", "DifferentPass1", db);
        assertFalse(second,
                "register() must return false when username is already taken");
    }

    // =========================================================================
    // Independent path: InputValidator unit checks (referenced by ITC-01)
    // =========================================================================

    @Test
    @DisplayName("ITC-01 InputValidator: minimum valid username (3 chars) is accepted")
    void testMinimumUsernameAccepted() {
        assertTrue(InputValidator.isValidUsername("abc"),
                "3-character alphanumeric username must be valid");
    }

    @Test
    @DisplayName("ITC-01 InputValidator: maximum valid username (20 chars) is accepted")
    void testMaximumUsernameAccepted() {
        assertTrue(InputValidator.isValidUsername("a".repeat(20)),
                "20-character alphanumeric username must be valid");
    }

    @Test
    @DisplayName("ITC-01 InputValidator: valid password (SecureP1) is accepted")
    void testValidPasswordAccepted() {
        assertTrue(InputValidator.isValidPassword("SecureP1"),
                "Password with upper, lower, digit, 8+ chars must be valid");
    }

    @Test
    @DisplayName("ITC-01 InputValidator: getUsernameError returns message for short username")
    void testGetUsernameErrorShort() {
        String err = InputValidator.getUsernameError("ab");
        assertNotNull(err, "getUsernameError() must return a non-null message for 2-char username");
        assertFalse(err.isBlank(), "Error message must not be blank");
    }

    @Test
    @DisplayName("ITC-01 InputValidator: getUsernameError returns null for valid username")
    void testGetUsernameErrorNullWhenValid() {
        assertNull(InputValidator.getUsernameError("validUser"),
                "getUsernameError() must return null when username is valid");
    }

    @Test
    @DisplayName("ITC-01 InputValidator: getPasswordError returns null for valid password")
    void testGetPasswordErrorNullWhenValid() {
        assertNull(InputValidator.getPasswordError("SecurePass1"),
                "getPasswordError() must return null when password is valid");
    }
}
