package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DatabaseManager (PlayerDBLayer) + InputValidator + PasswordUtil.
 * Covers: TC-09 (verify valid credentials), TC-10 (reject unknown username).
 * A3 Section 18, pages 94-95.
 *
 * Owner: Yiorgio (Part 1), Steven (Part 2)
 *
 * Actual signatures:
 *   db.verifyUser(String username, String passwordHash) → boolean
 *   db.verifyStatus(String username) → UserRole
 *   db.checkUsernameExists(String username) → boolean
 *   db.createUser(String username, String passwordHash, String salt, UserRole role) → int
 *   db.getUserID(String username) → int
 *   db.getSalt(String username) → String
 *   InputValidator.isValidUsername(String) → boolean
 *   InputValidator.isValidPassword(String) → boolean
 *   PasswordUtil.generateSalt() → String
 *   PasswordUtil.hash(String password, String salt) → String
 *   PasswordUtil.verify(String password, String salt, String storedHash) → boolean
 */
@DisplayName("DatabaseManager — PlayerDBLayer + Validation + Hashing")
class DatabaseManagerPlayerDBTest {

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: seed a test user:
        //   String salt = PasswordUtil.generateSalt();
        //   String hash = PasswordUtil.hash("SecureP1", salt);
        //   db.createUser("validUser", hash, salt, UserRole.PLAYER);
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close();
    }

    // =========================================================================
    //  TC-09 — Valid credentials verified successfully
    //  A3 Section 18, page 94
    // =========================================================================

    @Test
    @DisplayName("TC-09: Valid credentials return true")
    @Disabled("Remove @Disabled once verifyUser is implemented")
    void tc09_validCredentials() {
        // TODO: String salt = db.getSalt("validUser");
        // TODO: String hash = PasswordUtil.hash("SecureP1", salt);
        // TODO: assertTrue(db.verifyUser("validUser", hash));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-09 path: valid user, wrong password returns false")
    @Disabled("Remove @Disabled once verifyUser is implemented")
    void tc09_wrongPassword() {
        // TODO: String salt = db.getSalt("validUser");
        // TODO: String hash = PasswordUtil.hash("wrongPass1", salt);
        // TODO: assertFalse(db.verifyUser("validUser", hash));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-09 boundary: empty DB returns false")
    @Disabled("Remove @Disabled once verifyUser is implemented")
    void tc09_emptyDatabase() {
        // TODO: use a fresh DB with no users
        // TODO: assertFalse(db.verifyUser("nobody", "anyHash"));
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-10 — Verification fails for unknown username
    //  A3 Section 18, page 95
    // =========================================================================

    @Test
    @DisplayName("TC-10: Unknown username returns false")
    @Disabled("Remove @Disabled once verifyUser is implemented")
    void tc10_unknownUsername() {
        // TODO: assertFalse(db.verifyUser("unknownUser", "anyHash"));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-10 boundary: empty username returns false")
    @Disabled("Remove @Disabled once verifyUser is implemented")
    void tc10_emptyUsername() {
        // TODO: assertFalse(db.verifyUser("", "anyHash"));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-10 boundary: empty password hash returns false")
    @Disabled("Remove @Disabled once verifyUser is implemented")
    void tc10_emptyPasswordHash() {
        // TODO: assertFalse(db.verifyUser("validUser", ""));
        fail("Not yet implemented");
    }

    // ── InputValidator (used by TC-03 registration flow) ─────────────────────

    @Test
    @DisplayName("InputValidator: valid username accepted")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_validUsername() {
        assertTrue(InputValidator.isValidUsername("player1"));
    }

    @Test
    @DisplayName("InputValidator: 3 chars accepted (boundary)")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_min3() {
        assertTrue(InputValidator.isValidUsername("abc"));
    }

    @Test
    @DisplayName("InputValidator: 2 chars rejected (boundary)")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_tooShort() {
        assertFalse(InputValidator.isValidUsername("ab"));
    }

    @Test
    @DisplayName("InputValidator: 20 chars accepted (boundary)")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_max20() {
        assertTrue(InputValidator.isValidUsername("a".repeat(20)));
    }

    @Test
    @DisplayName("InputValidator: 21 chars rejected (boundary)")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_tooLong() {
        assertFalse(InputValidator.isValidUsername("a".repeat(21)));
    }

    @Test
    @DisplayName("InputValidator: special chars rejected")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_specialChars() {
        assertFalse(InputValidator.isValidUsername("user!name"));
    }

    @Test
    @DisplayName("InputValidator: null username rejected")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_nullUsername() {
        assertFalse(InputValidator.isValidUsername(null));
    }

    @Test
    @DisplayName("InputValidator: valid password accepted")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_validPassword() {
        assertTrue(InputValidator.isValidPassword("SecureP1"));
    }

    @Test
    @DisplayName("InputValidator: password missing uppercase rejected")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_noUppercase() {
        assertFalse(InputValidator.isValidPassword("nouppercase1"));
    }

    @Test
    @DisplayName("InputValidator: password missing digit rejected")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_noDigit() {
        assertFalse(InputValidator.isValidPassword("NoDigitHere"));
    }

    @Test
    @DisplayName("InputValidator: password too short rejected")
    @Disabled("Remove @Disabled once InputValidator is implemented")
    void inputValidator_tooShortPassword() {
        assertFalse(InputValidator.isValidPassword("Short1A"));
    }

    // ── PasswordUtil (used by TC-09 verification flow) ───────────────────────

    @Test
    @DisplayName("PasswordUtil: hash is not plaintext")
    @Disabled("Remove @Disabled once PasswordUtil is implemented")
    void passwordUtil_hashNotPlaintext() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("password", salt);
        assertNotEquals("password", hash);
    }

    @Test
    @DisplayName("PasswordUtil: same password, different salt → different hash")
    @Disabled("Remove @Disabled once PasswordUtil is implemented")
    void passwordUtil_differentSalts() {
        String salt1 = PasswordUtil.generateSalt();
        String salt2 = PasswordUtil.generateSalt();
        assertNotEquals(PasswordUtil.hash("password", salt1),
                        PasswordUtil.hash("password", salt2));
    }

    @Test
    @DisplayName("PasswordUtil: verify correct password returns true")
    @Disabled("Remove @Disabled once PasswordUtil is implemented")
    void passwordUtil_verifyCorrect() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("password", salt);
        assertTrue(PasswordUtil.verify("password", salt, hash));
    }

    @Test
    @DisplayName("PasswordUtil: verify wrong password returns false")
    @Disabled("Remove @Disabled once PasswordUtil is implemented")
    void passwordUtil_verifyWrong() {
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("password", salt);
        assertFalse(PasswordUtil.verify("wrongpass", salt, hash));
    }

    @Test
    @DisplayName("PasswordUtil: generateSalt returns non-null non-empty")
    @Disabled("Remove @Disabled once PasswordUtil is implemented")
    void passwordUtil_saltNotNull() {
        String salt = PasswordUtil.generateSalt();
        assertNotNull(salt);
        assertFalse(salt.isEmpty());
    }
}
