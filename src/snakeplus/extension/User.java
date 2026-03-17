package snakeplus.extension;

/**
 * Abstract base for Player and Administrator.
 * A3 Section 14.1.
 * Owner: Part 3.
 * Test cases: TC-01, TC-02, TC-03
 */
public abstract class User {

    protected int userID;
    protected String userName;
    protected String passwordHash;

    public User(int userID, String userName, String passwordHash) {
        this.userID = userID;
        this.userName = userName;
        this.passwordHash = passwordHash;
    }

    /**
     * Validates credentials, retrieves role, instantiates correct subclass,
     * calls SessionManager.login(). A3 Section 14.1, TC-01.
     * @return true if login succeeded
     */
    public static boolean login(String username, String password, DatabaseManager db) {
        // TODO Part 3
        return false;
    }

    /** Ends session via SessionManager. TC-02. */
    public static void logout() {
        // TODO Part 3
    }

    /**
     * Validates input, hashes password, calls db.createUser().
     * A3 Section 14.1, Issue 3 resolution. TC-03.
     * @return true if registration succeeded
     */
    public static boolean register(String username, String password, DatabaseManager db) {
        // TODO Part 3
        return false;
    }

    /**
     * Factory method — returns Player or Administrator based on role.
     * A3 Issue 7 resolution.
     */
    public static User createFromRole(int userID, String userName, String passwordHash, UserRole role) {
        // TODO Part 3
        return null;
    }

    public int getUserID() { return userID; }
    public String getUserName() { return userName; }
}
