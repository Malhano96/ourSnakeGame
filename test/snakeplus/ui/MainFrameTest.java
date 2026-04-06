package snakeplus.ui;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.awt.*;

/**
 * Tests for MainFrame CardLayout navigation.
 * A3 Section 15 (interface-level design).
 *
 * Owner: Phase 0
 *
 * Verifies that showCard() switches between screens correctly
 * and that all cards are registered.
 */
@DisplayName("MainFrame — CardLayout Navigation")
class MainFrameTest {

    private MainFrame frame;

    @BeforeEach
    void setUp() {
        frame = new MainFrame();
        frame.setVisible(false); // headless-friendly
    }

    @AfterEach
    void tearDown() {
        if (frame != null) {
            frame.dispose();
            frame = null;
        }
    }

    @Test
    @DisplayName("MainFrame constructs with all cards registered")
    void constructsWithAllCards() {
        assertDoesNotThrow(() -> new MainFrame());

        int count = frame.getContentPane().getComponentCount();
        assertTrue(count >= 8, "Expected at least 8 cards in main frame");

        assertNotNull(getVisibleCard());
    }

    @Test
    @DisplayName("Initial card is login")
    void initialCardIsLogin() {
        Component visible = getVisibleCard();
        assertNotNull(visible);
        assertTrue(visible instanceof LoginPanel, "Initial card should be LoginPanel");
    }

    @Test
    @DisplayName("showCard(menu) switches to MainMenuPanel")
    void showCardMenu() {
        frame.showCard("menu");
        Component visible = getVisibleCard();
        assertNotNull(visible);
        assertTrue(visible instanceof MainMenuPanel);
    }

    @Test
    @DisplayName("showCard(game) switches to GamePanel")
    void showCardGame() {
        frame.showCard("game");
        Component visible = getVisibleCard();
        assertNotNull(visible);
        assertTrue(visible instanceof GamePanel);
    }

    @Test
    @DisplayName("showCard(history) switches to HistoryPanel")
    void showCardHistory() {
        frame.showCard("history");
        Component visible = getVisibleCard();
        assertNotNull(visible);
        assertTrue(visible instanceof HistoryPanel);
    }

    @Test
    @DisplayName("showCard(admin) switches to AdminPanel")
    void showCardAdmin() {
        frame.showCard("admin");
        Component visible = getVisibleCard();
        assertNotNull(visible);
        assertTrue(visible instanceof AdminPanel);
    }

    // ── Utility ──────────────────────────────────────────────────────────────
    private Component getVisibleCard() {
        for (Component c : frame.getContentPane().getComponents()) {
            if (c.isVisible())
                return c;
        }
        return null;
    }
}
