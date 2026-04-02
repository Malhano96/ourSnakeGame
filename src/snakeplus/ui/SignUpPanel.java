package snakeplus.ui;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import snakeplus.extension.DatabaseManager;
import snakeplus.extension.InputValidator;
import snakeplus.extension.User;

/**
 * Sign-up screen — username + password fields, sign-up button, back-to-login link.
 * A3 Section 15.3, UC-01.
 * Owner: Part 4 (Majed).
 * Test cases: ITC-01
 *
 * Visual design matches the perfect reference version:
 *   - Same diagonal gradient background as LoginPanel (green → indigo)
 *   - Centred white card with rounded border
 *   - 🐍 SnakePlus logo, "Sign Up" subtitle
 *   - Username + Password input fields
 *   - Green "Sign Up" primary button
 *   - Blue link back to Login
 *   - Red wrapping error label (InputValidator messages or "Invalid Credentials")
 *   - On success: shows "Sign-up successful! Please log in." then navigates to login
 *
 * ITC-01 flow:
 *   1. User fills in username + password and clicks "Sign Up"
 *   2. InputValidator validates format rules
 *   3. User.register() checks uniqueness via DatabaseManager.checkUsernameExists()
 *   4. On success: DatabaseManager.createUser() inserts record
 *   5. Panel shows success message, then navigates to "login"
 *
 * Boundary cases (from ITC-01 spec):
 *   - Empty fields                     → "Invalid Credentials"
 *   - Username already exists          → "Invalid Credentials"
 *   - Username < 3 or > 20 chars       → InputValidator error message
 *   - Username non-alphanumeric        → InputValidator error message
 *   - Password < 8 chars               → InputValidator error message
 *   - Password missing upper/lower/digit → InputValidator error message
 */
public class SignUpPanel extends JPanel {

    private final MainFrame       frame;
    private final DatabaseManager db;

    private JTextField     userField;
    private JPasswordField passField;
    private JTextArea      msgArea;

    public SignUpPanel(MainFrame frame) {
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
     * Builds (or rebuilds) the card UI from scratch.
     * Called on construction and by reset() so fields are always fresh.
     */
private void buildUI() {
        removeAll();

        JPanel card = UiHelper.makeCard();
        card.setPreferredSize(new Dimension(360, 520));  // Slightly increased height

        // Logo row
        JLabel icon  = UiHelper.centred("\uD83D\uDC0D", 30, Font.PLAIN,  UiHelper.BTN_GREEN);
        JLabel title = UiHelper.centred("SnakePlus",    28, Font.BOLD,   UiHelper.TEXT_DARK);
        JLabel sub   = UiHelper.centred("Sign Up",      20, Font.BOLD,   UiHelper.TEXT_DARK);

        // Input fields
        userField = UiHelper.inputField();
        passField = UiHelper.passwordField();

        // ── Password requirements hint (simple text, left-aligned) ─────────────────
        JPanel hintPanel = new JPanel(new BorderLayout());
        hintPanel.setBackground(Color.WHITE);
        hintPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        hintPanel.setBorder(new EmptyBorder(4, 0, 4, 0));

        JPanel hintTextPanel = new JPanel();
        hintTextPanel.setLayout(new BoxLayout(hintTextPanel, BoxLayout.Y_AXIS));
        hintTextPanel.setBackground(Color.WHITE);
        hintTextPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hintTitle = new JLabel("Password must contain:");
        hintTitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hintTitle.setForeground(UiHelper.TEXT_GRAY);
        hintTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lengthReq = new JLabel("• At least 8 characters");
        JLabel upperReq  = new JLabel("• At least 1 uppercase letter (A-Z)");
        JLabel lowerReq  = new JLabel("• At least 1 lowercase letter (a-z)");
        JLabel digitReq  = new JLabel("• At least 1 number (0-9)");

        Font hintFont = new Font("Segoe UI", Font.PLAIN, 10);
        Color hintColor = new Color(107, 114, 128);  // gray

        for (JLabel lbl : new JLabel[]{lengthReq, upperReq, lowerReq, digitReq}) {
            lbl.setFont(hintFont);
            lbl.setForeground(hintColor);
            lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            hintTextPanel.add(lbl);
        }

        hintTextPanel.add(Box.createVerticalStrut(2));
        hintTextPanel.add(hintTitle);
        hintTextPanel.add(Box.createVerticalStrut(2));
        for (Component comp : hintTextPanel.getComponents()) {
            if (comp instanceof JLabel) {
                hintTextPanel.add(comp);
            }
        }
        // Better way - just add them in order:
        hintTextPanel.removeAll();
        hintTextPanel.add(hintTitle);
        hintTextPanel.add(Box.createVerticalStrut(2));
        hintTextPanel.add(lengthReq);
        hintTextPanel.add(upperReq);
        hintTextPanel.add(lowerReq);
        hintTextPanel.add(digitReq);

        hintPanel.add(hintTextPanel, BorderLayout.WEST);
        // Message area
        msgArea = new JTextArea(" ");
        msgArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        msgArea.setForeground(UiHelper.ERROR_RED);
        msgArea.setBackground(Color.WHITE);
        msgArea.setEditable(false);
        msgArea.setFocusable(false);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        msgArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        msgArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        // Sign Up button
        JButton signupBtn = UiHelper.primaryBtn("Sign Up");
        signupBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        signupBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signupBtn.addActionListener(e -> handleSignUp());

        // Back to Login link
        JButton loginLnk = UiHelper.linkBtn("Already have an account? Login");
        loginLnk.addActionListener(e -> {
            reset();
            frame.showCard("login");
        });

        // Assemble
        card.add(icon);                              card.add(Box.createVerticalStrut(2));
        card.add(title);                             card.add(Box.createVerticalStrut(4));
        card.add(sub);                               card.add(Box.createVerticalStrut(24));
        card.add(UiHelper.fieldBlock("Username", userField)); card.add(Box.createVerticalStrut(14));
        card.add(UiHelper.fieldBlock("Password", passField)); card.add(Box.createVerticalStrut(6));
        card.add(hintPanel);                         card.add(Box.createVerticalStrut(8));
        card.add(msgArea);                           card.add(Box.createVerticalStrut(4));
        card.add(signupBtn);                         card.add(Box.createVerticalStrut(14));
        card.add(loginLnk);

        add(card);
        revalidate();
        repaint();

        // Enter key submits
        ActionListener submit = e -> handleSignUp();
        userField.addActionListener(submit);
        passField.addActionListener(submit);
    }

    // ── core sign-up logic — covers ITC-01 ───────────────────────────────────
    /**
     * ITC-01 happy path:
     *   1. Validate format with InputValidator (username rules, password rules).
     *   2. Call User.register() which checks uniqueness and inserts into DB.
     *   3. Show success message then navigate to login.
     *
     * Boundary failures:
     *   - Empty fields              → "Invalid Credentials"
     *   - Bad username format       → InputValidator.getUsernameError()
     *   - Bad password format       → InputValidator.getPasswordError()
     *   - Username already taken    → "Invalid Credentials"
     */
    private void handleSignUp() {
        setMsg(" ", false);  // clear

        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        // Empty field check
        if (username.isEmpty() || password.isEmpty()) {
            setMsg("Invalid Credentials", true);
            return;
        }

        // Username format validation (returns specific message or null if OK)
        String uErr = InputValidator.getUsernameError(username);
        if (uErr != null) {
            setMsg(uErr, true);
            return;
        }

        // Password format validation
        String pErr = InputValidator.getPasswordError(password);
        if (pErr != null) {
            setMsg(pErr, true);
            return;
        }

        // Uniqueness + DB insert via User.register()
        // register() returns null on success, error message on failure
        boolean ok = User.register(username, password, db);
        if (!ok) {
            // Covers: username already taken, DB failure
            setMsg("Invalid Credentials", true);
            return;
        }

        // ITC-01 expected outcome: "Sign-up successful! Please log in."
        setMsg("Sign-up successful! Please log in.", false);
        revalidate(); repaint();

        // Navigate to login after a brief pause so user can read the message
        Timer delay = new Timer(1400, e -> {
            reset();
            frame.showCard("login");
        });
        delay.setRepeats(false);
        delay.start();
    }

    /**
     * Resets all fields and message area.
     * Called before navigating away so the panel is clean next time it's shown.
     */
    public void reset() {
        buildUI();
    }

    // ── helper: show message in red (error) or green (success) ───────────────
    private void setMsg(String msg, boolean isError) {
        msgArea.setForeground(isError ? UiHelper.ERROR_RED : UiHelper.SUCCESS_GRN);
        msgArea.setText((msg == null || msg.isBlank()) ? " " : msg);
        if (msgArea.getParent() != null) msgArea.getParent().revalidate();
    }
}
