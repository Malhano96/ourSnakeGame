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
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        cardPanel.add(new LoginPanel(this), "login");
        cardPanel.add(new SignUpPanel(this), "signup");
        cardPanel.add(new MainMenuPanel(this), "menu");
        cardPanel.add(new GamePanel(this), "game");
        cardPanel.add(new HistoryPanel(this), "history");
        cardPanel.add(new AdminPanel(this), "admin");

        setContentPane(cardPanel);
        cardLayout.show(cardPanel, "login");
    }

    /** Switch to a named card (e.g., "menu", "game", "history"). */
    public void showCard(String cardName) {
        cardLayout.show(cardPanel, cardName);
    }
}
