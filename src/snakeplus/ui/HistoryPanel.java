package snakeplus.ui;

import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import snakeplus.extension.DatabaseManager;
import snakeplus.extension.GameRecord;
import snakeplus.extension.SessionManager;
import snakeplus.ui.UiHelper.PlaceholderTextField;
import static snakeplus.ui.UiHelper.docListener;

/**
 * Player's own score history — table with filtering and sorting.
 * A3 Section 15.3, UC-04, UC-06.
 * Owner: Part 7.
 * Test cases: TC-04, TC-12, TC-13, ITC-05
 *
 * Visual design matches the perfect reference version exactly:
 *   - Light indigo outer background  (238, 242, 255)
 *   - White card with rounded border, padding
 *   - 📊 icon + "Game History" title + "{username}'s past games" subtitle
 *   - Count label  "X of Y games"
 *   - Search field with 🔍 icon
 *   - 4 filter controls in a grid: Difficulty | Maze | Sort | Order
 *   - Scrollable JTable with alternating rows + colour badges
 *   - Empty-state label when no results
 *   - "Back to Menu" indigo button
 */
public class HistoryPanel extends JPanel {

    // Shared date formatter for display
    protected static final DateTimeFormatter DATE_FMT =
        DateTimeFormatter.ofPattern("M/d/yyyy, h:mm:ss a");

    protected final MainFrame   frame;
    private final boolean       adminMode;

    // Raw data — filled by refresh()
    protected List<GameRecord>  history = new ArrayList<>();

    // Live filter controls — recreated on every build()
    private JTextField          searchField;
    private JComboBox<String>   diffCb, mazeCb, sortCb;
    protected JComboBox<String> playerCb;   // protected so AdminPanel can access
    private JButton             orderBtn;
    private boolean             sortAsc = false;

    // Output widgets — updated by filter()
    private JLabel              countLbl;
    private DefaultTableModel   model;
    private JScrollPane         tableScroll;
    private JLabel              emptyLbl;


    private JPanel              centerPanel;

    // ── constructors ──────────────────────────────────────────────────────────

    /** Standard player history panel (adminMode = false). */
    public HistoryPanel(MainFrame frame) {
        this(frame, false);
    }

    /** Shared constructor used by AdminPanel as well. */
    public HistoryPanel(MainFrame frame, boolean adminMode) {
        this.frame     = frame;
        this.adminMode = adminMode;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
    }

    // ── lifecycle ─────────────────────────────────────────────────────────────

    /**
     * Called by MainFrame.showCard("history").
     * Loads fresh data from the DB then rebuilds the UI.
     */
    public void refresh() {
        DatabaseManager db = frame.getDb();
        if (adminMode) {
            history = db.queryGlobalHistory();
        } else {
            int uid = SessionManager.getInstance().getCurrentUserID();
            history = db.queryPlayerHistory(uid);
        }
        build();
    }

    // ── UI construction ───────────────────────────────────────────────────────

    /**
     * Builds the full UI from scratch.
     * Matches HistoryScreen.build() in the perfect reference exactly.
     */
    protected void build() {
        removeAll();

        // Outer background panel — indigo-50 tint (perfect: 238,242,255)
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UiHelper.BG_LIGHTER_BLUE);
        outer.setBorder(new EmptyBorder(20, 30, 20, 30));

        // White card
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(UiHelper.BG_LIGHT_BLUE, 1, true),
            new EmptyBorder(20, 20, 20, 20)));
        if (adminMode) {
            card.setPreferredSize(new Dimension(1000, 800));
        }

        // ── Title block ───────────────────────────────────────────────────────
        JPanel tb = new JPanel();
        tb.setBackground(Color.WHITE);
        tb.setLayout(new BoxLayout(tb, BoxLayout.Y_AXIS));

        JLabel histIcon = new JLabel(adminMode ? "\uD83D\uDC51" : "\uD83D\uDCCA", SwingConstants.CENTER);
        histIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, adminMode ? 32 : 28));
        histIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        histIcon.setBorder(new javax.swing.border.EmptyBorder(adminMode ? 8 : 12, 0, 0, 0)); // Extra top padding for emoji

        JLabel title = UiHelper.centred(adminMode ? "Admin Panel" : "Game History", 24, Font.BOLD, UiHelper.TEXT_DARK);

        String uname = SessionManager.getInstance().getCurrentUserName();
        if (uname == null) uname = "";
        JLabel sub = UiHelper.centred(adminMode ? "All Players Score History"
                                                 : uname + "'s past games",
                                       13, Font.PLAIN, UiHelper.TEXT_GRAY);

        countLbl = UiHelper.centred("", 11, Font.PLAIN, UiHelper.TEXT_GRAY);

        tb.add(histIcon);
        tb.add(Box.createVerticalStrut(2));
        tb.add(title);
        tb.add(Box.createVerticalStrut(2));
        tb.add(sub);
        tb.add(Box.createVerticalStrut(1));
        tb.add(countLbl);

        // ── Filter block ──────────────────────────────────────────────────────
        searchField = new PlaceholderTextField(
            adminMode ? "Search by player, date, score, difficulty, or maze type..."
                      : "Search by date, score, difficulty, or maze type...");

        diffCb   = UiHelper.styledCb(new String[]{"All Difficulties", "EASY", "NORMAL", "HARD"});
        mazeCb   = UiHelper.styledCb(new String[]{"All Mazes", "EMPTY", "CROSS", "OBSTACLES"});
        sortCb   = UiHelper.styledCb(new String[]{"Sort by Date", "Sort by Score",
                                                    "Sort by Time", "Sort by Length"});
        orderBtn = new JButton("\u2193 Descending");
        orderBtn.addActionListener(e -> {
            sortAsc = !sortAsc;
            orderBtn.setText(sortAsc ? "\u2191 Ascending" : "\u2193 Descending");
            filter();
        });

        // Search row with magnifier icon
        JPanel sr = new JPanel(new BorderLayout(6, 0));
        sr.setBackground(Color.WHITE);
        JLabel searchIcon = new JLabel("\uD83D\uDD0D ");
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        sr.add(searchIcon, BorderLayout.WEST);
        sr.add(searchField, BorderLayout.CENTER);

        // Admin: player filter in its own row above the main filter row
        JPanel filterBlock = new JPanel();
        filterBlock.setBackground(Color.WHITE);
        filterBlock.setLayout(new BoxLayout(filterBlock, BoxLayout.Y_AXIS));
        filterBlock.add(sr);
        filterBlock.add(Box.createVerticalStrut(8));

        if (adminMode) {
            // Build player dropdown from loaded history
            playerCb = UiHelper.styledCb(new String[]{"All Players"});
            java.util.Set<String> seen = new java.util.LinkedHashSet<>();
            for (GameRecord r : history) {
                String name = frame.getDb().getUsernameByID(r.getUserID());
                if (name != null && seen.add(name)) playerCb.addItem(name);
            }
            playerCb.addActionListener(e -> filter());

            JPanel r1 = new JPanel(new GridLayout(1, 3, 8, 0));
            r1.setBackground(Color.WHITE);
            r1.add(playerCb); r1.add(diffCb); r1.add(mazeCb);

            JPanel r2 = new JPanel(new GridLayout(1, 2, 8, 0));
            r2.setBackground(Color.WHITE);
            r2.add(sortCb); r2.add(orderBtn);

            filterBlock.add(r1);
            filterBlock.add(Box.createVerticalStrut(6));
            filterBlock.add(r2);
        } else {
            JPanel fr = new JPanel(new GridLayout(1, 4, 8, 0));
            fr.setBackground(Color.WHITE);
            fr.add(diffCb); fr.add(mazeCb); fr.add(sortCb); fr.add(orderBtn);
            filterBlock.add(fr);
        }

        // Wire listeners
        searchField.getDocument().addDocumentListener(docListener(this::filter));
        diffCb.addActionListener(e -> filter());
        mazeCb.addActionListener(e -> filter());
        sortCb.addActionListener(e -> filter());

        // ── Table ─────────────────────────────────────────────────────────────
        String[] cols = adminMode
            ? new String[]{"Player", "Date", "Score", "Time", "Length", "Difficulty", "Maze Type"}
            : new String[]{"Date",   "Score", "Time", "Length", "Difficulty", "Maze Type"};

        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table;
        if (adminMode) {
            table = UiHelper.buildAdminTable(model);
            table.setRowHeight(30);
        } else {
            table = UiHelper.buildTable(model);
        }
        table.setFillsViewportHeight(true);

        tableScroll = new JScrollPane(table);
        if (adminMode) {
            tableScroll.setPreferredSize(new Dimension(0, 700));
            tableScroll.setMinimumSize(new Dimension(0, 650));
        } else {
            tableScroll.setPreferredSize(new Dimension(0, 340));
        }
        tableScroll.setBorder(new LineBorder(UiHelper.BG_LIGHT_BLUE, 1));

        emptyLbl = new JLabel("No game history found.", SwingConstants.CENTER);
        emptyLbl.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        emptyLbl.setForeground(UiHelper.TEXT_GRAY);
        emptyLbl.setPreferredSize(new Dimension(0, 200));
        emptyLbl.setVisible(false);

        // THIS IS MY BACKUP CODE...DO NOT DELETE!!!!!!!!!!!!
        /*JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(tableScroll, BorderLayout.CENTER);
        centerPanel.add(emptyLbl,    BorderLayout.SOUTH);*/
        // THIS IS MY BACKUP CODE...DO NOT DELETE!!!!!!!!!!!!

        centerPanel = new JPanel(new CardLayout());  // Note: assigning to field, not local variable
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(tableScroll, "TABLE");
        centerPanel.add(emptyLbl, "EMPTY");






        // ── Back button ───────────────────────────────────────────────────────
        JButton back = UiHelper.primaryBtn(
            "Back to Menu",
            adminMode ? UiHelper.PURPLE : UiHelper.BTN_BLUE);
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        back.addActionListener(e -> frame.showCard("menu"));

        // ── Admin extra controls (overridden by AdminPanel) ───────────────────
        JPanel adminControls = buildAdminControls();

        // ── North block assembly ──────────────────────────────────────────────
        JPanel northBlock = new JPanel(new BorderLayout(0, 12));
        northBlock.setBackground(Color.WHITE);
        northBlock.add(tb, BorderLayout.NORTH);

        if (adminControls != null) {
            JPanel mid = new JPanel(new BorderLayout(0, 8));
            mid.setBackground(Color.WHITE);
            mid.add(adminControls, BorderLayout.NORTH);
            mid.add(filterBlock,   BorderLayout.SOUTH);
            northBlock.add(mid, BorderLayout.SOUTH);
        } else {
            northBlock.add(filterBlock, BorderLayout.SOUTH);
        }

        card.add(northBlock,  BorderLayout.NORTH);
        card.add(centerPanel, BorderLayout.CENTER);
        card.add(back,        BorderLayout.SOUTH);

        outer.add(card, BorderLayout.CENTER);
        add(outer, BorderLayout.CENTER);

        filter();
        revalidate();
        repaint();
    }

    /**
     * Override point for AdminPanel to inject its extra control buttons.
     * Returns null by default (no extra controls).
     */
    protected JPanel buildAdminControls() {
        return null;
    }

    // ── filter / sort ─────────────────────────────────────────────────────────

    /**
     * Filters and sorts {@code history} according to current control values,
     * then repopulates the table model.
     * Matches filter() logic in the perfect reference exactly.
     */
    protected void filter() {
        if (model == null) return;

        String q  = searchField  != null ? searchField.getText().toLowerCase() : "";
        String df = diffCb       != null ? (String) diffCb.getSelectedItem()   : null;
        String mf = mazeCb       != null ? (String) mazeCb.getSelectedItem()   : null;
        String sf = sortCb       != null ? (String) sortCb.getSelectedItem()   : null;
        String pf = playerCb     != null ? (String) playerCb.getSelectedItem() : null;

        List<GameRecord> f = new ArrayList<>(history);

        // Text search
        if (!q.isEmpty()) {
            f.removeIf(r -> {
                String date  = r.getTimestampStart() != null
                    ? r.getTimestampStart().format(DATE_FMT).toLowerCase() : "";
                String score = String.valueOf(r.getScore());
                String diff  = r.getDifficulty() != null
                    ? r.getDifficulty().name().toLowerCase() : "";
                String maze  = r.getMazeType() != null
                    ? r.getMazeType().name().toLowerCase() : "";
                String uname = frame.getDb().getUsernameByID(r.getUserID());
                if (uname == null) uname = "";
                return !date.contains(q) && !score.contains(q)
                    && !diff.contains(q) && !maze.contains(q)
                    && !uname.toLowerCase().contains(q);
            });
        }

        // Difficulty filter
        if (df != null && !df.startsWith("All"))
            f.removeIf(r -> r.getDifficulty() == null
                || !r.getDifficulty().name().equalsIgnoreCase(df));

        // Maze filter
        if (mf != null && !mf.startsWith("All"))
            f.removeIf(r -> r.getMazeType() == null
                || !r.getMazeType().name().equalsIgnoreCase(mf));

        // Player filter (admin only)
        if (adminMode && pf != null && !pf.startsWith("All")) {
            int selUID = frame.getDb().getUserID(pf);
            f.removeIf(r -> r.getUserID() != selUID);
        }

        // Sort
        f.sort((a, b) -> {
            int cmp = 0;
            if (sf == null || sf.equals("Sort by Date")) {
                cmp = a.getTimestampStart() != null && b.getTimestampStart() != null
                    ? a.getTimestampStart().compareTo(b.getTimestampStart()) : 0;
            } else switch (sf) {
                case "Sort by Score"  -> cmp = Integer.compare(a.getScore(),       b.getScore());
                case "Sort by Time"   -> cmp = Integer.compare(a.getDuration(),    b.getDuration());
                case "Sort by Length" -> cmp = Integer.compare(a.getSnakeLength(), b.getSnakeLength());
            }
            return sortAsc ? cmp : -cmp;
        });

        // Populate table
        model.setRowCount(0);
        for (GameRecord r : f) {
            String date = r.getTimestampStart() != null
                ? r.getTimestampStart().format(DATE_FMT) : "";
            String time = UiHelper.formatTime(r.getDuration());
            String diff = r.getDifficulty() != null
                ? UiHelper.cap(r.getDifficulty().name()) : "";
            String maze = r.getMazeType() != null
                ? UiHelper.cap(r.getMazeType().name()) : "";

            if (adminMode) {
                String uname = frame.getDb().getUsernameByID(r.getUserID());
                if (uname == null) uname = "?";
                model.addRow(new Object[]{
                    uname, date, r.getScore(), time, r.getSnakeLength(), diff, maze
                });
            } else {
                model.addRow(new Object[]{
                    date, r.getScore(), time, r.getSnakeLength(), diff, maze
                });
            }
        }

        // Count label
        if (countLbl != null)
            countLbl.setText(f.size() + " of " + history.size() + " games");

        // Empty state
        // THIS IS MY BACKUP CODE...DO NOT DELETE!!!!!!!!!!!!
        /*if (emptyLbl != null) {
            emptyLbl.setText(history.isEmpty()
                ? "No game history found."
                : "No results match your filters.");
            emptyLbl.setVisible(f.isEmpty());
        }
        if (tableScroll != null)
            tableScroll.setVisible(!f.isEmpty());*/


        // Empty state - using CardLayout
        if (emptyLbl != null && centerPanel != null) {
            emptyLbl.setText(history.isEmpty()
                ? "No game history found."
                : "No results match your filters.");
            
            CardLayout cl = (CardLayout) centerPanel.getLayout();
            if (f.isEmpty()) {
                cl.show(centerPanel, "EMPTY");
            } else {
                cl.show(centerPanel, "TABLE");
            }
        }



    }
}
