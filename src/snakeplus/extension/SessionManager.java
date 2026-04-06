package snakeplus.extension;

import java.time.LocalDateTime;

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
    private LocalDateTime loginTimestamp; // A3 Section 14.5: when the current session started

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        if (instance == null)
            instance = new SessionManager();
        return instance;
    }

    /** Called after successful login + role verification. */
    public void login(int userID, String userName, UserRole role) {
        this.currentUserID = userID;
        this.currentUserName = userName;
        this.currentRole = role;
        this.authenticated = true;
        this.loginTimestamp = LocalDateTime.now();
    }

    /** Clears session state. */
    public void logout() {
        this.currentUserID = -1;
        this.currentUserName = null;
        this.currentRole = null;
        this.authenticated = false;
        this.loginTimestamp = null;
    }

    public int getCurrentUserID() {
        return currentUserID;
    }

    public String getCurrentUserName() {
        return currentUserName;
    }

    public UserRole getCurrentRole() {
        return currentRole;
    }

    public boolean isLoggedIn() {
        return authenticated;
    }

    public LocalDateTime getLoginTimestamp() {
        return loginTimestamp;
    }
}
