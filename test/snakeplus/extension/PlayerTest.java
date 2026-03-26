package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

/**
 * Unit tests for the Player class.
 * Covers: TC-04 (viewPersonalHistory), TC-05 (selectMazeType), TC-06 (startGame).
 * A3 Section 18, pages 92-93.
 *
 * Owner: Amin (Part 3 — Session + Users)
 *
 * Actual signatures:
 *   Player.viewPersonalHistory(DatabaseManager db) → List<GameRecord>
 *   Player.selectDifficulty(Difficulty) → void
 *   Player.selectMazeType(MazeType) → void
 *   Player.startGame() → void
 */
@DisplayName("Player — History, Maze, Start Game")
class PlayerTest {

    private DatabaseManager db;
    private Player player;

    @BeforeEach
    void setUp() {
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: create test user in DB, get their userID
        // TODO: player = new Player(userID, "testUser", "hashValue");
        // TODO: SessionManager.getInstance().login(userID, "testUser", UserRole.PLAYER);
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close(); SessionManager.getInstance().logout();
    }

    // =========================================================================
    //  TC-04 — View personal history
    //  A3 Section 18, page 92
    // =========================================================================

    @Test
    @DisplayName("TC-04: Player sees only own history")
    @Disabled("Remove @Disabled once viewPersonalHistory is implemented")
    void tc04_viewPersonalHistory() {
        // TODO: insert 3 GameRecords for testUser's userID via db.saveGameRecord()
        // TODO: insert 2 GameRecords for a different userID
        // TODO: List<GameRecord> records = player.viewPersonalHistory(db);
        // TODO: assertEquals(3, records.size());
        // TODO: for each record: assertEquals(player.getUserID(), record.getUserID());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-04 path: no history returns empty list")
    @Disabled("Remove @Disabled once viewPersonalHistory is implemented")
    void tc04_noHistory() {
        // TODO: List<GameRecord> records = player.viewPersonalHistory(db);
        // TODO: assertNotNull(records);
        // TODO: assertTrue(records.isEmpty());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-04 boundary: 100+ entries still returns within 3 seconds")
    @Disabled("Remove @Disabled once viewPersonalHistory is implemented")
    void tc04_manyEntries() {
        // TODO: insert 100+ records for testUser
        // TODO: long start = System.currentTimeMillis();
        // TODO: List<GameRecord> records = player.viewPersonalHistory(db);
        // TODO: assertTrue(System.currentTimeMillis() - start < 3000);
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-05 — Select maze type
    //  A3 Section 18, page 92
    // =========================================================================

    @Test
    @DisplayName("TC-05: Select OBSTACLES updates activeMaze")
    @Disabled("Remove @Disabled once selectMazeType is implemented")
    void tc05_selectObstacles() {
        // TODO: player.selectMazeType(MazeType.OBSTACLES);
        // TODO: assertEquals(MazeType.OBSTACLES, player.getActiveMaze());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-05 path: select EMPTY keeps default")
    @Disabled("Remove @Disabled once selectMazeType is implemented")
    void tc05_selectEmpty() {
        // TODO: player.selectMazeType(MazeType.EMPTY);
        // TODO: assertEquals(MazeType.EMPTY, player.getActiveMaze());
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-05 boundary: default maze is EMPTY")
    @Disabled("Remove @Disabled once selectMazeType is implemented")
    void tc05_defaultMaze() {
        // TODO: assertEquals(MazeType.EMPTY, player.getActiveMaze());
        fail("Not yet implemented");
    }

    // =========================================================================
    //  TC-06 — Start game initialization
    //  A3 Section 18, page 93
    // =========================================================================

    @Test
    @DisplayName("TC-06: startGame uses selected difficulty and maze")
    @Disabled("Remove @Disabled once startGame is implemented")
    void tc06_startGamePropagatesSettings() {
        // TODO: player.selectDifficulty(Difficulty.HARD);
        // TODO: player.selectMazeType(MazeType.OBSTACLES);
        // TODO: player.startGame();
        // TODO: verify GameEngine received HARD and OBSTACLES
        //       (may need a reference to GameEngine or verify via its getters)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("TC-06 path: no settings uses defaults (NORMAL, EMPTY)")
    @Disabled("Remove @Disabled once startGame is implemented")
    void tc06_defaultSettings() {
        // TODO: assertEquals(Difficulty.NORMAL, player.getActiveDifficulty());
        // TODO: assertEquals(MazeType.EMPTY, player.getActiveMaze());
        // TODO: player.startGame();
        fail("Not yet implemented");
    }
}
