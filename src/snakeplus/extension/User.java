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
    protected int highScore; // A3 Section 14.1: highest score associated with a userID

    public User(int userID, String userName, String passwordHash) {
        this.userID = userID;
        this.userName = userName;
        this.passwordHash = passwordHash;
        this.highScore = 0;
    }

    /**
     * Validates credentials, retrieves role, instantiates correct subclass,
     * calls SessionManager.login(). A3 Section 14.1, TC-01.
     * 
     * @return true if login succeeded
     */
    public static boolean login(String username, String password, DatabaseManager db) {
        if (username == null || password == null)
            return false;
        if (username.isEmpty() || password.isEmpty())
            return false;

        // Step 1: get salt for this user (null if user doesn't exist)
        String salt = db.getSalt(username);
        if (salt == null)
            return false;

        // Step 2: verify username + password hash
        if (!db.verifyUser(username, PasswordUtil.hash(password, salt))) {
            return false;
        }

        // Step 3: get role and userID
        UserRole role = db.verifyStatus(username);
        int userID = db.getUserID(username);
        if (userID == -1)
            return false;

        // Step 4: update session
        SessionManager.getInstance().login(userID, username, role);
        return true;
    }

    /** Ends session via SessionManager. TC-02. */
    public static void logout() {
        SessionManager.getInstance().logout();
    }

    /**
     * Validates input, hashes password, calls db.createUser().
     * A3 Section 14.1, Issue 3 resolution. TC-03.
     * 
     * @return true if registration succeeded
     */
    public static boolean register(String username, String password, DatabaseManager db) {
        if (!InputValidator.isValidUsername(username))
            return false;
        if (!InputValidator.isValidPassword(password))
            return false;
        if (db.checkUsernameExists(username))
            return false;

        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash(password, salt);

        int newID = db.createUser(username, hash, salt, UserRole.PLAYER);
        return newID != -1;
    }

    /**
     * Factory method — returns Player or Administrator based on role.
     * A3 Issue 7 resolution.
     */
    public static User createFromRole(int userID, String userName, String passwordHash, UserRole role) {
        if (role == UserRole.ADMIN) {
            return new Administrator(userID, userName, passwordHash);
        }
        return new Player(userID, userName, passwordHash);
    }

    public int getUserID() {
        return userID;
    }

    public String getUserName() {
        return userName;
    }

    public int getHighScore() {
        return highScore;
    }
}
