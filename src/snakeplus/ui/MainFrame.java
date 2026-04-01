package snakeplus.ui;

import java.awt.CardLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;

import snakeplus.extension.DatabaseManager;

/**
 * Replaces core/Main.java + core/Window.java as the application entry point.
 * Uses CardLayout to switch between screens.
 * Owner: Phase 0.
 *
 * Cards: "login", "signup", "menu", "game", "history", "admin"
 *
 * Updated by Part 4 (Majed): stores screen references so showCard() can
 * call lifecycle hooks (reset / refresh) on each navigation, keeping the
 * UI in sync with session state.
 */
public class MainFrame extends JFrame {

    private final CardLayout    cardLayout;
    private final JPanel        cardPanel;

    // Screen references — held so showCard() can call lifecycle methods
    private final LoginPanel    loginPanel;
    private final SignUpPanel   signUpPanel;
    private final MainMenuPanel mainMenuPanel;
    private final GamePanel     gamePanel;
    private final HistoryPanel  historyPanel;
    private final AdminPanel    adminPanel;

    // Database reference
    private DatabaseManager db;
    public DatabaseManager getDb() { return db; }

    public MainFrame() {
        // Ensure data directory exists before initializing database
        new java.io.File("snakeplus_data").mkdirs();
        
        // Initialize database connection
        this.db = new DatabaseManager("snakeplus_data/snakeplus.db");

        cardLayout    = new CardLayout();
        cardPanel     = new JPanel(cardLayout);

        loginPanel    = new LoginPanel(this);
        signUpPanel   = new SignUpPanel(this);
        mainMenuPanel = new MainMenuPanel(this);
        gamePanel     = new GamePanel(this);
        historyPanel  = new HistoryPanel(this, false);
        adminPanel    = new AdminPanel(this);

        cardPanel.add(loginPanel,    "login");
        cardPanel.add(signUpPanel,   "signup");
        cardPanel.add(mainMenuPanel, "menu");
        cardPanel.add(gamePanel,     "game");
        cardPanel.add(historyPanel,  "history");
        cardPanel.add(adminPanel,    "admin");

        setContentPane(cardPanel);
        cardLayout.show(cardPanel, "login");
    }

    /**
     * Switch to a named card.
     * Calls the appropriate lifecycle method on the target panel so it
     * always reflects the current session state.
     */
    public void showCard(String cardName) {
        switch (cardName) {
            case "login"   -> loginPanel.reset();
            case "signup"  -> signUpPanel.reset();
            case "menu"    -> mainMenuPanel.refresh();
            case "admin"   -> adminPanel.refresh();
            case "history" -> historyPanel.refresh();
        }
        cardLayout.show(cardPanel, cardName);
    }

    /** Expose the main menu panel so GamePanel can read difficulty/maze. */
    public MainMenuPanel getMainMenuPanel() { return mainMenuPanel; }
}
