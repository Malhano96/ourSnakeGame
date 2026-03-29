package snakeplus.extension;

/**
 * Core gameplay logic — refactored from core/ThreadsController.
 * A3 Section 14.2.
 * Owner: Part 5.
 * Test cases: TC-16 to TC-24
 *
 * KEY CHANGES FROM ORIGINAL ThreadsController:
 * - javax.swing.Timer instead of Thread + sleep (R1)
 * - Wall collision instead of wrap-around (R2)
 * - processGameOver() replaces infinite-loop stopTheGame() (R3)
 * - Obstacle collision support (R10)
 * - Direction enum instead of public static int (R5)
 * - isPaused flag with pause/resume (TC-23)
 * - HUD update callback on each tick (TC-22)
 * - Score computation: (foodConsumed * 10) * difficulty.multiplier (Issue 8)
 */
public class GameEngine {

    private boolean isPaused;
    private int currentScore;
    private int elapsedTime;       // seconds
    private int snakeLength;
    private int foodConsumed;
    private MazeType activeMaze;
    private Difficulty activeDifficulty;
    private Direction currentDirection = Direction.RIGHT;

    private GameDataManager gameDataManager;
    public GameEngine(GameDataManager gdm) {
        this.gameDataManager = gdm;
    }

    // TEMPORARY: until Player.startGame() wires GameDataManager
    public GameEngine() {
        this.gameDataManager = null;
    }

    // TODO Part 5: javax.swing.Timer field
    // TODO Part 5: reference to GameDataManager
    // TODO Part 5: grid state (from core/Window.Grid pattern or new structure)

    /** Configure difficulty. TC-16. */
    public void setDifficulty(Difficulty difficulty) {
        // TODO Part 5
    }

    /** Configure maze. TC-17. */
    public void setMap(MazeType maze) {
        // TODO Part 5
    }

    /** Reset board, place snake, place food, configure HUD, start timer. TC-18. */
    public void initSession() {
        // TODO Part 5
    }

    /** Move snake head one cell in current direction. TC-19. */
    public void updateMovement() {
        // TODO Part 5: replace moveInterne logic, remove modulo wrap
        // TODO Part 5: after moving head, check food:
        //   if (snakeEatsFood()) {
        //       foodConsumed++;
        //       spawnFood();
        //   }

        /**
        * Check if snake head is on the food cell. Design Change 1.
        * Called by updateMovement() after moving the snake.
        * @return true if head position equals food position
        */
    }

    private boolean snakeEatsFood() {
        // TODO Part 5: compare snake head position to food position
        return false;
    }

    /** Check wall, obstacle, and self collision. TC-20. */
    public boolean checkCollisions() {
        // TODO Part 5: add wall + obstacle checks, fix x/y inconsistency (R9)
        return false;
    }

    /** Place food on empty cell. TC-21. */
    public void spawnFood() {
        // TODO Part 5: avoid snake body AND obstacles
    }

    /** Refresh HUD side panel. TC-22. */
    public void updateHUD() {
        // TODO Part 5
    }

    /** Toggle pause. TC-23. */
    public void pauseGame() {
        // TODO Part 5: stop/start timer, set isPaused
    }

    /** End session, stop timer, trigger data pipeline. TC-24. */
    public void processGameOver() {
        // TODO Part 5: timer.stop(), call gameDataManager.finalizeGameData()
    }

    /** Called by KeyboardListener replacement. */
    public void setDirection(Direction dir) {
        if (dir.opposite() != currentDirection) {
            currentDirection = dir;

            // provide to GameDataManager
            // TEMPORARY: null check until no-arg constructor is removed.
            if (gameDataManager != null) {
                gameDataManager.recordMove(dir);
            }
        }
    }

    public boolean isPaused() { return isPaused; }
    public int getCurrentScore() { return currentScore; }
    public int getElapsedTime() { return elapsedTime; }
    public int getSnakeLength() { return snakeLength; }
}
