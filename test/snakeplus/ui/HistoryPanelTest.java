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
 *   - JTable with columns: Game ID, Date, Score, Difficulty,
 *     Maze Type, Duration, Snake Length
 *   - Filter/search controls
 *   - Sortable by column (NFR-01)
 *   - Shows only logged-in player's records (NFR-06)
 *   - "No game history found" when empty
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
    }

    @AfterEach
    void tearDown() {
        if (frame != null) frame.dispose();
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
        int cols = table.getColumnCount();
        assertTrue(cols >= 7); // Game ID, Date, Score, Diff, Maze, Duration, Length
        // TODO: verify column names match A3 spec
    }

    @Test
    @DisplayName("HistoryPanel has a Back button")
    void hasBackButton() {
        // TODO: find JButton with text "Back" or similar
        // TODO: assertNotNull(backButton);
    }

    @Test
    @DisplayName("Empty history shows 'No game history found' message")
    @Disabled("Remove @Disabled once HistoryPanel is implemented")
    void emptyHistoryMessage() {
        // TODO: with no records in DB, render panel
        // TODO: verify empty-state message is displayed
        //       (label text or table row count == 0)
        fail("Not yet implemented");
    }

    @Test
    @DisplayName("HistoryPanel has filter/search controls")
    @Disabled("Remove @Disabled once HistoryPanel is implemented")
    void hasFilterControls() {
        // TODO: find JComboBox or JTextField for filtering
        // TODO: assertNotNull — at least one filter control exists
        fail("Not yet implemented");
    }
}
