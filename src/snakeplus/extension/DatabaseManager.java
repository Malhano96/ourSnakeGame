package snakeplus.extension;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * All database operations in one class.
 * Combines A3 Section 14.3: PlayerDBLayer + GameRecordDBLayer +
 * DatabaseConnectionManager.
 * Owner: Part 1 (connection + schema), Part 2 (user methods), Part 6/7 (game
 * record methods).
 *
 * Test cases: TC-09, TC-10, TC-12 to TC-15, ITC-08
 */
public class DatabaseManager {

    private Connection connection;
    private String dbPath;

    public DatabaseManager(String dbPath) {
        this.dbPath = dbPath;
        connect();
        if (isConnected()) {
            initSchema();
        }
    }

    // --- Connection lifecycle (Part 1) ---

    /** A3 Issue 6: verify DB file is accessible. */
    private void connect() {
        try {
            Class.forName("org.sqlite.JDBC");
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] SQLite JDBC driver not found.");
            throw new RuntimeException("SQLite JDBC driver not found. Check lib folder and filename.", e);
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
            throw new RuntimeException("Failed to connect to database.", e);
        }
    }

    private boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean checkConnection() {
        return isConnected();
    }

    /** A3 Issue 6: restore a lost connection. */
    public boolean reconnect() {
        close();
        connect();
        return isConnected();
    }

    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error closing: " + e.getMessage());
        }
        connection = null;
    }

    private void initSchema() {
        // Column names match schema.sql + timestamp_end for Design Change
        String createUsers = """
                CREATE TABLE IF NOT EXISTS users (
                    user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
                    username      TEXT    NOT NULL UNIQUE,
                    password_hash TEXT    NOT NULL,
                    salt          TEXT    NOT NULL,
                    role          TEXT    NOT NULL DEFAULT 'PLAYER'
                )""";
        String createGames = """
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
                    timestamp_end  TEXT,
                    move_list      TEXT,
                    FOREIGN KEY (user_id) REFERENCES users(user_id)
                )""";
        String createIndex = "CREATE INDEX IF NOT EXISTS idx_game_records_user ON game_records(user_id)";
        try (Statement st = connection.createStatement()) {
            st.execute(createUsers);
            st.execute(createGames);
            st.execute(createIndex);

            // NEW: Migrate old RANDOM values to OBSTACLES
            st.execute("UPDATE game_records SET maze_type = 'OBSTACLES' WHERE maze_type = 'RANDOM'");

        } catch (SQLException e) {
            System.err.println("[DB] Schema init error: " + e.getMessage());
        }
    }

    // --- User operations (Part 2) ---

    /** A3 Section 14.3: confirm username/password match. TC-09, TC-10. */
    public boolean verifyUser(String username, String passwordHash) {
        if (!isConnected() || username == null || passwordHash == null)
            return false;
        if (username.isEmpty() || passwordHash.isEmpty())
            return false;
        String sql = "SELECT password_hash FROM users WHERE username = ?";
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
        if (!isConnected())
            return null;
        String sql = "SELECT role FROM users WHERE username = ?";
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
        return null;
    }

    public boolean checkUsernameExists(String username) {
        if (!isConnected())
            return false;
        String sql = "SELECT 1 FROM users WHERE username = ?";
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
        if (!isConnected())
            return -1;
        if (checkUsernameExists(username))
            return -1;
        String sql = "INSERT INTO users (username, password_hash, salt, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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

    public boolean updateRole(int userID, UserRole newRole) {
        if (!isConnected())
            return false;
        String sql = "UPDATE users SET role = ? WHERE user_id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, newRole.name());
            pstmt.setInt(2, userID);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating role: " + e.getMessage());
        }
        return false;
    }

    public int getUserID(String username) {
        if (!isConnected())
            return -1;
        String sql = "SELECT user_id FROM users WHERE username = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting user ID: " + e.getMessage());
        }
        return -1;
    }

    // Had to add this method to get username by ID for the admin view. Not in A3
    // but seems necessary.
    // Change documented in the project deliverable.
    public String getUsernameByID(int userID) {
        if (!isConnected())
            return null;
        String sql = "SELECT username FROM users WHERE user_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, userID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getString("username");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error getting username: " + e.getMessage());
        }
        return null;
    }

    public String getSalt(String username) {
        if (!isConnected())
            return null;
        String sql = "SELECT salt FROM users WHERE username = ?";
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
        if (!isConnected() || record == null)
            return false;
        String sql = """
                INSERT INTO game_records
                    (run_id, user_id, score, duration, snake_length, food_consumed,
                     difficulty, maze_type, timestamp, timestamp_end, move_list)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, record.getRunID());
            ps.setInt(2, record.getUserID());
            ps.setInt(3, record.getScore());
            ps.setInt(4, record.getDuration());
            ps.setInt(5, record.getSnakeLength());
            ps.setInt(6, record.getFoodConsumed());
            ps.setString(7, record.getDifficulty().name());
            ps.setString(8, record.getMazeType().name());
            ps.setString(9, record.getTimestampStart() != null
                    ? record.getTimestampStart().toString()
                    : LocalDateTime.now().toString());
            ps.setString(10, record.getTimestampEnd() != null
                    ? record.getTimestampEnd().toString()
                    : "");
            ps.setString(11, record.getMoveList() != null
                    ? record.getMoveList()
                    : "");
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("[DB] Error saving game record: " + e.getMessage());
        }
        return false;
    }

    /** A3 Section 14.3: player's own history. TC-12, TC-13, ITC-05. */
    public List<GameRecord> queryPlayerHistory(int userID) {
        if (!isConnected())
            return List.of();
        String sql = "SELECT * FROM game_records WHERE user_id = ? ORDER BY timestamp DESC";
        return queryRecords(sql, userID);
    }

    /** A3 Section 14.3: all records (admin). TC-14, TC-15, ITC-06. */
    public List<GameRecord> queryGlobalHistory() {
        if (!isConnected())
            return List.of();
        String sql = "SELECT * FROM game_records ORDER BY score DESC";
        return queryRecords(sql, -1);
    }

    private List<GameRecord> queryRecords(String sql, int userID) {
        List<GameRecord> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (userID > 0) {
                ps.setInt(1, userID);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String tsEnd = rs.getString("timestamp_end");
                    list.add(new GameRecord(
                            rs.getString("run_id"),
                            rs.getInt("user_id"),
                            rs.getInt("score"),
                            rs.getInt("duration"),
                            rs.getInt("snake_length"),
                            rs.getInt("food_consumed"),
                            Difficulty.valueOf(rs.getString("difficulty")),
                            MazeType.valueOf(rs.getString("maze_type")),
                            LocalDateTime.parse(rs.getString("timestamp")),
                            (tsEnd != null && !tsEnd.isEmpty()) ? LocalDateTime.parse(tsEnd) : null,
                            rs.getString("move_list")));
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB] Error querying records: " + e.getMessage());
        }
        return list;
    }
}