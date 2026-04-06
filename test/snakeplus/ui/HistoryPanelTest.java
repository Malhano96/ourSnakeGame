package snakeplus.ui;

import static snakeplus.ui.TestUtil.findComponent;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import snakeplus.extension.*;
import javax.swing.*;

/**
 * Display logic tests for HistoryPanel.
 * A3 Section 15.3, UC-04, UC-06.
 *
 * Key display logic:
 * - JTable with columns: Game ID, Date, Score, Difficulty,
 * Maze Type, Duration, Snake Length
 * - Filter/search controls
 * - Sortable by column (NFR-01)
 * - Shows only logged-in player's records (NFR-06)
 * - "No game history found" when empty
 *
 * Behavioral tests in ITC-05 (PlayerHistoryFlowTest).
 *
 * Owner: Olivier (Part 7 — History/Admin)
 */
@DisplayName("HistoryPanel — Display Logic")
class HistoryPanelTest {

    private MainFrame frame;
    private HistoryPanel panel;

    @BeforeEach
    void setUp() {
        SessionManager.getInstance().login(1, "testUser", UserRole.PLAYER);
        frame = new MainFrame();
        panel = new HistoryPanel(frame, false);
        panel.refresh();
    }

    @AfterEach
    void tearDown() {
        if (frame != null)
            frame.dispose();
        SessionManager.getInstance().logout();
    }

    @Test
    @DisplayName("HistoryPanel constructs without exception")
    void constructsWithoutError() {
        assertDoesNotThrow(() -> new HistoryPanel(frame, false));
    }

    @Test
    @DisplayName("HistoryPanel contains a JTable")
    void hasTable() {
        JTable table = findComponent(panel, JTable.class);
        assertNotNull(table);
    }

    @Test
    @DisplayName("Table has correct columns")
    void correctColumns() {
        JTable table = findComponent(panel, JTable.class);
        assertNotNull(table);
        int cols = table.getColumnCount();
        assertTrue(cols >= 6); // Date, Score, Time, Length, Difficulty, Maze Type
    }

    @Test
    @DisplayName("HistoryPanel has a Back button")
    void hasBackButton() {
        JButton backButton = findButtonByText(panel, "back");
        assertNotNull(backButton);
    }

    @Test
    @DisplayName("Empty history shows 'No game history found' message")
    void emptyHistoryMessage() {
        SessionManager.getInstance().login(99999, "ghost", UserRole.PLAYER);
        panel.refresh();

        JTable table = findComponent(panel, JTable.class);
        assertNotNull(table);
        assertEquals(0, table.getRowCount(), "Expected no history rows for unknown user");

        JLabel message = findLabelByText(panel, "No game history found.");
        assertNotNull(message);
        assertTrue(message.isVisible(), "Empty history message should be visible");
    }

    @Test
    @DisplayName("HistoryPanel has filter/search controls")
    void hasFilterControls() {
        assertNotNull(findComponent(panel, JTextField.class));
        assertNotNull(findComponent(panel, JComboBox.class));
    }

    private JButton findButtonByText(java.awt.Container parent, String text) {
        for (java.awt.Component child : parent.getComponents()) {
            if (child instanceof JButton btn) {
                if (btn.getText() != null && btn.getText().toLowerCase().contains(text.toLowerCase())) {
                    return btn;
                }
            }
            if (child instanceof java.awt.Container container) {
                JButton found = findButtonByText(container, text);
                if (found != null)
                    return found;
            }
        }
        return null;
    }

    private JLabel findLabelByText(java.awt.Container parent, String text) {
        for (java.awt.Component child : parent.getComponents()) {
            if (child instanceof JLabel label) {
                if (text.equals(label.getText()))
                    return label;
            }
            if (child instanceof java.awt.Container container) {
                JLabel found = findLabelByText(container, text);
                if (found != null)
                    return found;
            }
        }
        return null;
    }
}
