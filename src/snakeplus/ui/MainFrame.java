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
 * call lifecycle hooks (reset / refresh) on each navigation.
 *
 * Updated by Part 5 (Youcef): showCard("game") now calls gamePanel.startGame()
 * which wires the GameEngine and begins the session.
 */
public class MainFrame extends JFrame {

    private final CardLayout    cardLayout;
    private final JPanel        cardPanel;

    private final LoginPanel    loginPanel;
    private final SignUpPanel   signUpPanel;
    private final MainMenuPanel mainMenuPanel;
    private final GamePanel     gamePanel;
    private final HistoryPanel  historyPanel;
    private final AdminPanel    adminPanel;

    private DatabaseManager db;
    public DatabaseManager getDb() { return db; }

    public MainFrame() {
        new java.io.File("snakeplus_data").mkdirs();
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
     * Switch to a named card, calling the appropriate lifecycle hook.
     * "game" now triggers gamePanel.startGame() which wires and starts
     * the GameEngine with settings from MainMenuPanel.
     */
    public void showCard(String cardName) {
        switch (cardName) {
            case "login"   -> loginPanel.reset();
            case "signup"  -> signUpPanel.reset();
            case "menu"    -> mainMenuPanel.refresh();
            case "admin"   -> adminPanel.refresh();
            case "history" -> historyPanel.refresh();
            case "game"    -> gamePanel.startGame();   // Part 5 wiring
        }
        cardLayout.show(cardPanel, cardName);
    }

    public MainMenuPanel getMainMenuPanel() { return mainMenuPanel; }
}
