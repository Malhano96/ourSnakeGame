package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;
import java.util.List;

/**
 * Integration test: Admin Queries All History (ITC-06)
 * A3 Section 19.3, page 120.
 * Owner: Olivier (Part 7 — History/Admin)
 *
 * Flow: AdminPanel → SessionManager.getCurrentRole() == ADMIN
 *   → Administrator.viewGlobalHistory(db) → db.queryGlobalHistory()
 */
@DisplayName("ITC-06: Admin Queries All History")
class AdminHistoryFlowTest {

    private DatabaseManager db;
    private Administrator admin;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        String salt = PasswordUtil.generateSalt();
        int admin = db.createUser("admin", PasswordUtil.hash("AdminP1", salt), salt, UserRole.ADMIN);
        SessionManager.getInstance().login(admin, "admin", UserRole.ADMIN);
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String s2 = PasswordUtil.generateSalt();
        int p1 = db.createUser("p1", PasswordUtil.hash("Player1x", s2), s2, UserRole.PLAYER);
        String s3 = PasswordUtil.generateSalt();
        int p2 = db.createUser("p2", PasswordUtil.hash("Player2x", s3), s3, UserRole.PLAYER);
        db.saveGameRecord(new GameRecord("r1", p1, 100, 60, 5, 10, Difficulty.EASY, MazeType.EMPTY, now, now, ""));
        db.saveGameRecord(new GameRecord("r2", p2, 200, 90, 8, 20, Difficulty.HARD, MazeType.OBSTACLES, now, now, ""));
        db.saveGameRecord(new GameRecord("r3", admin, 150, 70, 6, 15, Difficulty.NORMAL, MazeType.EMPTY, now, now, ""));
    }

    @AfterEach
    void tearDown() { 
        SessionManager.getInstance().logout(); 
        db.close(); 

    }

    @Test
    @DisplayName("ITC-06: Admin sees all players' records")
    void itc06_adminSeesAll() {
        List<GameRecord> records = db.queryGlobalHistory();
        assertEquals(3, records.size());
    }

    @Test
    @DisplayName("ITC-06: Admin with role guard — non-admin denied")
    void itc06_nonAdminDenied() {
        SessionManager.getInstance().logout();
        SessionManager.getInstance().login(99, "fake", UserRole.PLAYER);
        Administrator fakeAdmin = new Administrator(99, "fake", "");
        assertFalse(fakeAdmin.setRole(1, UserRole.ADMIN, db));
    }

    @Test
    @DisplayName("ITC-06 boundary: 1000+ records under 3 seconds")
    @Disabled("Remove @Disabled once admin history flow is implemented")
    void itc06_performance() {
        // TODO: insert 1000+ records
        // TODO: long start = System.currentTimeMillis();
        // TODO: admin.viewGlobalHistory(db);
        // TODO: assertTrue(System.currentTimeMillis() - start < 3000);
        fail("Not yet implemented");
    }
}
