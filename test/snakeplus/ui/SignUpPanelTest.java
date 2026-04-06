package snakeplus.ui;

import static snakeplus.TestHelper.findComponent;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.swing.*;
import java.awt.*;

/**
 * Display logic tests for SignUpPanel.
 * A3 Section 18: UI display logic only.
 * Behavioral tests in ITC-01 (SignUpFlowTest).
 *
 * Owner: Majed (Part 4 — Auth UI)
 */
@DisplayName("SignUpPanel — Display Logic")
class SignUpPanelTest {

    private MainFrame frame;
    private SignUpPanel panel;

    @BeforeEach
    void setUp() {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless(), "UI tests are skipped in headless environments");
        frame = new MainFrame();
        frame.setVisible(false);
        panel = new SignUpPanel(frame);
    }

    @AfterEach
    void tearDown() {
        if (frame != null) {
            frame.dispose();
            frame = null;
        }
    }

    @Test
    @DisplayName("SignUpPanel constructs without exception")
    void constructsWithoutError() {
        assertNotNull(panel);
        assertDoesNotThrow(() -> new SignUpPanel(frame));
    }

    @Test
    @DisplayName("SignUpPanel contains username and password fields")
    void hasInputFields() {
        JTextField userField = findComponent(panel, JTextField.class);
        JPasswordField passField = findComponent(panel, JPasswordField.class);

        assertNotNull(userField, "Username field should be present");
        assertNotNull(passField, "Password field should be present");
    }

    @Test
    @DisplayName("SignUpPanel contains a Sign Up button")
    void hasSignUpButton() {
        JButton signupButton = null;
        for (Component c : panel.getComponents()) {
            if (c instanceof JPanel) {
                for (Component inner : ((JPanel) c).getComponents()) {
                    if (inner instanceof JButton && "Sign Up".equals(((JButton) inner).getText())) {
                        signupButton = (JButton) inner;
                        break;
                    }
                }
            }
        }
        assertNotNull(signupButton, "Sign Up button should be present");
    }

    @Test
    @DisplayName("SignUpPanel contains a back/login link")
    void hasBackLink() {
        boolean hasBack = false;
        for (Component c : panel.getComponents()) {
            if (c instanceof JPanel) {
                for (Component inner : ((JPanel) c).getComponents()) {
                    if (inner instanceof JButton && ((JButton) inner).getText().toLowerCase().contains("login")) {
                        hasBack = true;
                    }
                }
            }
        }
        assertTrue(hasBack, "Back/Login link should be present");
    }

    @Test
    @DisplayName("SignUpPanel: error area initially empty")
    void errorInitiallyEmpty() {
        JTextArea msgArea = findComponent(panel, JTextArea.class);
        assertNotNull(msgArea);
        assertTrue(msgArea.getText().isBlank() || msgArea.getText().equals(" "));
    }
}
