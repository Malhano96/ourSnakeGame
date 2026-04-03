package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;

/**
 * Integration test: Game Setup with Difficulty and Maze (ITC-03)
 * A3 Section 19.3, page 117.
 * Owner: Youcef (Part 5 — GameEngine)
 *
 * Flow: MainMenu → Player.selectDifficulty(Difficulty)
 *   → Player.selectMazeType(MazeType) → Player.startGame()
 *   → GameEngine.initSession()
 */
@DisplayName("ITC-03: Game Setup Flow")
class GameSetupFlowTest {

    private DatabaseManager db;
    private Player player;

    @BeforeEach
    void setUp() {
        // initialize with a clean state before each test.
        SessionManager.getInstance().logout();
        db = null;
        player = null;
    }

    @AfterEach
    void tearDown() {
        if (SessionManager.getInstance() != null) {
            SessionManager.getInstance().logout();
        }
        if (db != null) {
            db.close();
        }
    }

    @Test
    @DisplayName("ITC-03: HARD + OBSTACLES propagates to GameEngine")
    void itc03_configPropagates() {
        // Arrange
        db = new DatabaseManager(":memory:");
        String salt = PasswordUtil.generateSalt();
        int uid = db.createUser("player1", PasswordUtil.hash("Pass1234", salt), salt, UserRole.PLAYER);
        SessionManager.getInstance().login(uid, "player1", UserRole.PLAYER);

        player = new Player(uid, "player1", "hash");
        player.selectDifficulty(Difficulty.HARD);
        player.selectMazeType(MazeType.OBSTACLES);

        // Act
        GameEngine engine = player.startGame(db);

        // Assert
        assertNotNull(engine);
        assertEquals(Difficulty.HARD, player.getActiveDifficulty());
        assertEquals(MazeType.OBSTACLES, player.getActiveMaze());
        assertEquals(Difficulty.HARD, engine.getActiveDifficulty());
        assertEquals(MazeType.OBSTACLES, engine.getActiveMaze());
        assertFalse(engine.isGameOver(), "Game should not be over after initSession");
    }

    @Test
    @DisplayName("ITC-03 boundary: no selection → defaults NORMAL, EMPTY")
    void itc03_defaults() {
        db = new DatabaseManager(":memory:");
        String salt = PasswordUtil.generateSalt();
        int uid = db.createUser("player2", PasswordUtil.hash("Pass1234", salt), salt, UserRole.PLAYER);
        SessionManager.getInstance().login(uid, "player2", UserRole.PLAYER);

        player = new Player(uid, "player2", "hash");

        GameEngine engine = player.startGame(db);

        assertEquals(Difficulty.NORMAL, player.getActiveDifficulty());
        assertEquals(MazeType.EMPTY, player.getActiveMaze());
        assertEquals(Difficulty.NORMAL, engine.getActiveDifficulty());
        assertEquals(MazeType.EMPTY, engine.getActiveMaze());
        assertFalse(engine.isGameOver(), "Game should not be over after defaults start");
    }
}
