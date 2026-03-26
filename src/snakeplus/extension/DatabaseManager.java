package snakeplus.extension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

/**
 * All database operations in one class.
 * Combines A3 Section 14.3: PlayerDBLayer + GameRecordDBLayer + DatabaseConnectionManager.
 * Owner: Part 1 (connection + schema), Part 2 (user methods), Part 6/7 (game record methods).
 *
 * Test cases: TC-09, TC-10, TC-12 to TC-15, ITC-08
 */
public class DatabaseManager {

    private Connection connection;
    private String dbPath;

    public DatabaseManager(String dbPath) {
        this.dbPath = dbPath;
        // TODO Part 1: open connection, run schema.sql if tables don't exist
    }

    // --- Connection lifecycle (Part 1) ---

    /** A3 Issue 6: verify DB file is accessible. */
    public boolean checkConnection() {
        // TODO Part 1
        return false;
    }

    /** A3 Issue 6: restore a lost connection. */
    public boolean reconnect() {
        // TODO Part 1
        return false;
    }

    public void close() {
        // TODO Part 1
    }

    // --- User operations (Part 2) ---

    /** A3 Section 14.3: confirm username/password match. TC-09, TC-10. */
    public boolean verifyUser(String username, String passwordHash) {
        // TODO Part 2
        return false;
    }

    /** A3 Section 14.3: return role for a verified user. */
    public UserRole verifyStatus(String username) {
        // TODO Part 2
        return UserRole.PLAYER;
    }

    /** A3 Issue 3: check if username is taken. */
    public boolean checkUsernameExists(String username) {
        // TODO Part 2
        return false;
    }

    /** Insert new user. Returns userID or -1 on failure. */
    public int createUser(String username, String passwordHash, String salt, UserRole role) {
        // TODO Part 2
        return -1;
    }

    /** A3 Section 14.1: admin changes a user's role. */
    public boolean updateRole(int userID, UserRole newRole) {
        // TODO Part 2
        return false;
    }

    /** Get userID by username. Returns -1 if not found. */
    public int getUserID(String username) {
        // TODO Part 2
        return -1;
    }

    /** Get salt for a username (needed to verify password). */
    public String getSalt(String username) {
        // TODO Part 2
        return null;
    }

    // --- Game record operations (Part 6 write, Part 7 read) ---

    /** A3 Section 14.3: persist a completed game. TC-27, ITC-04. */
    public boolean saveGameRecord(GameRecord record) {
        // TODO Part 6
        return false;
    }

    /** A3 Section 14.3: player's own history. TC-12, TC-13, ITC-05. */
    public List<GameRecord> queryPlayerHistory(int userID) {
        // TODO Part 7
        return List.of();
    }

    /** A3 Section 14.3: all records (admin). TC-14, TC-15, ITC-06. */
    public List<GameRecord> queryGlobalHistory() {
        // TODO Part 7
        return List.of();
    }
}
