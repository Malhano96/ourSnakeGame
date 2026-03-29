package snakeplus.ui;

import javax.swing.*;
import java.awt.*;
import snakeplus.extension.*;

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

    @Override
    protected JPanel buildAdminControls() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row.setBackground(Color.WHITE);

        JButton roleBtn = UiHelper.primaryBtn("Manage Roles");
        roleBtn.addActionListener(e -> showRoleDialog());

        JButton configBtn = UiHelper.primaryBtn("Game Config");
        configBtn.addActionListener(e -> showConfigDialog());

        row.add(roleBtn);
        row.add(configBtn);
        return row;
    }

    private void showRoleDialog() {
        DatabaseManager db = frame.getDb();

        // Build username list from game records
        java.util.Set<String> usernames = new java.util.LinkedHashSet<>();
        for (GameRecord r : db.queryGlobalHistory()) {
            String name = db.getUsernameByID(r.getUserID());
            if (name != null) usernames.add(name);
        }

        if (usernames.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No players found.");
            return;
        }

        // Step 1: pick user (scrollable list)
        String[] userArray = usernames.toArray(new String[0]);
        int userPicked = UiHelper.listDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "👑 Manage Roles", "Select a user:",
            userArray, 0);
        if (userPicked < 0) return;

        // Step 2: pick role (radio buttons, pre-selected to current role)
        String username = userArray[userPicked];
        int uid = db.getUserID(username);
        UserRole currentRole = db.verifyStatus(username);
        int currentIdx = currentRole == UserRole.ADMIN ? 1 : 0;

        String[] roles = {"PLAYER", "ADMIN"};
        int rolePicked = UiHelper.radioDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "👑 Set Role", "Choose role for " + username + " (currently " + currentRole + "):",
            roles, currentIdx);
        if (rolePicked < 0) return;

        // Step 3: apply
        Administrator admin = new Administrator(
            SessionManager.getInstance().getCurrentUserID(),
            SessionManager.getInstance().getCurrentUserName(), "");
        boolean ok = admin.setRole(uid, UserRole.values()[rolePicked], db);
        JOptionPane.showMessageDialog(this,
            ok ? "Role updated to " + roles[rolePicked] + "." : "Failed to update role.");
    }

    private void showConfigDialog() {
        String[] options = {"1.0 (slow)", "1.5 (normal)", "2.0 (fast)"};
        int picked = UiHelper.radioDialog(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            "⚙ Game Config", "Set speed multiplier:",
            options, 1);
        if (picked >= 0) {
            double[] values = {1.0, 1.5, 2.0};
            Administrator admin = new Administrator(
                SessionManager.getInstance().getCurrentUserID(),
                SessionManager.getInstance().getCurrentUserName(), "");
            boolean ok = admin.editGameConfig("speedMultiplier", values[picked]);
            JOptionPane.showMessageDialog(this,
                ok ? "Config updated." : "Invalid configuration.");
        }
    }
}