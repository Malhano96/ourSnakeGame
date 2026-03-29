package snakeplus.ui;

import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Player's own score history — table with filtering and sorting.
 * A3 Section 15.3, UC-04, UC-06.
 * Owner: Part 7.
 * Test cases: TC-04, TC-12, TC-13, ITC-05
 *
 * Columns: Game ID, Date, Score, Difficulty, Maze Type, Duration, Snake Length
 * Calls DatabaseManager.queryPlayerHistory(userID) via Player.viewPersonalHistory().
 * Only shows records for the logged-in user (NFR-06).
 * Must support: sorting by column (NFR-01), search/filter, load < 3 seconds (NFR-04).
 */
public class HistoryPanel extends JPanel {

    public HistoryPanel(MainFrame frame) {
        // TODO Part 7:
        //   JTable with columns above
        //   Filter dropdowns (by difficulty, maze type, date range)
        //   Search field
        //   "Back" button → frame.showCard("menu")
        //   Load data on panel shown, not on construction
        JButton back = UiHelper.primaryBtn("Back to Menu");
        back.addActionListener(e -> frame.showCard("menu"));
        add(back);
    }
}
