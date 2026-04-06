package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Unit tests for the Player class.
 * Covers: TC-04, TC-05, TC-06 from A3 Section 18.
 * Owner: Amin (Part 3)
 *
 * Assertions based on A3 SPEC.
 * TC-05 and TC-06 are pure logic (no DB needed).
 * TC-04 needs a functional DatabaseManager.
 */
@DisplayName("Player — History, Maze, Start Game")
class PlayerTest {

    private DatabaseManager db;
    private Player player;
    private int playerID;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("Pass1234", salt);
        playerID = db.createUser("testUser", hash, salt, UserRole.PLAYER);
        player = new Player(playerID, "testUser", hash);
        SessionManager.getInstance().login(playerID, "testUser", UserRole.PLAYER);
    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
        db.close();
    }

    // =========================================================================
    // TC-04 — View personal history
    // A3 Section 18, page 92
    // Spec: Player retrieves only their own records. Returns List<GameRecord>.
    // Empty list if no records. Never other players' records.
    // =========================================================================

    @Test
    @DisplayName("TC-04: Player sees only own history")
    void tc04_ownRecordsOnly() {
        LocalDateTime now = LocalDateTime.now();
        // Insert records for testUser
        GameRecord r1 = new GameRecord("run1", playerID, 100, 60, 5, 10,
                Difficulty.NORMAL, MazeType.EMPTY, now, now, "");
        GameRecord r2 = new GameRecord("run2", playerID, 200, 90, 8, 20,
                Difficulty.HARD, MazeType.OBSTACLES, now, now, "");
        db.saveGameRecord(r1);
        db.saveGameRecord(r2);

        // Insert record for a different user
        String salt2 = PasswordUtil.generateSalt();
        String hash2 = PasswordUtil.hash("Other123", salt2);
        int otherID = db.createUser("otherUser", hash2, salt2, UserRole.PLAYER);
        GameRecord r3 = new GameRecord("run3", otherID, 50, 30, 3, 5,
                Difficulty.EASY, MazeType.OBSTACLES, now, now, "");
        db.saveGameRecord(r3);

        List<GameRecord> records = player.viewPersonalHistory(db);
        assertEquals(2, records.size(),
                "Player must see exactly their own 2 records");
        for (GameRecord r : records) {
            assertEquals(playerID, r.getUserID(),
                    "Every returned record must belong to the logged-in player");
        }
    }

    @Test
    @DisplayName("TC-04 path: no history returns empty list")
    void tc04_noHistory() {
        List<GameRecord> records = player.viewPersonalHistory(db);
        assertNotNull(records, "Must return a list, not null");
        assertTrue(records.isEmpty(), "No records inserted, list must be empty");
    }

    // =========================================================================
    // TC-05 — Select maze type
    // A3 Section 18, page 92
    // =========================================================================

    @Test
    @DisplayName("TC-05: Default maze is EMPTY")
    void tc05_defaultMaze() {
        assertEquals(MazeType.EMPTY, player.getActiveMaze(),
                "Default maze must be EMPTY");
    }

    @Test
    @DisplayName("TC-05: Select OBSTACLES updates activeMaze")
    void tc05_selectObstacles() {
        player.selectMazeType(MazeType.OBSTACLES);
        assertEquals(MazeType.OBSTACLES, player.getActiveMaze(),
                "Active maze must update to OBSTACLES");
    }

    @Test
    @DisplayName("TC-05 path: select EMPTY after OBSTACLES reverts")
    void tc05_revert() {
        player.selectMazeType(MazeType.OBSTACLES);
        player.selectMazeType(MazeType.EMPTY);
        assertEquals(MazeType.EMPTY, player.getActiveMaze(),
                "Maze must revert to EMPTY");
    }

    // =========================================================================
    // TC-06 — Start game initialization
    // A3 Section 18, page 93
    // =========================================================================

    @Test
    @DisplayName("TC-06: Default difficulty is NORMAL")
    void tc06_defaultDifficulty() {
        assertEquals(Difficulty.NORMAL, player.getActiveDifficulty(),
                "Default difficulty must be NORMAL");
    }

    @Test
    @DisplayName("TC-06: selectDifficulty(HARD) updates state")
    void tc06_selectHard() {
        player.selectDifficulty(Difficulty.HARD);
        assertEquals(Difficulty.HARD, player.getActiveDifficulty(),
                "Difficulty must update to HARD");
    }

    @Test
    @DisplayName("TC-06: selectDifficulty(EASY) updates state")
    void tc06_selectEasy() {
        player.selectDifficulty(Difficulty.EASY);
        assertEquals(Difficulty.EASY, player.getActiveDifficulty(),
                "Difficulty must update to EASY");
    }

    @Test
    @DisplayName("TC-06: startGame does not throw")
    void tc06_startGameNoCrash() {
        player.selectDifficulty(Difficulty.HARD);
        player.selectMazeType(MazeType.OBSTACLES);
        assertDoesNotThrow(() -> player.startGame(db),
                "startGame must not throw with valid settings");
    }
}
