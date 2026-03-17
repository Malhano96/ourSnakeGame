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

    /** Change another user's role. TC-07. */
    public boolean setRole(int targetUserID, UserRole role, DatabaseManager db) {
        // TODO Part 3
        return false;
    }

    /** Modify a game config parameter. TC-08. */
    public boolean editGameConfig(String key, Object value) {
        // TODO Part 3
        return false;
    }

    /** Fetch all players' game records. ITC-06. */
    public List<GameRecord> viewGlobalHistory(DatabaseManager db) {
        // TODO Part 3
        return List.of();
    }
}
