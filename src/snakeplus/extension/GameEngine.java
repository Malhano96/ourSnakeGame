package snakeplus.extension;

import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import javax.swing.Timer;

/**
 * Core gameplay logic — refactored from core/ThreadsController.
 * A3 Section 14.2 — Owner: Part 5 — TC-16 to TC-24
 *
 * KEY CHANGES FROM ORIGINAL ThreadsController:
 * - javax.swing.Timer instead of Thread + sleep (R1)
 * - Wall collision instead of wrap-around (R2)
 * - processGameOver() replaces infinite-loop stopTheGame() (R3)
 * - Obstacle collision support (R10)
 * - Direction enum instead of public static int (R5)
 * - isPaused flag with pause/resume (TC-23)
 * - HUD update callback on each tick (TC-22)
 * - Score: (foodConsumed * 10) * difficulty.multiplier (Issue 8)
 *
 * COORDINATE CONVENTION (R9 fix):
 * int[]{row, col} — row=0 is top, col=0 is left. No x/y swap anywhere.
 *
 * snakeBody START: tail=[5][2], body=[5][3], head=[5][4] — row 5 is clear of
 * all obstacle bars
 * Obstacle layout clears all three cells plus row 9 at the same cols.
 */
public class GameEngine {

    public static final int GRID_SIZE = 20;

    private static final int COLOR_SNAKE = 0;
    private static final int COLOR_EMPTY = 2;
    private static final int COLOR_OBSTACLE = 3;

    private final LinkedList<Direction> dirQueue = new LinkedList<>();
    private boolean waitingForFirstKey;
    private long gameStartTime;
    private long gameEndTime;
    private int tickCount;
    private Timer clockTimer; // separate 1-second timer for elapsed time
    // existing gameTimer stays for movement ticks

    // ── Pre-defined obstacle layout (task 5.7) ────────────────────────────────
    private static final boolean[][] CROSS_LAYOUT = buildCrossLayout();
    private boolean[][] RANDOM_LAYOUT = generateRandomObstacles();

    private static boolean[][] buildCrossLayout() {
        boolean[][] layout = new boolean[GRID_SIZE][GRID_SIZE];
        // Horizontal bar: rows 9-10, cols 3-16
        for (int col = 3; col <= 16; col++) {
            layout[9][col] = true;
            layout[10][col] = true;
        }
        // Vertical bar: rows 3-16, cols 9-10
        for (int row = 3; row <= 16; row++) {
            layout[row][9] = true;
            layout[row][10] = true;
        }
        return layout;
    }

    private static boolean[][] generateRandomObstacles() {
        boolean[][] layout = new boolean[GRID_SIZE][GRID_SIZE];
        Random rng = new Random();
        int placed = 0;
        while (placed < 10) {
            int r = rng.nextInt(GRID_SIZE - 4) + 2;
            int c = rng.nextInt(GRID_SIZE - 4) + 2;
            if ((r == 5 && c >= 2 && c <= 4) || layout[r][c])
                continue;
            layout[r][c] = true;
            placed++;
        }
        return layout;
    }

    // ── State ─────────────────────────────────────────────────────────────────
    private boolean isPaused;
    private boolean gameOver;
    private int currentScore;
    private int elapsedTime;
    private int snakeLength;
    private int foodConsumed;
    private MazeType activeMaze;
    private Difficulty activeDifficulty;
    private Direction currentDirection;
    private List<int[]> snakeBody;
    private int[] foodPos;
    private Timer gameTimer;

    // ── Dependencies ──────────────────────────────────────────────────────────
    private GameDataManager gameDataManager;
    private GamePanelCallback panelCallback;

    /**
     * Callback interface implemented by GamePanel.
     * Keeps GameEngine fully decoupled from Swing.
     */
    public interface GamePanelCallback {
        void setCellColor(int row, int col, int colorIndex);

        void updateHUD(int score, int elapsedSeconds, int snakeBodyLen,
                Difficulty difficulty, MazeType mazeType);

        void onGameOver(int finalScore);

        void onRestart(); // ← NEW: R key pressed on game over

        void onMenu(); // ← NEW: M key pressed on game over
    }

    // ── Constructors ──────────────────────────────────────────────────────────

    public GameEngine(GameDataManager gdm) {
        this.gameDataManager = gdm;
        this.activeDifficulty = Difficulty.NORMAL;
        this.activeMaze = MazeType.EMPTY;
        this.currentDirection = Direction.RIGHT;
    }

    public GameEngine() {
        this(null);
    }

    // ── Configuration (TC-16, TC-17) ──────────────────────────────────────────

    public void setDifficulty(Difficulty difficulty) {
        if (difficulty == null)
            return;
        this.activeDifficulty = difficulty;
        if (gameTimer != null)
            gameTimer.setDelay(difficulty.getTimerDelay());
    }

    public void setMap(MazeType maze) {
        if (maze == null)
            return;
        this.activeMaze = maze;
    }

    public void setPanelCallback(GamePanelCallback callback) {
        this.panelCallback = callback;
    }

    // ── Session lifecycle (TC-18) ─────────────────────────────────────────────

    /**
     * (Re)initialises a game session.
     * Called by MainFrame.showCard("game") and by the Restart button.
     * Matches GameEngine.initSession() in the perfect reference.
     */
    public void initSession() {
        if (gameTimer != null)
            gameTimer.stop();
        if (clockTimer != null)
            clockTimer.stop();

        isPaused = false;
        gameOver = false;
        waitingForFirstKey = true; // ← NEW from Majed
        gameStartTime = 0; // ← NEW from Majed
        currentScore = 0;
        elapsedTime = 0;
        tickCount = 0;
        foodConsumed = 0;
        snakeLength = 1;
        dirQueue.clear(); // ← NEW from Majed
        currentDirection = Direction.RIGHT;

        // snakeBody at {row, col} — head at last index
        snakeBody = new ArrayList<>();
        snakeBody.add(new int[] { 5, 4 }); // head (single segment)

        // Obstacles — depends on maze type
        // (CROSS uses static layout via isObstacleCell)
        // (OBSTACLES generates positions — store in a List<int[]>)
        if (activeMaze == MazeType.OBSTACLES) {
            generateRandomObstacles();
        }

        paintFullBoard();
        spawnFood();
        if (gameDataManager != null)
            gameDataManager.startTracking();
        updateHUD();

        // DON'T start timers yet — wait for first key press
        // (timers start in handleKey when waitingForFirstKey turns false)
    }

    // ── Game loop ─────────────────────────────────────────────────────────────

    private void gameTick() {
        if (isPaused || gameOver || waitingForFirstKey)
            return;
        updateMovement();
        if (!gameOver)
            updateHUD();
    }

    private void startTimers() {
        int delay = activeDifficulty != null
                ? activeDifficulty.getTimerDelay()
                : Difficulty.NORMAL.getTimerDelay();

        gameTimer = new Timer(delay, e -> gameTick());
        gameTimer.start();

        clockTimer = new Timer(1000, e -> {
            if (!isPaused && !gameOver) {
                elapsedTime++;
                updateHUD();
            }
        });
        clockTimer.start();
    }

    private void stopTimers() {
        if (gameTimer != null) {
            gameTimer.stop();
            gameTimer = null;
        }
        if (clockTimer != null) {
            clockTimer.stop();
            clockTimer = null;
        }
    }

    public void handleKey(int keyCode) {
        if (gameOver) {
            // R and M are UI concerns — signal via callback
            if (keyCode == KeyEvent.VK_R && panelCallback != null)
                panelCallback.onRestart();
            if (keyCode == KeyEvent.VK_M && panelCallback != null)
                panelCallback.onMenu();
            return;
        }

        if (waitingForFirstKey) {
            if (isArrowKey(keyCode)) {
                waitingForFirstKey = false;
                gameStartTime = System.currentTimeMillis();
                applyDirection(keyCode);
                dirQueue.clear();
                startTimers();
            }
            return;
        }

        if (keyCode == KeyEvent.VK_SPACE) {
            pauseGame();
            return;
        }

        if (isArrowKey(keyCode)) {
            enqueueDirection(keyCode);
        }
    }

    private boolean isArrowKey(int code) {
        return code == KeyEvent.VK_UP || code == KeyEvent.VK_DOWN
                || code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT;
    }

    private void applyDirection(int code) {
        switch (code) {
            case KeyEvent.VK_UP:
                currentDirection = Direction.UP;
                break;
            case KeyEvent.VK_DOWN:
                currentDirection = Direction.DOWN;
                break;
            case KeyEvent.VK_LEFT:
                currentDirection = Direction.LEFT;
                break;
            case KeyEvent.VK_RIGHT:
                currentDirection = Direction.RIGHT;
                break;
        }
    }

    private void enqueueDirection(int code) {
        Direction dir = switch (code) {
            case KeyEvent.VK_UP -> Direction.UP;
            case KeyEvent.VK_DOWN -> Direction.DOWN;
            case KeyEvent.VK_LEFT -> Direction.LEFT;
            case KeyEvent.VK_RIGHT -> Direction.RIGHT;
            default -> null;
        };
        if (dir == null)
            return;

        // Get the last queued direction, or current if queue is empty
        Direction last = dirQueue.isEmpty() ? currentDirection : dirQueue.peekLast();

        // Rule 1: Cannot reverse direction (180° turn)
        if (dir.opposite() == last) {
            return; // Ignore - would crash into itself
        }

        // Rule 2: Don't queue the same direction twice in a row
        if (dir == last) {
            return; // Ignore duplicate
        }

        // Rule 3: Keep queue manageable (max 4 is plenty)
        if (dirQueue.size() < 4) {
            dirQueue.add(dir);
        }
    }

    // Public test helper — clears the wait-for-first-key gate so updateMovement
    // works in tests
    public void clearWaitForTest() {
        waitingForFirstKey = false;
    }

    // ── Movement (TC-19) ──────────────────────────────────────────────────────

    public void updateMovement() {
        if (isPaused || gameOver || waitingForFirstKey)
            return;

        // Apply queued direction
        if (!dirQueue.isEmpty()) {
            Direction next = dirQueue.poll();
            if (next.opposite() != currentDirection) {
                currentDirection = next;
            }
        }

        int[] head = snakeBody.get(snakeBody.size() - 1);
        int newRow = head[0], newCol = head[1];

        switch (currentDirection) {
            case RIGHT:
                newCol++;
                break;
            case LEFT:
                newCol--;
                break;
            case UP:
                newRow--;
                break;
            case DOWN:
                newRow++;
                break;
        }

        // Wall collision check
        if (newRow < 0 || newRow >= GRID_SIZE || newCol < 0 || newCol >= GRID_SIZE) {
            processGameOver();
            return;
        }

        int[] newHead = new int[] { newRow, newCol };

        // FIX: Check collision BEFORE adding the head
        // Check if new head position is an obstacle OR self-collision
        if (isObstacleCell(newRow, newCol)) {
            processGameOver();
            return;
        }

        // Check self-collision (would hit existing body)
        for (int[] seg : snakeBody) {
            if (seg[0] == newRow && seg[1] == newCol) {
                processGameOver();
                return;
            }
        }

        // NOW add the head safely
        snakeBody.add(newHead);

        if (snakeEatsFood()) {
            foodConsumed++;
            currentScore = (int) (foodConsumed * 10 * getMultiplier() * getMazeMultiplier());
            snakeLength++;
            recordMove();
            spawnFood();
        } else {
            recordMove();
            snakeBody.remove(0);
        }
    }

    private double getMazeMultiplier() {
        return activeMaze.getMultiplier();
    }

    private boolean snakeEatsFood() {
        if (foodPos == null)
            return false;
        int[] head = snakeBody.get(snakeBody.size() - 1);
        return head[0] == foodPos[0] && head[1] == foodPos[1];
    }

    private void recordMove() {
        if (gameDataManager != null)
            gameDataManager.recordMove(currentDirection);
    }

    private double getMultiplier() {
        return activeDifficulty != null ? activeDifficulty.getMultiplier() : 1.0;
    }

    // ── Collision detection (TC-20) ───────────────────────────────────────────

    public boolean checkCollisions() {
        if (snakeBody == null || snakeBody.isEmpty())
            return false;
        int[] head = snakeBody.get(snakeBody.size() - 1);
        int hr = head[0], hc = head[1];
        // Self-collision
        for (int i = 0; i < snakeBody.size() - 1; i++) {
            int[] seg = snakeBody.get(i);
            if (seg[0] == hr && seg[1] == hc)
                return true;
        }
        // Obstacle collision
        return isObstacleCell(hr, hc);
    }

    // ── Food spawning (TC-21) ─────────────────────────────────────────────────

    public void spawnFood() {
        if (snakeBody == null)
            return;
        List<int[]> valid = new ArrayList<>();
        for (int r = 0; r < GRID_SIZE; r++)
            for (int c = 0; c < GRID_SIZE; c++)
                if (!isObstacleCell(r, c) && !isSnakeCell(r, c))
                    valid.add(new int[] { r, c });
        if (valid.isEmpty()) {
            processGameOver();
            return;
        }
        foodPos = valid.get((int) (Math.random() * valid.size()));
    }

    // ── Obstacle support (R10) ─────────────────────────────────────────────────

    public boolean isObstacleCell(int row, int col) {
        if (activeMaze == MazeType.CROSS) {
            return CROSS_LAYOUT[row][col];
        }
        if (activeMaze == MazeType.OBSTACLES) {
            return RANDOM_LAYOUT[row][col];
        }
        return false;
    }

    // ── HUD (TC-22) ───────────────────────────────────────────────────────────

    public void updateHUD() {
        if (panelCallback != null)
            panelCallback.updateHUD(currentScore, elapsedTime, snakeLength,
                    activeDifficulty, activeMaze);
    }

    // ── Pause (TC-23) ─────────────────────────────────────────────────────────

    public void pauseGame() {
        if (gameOver)
            return;
        if (isPaused) {
            isPaused = false;
            if (gameTimer != null)
                gameTimer.start();
        } else {
            isPaused = true;
            if (gameTimer != null)
                gameTimer.stop();
        }

        // Force board repaint to show/hide pause overlay
        if (panelCallback != null) {
            panelCallback.updateHUD(currentScore, elapsedTime, snakeLength, activeDifficulty, activeMaze);
        }

    }

    // ── Game over (TC-24) ─────────────────────────────────────────────────────

    public void processGameOver() {
        if (gameOver)
            return;
        gameOver = true;
        isPaused = false;
        gameEndTime = System.currentTimeMillis();
        stopTimers();

        int finalScore = (int) (foodConsumed * 10 * getMultiplier() * getMazeMultiplier());
        currentScore = finalScore;

        // Compute actual duration
        int duration = 0;
        if (gameStartTime > 0) {
            duration = (int) ((gameEndTime - gameStartTime) / 1000);
        }

        if (gameDataManager != null)
            gameDataManager.finalizeGameData(finalScore, snakeLength, foodConsumed,
                    activeDifficulty != null ? activeDifficulty : Difficulty.NORMAL,
                    activeMaze != null ? activeMaze : MazeType.EMPTY,
                    duration);

        if (panelCallback != null)
            panelCallback.onGameOver(finalScore);
    }

    // ── Direction (R5) ────────────────────────────────────────────────────────

    public void setDirection(Direction dir) {
        if (dir == null || gameOver || isPaused)
            return;
        if (dir != Direction.NONE && dir.opposite() != currentDirection)
            currentDirection = dir;
    }

    // ── Board painting ────────────────────────────────────────────────────────

    private void paintFullBoard() {
        if (panelCallback == null)
            return;
        for (int r = 0; r < GRID_SIZE; r++)
            for (int c = 0; c < GRID_SIZE; c++)
                panelCallback.setCellColor(r, c, COLOR_EMPTY);
        if (activeMaze == MazeType.OBSTACLES || activeMaze == MazeType.CROSS)
            for (int r = 0; r < GRID_SIZE; r++)
                for (int c = 0; c < GRID_SIZE; c++)
                    if (CROSS_LAYOUT[r][c])
                        panelCallback.setCellColor(r, c, COLOR_OBSTACLE);
        for (int[] seg : snakeBody)
            panelCallback.setCellColor(seg[0], seg[1], COLOR_SNAKE);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public boolean isPaused() {
        return isPaused;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    private boolean isSnakeCell(int row, int col) {
        for (int[] seg : snakeBody)
            if (seg[0] == row && seg[1] == col)
                return true;
        return false;
    }

    public int getCurrentScore() {
        return currentScore;
    }

    public int getElapsedTime() {
        return elapsedTime;
    }

    public int getSnakeLength() {
        return snakeLength;
    }

    public int getFoodConsumed() {
        return foodConsumed;
    }

    public MazeType getActiveMaze() {
        return activeMaze;
    }

    public Difficulty getActiveDifficulty() {
        return activeDifficulty;
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    public List<int[]> getSnakeBody() {
        List<int[]> copy = new ArrayList<>();
        if (snakeBody != null)
            for (int[] seg : snakeBody)
                copy.add(new int[] { seg[0], seg[1] });
        return copy;
    }

    public int[] getFoodPos() {
        return foodPos == null ? null : new int[] { foodPos[0], foodPos[1] };
    }

    public static boolean[][] getObstacleLayout() {
        return CROSS_LAYOUT;
    }

    public boolean isWaitingForFirstKey() {
        return waitingForFirstKey;
    }
}
