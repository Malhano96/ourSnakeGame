package snakeplus.integration;

import snakeplus.extension.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test: Valid User Login (ITC-02)
 * A3 reference: Section 19.3, page 116.
 *
 * Owner: Majed (Part 4 — Auth UI)
 *
 * Components: LoginPanel → User.login() → DatabaseManager.verifyUser()
 *             → User.createFromRole() → SessionManager.login() → SQLite DB
 */
@DisplayName("ITC-02: Valid User Login Flow")
class LoginFlowTest {

    @BeforeEach
    void setUp() {
        // TODO: In-memory DB, register "existinguser" with "Pass1234"
        // TODO: Reset SessionManager
    }

    @AfterEach
    void tearDown() {
        // TODO: Cleanup
    }

    @Test
    @DisplayName("ITC-02: Valid credentials → session set, redirect to menu")
    @Disabled("Remove @Disabled once login flow is implemented")
    void itc02_validLogin() {
        // Steps from A3:
        //   1. Enter "existinguser" / "Pass1234"
        //   2. User.login() calls verifyUser() → returns role
        //   3. createFromRole() instantiates Player or Administrator
        //   4. SessionManager.login() stores user
        //
        // TODO: User u = SnakePlus.User.login("existinguser", "Pass1234", app)
        // TODO: assertNotNull(u)
        // TODO: assertTrue(SessionManager.getInstance().isLoggedIn())
        // TODO: assertEquals("PLAYER", SessionManager.getInstance().getCurrentRole())
        // TODO: assertTrue(SessionManager.getInstance().getCurrentUserID() > 0)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-02 boundary: empty fields rejected")
    @Disabled("Remove @Disabled once login flow is implemented")
    void itc02_emptyFields() {
        // TODO: assertNull(SnakePlus.User.login("", "Pass1234", app))
        // TODO: assertNull(SnakePlus.User.login("existinguser", "", app))
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-02 boundary: non-existing username rejected")
    @Disabled("Remove @Disabled once login flow is implemented")
    void itc02_nonExistingUser() {
        // TODO: assertNull(SnakePlus.User.login("ghost", "Pass1234", app))
        // TODO: assertFalse(SessionManager.getInstance().isLoggedIn())
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-02 boundary: wrong password rejected")
    @Disabled("Remove @Disabled once login flow is implemented")
    void itc02_wrongPassword() {
        // TODO: assertNull(SnakePlus.User.login("existinguser", "Wrong1234", app))
        fail("Not yet implemented");
    }
}
