package snakeplus.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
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

    // Palette
    private static final Color BG_START    = new Color(72,  199, 116);
    private static final Color BG_END      = new Color(56,  189, 248);
    private static final Color BTN_LEFT    = new Color(72,  199, 116);
    private static final Color BTN_RIGHT   = new Color(56,  189, 248);
    private static final Color TEXT_DARK   = new Color(30,   41,  59);
    private static final Color TEXT_GRAY   = new Color(107, 114, 128);
    private static final Color TEXT_PURPLE = new Color(126,  34, 206);
    private static final Color TEXT_GREEN  = new Color(34,  197,  94);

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
        g2.setPaint(new GradientPaint(0, 0, BG_START,
                                      getWidth(), getHeight(), BG_END));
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

        JPanel card = makeCard();
        card.setPreferredSize(new Dimension(340, cardH));

        // ── header ───────────────────────────────────────────────────────────
        JLabel icon    = centred("\uD83D\uDC0D", 32, Font.PLAIN,  TEXT_GREEN);
        JLabel title   = centred("SnakePlus",    28, Font.BOLD,   TEXT_DARK);
        JLabel welcome = centred("Welcome, " + (username != null ? username : "") + "!",
                                  14, Font.PLAIN, TEXT_GRAY);

        card.add(icon);    card.add(Box.createVerticalStrut(2));
        card.add(title);   card.add(Box.createVerticalStrut(4));
        card.add(welcome);

        if (isAdmin) {
            JLabel adminBadge = centred("Admin Access", 13, Font.BOLD, TEXT_PURPLE);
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

            JButton btn = menuButton((String) item[0], (String) item[1]);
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
        String[] options = { "Easy", "Normal", "Hard" };
        int currentIdx = selectedDifficulty.ordinal();

        // Build a panel with radio buttons
        JPanel panel = dialogPanel("⚡ Game Difficulty", "Choose your challenge level:");
        ButtonGroup group = new ButtonGroup();
        JRadioButton[] radios = new JRadioButton[options.length];
        for (int i = 0; i < options.length; i++) {
            radios[i] = new JRadioButton(options[i], i == currentIdx);
            radios[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            radios[i].setBackground(Color.WHITE);
            group.add(radios[i]);
            panel.add(radios[i]);
            panel.add(Box.createVerticalStrut(6));
        }

        int result = JOptionPane.showConfirmDialog(
            frame, panel, "Game Difficulty",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            for (int i = 0; i < radios.length; i++) {
                if (radios[i].isSelected()) {
                    selectedDifficulty = Difficulty.values()[i];
                    break;
                }
            }
        }
    }

    // ── Maze Type selection dialog ────────────────────────────────────────────
    /**
     * Shows a simple option dialog for maze type selection.
     * Updates selectedMaze which is applied when "New Game" is clicked.
     */
    private void showMazeDialog() {
        String[] options = { "Empty — Classic open field", "Obstacles — Random blocks" };
        int currentIdx = selectedMaze.ordinal();

        JPanel panel = dialogPanel("🧩 Maze Type", "Select your playing field:");
        ButtonGroup group = new ButtonGroup();
        JRadioButton[] radios = new JRadioButton[options.length];
        for (int i = 0; i < options.length; i++) {
            radios[i] = new JRadioButton(options[i], i == currentIdx);
            radios[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            radios[i].setBackground(Color.WHITE);
            group.add(radios[i]);
            panel.add(radios[i]);
            panel.add(Box.createVerticalStrut(6));
        }

        int result = JOptionPane.showConfirmDialog(
            frame, panel, "Maze Type",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            for (int i = 0; i < radios.length; i++) {
                if (radios[i].isSelected()) {
                    selectedMaze = MazeType.values()[i];
                    break;
                }
            }
        }
    }

    // ── public accessors used by GamePanel ────────────────────────────────────
    public Difficulty getSelectedDifficulty() { return selectedDifficulty; }
    public MazeType   getSelectedMaze()       { return selectedMaze; }

    // ── UI factory helpers ────────────────────────────────────────────────────

    /** White card with rounded border + vertical BoxLayout */
    private JPanel makeCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(32, 36, 32, 36)));
        return p;
    }

    /** Centred label with Segoe UI Emoji font */
    private JLabel centred(String text, int size, int style, Color color) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI Emoji", style, size));
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    /**
     * Gradient menu button — matches MainMenuScreen.menuButton() in SnakePlus.java.
     * Label on the left, emoji on the right, painted via Graphics2D.
     */
    private JButton menuButton(String label, String emoji) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient fill
                boolean hov = getModel().isRollover();
                g2.setPaint(new GradientPaint(0, 0,
                    hov ? BTN_LEFT.darker()  : BTN_LEFT,
                    getWidth(), 0,
                    hov ? BTN_RIGHT.darker() : BTN_RIGHT));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                // Emoji (right side)
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
                g2.setColor(Color.WHITE);
                FontMetrics efm = g2.getFontMetrics();
                g2.drawString(emoji,
                    getWidth() - efm.stringWidth(emoji) - 16,
                    getHeight() / 2 + efm.getAscent() / 2 - 2);
                // Label text (left side)
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(label, 16, getHeight() / 2 + fm.getAscent() / 2 - 2);
            }
            @Override public Dimension getPreferredSize() { return new Dimension(280, 48); }
        };
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        return btn;
    }

    /** Helper: small white dialog panel with title + subtitle */
    private JPanel dialogPanel(String titleText, String subtitle) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 16, 8, 16));
        JLabel t = new JLabel(titleText);
        t.setFont(new Font("Segoe UI Emoji", Font.BOLD, 16));
        t.setForeground(TEXT_DARK);
        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        s.setForeground(TEXT_GRAY);
        p.add(t); p.add(Box.createVerticalStrut(4));
        p.add(s); p.add(Box.createVerticalStrut(12));
        return p;
    }
}
