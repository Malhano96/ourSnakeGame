package snakeplus.ui;

import javax.swing.JButton;
import javax.swing.JPanel;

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
public class AdminPanel extends JPanel {

    public AdminPanel(MainFrame frame) {
        // TODO Part 7:
        //   JTable with same columns as HistoryPanel + Player Name column
        //   Filter by player, difficulty, maze type, date
        // TODO: consider reusing HistoryPanel and adding an "admin mode" that shows the extra column and filter options, to avoid code duplication.

        // remove this when dialog is complete
        JButton back = UiHelper.primaryBtn("Back to Menu");
        back.addActionListener(e -> frame.showCard("menu"));
        add(back);
    }
}
