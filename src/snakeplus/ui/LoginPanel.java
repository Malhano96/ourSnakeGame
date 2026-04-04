package snakeplus.ui;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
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
        g2.setPaint(new GradientPaint(0, 0, UiHelper.BG_START,
                                      getWidth(), getHeight(), UiHelper.BG_END));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

    /**
     * Builds (or rebuilds) the entire card UI.
     * Called on construction and by reset() so fields are always fresh.
     */
    private void buildUI() {
        removeAll();

        JPanel card = UiHelper.makeCard();
        card.setPreferredSize(new Dimension(360, 440));

        // Logo row
        JLabel icon  = UiHelper.centred("\uD83D\uDC0D", 30, Font.PLAIN,  UiHelper.BTN_GREEN);
        JLabel title = UiHelper.centred("SnakePlus",    28, Font.BOLD,   UiHelper.TEXT_DARK);
        JLabel sub   = UiHelper.centred("Login",        20, Font.BOLD,   UiHelper.TEXT_DARK);

        // Input fields
        userField = UiHelper.inputField();
        passField = UiHelper.passwordField();

        // Error area (wraps so it never clips long messages)
        errorArea = new JTextArea(" ");
        errorArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorArea.setForeground(UiHelper.ERROR_RED);
        errorArea.setBackground(Color.WHITE);
        errorArea.setEditable(false);
        errorArea.setFocusable(false);
        errorArea.setLineWrap(true);
        errorArea.setWrapStyleWord(true);
        errorArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        errorArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        // Buttons
        JButton loginBtn  = UiHelper.primaryBtn("Login");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginBtn.addActionListener(e -> handleLogin());

        JButton signupLnk = UiHelper.linkBtn("Don't have an account? Sign Up");
        signupLnk.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        signupLnk.addActionListener(e -> frame.showCard("signup"));

        // Assemble
        card.add(icon);                              card.add(Box.createVerticalStrut(2));
        card.add(title);                             card.add(Box.createVerticalStrut(4));
        card.add(sub);                               card.add(Box.createVerticalStrut(24));
        card.add(UiHelper.fieldBlock("Username", userField)); card.add(Box.createVerticalStrut(14));
        card.add(UiHelper.fieldBlock("Password", passField)); card.add(Box.createVerticalStrut(10));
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
}
