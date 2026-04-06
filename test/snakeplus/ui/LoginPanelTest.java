package snakeplus.ui;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeFalse;
import javax.swing.*;
import java.awt.*;

/**
 * Display logic tests for LoginPanel.
 * A3 Section 18 (page 90): "For UI components, only display logic is
 * unit tested, verifying that the correct data is rendered given a
 * known input state."
 *
 * Behavioral tests (login submission, error propagation) are in
 * ITC-02 (LoginFlowTest) and ITC-07 (InvalidLoginFlowTest).
 *
 * Owner: Majed (Part 4 — Auth UI)
 */
@DisplayName("LoginPanel — Display Logic")
class LoginPanelTest {

    private MainFrame frame;
    private LoginPanel panel;

    @BeforeEach
    void setUp() {
        frame = new MainFrame();
        frame.setVisible(false);
        panel = new LoginPanel(frame);
    }

    @AfterEach
    void tearDown() {
        if (frame != null) {
            frame.dispose();
            frame = null;
        }
    }

    @Test
    @DisplayName("LoginPanel constructs without exception")
    void constructsWithoutError() {
        assertNotNull(panel);
        assertDoesNotThrow(() -> new LoginPanel(frame));
    }

    @Test
    @DisplayName("LoginPanel contains username and password fields")
    void hasInputFields() {
        JTextField userField = findComponent(panel, JTextField.class);
        JPasswordField passField = findComponent(panel, JPasswordField.class);

        assertNotNull(userField, "Username field should be present");
        assertNotNull(passField, "Password field should be present");
    }

    @Test
    @DisplayName("LoginPanel contains a Login button")
    void hasLoginButton() {
        JButton loginButton = findComponent(panel, JButton.class);
        assertNotNull(loginButton);
        assertEquals("Login", loginButton.getText());
    }

    @Test
    @DisplayName("LoginPanel contains a Sign Up link/button")
    void hasSignUpLink() {
        JButton signUpButton = findButtonByText(panel, "sign up");
        assertNotNull(signUpButton);
    }

    @Test
    @DisplayName("LoginPanel: error label is initially empty or hidden")
    void errorLabelInitiallyEmpty() {
        JTextArea errorArea = findComponent(panel, JTextArea.class);
        assertNotNull(errorArea);
        assertTrue(errorArea.getText().isBlank() || errorArea.getText().equals(" "));
    }

    // ── Utility: recursive component finder ──────────────────────────────────
    @SuppressWarnings("unchecked")
    static <T extends Component> T findComponent(Container parent, Class<T> type) {
        for (Component c : parent.getComponents()) {
            if (type.isInstance(c))
                return (T) c;
            if (c instanceof Container) {
                T found = findComponent((Container) c, type);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    private JButton findButtonByText(Container parent, String text) {
        for (Component c : parent.getComponents()) {
            if (c instanceof JButton btn) {
                if (btn.getText() != null && btn.getText().toLowerCase().contains(text.toLowerCase())) {
                    return btn;
                }
            }
            if (c instanceof Container container) {
                JButton found = findButtonByText(container, text);
                if (found != null)
                    return found;
            }
        }
        return null;
    }
}
