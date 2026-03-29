package snakeplus.ui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;

import snakeplus.extension.GameRecord;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import java.awt.*;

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

    // 1. Fields (top of class)
    private final MainFrame frame;
    private final boolean adminMode;
    private List<GameRecord> history = new ArrayList<>();
    private JTextField searchField;
    private JComboBox<String> diffCb, mazeCb, sortCb;
    private JButton orderBtn;
    private boolean sortAsc = false;
    private JLabel countLbl;
    private DefaultTableModel model;
    private JScrollPane tableScroll;
    private JLabel emptyLbl;

    // 2. Constructor (just stores references, sets layout)
    public HistoryPanel(MainFrame frame, boolean adminMode) {
        this.frame = frame;
        this.adminMode = adminMode;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

                // remove this when dialog is complete
        JButton back = UiHelper.primaryBtn("Back to Menu");
        back.addActionListener(e -> frame.showCard("menu"));
        add(back);
    }

    // 3. refresh() — called by MainFrame.showCard("history")
    //    loads data, then calls build()
    public void refresh() { /* ... */ }

    // 4. build() — constructs the full UI
    //    title, filters, table, back button
    private void build() { /* ... */ }

    // 5. filter() — filters/sorts the table when user interacts
    private void filter() { /* ... */ }
}