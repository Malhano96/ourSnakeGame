package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for role verification and subclass instantiation.
 * Covers: TC-11 (createFromRole factory method).
 * A3 Section 18, page 96.
 *
 * Owner: Amin (Part 3 — Session + Users)
 *
 * Actual signature:
 *   User.createFromRole(int userID, String userName, String passwordHash, UserRole role) → User
 */
@DisplayName("User — Role Verification and Object Instantiation")
class UserRoleTest {

    // =========================================================================
    //  TC-11 — Test role verification and object instantiation
    //  A3 Section 18, page 96
    // =========================================================================

    @Test
    @DisplayName("TC-11 path: PLAYER role returns Player instance")
    @Disabled("Remove @Disabled once createFromRole is implemented")
    void tc11_playerRole() {
        // TODO: User u = User.createFromRole(1, "testUser", "hash", UserRole.PLAYER);
        // TODO: assertNotNull(u);
        // TODO: assertTrue(u instanceof Player);
        // TODO: assertFalse(u instanceof Administrator);
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-11 path: ADMIN role returns Administrator instance")
    @Disabled("Remove @Disabled once createFromRole is implemented")
    void tc11_adminRole() {
        // TODO: User u = User.createFromRole(1, "admin", "hash", UserRole.ADMIN);
        // TODO: assertNotNull(u);
        // TODO: assertTrue(u instanceof Administrator);
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-11 boundary: null role handled safely")
    @Disabled("Remove @Disabled once createFromRole is implemented")
    void tc11_nullRole() {
        // TODO: Either defaults to Player or throws — verify your design choice
        // TODO: User u = User.createFromRole(1, "user", "hash", null);
        // TODO: assertTrue(u instanceof Player);
        //       OR: assertThrows(NullPointerException.class, () -> ...)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-11: Full login flow sets SessionManager role correctly")
    @Disabled("Remove @Disabled once login flow is implemented")
    void tc11_loginFlowSetsRole() {
        // TODO: DatabaseManager db = new DatabaseManager(":memory:");
        // TODO: register a user, then login
        // TODO: assertTrue(User.login("testUser", "SecureP1", db));
        // TODO: assertEquals(UserRole.PLAYER, SessionManager.getInstance().getCurrentRole());
        // TODO: db.close();
        fail("Not yet implemented");
    }
}
