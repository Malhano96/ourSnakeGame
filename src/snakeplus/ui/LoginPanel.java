package snakeplus.ui;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import snakeplus.extension.DatabaseManager;
import snakeplus.extension.User;

/**
 * Login screen — username + password fields, login button, sign-up link.
 * A3 Section 15.3, UC-02.
 * Owner: Part 4 (Majed).
 * Test cases: ITC-02, ITC-07
 *
 * Visual design matches the perfect reference version:
 *   - Full-screen diagonal gradient background (green-400 → indigo-500)
 *   - Centred white card with rounded border
 *   - 🐍 SnakePlus logo, "Login" subtitle
 *   - Username + Password input fields
 *   - Green "Login" primary button
 *   - Blue link that switches to SignUpPanel
 *   - Red wrapping error label (shows "Invalid Credentials" on any failure)
 */
public class LoginPanel extends JPanel {

    // Palette — identical to SnakePlus.java constants
    private static final Color BG_START     = new Color(52,  211, 153);
    private static final Color BG_END       = new Color(99,  102, 241);
    private static final Color BTN_GREEN    = new Color(34,  197,  94);
    private static final Color BTN_HOV      = new Color(22,  163,  74);
    private static final Color GRAY_BORDER  = new Color(209, 213, 219);
    private static final Color TEXT_DARK    = new Color( 30,  41,  59);
    private static final Color TEXT_GRAY    = new Color( 55,  65,  81);
    private static final Color INDIGO_LINK  = new Color( 99, 102, 241);
    private static final Color ERROR_RED    = new Color(239,  68,  68);

    private final MainFrame    frame;
    private final DatabaseManager db;

    // Kept as instance fields so reset() can wipe them
    private JTextField     userField;
    private JPasswordField passField;
    private JTextArea      errorArea;

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        this.db    = new DatabaseManager("snakeplus_data/snakeplus.db");
        setLayout(new GridBagLayout());
        buildUI();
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
     * Builds (or rebuilds) the entire card UI.
     * Called on construction and by reset() so fields are always fresh.
     */
    private void buildUI() {
        removeAll();

        JPanel card = makeCard();
        card.setPreferredSize(new Dimension(360, 440));

        // Logo row
        JLabel icon  = centred("\uD83D\uDC0D", 30, Font.PLAIN,  BTN_GREEN);
        JLabel title = centred("SnakePlus",    28, Font.BOLD,   TEXT_DARK);
        JLabel sub   = centred("Login",        20, Font.BOLD,   TEXT_DARK);

        // Input fields
        userField = inputField();
        passField = passwordField();

        // Error area (wraps so it never clips long messages)
        errorArea = new JTextArea(" ");
        errorArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorArea.setForeground(ERROR_RED);
        errorArea.setBackground(Color.WHITE);
        errorArea.setEditable(false);
        errorArea.setFocusable(false);
        errorArea.setLineWrap(true);
        errorArea.setWrapStyleWord(true);
        errorArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        errorArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        // Buttons
        JButton loginBtn  = primaryBtn("Login");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.addActionListener(e -> handleLogin());

        JButton signupLnk = linkBtn("Don't have an account? Sign Up");
        signupLnk.addActionListener(e -> frame.showCard("signup"));

        // Assemble
        card.add(icon);                              card.add(Box.createVerticalStrut(2));
        card.add(title);                             card.add(Box.createVerticalStrut(4));
        card.add(sub);                               card.add(Box.createVerticalStrut(24));
        card.add(fieldBlock("Username", userField)); card.add(Box.createVerticalStrut(14));
        card.add(fieldBlock("Password", passField)); card.add(Box.createVerticalStrut(10));
        card.add(errorArea);                         card.add(Box.createVerticalStrut(4));
        card.add(loginBtn);                          card.add(Box.createVerticalStrut(14));
        card.add(signupLnk);

        add(card);
        revalidate();
        repaint();

        // Enter key submits from either field
        ActionListener submit = e -> handleLogin();
        userField.addActionListener(submit);
        passField.addActionListener(submit);
    }

    // ── core login logic — covers ITC-02 (happy path) and ITC-07 (failures) ──
    /**
     * ITC-02 happy path:
     *   1. Reads username + password.
     *   2. Calls User.login() → verifies credentials via DatabaseManager,
     *      instantiates correct subclass, calls SessionManager.login().
     *   3. Navigates to "menu" on success.
     *
     * ITC-07 failure path (all show same generic message per spec):
     *   - Empty fields
     *   - Non-existent username
     *   - Incorrect password
     *   → Shows "Invalid Credentials", SessionManager stays unauthenticated.
     */
    private void handleLogin() {
        setError(" ");  // clear previous error

        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        // ITC-07 boundary: empty fields → "Invalid Credentials"
        if (username.isEmpty() || password.isEmpty()) {
            setError("Invalid Credentials");
            return;
        }

        // Delegate to User.login() — returns true only on full success
        boolean success = User.login(username, password, db);

        if (!success) {
            // ITC-07: wrong password OR non-existent user — same message for both
            setError("Invalid Credentials");
            // SessionManager.isAuthenticated() remains false (never called login())
            return;
        }

        // ITC-02: success — session set, navigate to main menu
        setError(" ");
        frame.showCard("menu");
    }

    /**
     * Called by MainFrame whenever "login" card is shown.
     * Rebuilds UI so fields are always empty and error is cleared.
     */
    public void reset() {
        buildUI();
    }

    // ── helper: set / clear the error label ──────────────────────────────────
    private void setError(String msg) {
        errorArea.setText((msg == null || msg.isBlank()) ? " " : msg);
        if (errorArea.getParent() != null) errorArea.getParent().revalidate();
    }

    // ── UI factory helpers (same pattern as SnakePlus.java) ──────────────────

    /** White card panel with rounded border + vertical BoxLayout */
    private JPanel makeCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(28, 44, 36, 44)));
        return p;
    }

    /** Centred JLabel with Segoe UI Emoji font */
    private JLabel centred(String text, int size, int style, Color color) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI Emoji", style, size));
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    private JTextField inputField() {
        JTextField tf = new JTextField(16);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBorder(new CompoundBorder(
            new LineBorder(GRAY_BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)));
        return tf;
    }

    private JPasswordField passwordField() {
        JPasswordField pf = new JPasswordField(16);
        pf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pf.setBorder(new CompoundBorder(
            new LineBorder(GRAY_BORDER, 1, true),
            new EmptyBorder(8, 12, 8, 12)));
        return pf;
    }

    /** Label above + field below, white background */
    private JPanel fieldBlock(String labelText, JComponent field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(TEXT_GRAY);
        p.add(lbl,   BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    /** Solid rounded primary button (green with hover effect) */
    private JButton primaryBtn(String text) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? BTN_HOV : BTN_GREEN);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setFont(getFont()); g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()  - fm.stringWidth(getText())) / 2,
                    (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setOpaque(false); btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        return btn;
    }

    /** Invisible text link (indigo colour) */
    private JButton linkBtn(String text) {
        JButton btn = new JButton(text);
        btn.setBorderPainted(false); btn.setContentAreaFilled(false);
        btn.setForeground(INDIGO_LINK);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }
}
