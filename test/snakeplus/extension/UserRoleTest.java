package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for role verification and subclass instantiation.
 * Covers: TC-11 (createFromRole factory method).
 * A3 reference: Section 18, page 96.
 *
 * Owner: Amin (Part 3 — Session + Users)
 *
 * Tests the User.createFromRole() factory method which returns
 * Player or Administrator based on the role string from the DB.
 * In the actual code: SnakePlus.User.createFromRole(uid, name, hash, role, highScore)
 */
@DisplayName("User — Role Verification and Object Instantiation")
class UserRoleTest {

    @BeforeEach
    void setUp() {
        // TODO: Reset SessionManager singleton
        // TODO: Reset DatabaseManager to in-memory DB
    }

    @AfterEach
    void tearDown() {
        // TODO: Cleanup
    }

    // =========================================================================
    //  TC-11 — Test role verification and object instantiation
    //  Component: User / SessionManager
    //  A3 reference: Section 18, page 96
    // =========================================================================
    //
    //  Objective: Ensure login flow instantiates the correct subclass
    //             (Player vs Administrator) based on database role.
    //
    //  Steps:
    //    1. verifyStatus() returns a role string
    //    2. Call User.createFromRole(role)
    //    3. Check the type of the returned object
    //    4. Verify SessionManager.login() stores the role
    //
    //  Expected: Correct subclass instance created.
    //            SessionManager stores the user role.
    //
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-11 path: PLAYER role returns Player instance")
    @Disabled("Remove @Disabled once createFromRole is implemented")
    void tc11_playerRole() {
        // Actual signature: User.createFromRole(int userID, String userName,
        //                     String passwordHash, String role, int highScore)
        // TODO: User u = SnakePlus.User.createFromRole(1, "testUser", "hash", "PLAYER", 0)
        // TODO: assertTrue(u instanceof SnakePlus.Player)
        // TODO: assertFalse(u instanceof SnakePlus.Administrator)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-11 path: ADMIN role returns Administrator instance")
    @Disabled("Remove @Disabled once createFromRole is implemented")
    void tc11_adminRole() {
        // TODO: User u = SnakePlus.User.createFromRole(1, "admin", "hash", "ADMIN", 0)
        // TODO: assertTrue(u instanceof SnakePlus.Administrator)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-11 boundary: undefined role defaults to Player")
    @Disabled("Remove @Disabled once createFromRole is implemented")
    void tc11_undefinedRoleDefaultsToPlayer() {
        // Boundary: undefined role string → should default to Player
        //           or throw exception (depends on design decision)
        // TODO: User u = SnakePlus.User.createFromRole(1, "user", "hash", "UNKNOWN", 0)
        // TODO: assertTrue(u instanceof SnakePlus.Player)
        //       OR: assertThrows(IllegalArgumentException.class, ...)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-11: Full login flow sets SessionManager role")
    @Disabled("Remove @Disabled once login flow is implemented")
    void tc11_loginFlowSetsSessionRole() {
        // End-to-end: register user, login, check SessionManager
        // TODO: Register "testUser" with "SecureP1"
        // TODO: User.login("testUser", "SecureP1", appFrame)
        // TODO: assertEquals("PLAYER", SessionManager.getInstance().getCurrentRole())
        // TODO: assertTrue(SessionManager.getInstance().isLoggedIn())
        fail("Not yet implemented");
    }
}
