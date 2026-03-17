package snakeplus.ui;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;

/**
 * Replaces core/Main.java + core/Window.java as the application entry point.
 * Uses CardLayout to switch between screens.
 * Owner: Phase 0.
 *
 * Cards: "login", "signup", "menu", "game", "history", "admin"
 */
public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel cardPanel;

    public MainFrame() {
        // TODO Phase 0: init CardLayout, add all panels as cards,
        //   show "login" by default, setSize to at least 700x500
    }

    /** Switch to a named card (e.g., "menu", "game", "history"). */
    public void showCard(String cardName) {
        // TODO Phase 0
    }
}
