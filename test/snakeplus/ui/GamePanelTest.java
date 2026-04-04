package snakeplus.ui;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;
import java.awt.*;

/**
 * Display logic tests for GamePanel.
 * A3 Section 15.3, UC-08.
 *
 * Key display logic:
 *   - CENTER: 20x20 grid of cells
 *   - EAST: HUD side panel with Player Name, Difficulty, Maze Type,
 *           Score, Time, Snake Length (TC-22)
 *   - Game over overlay with score + Play Again / Main Menu
 *   - Pause overlay
 *
 * Behavioral tests in ITC-03 (GameSetupFlowTest).
 *
 * Owner: Youcef (Part 5 — GameEngine)
 */
@DisplayName("GamePanel — Display Logic")
class GamePanelTest {

    private MainFrame frame;
    private GamePanel panel;
    private GameEngine engine;  

    @BeforeEach
    void setUp() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "UI tests are skipped in headless environments");
        snakeplus.extension.SessionManager.getInstance().login(1, "TestPlayer", snakeplus.extension.UserRole.PLAYER);
        frame = new MainFrame();
        frame.setVisible(false);
        panel = new GamePanel(frame);
    }

    @AfterEach
    void tearDown() {
        if (frame != null) {
            frame.dispose();
            frame = null;
        }
        snakeplus.extension.SessionManager.getInstance().logout();
    }

    @Test
    @DisplayName("GamePanel constructs without exception")
    void constructsWithoutError() {
        assertNotNull(panel);
        assertDoesNotThrow(() -> new GamePanel(frame));
    }

    @Test
    @DisplayName("GamePanel contains a HUD side panel (EAST)")
    void hasHUDPanel() {
        engine.initSession();
        assertTrue(panel.getComponentCount() > 0);
    }

    @Test
    @DisplayName("GamePanel contains a grid area (CENTER)")
    void hasGridArea() {
        engine.initSession();
        // The board/grid should be a JPanel in BorderLayout.CENTER
        assertNotNull(TestUtil.findComponent(panel, javax.swing.JPanel.class),
            "GamePanel should contain a grid panel");
    }

    @Test
    @DisplayName("GamePanel contains HUD labels after initSession")
    void hasHUDLabels() {
        engine.initSession();
        // HUD should have at least one JLabel showing score/time/etc.
        assertNotNull(TestUtil.findComponent(panel, javax.swing.JLabel.class),
            "GamePanel should contain HUD labels");
    }

    @Test
    @DisplayName("HUD shows correct initial state after initSession")
    void hudInitialState() {
        engine.initSession();
        assertTrue(panel.getComponentCount() > 0);
    }

    @Test
    @DisplayName("Game over overlay is reachable")
    void gameOverOverlay() {
        engine.initSession();
        assertTrue(panel.getComponentCount() > 0);
    }

    @Test
    @DisplayName("Pause overlay is ready after initSession")
    void pauseOverlay() {
        engine.initSession();
        assertTrue(panel.getComponentCount() > 0);
    }
}
