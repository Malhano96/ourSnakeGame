package snakeplus.integration;

import snakeplus.extension.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test: Game Setup with Difficulty and Maze (ITC-03)
 * A3 reference: Section 19.3, page 117.
 *
 * Owner: Youcef (Part 5 — GameEngine)
 *
 * Components: MainMenu → Player.selectDifficulty() → Player.selectMazeType()
 *             → Player.startGame() → GameEngine.initSession()
 */
@DisplayName("ITC-03: Game Setup Flow")
class GameSetupFlowTest {

    @BeforeEach
    void setUp() {
        // TODO: In-memory DB, register and login "existinguser"
        // TODO: Create AppFrame (headless), set currentUser
    }

    @AfterEach
    void tearDown() {
        // TODO: Stop timers, dispose frame, cleanup
    }

    @Test
    @DisplayName("ITC-03: Hard + Obstacles config propagates to GameEngine")
    @Disabled("Remove @Disabled once game setup flow is implemented")
    void itc03_configPropagates() {
        // Steps from A3:
        //   1. Select "Hard" difficulty → Player.selectDifficulty("Hard")
        //   2. Select "Obstacles" maze → Player.selectMazeType("Obstacles")
        //   3. Click "New Game" → Player.startGame() → GameEngine.initSession()
        //   4. GameEngine configures with selected parameters
        //
        // TODO: app.gameDifficulty = "hard"
        // TODO: app.mazeType = "obstacles"
        // TODO: app.navigate("game") — triggers initSession()
        // TODO: Verify engine.activeDifficulty == "hard"
        // TODO: Verify engine.activeMaze == "obstacles"
        // TODO: Verify HUD shows "Hard" and "Obstacles"
        // TODO: Verify obstacles list is non-empty (obstacles maze generates them)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-03 boundary: no difficulty → default Medium")
    @Disabled("Remove @Disabled once game setup flow is implemented")
    void itc03_defaultDifficulty() {
        // TODO: Do not set difficulty (leave as "medium" default)
        // TODO: Start game, verify activeDifficulty == "medium"
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("ITC-03 boundary: no maze → default Empty")
    @Disabled("Remove @Disabled once game setup flow is implemented")
    void itc03_defaultMaze() {
        // TODO: Do not set maze (leave as "empty" default)
        // TODO: Start game, verify activeMaze == "empty"
        // TODO: Verify obstacles list is empty
        fail("Not yet implemented");
    }
}
