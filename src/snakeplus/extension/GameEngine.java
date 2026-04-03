package snakeplus.extension;

import javax.swing.Timer;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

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
 * SNAKE START: tail=[5][2], body=[5][3], head=[5][4] — row 5 is clear of all obstacle bars
 * Obstacle layout clears all three cells plus row 9 at the same cols.
 */
public class GameEngine {

    public static final int GRID_SIZE = 20;

    private static final int COLOR_SNAKE    = 0;
    private static final int COLOR_FOOD     = 1;
    private static final int COLOR_EMPTY    = 2;
    private static final int COLOR_OBSTACLE = 3;

    // ── Pre-defined obstacle layout (task 5.7) ────────────────────────────────
    private static final boolean[][] OBSTACLE_LAYOUT = buildObstacleLayout();

    private static boolean[][] buildObstacleLayout() {
        boolean[][] layout = new boolean[GRID_SIZE][GRID_SIZE];
        // Horizontal bar: rows 9-10, cols 3-16
        for (int col = 3; col <= 16; col++) {
            layout[9][col]  = true;
            layout[10][col] = true;
        }
        // Vertical bar: rows 3-16, cols 9-10
        for (int row = 3; row <= 16; row++) {
            layout[row][9]  = true;
            layout[row][10] = true;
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
    private int tickCount;

    // ── Dependencies ──────────────────────────────────────────────────────────
    private GameDataManager gameDataManager;
    private GamePanelCallback panelCallback;

    /**
     * Callback interface implemented by GamePanel.
     * Keeps GameEngine fully decoupled from Swing.
     */
    public interface GamePanelCallback {
        void setCellColor(int row, int col, int colorIndex);
        void updateHUD(int score, int elapsedSeconds, int snakeLen,
                       Difficulty difficulty, MazeType mazeType);
        void onGameOver(int finalScore);
    }

    // ── Constructors ──────────────────────────────────────────────────────────

    public GameEngine(GameDataManager gdm) {
        this.gameDataManager  = gdm;
        this.activeDifficulty = Difficulty.NORMAL;
        this.activeMaze       = MazeType.EMPTY;
        this.currentDirection = Direction.RIGHT;
    }

    public GameEngine() { this(null); }

    // ── Configuration (TC-16, TC-17) ──────────────────────────────────────────

    public void setDifficulty(Difficulty difficulty) {
        if (difficulty == null) return;
        this.activeDifficulty = difficulty;
        if (gameTimer != null) gameTimer.setDelay(difficulty.getTimerDelay());
    }

    public void setMap(MazeType maze) {
        if (maze == null) return;
        this.activeMaze = maze;
    }

    public void setPanelCallback(GamePanelCallback callback) {
        this.panelCallback = callback;
    }

    // ── Session lifecycle (TC-18) ─────────────────────────────────────────────

    public void initSession() {
        if (gameTimer != null && gameTimer.isRunning()) gameTimer.stop();

        isPaused = false; gameOver = false;
        currentScore = 0; elapsedTime = 0; tickCount = 0;
        foodConsumed = 0; snakeLength = 3;
        currentDirection = Direction.RIGHT;

        snakeBody = new ArrayList<>();
        snakeBody.add(new int[]{5, 2});   // tail
        snakeBody.add(new int[]{5, 3});   // body
        snakeBody.add(new int[]{5, 4});   // head

        paintFullBoard();
        spawnFood();
        if (gameDataManager != null) gameDataManager.startTracking();
        updateHUD();

        int delay = activeDifficulty != null
                ? activeDifficulty.getTimerDelay() : Difficulty.NORMAL.getTimerDelay();
        gameTimer = new Timer(delay, new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { gameTick(); }
        });
        gameTimer.start();
    }

    // ── Game loop ─────────────────────────────────────────────────────────────

    private void gameTick() {
        if (isPaused || gameOver) return;
        tickCount++;
        int delay = gameTimer.getDelay();
        if (delay > 0 && tickCount >= (1000 / delay)) { elapsedTime++; tickCount = 0; }
        updateMovement();
        if (!gameOver) updateHUD();
    }

    // ── Movement (TC-19) ──────────────────────────────────────────────────────

    public void updateMovement() {
        if (isPaused || gameOver) return;

        int[] head = snakeBody.get(snakeBody.size() - 1);
        int newRow = head[0], newCol = head[1];

        switch (currentDirection) {
            case RIGHT: newCol++; break;
            case LEFT:  newCol--; break;
            case UP:    newRow--; break;
            case DOWN:  newRow++; break;
            default: return;
        }

        // R2: wall = game over, no wrap
        if (newRow < 0 || newRow >= GRID_SIZE || newCol < 0 || newCol >= GRID_SIZE) {
            processGameOver(); return;
        }

        snakeBody.add(new int[]{newRow, newCol});

        if (checkCollisions()) { processGameOver(); return; }

        if (snakeEatsFood()) {
            foodConsumed++;
            currentScore = (int)(foodConsumed * 10 * getMultiplier());
            snakeLength++;
            paintCell(newRow, newCol, COLOR_SNAKE);
            recordMove();
            spawnFood();
        } else {
            paintCell(newRow, newCol, COLOR_SNAKE);
            recordMove();
            int[] tail = snakeBody.remove(0);
            paintCell(tail[0], tail[1], isObstacleCell(tail[0], tail[1]) ? COLOR_OBSTACLE : COLOR_EMPTY);
        }
    }

    private boolean snakeEatsFood() {
        if (foodPos == null) return false;
        int[] head = snakeBody.get(snakeBody.size() - 1);
        return head[0] == foodPos[0] && head[1] == foodPos[1];
    }

    private void recordMove() {
        if (gameDataManager != null) gameDataManager.recordMove(currentDirection);
    }

    private double getMultiplier() {
        return activeDifficulty != null ? activeDifficulty.getMultiplier() : 1.0;
    }

    // ── Collision detection (TC-20) ───────────────────────────────────────────

    public boolean checkCollisions() {
        if (snakeBody == null || snakeBody.isEmpty()) return false;
        int[] head = snakeBody.get(snakeBody.size() - 1);
        int hr = head[0], hc = head[1];
        for (int i = 0; i < snakeBody.size() - 1; i++) {
            int[] seg = snakeBody.get(i);
            if (seg[0] == hr && seg[1] == hc) return true;
        }
        return isObstacleCell(hr, hc);
    }

    private boolean isObstacleCell(int row, int col) {
        if (activeMaze != MazeType.OBSTACLES) return false;
        if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) return false;
        return OBSTACLE_LAYOUT[row][col];
    }

    // ── Food spawning (TC-21) ─────────────────────────────────────────────────

    public void spawnFood() {
        if (snakeBody == null) return;
        List<int[]> valid = new ArrayList<>();
        for (int r = 0; r < GRID_SIZE; r++)
            for (int c = 0; c < GRID_SIZE; c++)
                if (!isObstacleCell(r, c) && !isSnakeCell(r, c))
                    valid.add(new int[]{r, c});
        if (valid.isEmpty()) { processGameOver(); return; }
        foodPos = valid.get((int)(Math.random() * valid.size()));
        paintCell(foodPos[0], foodPos[1], COLOR_FOOD);
    }

    private boolean isSnakeCell(int row, int col) {
        for (int[] seg : snakeBody) if (seg[0] == row && seg[1] == col) return true;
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
        if (gameOver) return;
        if (isPaused) { isPaused = false; if (gameTimer != null) gameTimer.start(); }
        else          { isPaused = true;  if (gameTimer != null) gameTimer.stop();  }
    }

    // ── Game over (TC-24) ─────────────────────────────────────────────────────

    public void processGameOver() {
        if (gameOver) return;
        gameOver = true; isPaused = false;
        if (gameTimer != null) gameTimer.stop();

        int finalScore = (int)(foodConsumed * 10 * getMultiplier());
        currentScore = finalScore;

        if (gameDataManager != null)
            gameDataManager.finalizeGameData(finalScore, snakeLength, foodConsumed,
                    activeDifficulty != null ? activeDifficulty : Difficulty.NORMAL,
                    activeMaze       != null ? activeMaze       : MazeType.EMPTY,
                    elapsedTime);

        if (panelCallback != null) panelCallback.onGameOver(finalScore);
    }

    // ── Direction (R5) ────────────────────────────────────────────────────────

    public void setDirection(Direction dir) {
        if (dir == null || gameOver || isPaused) return;
        if (dir != Direction.NONE && dir.opposite() != currentDirection)
            currentDirection = dir;
    }

    // ── Board painting ────────────────────────────────────────────────────────

    private void paintCell(int row, int col, int colorIndex) {
        if (panelCallback != null) panelCallback.setCellColor(row, col, colorIndex);
    }

    private void paintFullBoard() {
        if (panelCallback == null) return;
        for (int r = 0; r < GRID_SIZE; r++)
            for (int c = 0; c < GRID_SIZE; c++)
                panelCallback.setCellColor(r, c, COLOR_EMPTY);
        if (activeMaze == MazeType.OBSTACLES)
            for (int r = 0; r < GRID_SIZE; r++)
                for (int c = 0; c < GRID_SIZE; c++)
                    if (OBSTACLE_LAYOUT[r][c]) panelCallback.setCellColor(r, c, COLOR_OBSTACLE);
        for (int[] seg : snakeBody) panelCallback.setCellColor(seg[0], seg[1], COLOR_SNAKE);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public boolean isPaused()               { return isPaused; }
    public boolean isGameOver()             { return gameOver; }
    public int getCurrentScore()            { return currentScore; }
    public int getElapsedTime()             { return elapsedTime; }
    public int getSnakeLength()             { return snakeLength; }
    public int getFoodConsumed()            { return foodConsumed; }
    public MazeType getActiveMaze()         { return activeMaze; }
    public Difficulty getActiveDifficulty() { return activeDifficulty; }
    public Direction getCurrentDirection()  { return currentDirection; }

    public List<int[]> getSnakeBody() {
        List<int[]> copy = new ArrayList<>();
        if (snakeBody != null)
            for (int[] seg : snakeBody) copy.add(new int[]{seg[0], seg[1]});
        return copy;
    }

    public int[] getFoodPos() {
        return foodPos == null ? null : new int[]{foodPos[0], foodPos[1]};
    }

    public static boolean[][] getObstacleLayout() { return OBSTACLE_LAYOUT; }
}
