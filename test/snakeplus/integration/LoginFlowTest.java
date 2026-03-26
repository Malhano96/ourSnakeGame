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
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: User.register("existinguser", "Pass1234", db);
        // TODO: SessionManager.getInstance().logout();
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close(); SessionManager.getInstance().logout();
    }

    @Test
    @DisplayName("ITC-02: Valid credentials → session active, role set")
    @Disabled("Remove @Disabled once login flow is implemented")
    void itc02_validLogin() {
        // TODO: assertTrue(User.login("existinguser", "Pass1234", db));
        // TODO: assertTrue(SessionManager.getInstance().isLoggedIn());
        // TODO: assertEquals(UserRole.PLAYER, SessionManager.getInstance().getCurrentRole());
        // TODO: assertTrue(SessionManager.getInstance().getCurrentUserID() > 0);
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-02 boundary: wrong password rejected")
    @Disabled("Remove @Disabled once login flow is implemented")
    void itc02_wrongPassword() {
        // TODO: assertFalse(User.login("existinguser", "Wrong1234", db));
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-02 boundary: non-existing username rejected")
    @Disabled("Remove @Disabled once login flow is implemented")
    void itc02_nonExisting() {
        // TODO: assertFalse(User.login("ghost", "Pass1234", db));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-02 boundary: empty fields rejected")
    @Disabled("Remove @Disabled once login flow is implemented")
    void itc02_emptyFields() {
        // TODO: assertFalse(User.login("", "Pass1234", db));
        // TODO: assertFalse(User.login("existinguser", "", db));
        fail("Not yet implemented");
    }
}
