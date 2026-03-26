package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Administrator class.
 * Covers: TC-07 (set user role), TC-08 (edit game configuration).
 * A3 reference: Section 18, pages 93-94.
 *
 * Owner: Amin (Part 3 — Session + Users)
 */
@DisplayName("Administrator — Role Management, Config")
class AdministratorTest {

    @BeforeEach
    void setUp() {
        // TODO: Reset DB to in-memory, seed admin account
        // TODO: Login as admin so SessionManager.getCurrentRole() == "ADMIN"
    }

    @AfterEach
    void tearDown() {
        // TODO: Close DB, clear session
    }

    // =========================================================================
    //  TC-07 — Test set user role
    //  Component: Administrator
    //  A3 reference: Section 18, page 93
    // =========================================================================
    //
    //  Objective: Ensure admins can change user roles.
    //
    //  Steps:
    //    1. Call Administrator.setRole(targetID, "ADMIN")
    //    2. Verify caller is admin via SessionManager
    //    3. Verify database role is updated
    //
    //  Expected: Role is updated in DB. Method returns true.
    //
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-07: Admin changes user role to ADMIN")
    @Disabled("Remove @Disabled once setRole is implemented")
    void tc07_setRoleToAdmin() {
        // TODO: Register a regular player "targetUser"
        // TODO: Get targetUser's ID
        // TODO: Call administrator.setRole(targetUserID, "ADMIN")
        // TODO: Verify the user's role in DB is now "ADMIN"
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-07 path: non-admin denied role change")
    @Disabled("Remove @Disabled once setRole is implemented")
    void tc07_nonAdminDenied() {
        // Independent path: non-admin tries role change → access denied
        // TODO: Login as regular player
        // TODO: Attempt setRole() → should fail or throw
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-07 boundary: admin demotes self")
    @Disabled("Remove @Disabled once setRole is implemented")
    void tc07_adminDemotesSelf() {
        // Boundary: admin demotes themselves → should prompt or fail
        // TODO: Call setRole(ownID, "PLAYER")
        // TODO: Verify behavior (prompt, error, or successful demotion)
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-08 — Test edit game configuration
    //  Component: Administrator
    //  A3 reference: Section 18, page 94
    // =========================================================================
    //
    //  Objective: Ensure global game parameters can be modified by admins.
    //
    //  Steps:
    //    1. Identify key "speedMultiplier"
    //    2. Call Administrator.editGameConfig("speedMultiplier", 1.5)
    //    3. Inspect GameEngine configuration
    //
    //  Expected: Configuration is updated to 1.5.
    //
    // ─────────────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("TC-08: Admin edits game config")
    @Disabled("Remove @Disabled once editGameConfig is implemented")
    void tc08_editGameConfig() {
        // TODO: Call administrator.editGameConfig("speedMultiplier", 1.5)
        // TODO: Verify the config was applied
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-08 path: invalid config key returns false")
    @Disabled("Remove @Disabled once editGameConfig is implemented")
    void tc08_invalidConfigKey() {
        // Independent path: invalid key → error handling
        // TODO: Call editGameConfig("nonExistentKey", 1.0)
        // TODO: Verify it returns false or does not crash
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-08 boundary: multiplier 0.0 rejected")
    @Disabled("Remove @Disabled once editGameConfig is implemented")
    void tc08_zeroMultiplierRejected() {
        // Boundary: 0.0 or negative → system rejects or uses default
        // TODO: Call editGameConfig("speedMultiplier", 0.0)
        // TODO: Verify rejection or default fallback
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-08 boundary: negative multiplier rejected")
    @Disabled("Remove @Disabled once editGameConfig is implemented")
    void tc08_negativeMultiplierRejected() {
        // TODO: Call editGameConfig("speedMultiplier", -1.0)
        // TODO: Verify rejection
        fail("Not yet implemented");
    }
}
