package snakeplus.ui;

/**
 * Admin view — all players' game history with filtering.
 * A3 Section 15.3, UC-07.
 * Owner: Part 7.
 * Test cases: TC-14, TC-15, ITC-06
 *
 * Same table layout as HistoryPanel but shows ALL records.
 * Calls DatabaseManager.queryGlobalHistory() via Administrator.viewGlobalHistory().
 * Additional filter: by player name/ID.
 * Only accessible when SessionManager.getCurrentRole() == ADMIN.
 */
public class AdminPanel extends HistoryPanel {
    public AdminPanel(MainFrame frame) {
        super(frame, true);
    }
}
