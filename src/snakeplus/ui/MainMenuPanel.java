package snakeplus.ui;

import java.awt.*;
import javax.swing.*;
import snakeplus.extension.Difficulty;
import snakeplus.extension.MazeType;
import snakeplus.extension.SessionManager;
import snakeplus.extension.User;
import snakeplus.extension.UserRole;

/**
 * Main menu — shown after login. Buttons vary by role.
 * A3 Section 15.3, UC-03.
 * Owner: Part 4 (Majed).
 *
 * Player sees:  New Game | Game Difficulty | Maze Type | History | Exit
 * Admin sees:   all of the above + Admin Panel
 *
 * Visual design matches the perfect reference version:
 *   - Full-screen diagonal gradient (green-400 → teal-blue)
 *   - Centred white card
 *   - 🐍 SnakePlus logo + "Welcome, {username}!" + optional "Admin Access" badge
 *   - Gradient buttons (green → teal-blue) with label left, emoji right
 *   - Exit logs out and returns to LoginPanel
 *
 * SessionManager.getCurrentRole() == ADMIN → show "Admin Panel" button.
 */
public class MainMenuPanel extends JPanel {



    private final MainFrame frame;

    // Current difficulty and maze selections (owned by the menu,
    // written into SessionManager / Player before starting a game)
    private Difficulty selectedDifficulty = Difficulty.NORMAL;
    private MazeType   selectedMaze       = MazeType.EMPTY;

    public MainMenuPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridBagLayout());
        // Initial build happens on first refresh()
    }

    // ── gradient background ──────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, UiHelper.BG_START,
                                      getWidth(), getHeight(), UiHelper.BG_END));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

    /**
     * Called by MainFrame every time the "menu" card is shown.
     * Rebuilds the card so username and role are always up to date.
     */
    public void refresh() {
        removeAll();

        SessionManager session = SessionManager.getInstance();
        String  username = session.getCurrentUserName();
        boolean isAdmin  = session.getCurrentRole() == UserRole.ADMIN;

        // Dynamic card height based on number of menu items
        int itemCount = isAdmin ? 6 : 5;
        int cardH     = 140 + itemCount * 58;

        JPanel card = UiHelper.makeCard();
        card.setPreferredSize(new Dimension(340, cardH));

        // ── header ───────────────────────────────────────────────────────────
        JLabel icon    = UiHelper.centred("\uD83D\uDC0D", 32, Font.PLAIN,  UiHelper.TEXT_GREEN);
        JLabel title   = UiHelper.centred("SnakePlus",    28, Font.BOLD,   UiHelper.TEXT_DARK);
        JLabel welcome = UiHelper.centred("Welcome, " + (username != null ? username : "") + "!",
                                  14, Font.PLAIN, UiHelper.TEXT_GRAY);

        card.add(icon);    card.add(Box.createVerticalStrut(2));
        card.add(title);   card.add(Box.createVerticalStrut(4));
        card.add(welcome);

        if (isAdmin) {
            JLabel adminBadge = UiHelper.centred("Admin Access", 13, Font.BOLD, UiHelper.TEXT_PURPLE);
            card.add(adminBadge);
        }
        card.add(Box.createVerticalStrut(24));

        // ── menu items: {label, emoji, action} ───────────────────────────────
        // All items declared upfront; admin item filtered below
        Object[][] items = {
            { "New Game",        "\uD83C\uDFAE", "game"    },
            { "Game Difficulty", "\u26A1",       "diff"    },
            { "Maze Type",       "\uD83E\uDDE9", "maze"    },
            { "History",         "\uD83D\uDCCA", "history" },
            { "Admin Panel",     "\uD83D\uDC51", "admin"   },  // only shown if admin
            { "Exit",            "\uD83D\uDEAA", null       },  // null = logout
        };

        for (Object[] item : items) {
            String action = (String) item[2];

            // Skip Admin Panel for non-admin users
            if ("admin".equals(action) && !isAdmin) continue;

            JButton btn = UiHelper.menuButton((String) item[0], (String) item[1]);
            btn.addActionListener(e -> handleAction(action));
            card.add(btn);
            card.add(Box.createVerticalStrut(10));
        }

        add(card);
        revalidate();
        repaint();
    }

    // ── action routing ───────────────────────────────────────────────────────
    /**
     * Routes each menu button to the correct behaviour.
     * "diff" and "maze" open inline selection dialogs so the player
     * can pick a setting without leaving the menu (matches UC-05/UC-06 flow).
     */
    private void handleAction(String action) {
        if (action == null) {
            // Exit — logout + return to login
            User.logout();
            frame.showCard("login");
            return;
        }
        switch (action) {
            case "game"    -> frame.showCard("game");
            case "history" -> frame.showCard("history");
            case "admin"   -> frame.showCard("admin");
            case "diff"    -> showDifficultyDialog();
            case "maze"    -> showMazeDialog();
        }
    }

    // ── Difficulty selection dialog ───────────────────────────────────────────
    /**
     * Shows a simple option dialog for difficulty selection.
     * Updates selectedDifficulty which is applied when "New Game" is clicked.
     */
    private void showDifficultyDialog() {
        String[] options = {"Easy", "Normal", "Hard"};
        int picked = UiHelper.radioDialog(frame, "⚡ Game Difficulty",
            "Choose your challenge level:", options, selectedDifficulty.ordinal());
        if (picked >= 0) selectedDifficulty = Difficulty.values()[picked];
    }

    // ── Maze Type selection dialog ────────────────────────────────────────────
    /**
     * Shows a simple option dialog for maze type selection.
     * Updates selectedMaze which is applied when "New Game" is clicked.
     */
    private void showMazeDialog() {
        String[] options = {"Empty — Classic open field", "Obstacles — Random blocks"};
        int picked = UiHelper.radioDialog(frame, "🧩 Maze Type",
            "Select your playing field:", options, selectedMaze.ordinal());
        if (picked >= 0) selectedMaze = MazeType.values()[picked];
    }

    // ── public accessors used by GamePanel ────────────────────────────────────
    public Difficulty getSelectedDifficulty() { return selectedDifficulty; }
    public MazeType   getSelectedMaze()       { return selectedMaze; }

}
