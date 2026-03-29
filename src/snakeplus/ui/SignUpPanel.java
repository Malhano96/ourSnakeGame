package snakeplus.ui;

import java.awt.*;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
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

    // Palette — same as LoginPanel / SnakePlus.java constants
    private static final Color BG_START    = new Color(52,  211, 153);
    private static final Color BG_END      = new Color(99,  102, 241);
    private static final Color BTN_GREEN   = new Color(34,  197,  94);
    private static final Color BTN_HOV     = new Color(22,  163,  74);
    private static final Color GRAY_BORDER = new Color(209, 213, 219);
    private static final Color TEXT_DARK   = new Color( 30,  41,  59);
    private static final Color TEXT_GRAY   = new Color( 55,  65,  81);
    private static final Color INDIGO_LINK = new Color( 99, 102, 241);
    private static final Color ERROR_RED   = new Color(239,  68,  68);
    private static final Color SUCCESS_GRN = new Color( 22, 163,  74);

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
        g2.setPaint(new GradientPaint(0, 0, BG_START,
                                      getWidth(), getHeight(), BG_END));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }

    /**
     * Builds (or rebuilds) the card UI from scratch.
     * Called on construction and by reset() so fields are always fresh.
     */
    private void buildUI() {
        removeAll();

        JPanel card = makeCard();
        card.setPreferredSize(new Dimension(360, 460));

        // Logo row
        JLabel icon  = centred("\uD83D\uDC0D", 30, Font.PLAIN,  BTN_GREEN);
        JLabel title = centred("SnakePlus",    28, Font.BOLD,   TEXT_DARK);
        JLabel sub   = centred("Sign Up",      20, Font.BOLD,   TEXT_DARK);

        // Input fields
        userField = inputField();
        passField = passwordField();

        // Message area — used for both errors (red) and success (green)
        msgArea = new JTextArea(" ");
        msgArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        msgArea.setForeground(ERROR_RED);
        msgArea.setBackground(Color.WHITE);
        msgArea.setEditable(false);
        msgArea.setFocusable(false);
        msgArea.setLineWrap(true);
        msgArea.setWrapStyleWord(true);
        msgArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        msgArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        // Sign Up button
        JButton signupBtn = primaryBtn("Sign Up");
        signupBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        signupBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signupBtn.addActionListener(e -> handleSignUp());

        // Back to Login link
        JButton loginLnk = linkBtn("Already have an account? Login");
        loginLnk.addActionListener(e -> {
            reset();
            frame.showCard("login");
        });

        // Assemble
        card.add(icon);                              card.add(Box.createVerticalStrut(2));
        card.add(title);                             card.add(Box.createVerticalStrut(4));
        card.add(sub);                               card.add(Box.createVerticalStrut(24));
        card.add(fieldBlock("Username", userField)); card.add(Box.createVerticalStrut(14));
        card.add(fieldBlock("Password", passField)); card.add(Box.createVerticalStrut(10));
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
        msgArea.setForeground(isError ? ERROR_RED : SUCCESS_GRN);
        msgArea.setText((msg == null || msg.isBlank()) ? " " : msg);
        if (msgArea.getParent() != null) msgArea.getParent().revalidate();
    }

    // ── UI factory helpers (same pattern as SnakePlus.java / LoginPanel) ──────

    private JPanel makeCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(28, 44, 36, 44)));
        return p;
    }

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
