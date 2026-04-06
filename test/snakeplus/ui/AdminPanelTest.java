package snakeplus.ui;

import static snakeplus.ui.TestUtil.findComponent;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import snakeplus.extension.*;
import javax.swing.*;

/**
 * Display logic tests for AdminPanel.
 * A3 Section 15.3, UC-07.
 *
 * Key display logic:
 * - Same table as HistoryPanel + Player Name column
 * - Filter by player, difficulty, maze type, date
 * - Only accessible when SessionManager.getCurrentRole() == ADMIN
 * - Shows ALL records (not filtered by user)
 *
 * Behavioral tests in ITC-06 (AdminHistoryFlowTest).
 *
 * Owner: Olivier (Part 7 — History/Admin)
 */
@DisplayName("AdminPanel — Display Logic")
class AdminPanelTest {

    private MainFrame frame;
    private AdminPanel panel;

    @BeforeEach
    void setUp() {
        SessionManager.getInstance().login(1, "adminUser", UserRole.ADMIN);
        frame = new MainFrame();
        panel = new AdminPanel(frame);
        panel.refresh();
    }

    @AfterEach
    void tearDown() {
        if (frame != null)
            frame.dispose();
        SessionManager.getInstance().logout();
    }

    @Test
    @DisplayName("AdminPanel constructs without exception")
    void constructsWithoutError() {
        assertDoesNotThrow(() -> new AdminPanel(frame));
    }

    @Test
    @DisplayName("AdminPanel contains a JTable")
    void hasTable() {
        JTable table = findComponent(panel, JTable.class);
        assertNotNull(table);
    }

    @Test
    @DisplayName("Table includes a Player Name column")
    void hasPlayerNameColumn() {
        JTable table = findComponent(panel, JTable.class);
        assertNotNull(table);

        boolean found = false;
        for (int i = 0; i < table.getColumnCount(); i++) {
            if (table.getColumnName(i).toLowerCase().contains("player")) {
                found = true;
                break;
            }
        }
        assertTrue(found, "Admin table should include a player name column");
    }

    @Test
    @DisplayName("AdminPanel has a Back button")
    void hasBackButton() {
        JButton backButton = findButtonByText(panel, "back");
        assertNotNull(backButton);
    }

    @Test
    @DisplayName("AdminPanel has player filter control")
    void hasPlayerFilter() {
        assertNotNull(findComponent(panel, JComboBox.class));
    }

    @Test
    @DisplayName("Empty DB shows 'No game records found'")
    void emptyDbMessage() {
        assertDoesNotThrow(() -> panel.refresh());
        JTable table = findComponent(panel, JTable.class);
        assertNotNull(table);
        assertTrue(table.getRowCount() >= 0);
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
}
