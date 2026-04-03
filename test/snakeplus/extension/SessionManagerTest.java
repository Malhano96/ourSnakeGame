package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

/**
 * Unit tests for the SessionManager singleton.
 * Owner: Part 7
 */
@DisplayName("SessionManager — login/logout state")
class SessionManagerTest {

    @BeforeEach
    void setUp() {
        SessionManager.getInstance().logout();
    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
    }

    @Test
    @DisplayName("Default session is logged out")
    void defaultSessionIsLoggedOut() {
        SessionManager s = SessionManager.getInstance();
        assertFalse(s.isLoggedIn());
        assertEquals(-1, s.getCurrentUserID());
        assertNull(s.getCurrentUserName());
        assertNull(s.getCurrentRole());
        assertNull(s.getLoginTimestamp());
    }

    @Test
    @DisplayName("login sets current user and authenticated flag")
    void loginUpdatesSession() {
        SessionManager s = SessionManager.getInstance();
        s.login(77, "test-username", UserRole.PLAYER);

        assertTrue(s.isLoggedIn());
        assertEquals(77, s.getCurrentUserID());
        assertEquals("test-username", s.getCurrentUserName());
        assertEquals(UserRole.PLAYER, s.getCurrentRole());
        assertNotNull(s.getLoginTimestamp());
        assertTrue(s.getLoginTimestamp().isBefore(LocalDateTime.now()) ||
                   s.getLoginTimestamp().isEqual(LocalDateTime.now()));
    }

    @Test
    @DisplayName("logout clears session")
    void logoutClearsSession() {
        SessionManager s = SessionManager.getInstance();
        s.login(77, "test-username", UserRole.ADMIN);
        assertTrue(s.isLoggedIn());

        s.logout();

        assertFalse(s.isLoggedIn());
        assertEquals(-1, s.getCurrentUserID());
        assertNull(s.getCurrentUserName());
        assertNull(s.getCurrentRole());
        assertNull(s.getLoginTimestamp());
    }

    @Test
    @DisplayName("singleton returns same instance")
    void singletonIdentity() {
        SessionManager first = SessionManager.getInstance();
        SessionManager second = SessionManager.getInstance();
        assertSame(first, second);
    }
}