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
 *   - Same table as HistoryPanel + Player Name column
 *   - Filter by player, difficulty, maze type, date
 *   - Only accessible when SessionManager.getCurrentRole() == ADMIN
 *   - Shows ALL records (not filtered by user)
 *
 * Behavioral tests in ITC-06 (AdminHistoryFlowTest).
 *
 * Owner: Olivier (Part 7 — History/Admin)
 */
@DisplayName("AdminPanel — Display Logic")
class AdminPanelTest {

    private MainFrame frame;
    private HistoryPanel panel;

    @BeforeEach
    void setUp() {
        SessionManager.getInstance().login(1, "adminUser", UserRole.ADMIN);
        frame = new MainFrame();
        panel = new HistoryPanel(frame, true);
    }

    @AfterEach
    void tearDown() {
        if (frame != null) frame.dispose();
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
        // TODO: JTable table = findComponent(panel, JTable.class);
        // TODO: verify one column header is "Player" or "Player Name"
        //       boolean found = false;
        //       for (int i = 0; i < table.getColumnCount(); i++) {
        //           if (table.getColumnName(i).toLowerCase().contains("player")) found = true;
        //       }
        //       assertTrue(found);
    }

    @Test
    @DisplayName("AdminPanel has a Back button")
    void hasBackButton() {
        // TODO: find JButton with "Back"
        // TODO: assertNotNull(backButton);
    }

    @Test
    @DisplayName("AdminPanel has player filter control")
    void hasPlayerFilter() {
        // TODO: find JComboBox or JTextField for player name filtering
        // TODO: assertNotNull
    }

    @Test
    @DisplayName("Empty DB shows 'No game records found'")
    void emptyDbMessage() {
        // TODO: with empty DB, render panel
        // TODO: verify empty-state message or table row count == 0
    }
}
