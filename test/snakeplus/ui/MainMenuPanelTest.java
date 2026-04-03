package snakeplus.ui;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import snakeplus.extension.*;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Display logic tests for MainMenuPanel.
 * A3 Section 15.3, UC-03.
 *
 * Key display logic:
 *   - Player sees: New Game, Game Difficulty, Maze Type, History, Exit
 *   - Admin sees: all of above + Admin Panel button
 *   - Role check via SessionManager.getCurrentRole()
 *
 * Owner: Majed (Part 4 — Auth UI)
 */
@DisplayName("MainMenuPanel — Display Logic")
class MainMenuPanelTest {

    private MainFrame frame;

    @BeforeEach
    void setUp() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "UI tests are skipped in headless environments");
        frame = new MainFrame();
        frame.setVisible(false);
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
    @DisplayName("MainMenuPanel constructs without exception")
    void constructsWithoutError() {
        MainMenuPanel panel = new MainMenuPanel(frame);
        assertNotNull(panel);
    }

    @Test
    @DisplayName("Player menu shows 5 buttons (no Admin Panel)")
    void playerMenuButtons() {
        snakeplus.extension.SessionManager.getInstance().login(1, "player", snakeplus.extension.UserRole.PLAYER);
        MainMenuPanel panel = new MainMenuPanel(frame);
        panel.refresh();

        int count = 0;
        for (Component c : panel.getComponents()) {
            if (c instanceof JPanel) {
                for (Component inner : ((JPanel) c).getComponents()) {
                    if (inner instanceof JButton) count++;
                }
            }
        }

        assertEquals(5, count, "Player menu has 5 buttons");
    }

    @Test
    @DisplayName("Admin menu shows 6 buttons (includes Admin Panel)")
    void adminMenuButtons() {
        snakeplus.extension.SessionManager.getInstance().login(1, "admin", snakeplus.extension.UserRole.ADMIN);
        MainMenuPanel panel = new MainMenuPanel(frame);
        panel.refresh();

        int count = 0;
        for (Component c : panel.getComponents()) {
            if (c instanceof JPanel) {
                for (Component inner : ((JPanel) c).getComponents()) {
                    if (inner instanceof JButton) count++;
                }
            }
        }

        assertEquals(6, count, "Admin menu has 6 buttons");
    }

    // ── Utility ──────────────────────────────────────────────────────────────
    // static List<JButton> findAllButtons(Container parent) {
    //     List<JButton> buttons = new ArrayList<>();
    //     for (Component c : parent.getComponents()) {
    //         if (c instanceof JButton) buttons.add((JButton) c);
    //         if (c instanceof Container) buttons.addAll(findAllButtons((Container) c));
    //     }
    //     return buttons;
    // }
}
