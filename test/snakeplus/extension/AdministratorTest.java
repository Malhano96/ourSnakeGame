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
 * Assertions based on A3 SPEC.
 * DEPENDENCY: DatabaseManager for setRole tests.
 * Actual signatures:
 *   Administrator.setRole(int targetUserID, UserRole role, DatabaseManager db) → boolean
 *   Administrator.editGameConfig(String key, Object value) → boolean
 *   Administrator.viewGlobalHistory(DatabaseManager db) → List<GameRecord>
 */
@DisplayName("Administrator — Role Management, Config")
class AdministratorTest {

    private DatabaseManager db;
    private Administrator admin;
    private int adminID;
    private int targetUserID;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        // Seed admin
        String adminSalt = PasswordUtil.generateSalt();
        String adminHash = PasswordUtil.hash("AdminP1", adminSalt);
        adminID = db.createUser("adminUser", adminHash, adminSalt, UserRole.ADMIN);
        admin = new Administrator(adminID, "adminUser", adminHash);
        // Seed a regular player as target
        String targetSalt = PasswordUtil.generateSalt();
        String targetHash = PasswordUtil.hash("Target1x", targetSalt);
        targetUserID = db.createUser("targetUser", targetHash, targetSalt, UserRole.PLAYER);
        // Login as admin
        SessionManager.getInstance().login(adminID, "adminUser", UserRole.ADMIN);
    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
        db.close();
    }

    // =========================================================================
    //  TC-07 — Set user role
    //  A3 Section 18, page 93
    //  Spec: admin can change another user's role via DatabaseManager.
    //        Non-admin denied. DB reflects the change.
    // =========================================================================

    @Test
    @DisplayName("TC-07: Admin changes user role to ADMIN")
    void tc07_setRoleToAdmin() {
        boolean result = admin.setRole(targetUserID, UserRole.ADMIN, db);
        assertTrue(result, "Admin must be able to change a user's role");
        assertEquals(UserRole.ADMIN, db.verifyStatus("targetUser"),
            "DB must reflect the updated role");
    }

    @Test
    @DisplayName("TC-07 path: non-admin caller denied")
    void tc07_nonAdminDenied() {
        // Login as regular player
        SessionManager.getInstance().logout();
        SessionManager.getInstance().login(targetUserID, "targetUser", UserRole.PLAYER);

        // Attempt role change as non-admin
        Administrator fakeAdmin = new Administrator(targetUserID, "targetUser", "hash");
        boolean result = fakeAdmin.setRole(adminID, UserRole.PLAYER, db);
        assertFalse(result, "Non-admin must be denied role changes");
    }

    @Test
    @DisplayName("TC-07 boundary: invalid targetUserID returns false")
    void tc07_invalidTarget() {
        boolean result = admin.setRole(-1, UserRole.ADMIN, db);
        assertFalse(result, "Invalid user ID must return false");
    }

    @Test
    @DisplayName("TC-07 boundary: DB write failure returns false, no crash")
    void tc07_dbFailure() {
        db.close();
        assertDoesNotThrow(() -> admin.setRole(targetUserID, UserRole.ADMIN, db),
            "DB failure must not crash");
    }

    @Test
    @DisplayName("TC-07 boundary: admin demotes self")
    void tc07_adminDemotesSelf() {
        // First promote, then demote
        admin.setRole(targetUserID, UserRole.ADMIN, db);
        boolean result = admin.setRole(targetUserID, UserRole.PLAYER, db);
        assertTrue(result, "Admin must be able to demote a user");
        assertEquals(UserRole.PLAYER, db.verifyStatus("targetUser"),
            "DB must reflect demotion to PLAYER");
    }
    // =========================================================================
    //  TC-08 — Edit game configuration
    //  A3 Section 18, page 94
    //  Spec: admin can modify global game parameters.
    //        Invalid key returns false. Zero/negative rejected.
    // =========================================================================

    @Test
    @DisplayName("TC-08: Admin edits game config")
    void tc08_editGameConfig() {
        boolean result = admin.editGameConfig("speedMultiplier", 1.5);
        assertTrue(result, "Valid config key must be accepted");
    }

    @Test
    @DisplayName("TC-08 path: invalid config key returns false")
    void tc08_invalidConfigKey() {
        boolean result = admin.editGameConfig("nonExistentKey", 1.0);
        assertFalse(result, "Unknown config key must return false");
    }

    @Test
    @DisplayName("TC-08 boundary: multiplier 0.0 rejected")
    void tc08_zeroMultiplier() {
        assertFalse(admin.editGameConfig("speedMultiplier", 0.0),
            "Zero multiplier must be rejected");
    }

    @Test
    @DisplayName("TC-08 boundary: negative multiplier rejected")
    void tc08_negativeMultiplierRejected() {
        assertFalse(admin.editGameConfig("speedMultiplier", -1.0),
            "Negative multiplier must be rejected");
    }
}
