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
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: SessionManager.getInstance().logout();
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close();
    }

    @Test
    @DisplayName("ITC-01: Valid sign-up creates user and allows login")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_validSignUp() {
        // TODO: assertTrue(User.register("newplayer", "SecurePass1", db));
        // TODO: assertTrue(db.checkUsernameExists("newplayer"));
        // TODO: assertTrue(User.login("newplayer", "SecurePass1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-01 boundary: empty username rejected")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_emptyUsername() {
        // TODO: assertFalse(User.register("", "SecurePass1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-01 boundary: duplicate username rejected")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_duplicate() {
        // TODO: User.register("newplayer", "SecurePass1", db);
        // TODO: assertFalse(User.register("newplayer", "OtherPass1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-01 boundary: username < 3 chars rejected")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_shortUsername() {
        // TODO: assertFalse(User.register("ab", "SecurePass1", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-01 boundary: weak password rejected")
    @Disabled("Remove @Disabled once sign-up flow is implemented")
    void itc01_weakPassword() {
        // TODO: assertFalse(User.register("newplayer", "nodigit", db));
        fail("Not yet implemented");
    }
}
