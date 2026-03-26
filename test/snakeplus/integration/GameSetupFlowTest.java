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
        // TODO: db = new DatabaseManager(":memory:");
        // TODO: register + login user, create Player instance
    }

    @AfterEach
    void tearDown() {
        // TODO: db.close(); SessionManager.getInstance().logout();
    }

    @Test
    @DisplayName("ITC-03: HARD + OBSTACLES propagates to GameEngine")
    @Disabled("Remove @Disabled once game setup flow is implemented")
    void itc03_configPropagates() {
        // TODO: player.selectDifficulty(Difficulty.HARD);
        // TODO: player.selectMazeType(MazeType.OBSTACLES);
        // TODO: player.startGame();
        // TODO: verify GameEngine received HARD and OBSTACLES via its getters
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-03 boundary: no selection → defaults NORMAL, EMPTY")
    @Disabled("Remove @Disabled once game setup flow is implemented")
    void itc03_defaults() {
        // TODO: assertEquals(Difficulty.NORMAL, player.getActiveDifficulty());
        // TODO: assertEquals(MazeType.EMPTY, player.getActiveMaze());
        fail("Not yet implemented");
    }
}
