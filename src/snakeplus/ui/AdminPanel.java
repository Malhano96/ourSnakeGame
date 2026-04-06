package snakeplus.ui;

import java.awt.*;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import snakeplus.extension.Administrator;
import snakeplus.extension.DatabaseManager;
import snakeplus.extension.GameRecord;
import snakeplus.extension.SessionManager;
import snakeplus.extension.UserRole;

/**
 * Admin view — all players' game history with stats, filtering, and role
 * management.
 * A3 Section 15.3, UC-07.
 * Owner: Part 7.
 * Test cases: TC-14, TC-15, ITC-06
 *
 * Visual design matches the perfect reference version exactly:
 * - Light purple outer background (245, 240, 255)
 * - White card with rounded border
 * - 👑 icon + "Admin Panel" + "All Players Score History"
 * - Three stat tiles: Total Players | Total Games | Highest Score
 * - Filters: search | Player | Difficulty | Maze | Sort | Order
 * - Same styled table as HistoryPanel but with added "Player" column (purple,
 * 👤)
 * - "Manage Roles" + "Game Config" admin action buttons
 * - "Back to Menu" purple button
 *
 * Extends HistoryPanel (adminMode = true) so all filter/sort/table logic is
 * shared.
 * This class overrides:
 * - build() — adds stat tiles and purple outer background
 * - buildAdminControls() — adds action buttons row
 */
public class AdminPanel extends HistoryPanel {

    // Stat tile value labels — updated by refresh()
    private JLabel totalPlayersLbl, totalGamesLbl, highScoreLbl;

    public AdminPanel(MainFrame frame) {
        super(frame, true); // adminMode = true
    }

    // ── lifecycle ─────────────────────────────────────────────────────────────

    /**
     * Overrides HistoryPanel.refresh() to additionally compute stat values
     * before calling build().
     */
    @Override
    public void refresh() {
        // Load all records from DB
        history = frame.getDb().queryGlobalHistory();
        build();
    }

    // ── UI construction ───────────────────────────────────────────────────────

    /**
     * Overrides HistoryPanel.build() to swap the outer background to
     * light-purple and inject the stat-tiles block above the filters.
     * Everything else delegates to super.build().
     */
    @Override
    protected void build() {
        // Let HistoryPanel lay out the card (title, filters, table, back button)
        super.build();

        // HistoryPanel.build() puts everything inside an outer panel with
        // the indigo-50 background. We need to change it to light purple for admin.
        // The outer panel is the one direct child of this JPanel.
        if (getComponentCount() > 0 && getComponent(0) instanceof JPanel outer) {
            outer.setBackground(UiHelper.BG_LIGHT_PURPLE);
        }
    }

    // ── admin controls (stat tiles + action buttons) ──────────────────────────

    /**
     * Called by HistoryPanel.build() to inject the admin-specific controls
     * above the filter bar. Returns a panel containing:
     * - Stat tiles (Total Players, Total Games, Highest Score)
     * - Action buttons (Manage Roles, Game Config)
     */
    @Override
    protected JPanel buildAdminControls() {
        JPanel wrapper = new JPanel();
        wrapper.setBackground(Color.WHITE);
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));

        // ── Stat tiles ────────────────────────────────────────────────────────
        // Compute values from the snapshot already loaded into history
        Set<Integer> playerIDs = new LinkedHashSet<>();
        int highScore = 0;
        for (GameRecord r : history) {
            playerIDs.add(r.getUserID());
            if (r.getScore() > highScore)
                highScore = r.getScore();
        }

        JPanel stats = new JPanel(new GridLayout(1, 3, 12, 0));
        stats.setBackground(Color.WHITE);
        totalPlayersLbl = statTile(stats, "Total Players",
                String.valueOf(playerIDs.size()),
                UiHelper.BG_LIGHTER_BLUE, UiHelper.BLUE);
        totalGamesLbl = statTile(stats, "Total Games",
                String.valueOf(history.size()),
                UiHelper.BG_LIGHTER_GREEN, UiHelper.GREEN);
        highScoreLbl = statTile(stats, "Highest Score",
                String.valueOf(highScore),
                UiHelper.BG_LIGHTER_PURPLE, UiHelper.PURPLE);

        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        wrapper.add(stats);
        wrapper.add(Box.createVerticalStrut(12));

        // ── Action buttons ────────────────────────────────────────────────────
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionRow.setBackground(Color.WHITE);

        JButton roleBtn = UiHelper.primaryBtn("👑 Manage Roles", UiHelper.PURPLE);
        roleBtn.addActionListener(e -> showRoleDialog());

        JButton configBtn = UiHelper.primaryBtn("⚙ Game Config", UiHelper.GRAY);
        configBtn.addActionListener(e -> showConfigDialog());

        actionRow.add(roleBtn);
        actionRow.add(configBtn);
        wrapper.add(actionRow);

        return wrapper;
    }

    // ── admin action dialogs ──────────────────────────────────────────────────

    /**
     * Manage Roles dialog — lets admin pick a player and assign PLAYER or ADMIN
     * role.
     * Uses UiHelper.listDialog() then UiHelper.radioDialog() for clean UX.
     */
    private void showRoleDialog() {
        DatabaseManager db = frame.getDb();

        // Collect distinct usernames from the current history snapshot
        Set<String> usernames = new LinkedHashSet<>();
        for (GameRecord r : history) {
            String name = db.getUsernameByID(r.getUserID());
            if (name != null)
                usernames.add(name);
        }
        if (usernames.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No players found.");
            return;
        }

        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        String[] userArray = usernames.toArray(new String[0]);

        // Step 1: pick user from scrollable list
        int userPicked = UiHelper.listDialog(owner,
                "\uD83D\uDC51 Manage Roles", "Select a user:", userArray, 0);
        if (userPicked < 0)
            return;

        // Step 2: pick role (pre-selected to current role)
        String username = userArray[userPicked];
        int uid = db.getUserID(username);
        UserRole current = db.verifyStatus(username);
        int currentIdx = current == UserRole.ADMIN ? 1 : 0;

        String[] roles = { "PLAYER", "ADMIN" };
        int rolePicked = UiHelper.radioDialog(owner,
                "\uD83D\uDC51 Set Role",
                "Choose role for " + username + " (currently " + current + "):",
                roles, currentIdx);
        if (rolePicked < 0)
            return;

        // Step 3: apply via Administrator.setRole()
        Administrator admin = new Administrator(
                SessionManager.getInstance().getCurrentUserID(),
                SessionManager.getInstance().getCurrentUserName(), "");
        boolean ok = admin.setRole(uid, UserRole.values()[rolePicked], db);
        JOptionPane.showMessageDialog(this,
                ok ? "Role updated to " + roles[rolePicked] + "."
                        : "Failed to update role.");
    }

    /**
     * Game Config dialog — lets admin adjust the speed multiplier setting.
     */
    private void showConfigDialog() {
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        String[] opts = { "1.0 \u2014 Slow", "1.5 \u2014 Normal", "2.0 \u2014 Fast" };
        int picked = UiHelper.radioDialog(owner,
                "\u2699 Game Config", "Set global speed multiplier:", opts, 1);
        if (picked < 0)
            return;

        double[] values = { 1.0, 1.5, 2.0 };
        Administrator admin = new Administrator(
                SessionManager.getInstance().getCurrentUserID(),
                SessionManager.getInstance().getCurrentUserName(), "");
        boolean ok = admin.editGameConfig("speedMultiplier", values[picked]);
        JOptionPane.showMessageDialog(this,
                ok ? "Config updated." : "Invalid configuration.");
    }

    // ── stat tile factory ─────────────────────────────────────────────────────

    /**
     * Creates one coloured stat tile and adds it to {@code parent}.
     * Returns the value JLabel so it can be updated later.
     * Matches AdminScreen.statTile() in the perfect reference exactly.
     */
    private JLabel statTile(JPanel parent, String header, String value,
            Color bg, Color fg) {
        JPanel tile = new JPanel();
        tile.setBackground(bg);
        tile.setBorder(new EmptyBorder(12, 12, 12, 12));
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));

        JLabel valLbl = new JLabel(value, SwingConstants.CENTER);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valLbl.setForeground(fg);
        valLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel hdrLbl = new JLabel(header, SwingConstants.CENTER);
        hdrLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hdrLbl.setForeground(UiHelper.TEXT_GRAY);
        hdrLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        tile.add(valLbl);
        tile.add(hdrLbl);
        parent.add(tile);
        return valLbl;
    }
}
