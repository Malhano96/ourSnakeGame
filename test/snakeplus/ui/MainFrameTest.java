package snakeplus.ui;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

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
        // TODO: frame = new MainFrame();
    }

    @AfterEach
    void tearDown() {
        // TODO: if (frame != null) frame.dispose();
    }

    @Test
    @DisplayName("MainFrame constructs with all cards registered")
    @Disabled("Remove @Disabled once MainFrame is implemented")
    void constructsWithAllCards() {
        // TODO: assertDoesNotThrow(() -> new MainFrame());
        // TODO: verify 6 cards: login, signup, menu, game, history, admin
        //       (component count on the card panel)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("Initial card is login")
    @Disabled("Remove @Disabled once MainFrame is implemented")
    void initialCardIsLogin() {
        // TODO: the visible card after construction should be LoginPanel
        // TODO: Component visible = getVisibleCard(frame);
        // TODO: assertTrue(visible instanceof LoginPanel);
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("showCard(menu) switches to MainMenuPanel")
    @Disabled("Remove @Disabled once MainFrame is implemented")
    void showCardMenu() {
        // TODO: frame.showCard("menu");
        // TODO: Component visible = getVisibleCard(frame);
        // TODO: assertTrue(visible instanceof MainMenuPanel);
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("showCard(game) switches to GamePanel")
    @Disabled("Remove @Disabled once MainFrame is implemented")
    void showCardGame() {
        // TODO: frame.showCard("game");
        // TODO: assertTrue(getVisibleCard(frame) instanceof GamePanel);
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("showCard(history) switches to HistoryPanel")
    @Disabled("Remove @Disabled once MainFrame is implemented")
    void showCardHistory() {
        // TODO: frame.showCard("history");
        // TODO: assertTrue(getVisibleCard(frame) instanceof HistoryPanel);
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("showCard(admin) switches to AdminPanel")
    @Disabled("Remove @Disabled once MainFrame is implemented")
    void showCardAdmin() {
        // TODO: frame.showCard("admin");
        // TODO: assertTrue(getVisibleCard(frame) instanceof AdminPanel);
        fail("Not yet implemented");
    }

    // ── Utility ──────────────────────────────────────────────────────────────
    // static Component getVisibleCard(MainFrame frame) {
    //     for (Component c : frame.getContentPane().getComponents()) {
    //         if (c.isVisible()) return c;
    //     }
    //     return null;
    // }
}
