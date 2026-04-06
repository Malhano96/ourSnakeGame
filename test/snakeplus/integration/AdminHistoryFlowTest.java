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
 * → Administrator.viewGlobalHistory(db) → db.queryGlobalHistory()
 */
@DisplayName("ITC-06: Admin Queries All History")
class AdminHistoryFlowTest {

    private DatabaseManager db;
    private Administrator admin;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        String salt = PasswordUtil.generateSalt();
        int adminId = db.createUser("admin", PasswordUtil.hash("AdminP1", salt), salt, UserRole.ADMIN);
        this.admin = new Administrator(adminId, "admin", PasswordUtil.hash("AdminP1", salt));
        SessionManager.getInstance().login(adminId, "admin", UserRole.ADMIN);
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        String s2 = PasswordUtil.generateSalt();
        int p1 = db.createUser("p1", PasswordUtil.hash("Player1x", s2), s2, UserRole.PLAYER);
        String s3 = PasswordUtil.generateSalt();
        int p2 = db.createUser("p2", PasswordUtil.hash("Player2x", s3), s3, UserRole.PLAYER);
        db.saveGameRecord(new GameRecord("r1", p1, 100, 60, 5, 10, Difficulty.EASY, MazeType.EMPTY, now, now, ""));
        db.saveGameRecord(new GameRecord("r2", p2, 200, 90, 8, 20, Difficulty.HARD, MazeType.OBSTACLES, now, now, ""));
        db.saveGameRecord(
                new GameRecord("r3", adminId, 150, 70, 6, 15, Difficulty.NORMAL, MazeType.EMPTY, now, now, ""));
    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
        db.close();

    }

    @Test
    @DisplayName("ITC-06: Admin retrieves all records via viewGlobalHistory()")
    void itc06_adminViewGlobalHistory() {
        List<GameRecord> records = admin.viewGlobalHistory(db);
        assertEquals(3, records.size(), "viewGlobalHistory must return all users' records");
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
    void itc06_performance() {
        // Insert 1000+ records across multiple users
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        for (int i = 0; i < 1000; i++) {
            int userId = (i % 3) + 1; // Distribute across 3 users
            db.saveGameRecord(new GameRecord("perf-r" + i, userId, 100 + i, 60 + (i % 60), 5, 10, Difficulty.NORMAL,
                    MazeType.EMPTY, now, now, ""));
        }

        // Measure query performance
        long start = System.currentTimeMillis();
        List<GameRecord> records = db.queryGlobalHistory();
        long duration = System.currentTimeMillis() - start;

        assertTrue(records.size() >= 1000, "Should have at least 1000 records");
        assertTrue(duration < 3000, "Query should complete in under 3 seconds, took " + duration + "ms");
    }
}
