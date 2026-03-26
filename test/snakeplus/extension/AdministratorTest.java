package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Unit tests for the Administrator class.
 * Covers: TC-07 (setRole), TC-08 (editGameConfig).
 * A3 Section 18, pages 93-94.
 *
 * Owner: Amin (Part 3 — Session + Users)
 *
 * Actual signatures:
 *   Administrator.setRole(int targetUserID, UserRole role, DatabaseManager db) → boolean
 *   Administrator.editGameConfig(String key, Object value) → boolean
 *   Administrator.viewGlobalHistory(DatabaseManager db) → List<GameRecord>
 */
@DisplayName("Administrator — Role Management, Config")
class AdministratorTest {

    private DatabaseManager db;
    private Administrator admin;

    @BeforeEach
    void setUp() {
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: seed admin user, get adminID
        // TODO: admin = new Administrator(adminID, "adminUser", "hashValue");
        // TODO: SessionManager.getInstance().login(adminID, "adminUser", UserRole.ADMIN);
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close(); SessionManager.getInstance().logout();
    }

    // =========================================================================
    //  TC-07 — Set user role
    //  A3 Section 18, page 93

    @Test
    @DisplayName("TC-07: Admin changes user role to ADMIN")
    @Disabled("Remove @Disabled once setRole is implemented")
    void tc07_setRoleToAdmin() {
        // TODO: seed a regular player, get targetUserID
        // TODO: boolean result = admin.setRole(targetUserID, UserRole.ADMIN, db);
        // TODO: assertTrue(result);
        // TODO: assertEquals(UserRole.ADMIN, db.verifyStatus("targetUser"));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-07 path: non-admin denied role change")
    @Disabled("Remove @Disabled once setRole is implemented")
    void tc07_nonAdminDenied() {
        // TODO: login as regular player in SessionManager
        // TODO: create Player instance, attempt setRole — should fail
        //       (Player doesn't have setRole method, but verify the
        //        SessionManager role check inside Administrator.setRole)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-07 boundary: admin demotes self")
    @Disabled("Remove @Disabled once setRole is implemented")
    void tc07_adminDemotesSelf() {
        // TODO: boolean result = admin.setRole(admin.getUserID(), UserRole.PLAYER, db);
        // TODO: verify behavior — should prompt/fail or succeed based on design
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-08 — Edit game configuration
    //  A3 Section 18, page 94
    // =========================================================================

    @Test
    @DisplayName("TC-08: Admin edits game config")
    @Disabled("Remove @Disabled once editGameConfig is implemented")
    void tc08_editGameConfig() {
        // TODO: boolean result = admin.editGameConfig("speedMultiplier", 1.5);
        // TODO: assertTrue(result);
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-08 path: invalid config key returns false")
    @Disabled("Remove @Disabled once editGameConfig is implemented")
    void tc08_invalidConfigKey() {
        // TODO: boolean result = admin.editGameConfig("nonExistentKey", 1.0);
        // TODO: assertFalse(result);
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-08 boundary: multiplier 0.0 rejected")
    @Disabled("Remove @Disabled once editGameConfig is implemented")
    void tc08_zeroMultiplierRejected() {
        // TODO: assertFalse(admin.editGameConfig("speedMultiplier", 0.0));
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-08 boundary: negative multiplier rejected")
    @Disabled("Remove @Disabled once editGameConfig is implemented")
    void tc08_negativeMultiplierRejected() {
        // TODO: assertFalse(admin.editGameConfig("speedMultiplier", -1.0));
        fail("Not yet implemented");
    }
}
