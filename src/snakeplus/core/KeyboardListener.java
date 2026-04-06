package snakeplus.core;

import snakeplus.extension.Direction;
import snakeplus.extension.GameEngine;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * Refactored from the base repo's core/KeyboardListener.
 *
 * ORIGINAL BEHAVIOUR (base repo, 32 lines):
 * Extended KeyAdapter. Handled four arrow keys. Mutated
 * ThreadsController.directionSnake directly as a public static int,
 * with inline reverse-direction rejection (e.g. "if directionSnake != 2
 * then set to 1"). No pause, no session start, no game-over handling.
 *
 * WHAT CHANGED AND WHY:
 * 1. Target object: ThreadsController (deleted) -> GameEngine.
 * Direction is now a Direction enum, not a magic int (R5 mitigation).
 *
 * 2. Reverse-direction rejection moved out of this class.
 * The original only had to reject 180° turns against a single
 * current direction. SnakePlus buffers up to 4 queued directions
 * (fixes fast-input bugs where two keys in one tick would crash the
 * snake into itself). That rule now depends on the queue tail, which
 * is engine state, so it lives in GameEngine.enqueueDirection().
 * This class is pure input translation.
 *
 * 3. Three new input contexts added for A3 requirements:
 * - First-key gate (TC-18): the game does not start its timers
 * until the player presses an arrow. Prevents the snake from
 * moving into a wall before the player is ready.
 * - Pause toggle (TC-23): SPACE or P.
 * - Game-over keys (TC-24): R restarts, M returns to menu.
 *
 * 4. Key-code translation isolated in toDirection(). The original
 * inlined key codes (39, 38, 37, 40) in the switch. Named constants
 * (VK_UP etc.) are clearer and the helper avoids duplication between
 * the first-key branch and the normal-gameplay branch.
 *
 * Design Change reference: see Section 5, DC-X (KeyboardListener scope
 * extended) in the project report.
 *
 * Owner: Part 5
 */
public class KeyboardListener extends KeyAdapter {

    private final GameEngine engine;

    public KeyboardListener(GameEngine engine) {
        this.engine = engine;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();

        // Context 1: game is over.
        // Only R (restart) and M (menu) are meaningful. Everything else
        // is ignored so stray arrow presses do not leak into the next
        // session. Both calls forward to GamePanelCallback via the engine.
        if (engine.isGameOver()) {
            if (code == KeyEvent.VK_R)
                engine.requestRestart();
            else if (code == KeyEvent.VK_M)
                engine.requestMenu();
            return;
        }

        // Context 2: session initialised but not yet started (TC-18).
        // The engine's timers are stopped. The first arrow press is what
        // kicks off gameStartTime and the movement/clock timers, via
        // engine.beginPlay(). Non-arrow keys (including SPACE) are
        // ignored in this state — the player cannot pause a game that
        // has not started.
        if (engine.isWaitingForFirstKey()) {
            Direction dir = toDirection(code);
            if (dir != null)
                engine.beginPlay(dir);
            return;
        }

        // Context 3: normal gameplay — pause toggle (TC-23).
        // Both SPACE and P are accepted. SPACE is the SnakePlus default;
        // P is kept for the team members who wired it in first.
        if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_P) {
            engine.pauseGame();
            return;
        }

        // Context 4: normal gameplay — movement input.
        // Hand the Direction to the engine. The engine applies the queue
        // rules (no 180° turn, no duplicate of the last queued direction,
        // max 4 pending). Non-arrow keys fall through as no-ops.
        Direction dir = toDirection(code);
        if (dir != null)
            engine.enqueueDirection(dir);
    }

    /**
     * Pure AWT-keycode to Direction translation. No game state read or
     * written. Returns null for any non-arrow key so callers can decide
     * whether to ignore or branch.
     *
     * Replaces the original listener's inline "case 39/38/37/40" switch.
     */
    private Direction toDirection(int code) {
        return switch (code) {
            case KeyEvent.VK_UP -> Direction.UP;
            case KeyEvent.VK_DOWN -> Direction.DOWN;
            case KeyEvent.VK_LEFT -> Direction.LEFT;
            case KeyEvent.VK_RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }
}