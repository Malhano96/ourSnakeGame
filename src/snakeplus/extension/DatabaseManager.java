package snakeplus.extension;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseManager — Parts 1, 2, 3 foundation.
 * This version includes ALL methods required for Part 3.
 *
 * Later parts (6–7) will extend this with saveGameRecord(), query history, etc.
 */
public class DatabaseManager {

    private Connection conn;

    /** Connect to SQLite and load schema.sql */
    public DatabaseManager(String dbPath) {
        try {
            conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            runSchema();
        } catch (Exception e) {
            throw new RuntimeException("DB connection failed", e);
        }
    }

    /** Executes schema.sql on startup */
    private void runSchema() {
        try {
            String schema = """
                CREATE TABLE IF NOT EXISTS users (
                    user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
                    username      TEXT    NOT NULL UNIQUE,
                    password_hash TEXT    NOT NULL,
                    salt          TEXT    NOT NULL,
                    role          TEXT    NOT NULL DEFAULT 'PLAYER'
                );

                CREATE TABLE IF NOT EXISTS game_records (
                    run_id         TEXT    PRIMARY KEY,
                    user_id        INTEGER NOT NULL,
                    score          INTEGER NOT NULL DEFAULT 0,
                    duration       INTEGER NOT NULL DEFAULT 0,
                    snake_length   INTEGER NOT NULL DEFAULT 0,
                    food_consumed  INTEGER NOT NULL DEFAULT 0,
                    difficulty     TEXT    NOT NULL DEFAULT 'NORMAL',
                    maze_type      TEXT    NOT NULL DEFAULT 'EMPTY',
                    timestamp      TEXT    NOT NULL,
                    move_list      TEXT,
                    FOREIGN KEY (user_id) REFERENCES users(user_id)
                );

                CREATE INDEX IF NOT EXISTS idx_game_records_user ON game_records(user_id);
            """;

            Statement st = conn.createStatement();
            st.executeUpdate(schema);
            st.close();

        } catch (Exception e) {
            throw new RuntimeException("Schema load failed", e);
        }
    }

    /* ---------------------------------------------------------
     *  PART 2 + PART 3 — USER MANAGEMENT
     * --------------------------------------------------------- */

    /** Record type for user lookup */
    public static record UserRow(
            int userID,
            String username,
            String passwordHash,
            String salt,
            UserRole role
    ) {}

    /** Create a new user (Part 2 + used by User.register) */
    public boolean createUser(String username, String hash, String salt, UserRole role) {
        String sql = "INSERT INTO users(username, password_hash, salt, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash);
            ps.setString(3, salt);
            ps.setString(4, role.name());
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Fetch user by username (Part 2 + used by User.login) */
    public UserRow getUserByUsername(String username) {
        String sql = "SELECT user_id, username, password_hash, salt, role FROM users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (!rs.next()) return null;

            return new UserRow(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    rs.getString("salt"),
                    UserRole.valueOf(rs.getString("role"))
            );

        } catch (Exception e) {
            return null;
        }
    }

    /** Admin: update a user's role (Part 3 — Administrator.setRole) */
    public boolean updateUserRole(int userID, UserRole newRole) {
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newRole.name());
            ps.setInt(2, userID);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /* ---------------------------------------------------------
     *  PART 3 — PLAYER HISTORY (Player.viewPersonalHistory)
     *  Only stubbed here; full implementation is Part 7.
     * --------------------------------------------------------- */

    public List<GameRecord> queryPlayerHistory(int userID) {
        // Part 7 will implement this fully.
        return new ArrayList<>();
    }

    /* ---------------------------------------------------------
     *  Connection getter (optional)
     * --------------------------------------------------------- */

    public Connection getConnection() {
        return conn;
    }
}
