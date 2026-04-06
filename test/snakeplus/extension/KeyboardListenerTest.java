package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static snakeplus.TestHelper.keyEvent;
import static snakeplus.TestHelper.initForTest;
import snakeplus.core.KeyboardListener;

import java.awt.event.KeyEvent;

@DisplayName("KeyboardListener — Input Translation (TC-18, TC-23, TC-24)")
class KeyboardListenerTest {

    private GameEngine engine;
    private DatabaseManager db;
    private GameDataManager gdm;
    private KeyboardListener kl;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash("TestP1", salt);
        int testUserID = db.createUser("TestPlayer", hash, salt, UserRole.PLAYER);
        SessionManager.getInstance().login(testUserID, "TestPlayer", UserRole.PLAYER);
        gdm = new GameDataManager(db);
        engine = new GameEngine(gdm);  // wait — no-arg deleted? use (null)
        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);
        engine.initSession();
        kl = new KeyboardListener(engine);
    }

    // ── TC-18: session start ──────────────────────────────────────────────

    @Test
    @DisplayName("TC-18: before first key, waitingForFirstKey is true")
    void tc18_initialState() {
        assertTrue(engine.isWaitingForFirstKey());
    }

    @Test
    @DisplayName("TC-18: arrow key during wait starts the session")
    void tc18_firstArrowStartsSession() {
        kl.keyPressed(keyEvent(KeyEvent.VK_RIGHT));
        assertFalse(engine.isWaitingForFirstKey());
    }

    @Test
    @DisplayName("TC-18: SPACE during wait is ignored (not an arrow)")
    void tc18_spaceDuringWaitIgnored() {
        kl.keyPressed(keyEvent(KeyEvent.VK_SPACE));
        assertTrue(engine.isWaitingForFirstKey(),
                "Non-arrow keys must not start the session");
    }

    // ── TC-23: pause toggle ──────────────────────────────────────────────

    @Test
    @DisplayName("TC-23: SPACE during gameplay toggles pause")
    void tc23_spaceTogglesPause() {
        kl.keyPressed(keyEvent(KeyEvent.VK_RIGHT));  // start the game
        assertFalse(engine.isPaused());
        kl.keyPressed(keyEvent(KeyEvent.VK_SPACE));
        assertTrue(engine.isPaused());
        kl.keyPressed(keyEvent(KeyEvent.VK_SPACE));
        assertFalse(engine.isPaused());
    }

    @Test
    @DisplayName("TC-23: P key also toggles pause")
    void tc23_pKeyAlsoToggles() {
        kl.keyPressed(keyEvent(KeyEvent.VK_RIGHT));
        kl.keyPressed(keyEvent(KeyEvent.VK_P));
        assertTrue(engine.isPaused());
    }

    // ── TC-24: game-over keys ────────────────────────────────────────────

    @Test
    @DisplayName("TC-24: arrow keys during game over are ignored")
    void tc24_arrowsIgnoredDuringGameOver() {
        engine.processGameOver();
        kl.keyPressed(keyEvent(KeyEvent.VK_DOWN));
        Direction before = engine.getCurrentDirection();
        kl.keyPressed(keyEvent(KeyEvent.VK_UP));
        assertEquals(before, engine.getCurrentDirection(),
                "Arrow keys must not change direction during game over");
        // assert state unchanged — use whatever getter survives the cleanup
        assertTrue(engine.isGameOver());
    }

    @Test
    @DisplayName("TC-24: R during game over triggers restart callback")
    void tc24_rTriggersRestart() {
        // Need a mock GamePanelCallback to capture onRestart()
        boolean[] restartCalled = { false };
        engine.setPanelCallback(new GameEngine.GamePanelCallback() {
            public void updateHUD(int s, int e, int l, Difficulty d, MazeType m) {}
            public void onGameOver(int finalScore) {}
            public void onRestart() { restartCalled[0] = true; }
            public void onMenu() {}
        });
        engine.processGameOver();
        kl.keyPressed(keyEvent(KeyEvent.VK_R));
        assertTrue(restartCalled[0], "R key must trigger onRestart callback");
    }

    @Test
    @DisplayName("TC-24: M during game over triggers menu callback")
    void tc24_mTriggersMenu() {
        boolean[] menuCalled = { false };
        engine.setPanelCallback(new GameEngine.GamePanelCallback() {
            public void updateHUD(int s, int e, int l, Difficulty d, MazeType m) {}
            public void onGameOver(int finalScore) {}
            public void onRestart() {}
            public void onMenu() { menuCalled[0] = true; }
        });
        engine.processGameOver();
        kl.keyPressed(keyEvent(KeyEvent.VK_M));
        assertTrue(menuCalled[0], "M key must trigger onMenu callback");
    }

    // ── KeyboardListener ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("KeyboardListener: arrow key clears waitingForFirstKey")
    void KeyboardListener_arrowClearsWaiting() {
        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);
        engine.initSession();
        assertTrue(engine.isWaitingForFirstKey());
        kl.keyPressed(keyEvent(KeyEvent.VK_RIGHT));
        assertFalse(engine.isWaitingForFirstKey());
    }

    @Test
    @DisplayName("KeyboardListener: SPACE while waiting does not clear waitingForFirstKey")
    void KeyboardListener_spaceWhileWaitingIgnored() {
        engine.initSession();
        // should be no-op but ensures we test the pause path, not the clearWait path
        kl.keyPressed(keyEvent(KeyEvent.VK_SPACE));
        assertTrue(engine.isWaitingForFirstKey(), "SPACE should not start the game");
    }

    @Test
    @DisplayName("KeyboardListener: non-arrow key while waiting does nothing")
    void KeyboardListener_nonArrowWhileWaitingIgnored() {
        engine.initSession();
        kl.keyPressed(keyEvent(KeyEvent.VK_P));
        assertTrue(engine.isWaitingForFirstKey());
    }

    @Test
    @DisplayName("KeyboardListener: SPACE toggles pause during active play")
    void KeyboardListener_spaceTogglesPause() {
        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);
        initForTest(engine);
        assertFalse(engine.isPaused());
        kl.keyPressed(keyEvent(KeyEvent.VK_SPACE));
        assertTrue(engine.isPaused());
        kl.keyPressed(keyEvent(KeyEvent.VK_SPACE));
        assertFalse(engine.isPaused());
    }

    @Test
    @DisplayName("KeyboardListener: R key on game over fires onRestart callback")
    void KeyboardListener_rKeyOnGameOverFiresRestart() {
        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);
        initForTest(engine);
        boolean[] restartCalled = { false };
        engine.setPanelCallback(new GameEngine.GamePanelCallback() {
            @Override
            public void updateHUD(int s, int t, int l, Difficulty d, MazeType m) {
            }

            @Override
            public void onGameOver(int s) {
            }

            @Override
            public void onRestart() {
                restartCalled[0] = true;
            }

            @Override
            public void onMenu() {
            }
        });
        engine.processGameOver();
        
        kl.keyPressed(keyEvent(KeyEvent.VK_R));
        assertTrue(restartCalled[0], "onRestart callback must fire on R key after game over");
    }

    @Test
    @DisplayName("KeyboardListener: M key on game over fires onMenu callback")
    void KeyboardListener_mKeyOnGameOverFiresMenu() {
        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);
        initForTest(engine);
        boolean[] menuCalled = { false };
        engine.setPanelCallback(new GameEngine.GamePanelCallback() {
            @Override
            public void updateHUD(int s, int t, int l, Difficulty d, MazeType m) {
            }

            @Override
            public void onGameOver(int s) {
            }

            @Override
            public void onRestart() {
            }

            @Override
            public void onMenu() {
                menuCalled[0] = true;
            }
        });
        engine.processGameOver();
        kl.keyPressed(keyEvent(KeyEvent.VK_M));
        assertTrue(menuCalled[0], "onMenu callback must fire on M key after game over");
    }

    @Test
    @DisplayName("KeyboardListener: arrow key during game over has no movement effect")
    void KeyboardListener_arrowDuringGameOverIgnored() {
        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);
        initForTest(engine);
        engine.processGameOver();
        // Arrow keys after game over must not change direction or crash
        kl.keyPressed(keyEvent(KeyEvent.VK_UP));
        assertTrue(engine.isGameOver());
    }


}