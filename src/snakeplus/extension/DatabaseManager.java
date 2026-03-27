package snakeplus.extension;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

    // mock
    private boolean connected;
    // mock


    public DatabaseManager(String dbPath) {
        this.dbPath = dbPath;
        // TODO Part 1: open connection, run schema.sql if tables don't exist
        
        // MOCK while waiting  for it
        this.connected = true;
        // mock
    }

    // --- Connection lifecycle (Part 1) ---

    /** A3 Issue 6: verify DB file is accessible. */
    public boolean checkConnection() {
        // TODO Part 1

        // mock
        return connected;
        // mock;
    }

    /** A3 Issue 6: restore a lost connection. */
    public boolean reconnect() {
        // TODO Part 1

        // mock
        connected = true;
        return true;
        // mock
    }

    public void close() {
        // TODO Part 1
        // mock
        connected = false;
        // mock
    }

    // --- User operations (Part 2) ---

    /** A3 Section 14.3: confirm username/password match. TC-09, TC-10. */
    public boolean verifyUser(String username, String passwordHash) {
        String sql = "SELECT password_hash FROM users WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("password_hash").equals(passwordHash);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error verifying user: " + e.getMessage());
        }
        return false;
    }

    /** A3 Section 14.3: return role for a verified user. */
    public UserRole verifyStatus(String username) {
        String sql = "SELECT role FROM users WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return UserRole.valueOf(rs.getString("role"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error verifying status: " + e.getMessage());
        }
        return UserRole.PLAYER;
    }

    /** A3 Issue 3: check if username is taken. */
    public boolean checkUsernameExists(String username) {
        String sql = "SELECT 1 FROM users WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
        }
        return false;
    }

    /** Insert new user. Returns userID or -1 on failure. */
    public int createUser(String username, String passwordHash, String salt, UserRole role) {
        String sql = "INSERT INTO users (userName, password_hash, salt, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            pstmt.setString(3, salt);
            pstmt.setString(4, role.name());
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
        }
        return -1;
    }

    /** A3 Section 14.1: admin changes a user's role. */
    public boolean updateRole(int userID, UserRole newRole) {
        String sql = "UPDATE users SET role = ? WHERE userID = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, newRole.name());
            pstmt.setInt(2, userID);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating role: " + e.getMessage());
        }
        return false;
    }

    /** Get userID by username. Returns -1 if not found. */
    public int getUserID(String username) {
        String sql = "SELECT userID FROM users WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("userID");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting user ID: " + e.getMessage());
        }
        return -1;
    }

    /** Get salt for a username (needed to verify password). */
    public String getSalt(String username) {
        String sql = "SELECT salt FROM users WHERE userName = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("salt");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting salt: " + e.getMessage());
        }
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
