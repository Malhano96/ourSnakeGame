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
import snakeplus.extension.SessionManager;
import snakeplus.ui.UiHelper.PlaceholderTextField;
import static snakeplus.ui.UiHelper.docListener;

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
    protected final MainFrame frame;
    private final boolean adminMode;
    private List<GameRecord> history = new ArrayList<>();
    private JTextField searchField;
    private JComboBox<String> diffCb, mazeCb, sortCb, playerCb;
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
        build();
    }

    // 3. refresh() — called by MainFrame.showCard("history")
    //    loads data, then calls build()
    public void refresh() { 
        int userID = SessionManager.getInstance().getCurrentUserID();
        if (adminMode) {
            history = frame.getDb().queryGlobalHistory();
        } else {
            history = frame.getDb().queryPlayerHistory(userID);
        }
        build();
    }

    // 4. build() — constructs the full UI
    //    title, filters, table, back button
    private void build() {
        removeAll();
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(UiHelper.BG_LIGHT_PURPLE);
        outer.setBorder(new EmptyBorder(20,30,20,30));

        JPanel card = new JPanel(new BorderLayout(0,12));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(new LineBorder(UiHelper.GRAY_BORDER,1,true), new EmptyBorder(20,20,20,20)));

        // Title block
        JPanel titleBlock = new JPanel();
        titleBlock.setBackground(Color.WHITE);
        titleBlock.setLayout(new BoxLayout(titleBlock,BoxLayout.Y_AXIS));
        JLabel histIcon = UiHelper.centred("\uD83D\uDCCA", 28, Font.PLAIN, Color.BLACK);
        JLabel title = UiHelper.centred("Game History", 24, Font.BOLD, new Color(30,41,59));
        String userName;
        if (SessionManager.getInstance().getCurrentUserName() != null) {
            userName = SessionManager.getInstance().getCurrentUserName();
        } else {
            userName = "";
        }
        JLabel sub = UiHelper.centred(userName+"'s past games", 13, Font.PLAIN, UiHelper.TEXT_GRAY);
        countLbl = UiHelper.centred("", 11, Font.PLAIN, UiHelper.TEXT_GRAY);
        titleBlock.add(histIcon);
        titleBlock.add(Box.createVerticalStrut(2));
        titleBlock.add(title); 
        titleBlock.add(Box.createVerticalStrut(2)); 
        titleBlock.add(sub); 
        titleBlock.add(countLbl);

        // Filter block
        searchField = new PlaceholderTextField("Search by date, score, difficulty, or maze type...");

        diffCb = UiHelper.styledCb(new String[]{"All Difficulties","easy","normal","hard"});
        mazeCb = UiHelper.styledCb(new String[]{"All Mazes","empty","obstacles"});
        sortCb = UiHelper.styledCb(new String[]{"Sort by Date","Sort by Score","Sort by Time","Sort by Length"});
        orderBtn = new JButton("\u2193 Descending");
        UiHelper.styleOrderBtn(orderBtn);
        orderBtn.addActionListener(e->{ sortAsc=!sortAsc; orderBtn.setText(sortAsc?"\u2191 Ascending":"\u2193 Descending"); filter(); });

        JPanel sr = new JPanel(new BorderLayout(6,0)); sr.setBackground(Color.WHITE);
        JLabel searchIcon = new JLabel("\uD83D\uDD0D "); searchIcon.setFont(new Font("Segoe UI Emoji",Font.PLAIN,14));
        sr.add(searchIcon,BorderLayout.WEST); sr.add(searchField,BorderLayout.CENTER);

        JPanel fr = new JPanel(new GridLayout(1,4,8,0)); fr.setBackground(Color.WHITE);
        fr.add(diffCb); fr.add(mazeCb); fr.add(sortCb); fr.add(orderBtn);

        if (adminMode) {
            playerCb = UiHelper.styledCb(new String[]{"All Players"});
            // Populate with distinct usernames from history
            java.util.Set<String> seen = new java.util.LinkedHashSet<>();
            for (GameRecord r : history) {
                // Look up username by userID
                String name = frame.getDb().getUsernameByID(r.getUserID());
                if (name != null && seen.add(name)) playerCb.addItem(name);
            }
            playerCb.addActionListener(e -> filter());
            fr.add(playerCb, 0);  // insert as first dropdown
        }

        JPanel filterBlock = new JPanel(); filterBlock.setBackground(Color.WHITE); filterBlock.setLayout(new BoxLayout(filterBlock,BoxLayout.Y_AXIS));
        filterBlock.add(sr); filterBlock.add(Box.createVerticalStrut(8)); filterBlock.add(fr);

        searchField.getDocument().addDocumentListener(docListener(()->filter()));
        diffCb.addActionListener(e->filter()); mazeCb.addActionListener(e->filter()); sortCb.addActionListener(e->filter());

        // Table block
        String[] cols = {"Game ID","Date","Score","Difficulty","Maze Type","Duration","Length"};
        model = new DefaultTableModel(cols,0){ @Override public boolean isCellEditable(int r,int c){return false;} };
        JTable table = UiHelper.buildTable(model);
        tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new LineBorder(new Color(226,232,240),1));

        emptyLbl = new JLabel("No game history found.", SwingConstants.CENTER);
        emptyLbl.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        emptyLbl.setForeground(UiHelper.TEXT_GRAY);
        emptyLbl.setPreferredSize(new Dimension(0, 200));
        emptyLbl.setVisible(false);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(tableScroll, BorderLayout.CENTER);
        centerPanel.add(emptyLbl,    BorderLayout.SOUTH);

        JButton back = UiHelper.primaryBtn("Back to Menu", UiHelper.BTN_BLUE);
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        back.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        back.addActionListener(e->frame.showCard("menu"));

        JPanel northBlock = new JPanel(new BorderLayout(0,12));
        northBlock.setBackground(Color.WHITE);
        northBlock.add(titleBlock, BorderLayout.NORTH);
        JPanel adminControls = buildAdminControls();
        if (adminControls != null) {
            JPanel mid = new JPanel(new BorderLayout(0,12));
            mid.setBackground(Color.WHITE);
            mid.add(adminControls, BorderLayout.NORTH);
            mid.add(filterBlock, BorderLayout.SOUTH);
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


    /** Override in AdminPanel to add extra controls. */
    protected JPanel buildAdminControls() {
        return null;
    }
    
    // 5. filter() — filters/sorts the table when user interacts
    private void filter() {
        // 1. Get current filter values from UI controls
        String searchText  = searchField.getText().toLowerCase();           // search text
        String difficultyField = (String)diffCb.getSelectedItem();          // "All Difficulties" or "easy" etc
        String mazeField = (String)mazeCb.getSelectedItem();                // "All Mazes" or "obstacles"
        String sortField = (String)sortCb.getSelectedItem();                // "Sort by Score" etc

        // 2. Start with full history, remove non-matches
        List<GameRecord> f = new ArrayList<>(history);
        if (!searchText.isEmpty()) f.removeIf(r -> !r.getTimestampStart().toString().toLowerCase().contains(searchText) && !String.valueOf(r.getScore()).contains(searchText) && !r.getDifficulty().name().toLowerCase().contains(searchText) && !r.getMazeType().name().toLowerCase().contains(searchText));

        if (difficultyField != null && !difficultyField.startsWith("All"))
            f.removeIf(r -> !r.getDifficulty().name().equalsIgnoreCase(difficultyField));
        if (mazeField != null && !mazeField.startsWith("All"))
            f.removeIf(r -> !r.getMazeType().name().equalsIgnoreCase(mazeField));
        if (adminMode && playerCb != null) {
            String pf = (String) playerCb.getSelectedItem();
            if (pf != null && !pf.startsWith("All")) {
                int selectedUID = frame.getDb().getUserID(pf);
                f.removeIf(r -> r.getUserID() != selectedUID);
            }
        }

        // 3. Sort
        int col = switch(sortField) {
            case "Sort by Score" -> 1;
            case "Sort by Time" -> 2;
            case "Sort by Length" -> 3;
            default -> 0; // Sort by Date
        };
        final int sortCol = col;
        f.sort((a, b) -> {
            int cmp = 0;
            if (sortCol == 0) cmp = a.getTimestampStart().compareTo(b.getTimestampStart());
            else if (sortCol == 1) cmp = Integer.compare(a.getScore(), b.getScore());
            else if (sortCol == 2) cmp = Integer.compare(a.getDuration(), b.getDuration());
            else if (sortCol == 3) cmp = Integer.compare(a.getSnakeLength(), b.getSnakeLength());
            return sortAsc ? cmp : -cmp;
        });

        // 4. Repopulate table
        model.setRowCount(0);
        for (GameRecord r : f) model.addRow(new Object[]{
            r.getRunID(),
            r.getTimestampStart(),
            r.getScore(),
            r.getDifficulty().name(),
            r.getMazeType().name(),
            r.getDuration(),
            r.getSnakeLength()
        });

        // 5. Update count label and empty state
        countLbl.setText(f.size() + " of " + history.size() + " games");
        emptyLbl.setVisible(f.isEmpty());
        tableScroll.setVisible(!f.isEmpty());
    }


/*          

Old (String[])  New (GameRecord)
r[0]            (date)r.getTimestampStart().toString()
r[1]            (score)String.valueOf(r.getScore())
r[2]            (difficulty)r.getDifficulty().name()
r[3]            (maze)r.getMazeType().name()
r[4]            (duration)String.valueOf(r.getDuration())
r[5]            (length)String.valueOf(r.getSnakeLength())



            if (model==null) return;
            String s  = searchField!=null?searchField.getText().toLowerCase():"";
            String df = diffCb!=null?(String)diffCb.getSelectedItem():null;
            String mf = mazeCb!=null?(String)mazeCb.getSelectedItem():null;
            String sf = sortCb!=null?(String)sortCb.getSelectedItem():null;
            List<String[]> f = new ArrayList<>(history);
            if (!s.isEmpty()) f.removeIf(r->!r[0].toLowerCase().contains(s)&&!r[1].contains(s)&&!r[2].toLowerCase().contains(s)&&!r[3].toLowerCase().contains(s));
            if (df!=null&&!df.startsWith("All")) f.removeIf(r->!r[2].equals(df));
            if (mf!=null&&!mf.startsWith("All")) f.removeIf(r->!r[3].equals(mf));
            int col=sf==null?-1:switch(sf){case "Sort by Score"->1;case "Sort by Time"->4;case "Sort by Length"->5;default->-1;};
            f.sort((a,b)->{ int c2=(col==-1)?a[0].compareTo(b[0]):Integer.compare(safeInt(a[col]),safeInt(b[col])); return sortAsc?c2:-c2; });
            model.setRowCount(0);
            for (String[] r:f) model.addRow(new Object[]{r[0],r[1],formatTime(safeInt(r[4])),r[5],r[2],r[3]});
            if (countLbl!=null) countLbl.setText(f.size()+" of "+history.size()+" games");
            boolean isEmpty = f.isEmpty();
            if (emptyLbl != null) {
                emptyLbl.setText(history.isEmpty() ? "No game history found." : "No results match your filters.");
                emptyLbl.setVisible(isEmpty);
            }
            if (tableScroll != null) tableScroll.setVisible(!isEmpty);
*/



}