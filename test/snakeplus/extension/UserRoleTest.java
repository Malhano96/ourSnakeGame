package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for role verification and subclass instantiation.
 * Covers: TC-11 (createFromRole factory method).
 * A3 Section 18, page 96.
 * Owner: Amin (Part 3)
 *
 * Assertions based on A3 SPEC.
 * createFromRole is pure logic — no DB needed.
 */
@DisplayName("User — Role Verification and Object Instantiation")
class UserRoleTest {

    // =========================================================================
    // TC-11 — createFromRole returns correct subclass
    // A3 Section 18, page 96, Issue 7 resolution.
    // =========================================================================

    @Test
    @DisplayName("TC-11: PLAYER role returns Player instance")
    void tc11_playerRole() {
        User u = User.createFromRole(1, "testUser", "hash", UserRole.PLAYER);
        assertNotNull(u, "createFromRole must not return null for PLAYER");
        assertTrue(u instanceof Player,
                "PLAYER role must produce a Player instance");
        assertFalse(u instanceof Administrator,
                "PLAYER role must NOT produce an Administrator instance");
    }

    @Test
    @DisplayName("TC-11: ADMIN role returns Administrator instance")
    void tc11_adminRole() {
        User u = User.createFromRole(1, "adminUser", "hash", UserRole.ADMIN);
        assertNotNull(u, "createFromRole must not return null for ADMIN");
        assertTrue(u instanceof Administrator,
                "ADMIN role must produce an Administrator instance");
    }

    @Test
    @DisplayName("TC-11: Returned object preserves userID and userName")
    void tc11_fieldsPreserved() {
        User u = User.createFromRole(42, "someUser", "someHash", UserRole.PLAYER);
        assertEquals(42, u.getUserID(), "userID must be preserved");
        assertEquals("someUser", u.getUserName(), "userName must be preserved");
    }

    @Test
    @DisplayName("TC-11 boundary: null role handled safely")
    void tc11_nullRole() {
        try {
            User u = User.createFromRole(1, "user", "hash", null);
            assertNotNull(u, "Null role must not silently return null");
            assertTrue(u instanceof Player,
                    "Null role should default to Player if no exception");
        } catch (Exception e) {
            assertTrue(e instanceof NullPointerException
                    || e instanceof IllegalArgumentException,
                    "Exception for null role must be NullPointerException or IllegalArgumentException");
        }
    }

    @Test
    @DisplayName("TC-11: Full login flow sets SessionManager correctly")
    void tc11_loginFlowSetsSession() {
        DatabaseManager db = new DatabaseManager(":memory:");
        User.register("flowUser", "SecureP1", db);
        SessionManager.getInstance().logout();

        assertTrue(User.login("flowUser", "SecureP1", db),
                "Login must succeed for registered user");
        assertTrue(SessionManager.getInstance().isLoggedIn(),
                "Session must be authenticated");
        assertEquals(UserRole.PLAYER, SessionManager.getInstance().getCurrentRole(),
                "Registered user defaults to PLAYER role");
        assertEquals("flowUser", SessionManager.getInstance().getCurrentUserName(),
                "Session must store correct username");

        SessionManager.getInstance().logout();
        db.close();
    }

    // =========================================================================
    // SessionManager loginTimestamp — A3 Section 14.5
    // =========================================================================

    @Test
    @DisplayName("SessionManager: loginTimestamp set on login, null on logout")
    void sessionManager_loginTimestamp() {
        DatabaseManager db = new DatabaseManager(":memory:");
        User.register("tsUser", "SecureP1", db);
        SessionManager.getInstance().logout();

        assertNull(SessionManager.getInstance().getLoginTimestamp(),
                "Timestamp must be null before login");

        User.login("tsUser", "SecureP1", db);
        assertNotNull(SessionManager.getInstance().getLoginTimestamp(),
                "Timestamp must be set after login");

        SessionManager.getInstance().logout();
        assertNull(SessionManager.getInstance().getLoginTimestamp(),
                "Timestamp must be null after logout");

        db.close();
    }
}
