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

    public static boolean login(String username, String password, DatabaseManager db) {
        try {
            var userRow = db.getUserByUsername(username);
            if (userRow == null) return false;

            int id = userRow.userID();
            String storedHash = userRow.passwordHash();
            String salt = userRow.salt();
            UserRole role = userRow.role();

            if (!PasswordUtil.verify(password, salt, storedHash))
                return false;

            User user = createFromRole(id, username, storedHash, role);
            SessionManager.getInstance().login(id, username, role);
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    public static void logout() {
        SessionManager.getInstance().logout();
    }

    public static boolean register(String username, String password, DatabaseManager db) {
        if (!InputValidator.validateUsername(username)) return false;
        if (!InputValidator.validatePassword(password)) return false;

        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash(password, salt);

        return db.createUser(username, hash, salt, UserRole.PLAYER);
    }

    public static User createFromRole(int userID, String userName, String passwordHash, UserRole role) {
        return switch (role) {
            case PLAYER -> new Player(userID, userName, passwordHash);
            case ADMIN -> new Administrator(userID, userName, passwordHash);
        };
    }

    public int getUserID() { return userID; }
    public String getUserName() { return userName; }
}
