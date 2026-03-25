

/**
 * Administrator subclass of User.
 * A3 Section 14.1.
 * Owner: Part 3.
 * Test cases: TC-07, TC-08
 */
package snakeplus.extension;

import java.util.List;

public class Administrator extends User {

    public Administrator(int userID, String userName, String passwordHash) {
        super(userID, userName, passwordHash);
    }

    public boolean setRole(int targetUserID, UserRole newRole, DatabaseManager db) {
        return db.updateUserRole(targetUserID, newRole);
    }

    public boolean editGameConfig(String key, String value, GameDataManager gdm) {
        return gdm.updateConfig(key, value);
    }

    public List<GameRecord> viewGlobalHistory(DatabaseManager db) {
        return db.queryGlobalHistory();
    }
}
