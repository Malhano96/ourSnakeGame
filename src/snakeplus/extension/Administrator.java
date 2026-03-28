package snakeplus.extension;

import java.util.List;

/**
 * Administrator subclass of User.
 * A3 Section 14.1.
 * Owner: Part 3.
 * Test cases: TC-07, TC-08
 */
public class Administrator extends User {

    public Administrator(int userID, String userName, String passwordHash) {
        super(userID, userName, passwordHash);
    }

    /** Change another user's role. TC-07.
     *  A3 spec: non-admin caller must be denied. */
    public boolean setRole(int targetUserID, UserRole role, DatabaseManager db) {
        // Verify caller is admin via SessionManager
        if (SessionManager.getInstance().getCurrentRole() != UserRole.ADMIN) {
            return false;
        }
        return db.updateRole(targetUserID, role);
    }

    /** Modify a game config parameter. TC-08.
     *  A3 spec: invalid key returns false, zero/negative rejected. */
    public boolean editGameConfig(String key, Object value) {
        // Part 3 requirement: stub only, no real config system
        if (key == null) return false;
 
        // Only known keys are accepted
        if (!key.equals("speedMultiplier")) return false;
 
        // Validate numeric values: must be positive
        if (value instanceof Number) {
            double v = ((Number) value).doubleValue();
            if (v <= 0.0) return false;
        }
 
        // TODO: Config accepted (no persistent storage for now)
        return true;
    }

    /** A3 Section 14.1: test helper for invincibility mode. */
    public void setInvincibilityForTest(int targetUserID, boolean enabled) {
        // TODO: No real implementation needed for current scope
    }
 
    /** Fetch all players' game records. ITC-06. */
    public List<GameRecord> viewGlobalHistory(DatabaseManager db) {
        return db.queryGlobalHistory();
    }
}
