package snakeplus.extension;

/**
 * Tracks the currently logged-in user. Singleton.
 * A3 Section 14.5, Issue 9 resolution.
 * Owner: Part 3.
 * Test cases: TC-01, TC-02, TC-11
 */
public class SessionManager {

    private static SessionManager instance;

    private int currentUserID = -1;
    private String currentUserName;
    private UserRole currentRole;
    private boolean authenticated = false;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    /** Called after successful login + role verification. */
    public void login(int userID, String userName, UserRole role) {
        // TODO Part 3
    }

    /** Clears session state. */
    public void logout() {
        // TODO Part 3
    }
// here too
    public int getCurrentUserID() { return currentUserID; }
    public String getCurrentUserName() { return currentUserName; }
    public UserRole getCurrentRole() { return currentRole; }
    public boolean isLoggedIn() { return authenticated; }
}
