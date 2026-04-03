package snakeplus.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import snakeplus.core.KeyboardListenerNew;
import snakeplus.core.SquarePanel;
import snakeplus.extension.Difficulty;
import snakeplus.extension.GameDataManager;
import snakeplus.extension.GameEngine;
import snakeplus.extension.MazeType;
import snakeplus.extension.SessionManager;

/**
 * Game screen — 20×20 grid + HUD side panel.
 * A3 Section 15.3, UC-08.
 * Owner: Part 5 (adapted by Part 4 to match the perfect reference).
 * Test cases: TC-18, TC-22, ITC-03
 *
 * Visual design matches the perfect reference GameEngine exactly:
 * - White background overall
 * - Top bar: 🐍 SnakePlus title + "Arrow keys to move • Space to pause" hint
 * - Control row: "Score: N" + Restart + Menu buttons
 * - Game board: soft warm-white background, subtle sage grid lines, dark green
 * border
 * Snake = green rounded rects, Food = red circle, Obstacles = dark slate
 * squares
 * Game-over overlay (black 70%) and pause overlay (black 47%)
 * - Right side panel: white, "Game Info" + 5 coloured info tiles +
 * Controls hint box at the bottom
 *
 * Constants (from SnakePlus.java):
 * GRID_SIZE = 20, CELL_SIZE = 22
 *
 * Keyboard:
 * Arrow keys — queue direction (max 2 ahead, no 180° reversal)
 * Space — toggle pause
 * R — restart (game over state)
 * M — menu (game over state)
 */
public class GamePanel extends JPanel implements GameEngine.GamePanelCallback {

    private static final int GRID_SIZE = GameEngine.GRID_SIZE;

    private static final Color[] CELL_COLORS = {
            Color.DARK_GRAY, // 0 = snake
            Color.BLUE, // 1 = food
            Color.WHITE, // 2 = empty
            Color.GRAY // 3 = obstacle (Phase 0 addition)
    };

    // ── Grid ──────────────────────────────────────────────────────────────────
    // grid[row][col] — row-major, matches GameEngine coordinate convention
    private final SquarePanel[][] grid = new SquarePanel[GRID_SIZE][GRID_SIZE];

    // ── HUD labels ────────────────────────────────────────────────────────────
    private JLabel lblPlayerName;
    private JLabel lblDifficulty;
    private JLabel lblMazeType;
    private JLabel lblScore;
    private JLabel lblTime;
    private JLabel lblLength;

    // ── Overlays ──────────────────────────────────────────────────────────────
    private JPanel gameOverOverlay;
    private JLabel lblGameOverScore;
    private JPanel pauseOverlay;

    // ── Engine ────────────────────────────────────────────────────────────────
    private GameEngine engine;
    private final MainFrame frame;

    // ── Constructor ───────────────────────────────────────────────────────────

    // Grid constants matching the perfect reference
    private static final int GRID = 20;
    private static final int CELL = 22;
    private static final int BOARD_PX = GRID * CELL; // 440

    // Game state
    private List<int[]> snake;
    private final LinkedList<int[]> dirQueue = new LinkedList<>();
    private int[] direction = { 1, 0 };
    private int[] food;
    private List<int[]> obstacles = new ArrayList<>();
    private boolean gameOver, isPaused;
    private boolean waitingForFirstKey = true; // NEW: game starts paused until first key
    private int currentScore, elapsedTime, foodEaten;
    private String username, activeDifficulty, activeMaze;

    private long gameStartTime; // Timestamp when game actually starts (first key press)
    private long gameEndTime; // Timestamp when game ends

    // Swing timers
    private javax.swing.Timer gameTimer, clockTimer;

    // UI widgets updated during play
    private JLabel scoreLabel, timeLabel, lengthLabel, diffLabel, mazeLabel, playerLabel;
    private Board board;

    // ── constructor ───────────────────────────────────────────────────────────

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        buildLayout();

        // Ensure this panel is focusable and request focus when shown
        setFocusable(true);
        addHierarchyListener(e -> {
            if (e.getID() == HierarchyEvent.SHOWING_CHANGED && isShowing()) {
                requestFocusInWindow();
            }
        });

    }

    // ── layout construction ───────────────────────────────────────────────────

    /**
     * Builds the full panel layout once.
     * Matches GameEngine.buildLayout() + buildSidePanel() in the perfect reference.
     */
    private void buildLayout() {
        removeAll();
        setBackground(Color.WHITE);

        // ── Top bar ───────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout(0, 4));
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(new EmptyBorder(16, 20, 8, 20));

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        titleRow.setBackground(Color.WHITE);
        JLabel snakeIcon = new JLabel("\uD83D\uDC0D");
        snakeIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        snakeIcon.setForeground(new Color(34, 197, 94));
        JLabel titleLbl = new JLabel("SnakePlus");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLbl.setForeground(new Color(30, 41, 59));
        titleRow.add(snakeIcon);
        titleRow.add(titleLbl);

        JLabel hintLbl = new JLabel(
                "Arrow keys to move \u2022 Space to pause", SwingConstants.CENTER);
        hintLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hintLbl.setForeground(new Color(107, 114, 128));

        topBar.add(titleRow, BorderLayout.CENTER);
        topBar.add(hintLbl, BorderLayout.SOUTH);

        // ── Control bar (Score + Restart + Menu) ──────────────────────────────

        JPanel ctrlBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        ctrlBar.setBackground(Color.WHITE);
        ctrlBar.setBorder(new EmptyBorder(0, 20, 0, 0));

        // Create a styled panel for the score
        JPanel scorePanel = new JPanel();
        scorePanel.setBackground(new Color(34, 197, 94)); // Green background
        scorePanel.setBorder(new CompoundBorder(
                new LineBorder(new Color(21, 128, 61), 1, true), // Dark green border
                new EmptyBorder(4, 12, 4, 12)));
        scorePanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));

        scoreLabel = new JLabel("Score: 0");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        scoreLabel.setForeground(Color.WHITE); // White text
        scorePanel.add(scoreLabel);

        JButton restartBtn = smallBtn("Restart", new Color(59, 130, 246));
        restartBtn.addActionListener(e -> restartGame());
        JButton menuBtn = smallBtn("Menu", new Color(107, 114, 128));
        menuBtn.addActionListener(e -> {
            stopTimers();
            frame.showCard("menu");
        });

        ctrlBar.add(scorePanel);
        ctrlBar.add(restartBtn);
        ctrlBar.add(menuBtn);

        // ── Board ─────────────────────────────────────────────────────────────
        board = new Board();
        JPanel boardWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        boardWrap.setBackground(new Color(240, 245, 238));
        boardWrap.add(board);

        // ── Side panel ────────────────────────────────────────────────────────
        JPanel sidePanel = buildSidePanel();

        // ── Main area with vertical centering for the board ─────────────────────
        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(new Color(240, 245, 238));

        // Create a vertical centering wrapper for the board only
        JPanel boardCenterWrapper = new JPanel(new GridBagLayout());
        boardCenterWrapper.setBackground(new Color(240, 245, 238));
        boardCenterWrapper.add(boardWrap);

        mainArea.add(boardCenterWrapper, BorderLayout.CENTER);
        mainArea.add(sidePanel, BorderLayout.EAST);

        // ── Assemble ──────────────────────────────────────────────────────────
        JPanel north = new JPanel();
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.setBackground(Color.WHITE);
        north.add(topBar);
        north.add(ctrlBar);

        add(north, BorderLayout.NORTH);
        add(mainArea, BorderLayout.CENTER);

        // Key listener on this panel
        setFocusable(true);
    }

    /**
     * Builds the right-side "Game Info" HUD panel.
     * Matches GameEngine.buildSidePanel() in the perfect reference exactly.
     */
    private JPanel buildSidePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(220, 0));
        panel.setBorder(new EmptyBorder(10, 10, 10, 20));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Game Info");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(30, 41, 59));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(new javax.swing.border.MatteBorder(0, 0, 2, 0, new Color(226, 232, 240)));

        panel.add(title);
        panel.add(Box.createVerticalStrut(16));

        // Info tiles — order, colours and initial values from perfect reference
        timeLabel = infoTile(panel, "Time", "0:00", new Color(239, 246, 255), new Color(37, 99, 235));
        lengthLabel = infoTile(panel, "Snake Length", "1", new Color(240, 253, 244), new Color(21, 128, 61));
        diffLabel = infoTile(panel, "Difficulty", "medium", new Color(250, 245, 255), new Color(126, 34, 206));
        mazeLabel = infoTile(panel, "Maze Type", "empty", new Color(255, 247, 237), new Color(194, 65, 12));
        playerLabel = infoTile(panel, "Player", "---", new Color(249, 250, 251), new Color(55, 65, 81));

        panel.add(Box.createVerticalGlue());

        // Controls hint box
        JPanel ctrlHint = new JPanel();
        ctrlHint.setBackground(new Color(249, 250, 251));
        ctrlHint.setBorder(new CompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        ctrlHint.setLayout(new BoxLayout(ctrlHint, BoxLayout.Y_AXIS));
        ctrlHint.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        ctrlHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel ctrlTitle = new JLabel("\u25A0 Controls:");
        ctrlTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        ctrlTitle.setForeground(new Color(107, 114, 128));

        JLabel ctrlText = new JLabel("<html>↑ ↓ ← → : Move<br>Space : Pause</html>");
        ctrlText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        ctrlText.setForeground(new Color(107, 114, 128));

        ctrlHint.add(ctrlTitle);
        ctrlHint.add(ctrlText);
        panel.add(ctrlHint);
        return panel;
    }

    // ── game session ──────────────────────────────────────────────────────────

    /**
     * (Re)initialises a game session.
     * Called by MainFrame.showCard("game") and by the Restart button.
     * Matches GameEngine.initSession() in the perfect reference.
     */
    public void initSession() {
        stopTimers();

        username = SessionManager.getInstance().getCurrentUserName();
        if (username == null)
            username = "Player";

        // Pull difficulty and maze from the main menu selections
        MainMenuPanel menu = frame.getMainMenuPanel();
        activeDifficulty = menu.getSelectedDifficulty().name().toLowerCase();
        activeMaze = menu.getSelectedMaze().name().toLowerCase();

        // Reset state
        snake = new ArrayList<>();
        snake.add(new int[] { 10, 10 });
        direction = new int[] { 1, 0 };
        dirQueue.clear();
        gameOver = false;
        isPaused = false;
        waitingForFirstKey = true; // NEW: waiting for first arrow key

        gameStartTime = 0; // Reset start time

        currentScore = 0;
        elapsedTime = 0;
        foodEaten = 0;

        // Obstacles
        obstacles = new ArrayList<>();
        if ("obstacles".equals(activeMaze)) {
            Random rng = new Random();
            for (int i = 0; i < 10; i++) {
                int ox = rng.nextInt(GRID - 4) + 2;
                int oy = rng.nextInt(GRID - 4) + 2;
                if (ox != 10 || oy != 10)
                    obstacles.add(new int[] { ox, oy });
            }
        }

        food = spawnFood();
        updateHUD();
        board.repaint();

        // Game speed — matches DIFFICULTY_SPEEDS in the reference
        int speed = switch (activeDifficulty) {
            case "easy" -> 200;
            case "hard" -> 100;
            default -> 150;
        };

        SwingUtilities.invokeLater(() -> {
            requestFocusInWindow();
        });
    }

    // ── game loop ─────────────────────────────────────────────────────────────

    private void updateMovement() {

        if (gameOver || isPaused || waitingForFirstKey)
            return;

        if (gameOver || isPaused)
            return;

        // Apply next queued direction (if not a 180° reversal)
        if (!dirQueue.isEmpty()) {
            int[] next = dirQueue.poll();
            if (next[0] + direction[0] != 0 || next[1] + direction[1] != 0)
                direction = next;
        }

        int[] h = snake.get(0);
        int[] nh = { h[0] + direction[0], h[1] + direction[1] };

        if (checkCollisions(nh)) {
            processGameOver();
            return;
        }

        snake.add(0, nh);
        /*
         * if (nh[0] == food[0] && nh[1] == food[1]) {
         * foodEaten++;
         * // Score = food * 10 * difficulty multiplier (Issue 8)
         * currentScore = (int) Math.round(foodEaten * 10 * difficultyMultiplier());
         * scoreLabel.setText("Score: " + currentScore);
         * lengthLabel.setText(String.valueOf(snake.size()));
         * food = spawnFood();
         * }
         */
        if (nh[0] == food[0] && nh[1] == food[1]) {
            foodEaten++;
            // Score = food * 10 * difficulty multiplier * maze multiplier
            double difficultyMult = difficultyMultiplier();
            double mazeMult = getMazeMultiplier(); // NEW
            currentScore = (int) Math.round(foodEaten * 10 * difficultyMult * mazeMult);
            scoreLabel.setText("Score: " + currentScore);
            lengthLabel.setText(String.valueOf(snake.size()));
            food = spawnFood();
        }

        else {
            snake.remove(snake.size() - 1);
        }
        board.repaint();
    }

    private boolean checkCollisions(int[] h) {
        if (h[0] < 0 || h[0] >= GRID || h[1] < 0 || h[1] >= GRID)
            return true;
        for (int[] o : obstacles)
            if (o[0] == h[0] && o[1] == h[1])
                return true;
        for (int[] s : snake)
            if (s[0] == h[0] && s[1] == h[1])
                return true;
        return false;
    }

    private int[] spawnFood() {
        Random rng = new Random();
        outer: while (true) {
            int fx = rng.nextInt(GRID), fy = rng.nextInt(GRID);
            for (int[] o : obstacles)
                if (o[0] == fx && o[1] == fy)
                    continue outer;
            for (int[] s : snake)
                if (s[0] == fx && s[1] == fy)
                    continue outer;
            return new int[] { fx, fy };
        }
    }

    private double difficultyMultiplier() {
        return switch (activeDifficulty) {
            case "easy" -> 1.0;
            case "hard" -> 2.0;
            default -> 1.5;
        };
    }

    // NEW: Maze multiplier for scoring (Phase 0 addition)
    private double getMazeMultiplier() {
        if ("obstacles".equals(activeMaze)) {
            return 2.0; // 2x bonus for obstacle maze
        }
        return 1.0; // Empty maze = normal score
    }

    // ── key handling ──────────────────────────────────────────────────────────

    private void handleKey(int code) {
        if (gameOver) {
            if (code == KeyEvent.VK_R)
                initSession();
            if (code == KeyEvent.VK_M) {
                stopTimers();
                frame.showCard("menu");
            }
            return;
        }

        // NEW: If waiting for first key, start the game on any arrow key press
        if (waitingForFirstKey) {
            if (code == KeyEvent.VK_UP || code == KeyEvent.VK_DOWN ||
                    code == KeyEvent.VK_LEFT || code == KeyEvent.VK_RIGHT) {

                waitingForFirstKey = false;

                gameStartTime = System.currentTimeMillis(); // Record actual start time

                // Start the game timer
                int speed = switch (activeDifficulty) {
                    case "easy" -> 200;
                    case "hard" -> 100;
                    default -> 150;
                };
                gameTimer = new javax.swing.Timer(speed, e -> updateMovement());
                gameTimer.start();

                // Start the clock timer
                clockTimer = new javax.swing.Timer(1000, e -> {
                    if (!gameOver && !isPaused) {
                        elapsedTime++;
                        timeLabel.setText(formatTime(elapsedTime));
                    }
                });
                clockTimer.start();

                // FIX: Set direction directly based on the key pressed (no queue, no reversal
                // check)
                switch (code) {
                    case KeyEvent.VK_UP -> direction = new int[] { 0, -1 };
                    case KeyEvent.VK_DOWN -> direction = new int[] { 0, 1 };
                    case KeyEvent.VK_LEFT -> direction = new int[] { -1, 0 };
                    case KeyEvent.VK_RIGHT -> direction = new int[] { 1, 0 };
                }
                dirQueue.clear(); // Clear any pending queued directions
                return; // Don't fall through to normal handling

                // Now process the arrow key for actual movement
                // Fall through to normal key handling
            } else if (code == KeyEvent.VK_SPACE) {
                // Space does nothing while waiting (or could show a message)
                return;
            } else {
                // Any other key does nothing while waiting
                return;
            }
        }

        int[] last = dirQueue.isEmpty() ? direction : dirQueue.peekLast();
        switch (code) {
            case KeyEvent.VK_UP -> {
                if (last[1] == 0)
                    enqueue(new int[] { 0, -1 });
            }
            case KeyEvent.VK_DOWN -> {
                if (last[1] == 0)
                    enqueue(new int[] { 0, 1 });
            }
            case KeyEvent.VK_LEFT -> {
                if (last[0] == 0)
                    enqueue(new int[] { -1, 0 });
            }
            case KeyEvent.VK_RIGHT -> {
                if (last[0] == 0)
                    enqueue(new int[] { 1, 0 });
            }
            case KeyEvent.VK_SPACE -> togglePause();
        }
    }

    private void enqueue(int[] d) {
        if (dirQueue.size() < 2)
            dirQueue.add(d);
    }

    private void togglePause() {
        if (waitingForFirstKey)
            return; // Can't pause before game starts
        isPaused = !isPaused;
        board.repaint();
    }

    // ── game over ─────────────────────────────────────────────────────────────

    private void processGameOver() {
        gameOver = true;

        gameEndTime = System.currentTimeMillis(); // Record end time
        // Calculate actual duration in seconds
        long actualDurationSeconds = 0;
        if (gameStartTime > 0) {
            actualDurationSeconds = (gameEndTime - gameStartTime) / 1000;
        }

        finalizeGameData(actualDurationSeconds);
        stopTimers();
        board.repaint();
    }

    /**
     * Delegates persistence to GameDataManager.
     * Uses the actual repo API: startTracking() + finalizeGameData(score, length,
     * food, diff, maze).
     */

    /*
     * private void finalizeGameData() {
     * try {
     * Difficulty diff = Difficulty.valueOf(activeDifficulty.toUpperCase());
     * MazeType maze = MazeType.valueOf(activeMaze.toUpperCase());
     * 
     * GameDataManager gdm = new GameDataManager(frame.getDb());
     * gdm.startTracking();
     * gdm.finalizeGameData(currentScore, snake.size(), foodEaten, diff, maze);
     * } catch (Exception ex) {
     * JOptionPane.showMessageDialog(this,
     * "ERROR: game was unable to be saved.\n" + ex.getMessage(),
     * "Save Error", JOptionPane.ERROR_MESSAGE);
     * }
     * }
     */
    private void finalizeGameData(long actualDurationSeconds) {
        try {
            Difficulty diff = Difficulty.valueOf(activeDifficulty.toUpperCase());
            MazeType maze = MazeType.valueOf(activeMaze.toUpperCase());

            GameDataManager gdm = new GameDataManager(frame.getDb());
            gdm.startTracking();
            // Pass the actual duration instead of elapsedTime
            boolean saved = gdm.finalizeGameData(currentScore, snake.size(), foodEaten, diff, maze,
                    (int) actualDurationSeconds);
            if (!saved) {
                JOptionPane.showMessageDialog(this,
                        "ERROR: game was unable to be saved.",
                        "Save Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "ERROR: game was unable to be saved.\n" + ex.getMessage(),
                    "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Called when the game panel is shown - ensures keyboard focus is on the game
     * board
     */
    public void requestGameFocus() {
        requestFocusInWindow();
        // Also make sure the board panel itself doesn't steal focus
        if (board != null) {
            board.setFocusable(false);
        }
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

    // ── HUD helpers ───────────────────────────────────────────────────────────

    private void updateHUD() {
        if (activeDifficulty == null)
            activeDifficulty = "medium";
        if (activeMaze == null)
            activeMaze = "empty";
        scoreLabel.setText("Score: " + currentScore);
        timeLabel.setText(formatTime(elapsedTime));
        lengthLabel.setText(String.valueOf(snake != null && !snake.isEmpty() ? snake.size() : 1));
        diffLabel.setText(cap(activeDifficulty));
        mazeLabel.setText(cap(activeMaze));
        playerLabel.setText(username != null ? username : "---");
    }

    private static String formatTime(int sec) {
        return sec / 60 + ":" + String.format("%02d", sec % 60);
    }

    private static String cap(String s) {
        if (s == null || s.isEmpty())
            return s;
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    // ── UI factory helpers ────────────────────────────────────────────────────

    /**
     * Creates a coloured info tile and adds it to {@code parent}.
     * Returns the value JLabel so updateHUD() can update it.
     * Matches GameEngine.infoTile() in the perfect reference.
     */
    private JLabel infoTile(JPanel parent, String header, String initVal,
            Color bg, Color fg) {
        JPanel tile = new JPanel();
        tile.setBackground(bg);
        tile.setBorder(new EmptyBorder(10, 12, 10, 12));
        tile.setLayout(new BoxLayout(tile, BoxLayout.Y_AXIS));
        tile.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        tile.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hdr = new JLabel(header);
        hdr.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hdr.setForeground(new Color(107, 114, 128));

        JLabel val = new JLabel(initVal);
        val.setFont(new Font("Segoe UI", Font.BOLD, 22));
        val.setForeground(fg);

        tile.add(hdr);
        tile.add(val);
        parent.add(tile);
        parent.add(Box.createVerticalStrut(8));
        return val;
    }

    /** Small opaque button for the control bar (Restart / Menu). */
    private JButton smallBtn(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(new EmptyBorder(5, 14, 5, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Board canvas ──────────────────────────────────────────────────────────

    /**
     * Inner canvas that draws the 20×20 grid.
     * Matches GameEngine.GameBoard in the perfect reference exactly:
     *   - Soft warm-white background (245, 248, 243)
     *   - Subtle sage grid lines (210, 222, 207)
     *   - Dark green border (160, 185, 155)
     *   - Snake: green rounded rects (34, 197, 94)
     *   - Food: red circle (239, 68, 68)
     *   - Obstacles: dark slate squares (71, 85, 105)
     *   - Game-over overlay: black 70%  with text
     *   - Pause overlay: black 47% with "PAUSED"
     */
    private class Board extends JPanel {
        private static final int OFF = 1;   // inner pixel offset

        Board() {
            int sz = BOARD_PX + OFF * 2;
            setPreferredSize(new Dimension(sz + 6, sz + 6));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (engine == null) return;

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            // Board background
            g2.setColor(new Color(245, 248, 243));
            g2.fillRect(OFF, OFF, BOARD_PX, BOARD_PX);

            // Grid lines
            g2.setColor(new Color(210, 222, 207));
            for (int i = 0; i <= GRID; i++) {
                g2.drawLine(OFF + i * CELL, OFF, OFF + i * CELL, OFF + BOARD_PX);
                g2.drawLine(OFF, OFF + i * CELL, OFF + BOARD_PX, OFF + i * CELL);
            }

            // Board border
            g2.setColor(new Color(160, 185, 155));
            g2.setStroke(new java.awt.BasicStroke(2));
            g2.drawRect(OFF, OFF, BOARD_PX, BOARD_PX);
            g2.setStroke(new java.awt.BasicStroke(1));

            // Obstacles — read from GameEngine static layout
            // *** COORDINATE SWAP: engine returns {row, col}, Board draws {x=col, y=row} ***
            if (engine.getActiveMaze() == MazeType.OBSTACLES) {
                boolean[][] layout = GameEngine.getObstacleLayout();
                g2.setColor(new Color(71, 85, 105));
                for (int r = 0; r < GRID; r++)
                    for (int c = 0; c < GRID; c++)
                        if (layout[r][c])
                            g2.fillRect(OFF + c * CELL + 1, OFF + r * CELL + 1,
                                        CELL - 2, CELL - 2);
            }

            // Snake — SWAP: seg[0]=row→y, seg[1]=col→x
            g2.setColor(new Color(34, 197, 94));
            for (int[] seg : engine.getSnakeBody())
                g2.fillRoundRect(OFF + seg[1] * CELL + 1, OFF + seg[0] * CELL + 1,
                                CELL - 2, CELL - 2, 4, 4);

            // Food — SWAP: food[0]=row→y, food[1]=col→x
            int[] fp = engine.getFoodPos();
            if (fp != null) {
                g2.setColor(new Color(239, 68, 68));
                g2.fillOval(OFF + fp[1] * CELL + 3, OFF + fp[0] * CELL + 3,
                            CELL - 6, CELL - 6);
            }

            // Game-over overlay
            if (engine.isGameOver()) {
                g2.setColor(new Color(0, 0, 0, 180));
                g2.fillRect(OFF, OFF, BOARD_PX, BOARD_PX);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
                drawCentred(g2, "Game Over!", OFF + BOARD_PX / 2 - 30);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                drawCentred(g2, "Final Score: " + engine.getCurrentScore(),
                            OFF + BOARD_PX / 2 + 4);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                drawCentred(g2, "R = Restart   M = Menu", OFF + BOARD_PX / 2 + 28);
            }
            // Pause overlay
            else if (engine.isPaused()) {
                g2.setColor(new Color(0, 0, 0, 120));
                g2.fillRect(OFF, OFF, BOARD_PX, BOARD_PX);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
                drawCentred(g2, "PAUSED", OFF + BOARD_PX / 2);
            }
        }

        /** Draws a string horizontally centred within the board. */
        private void drawCentred(Graphics2D g2, String text, int y) {
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, OFF + (BOARD_PX - fm.stringWidth(text)) / 2, y);
        }
    }

    // ── Build helpers ─────────────────────────────────────────────────────────

    private void buildGrid() {
        JPanel gridPanel = new JPanel(new GridLayout(GRID_SIZE, GRID_SIZE, 0, 0));
        gridPanel.setBackground(Color.BLACK);
        gridPanel.setPreferredSize(new Dimension(500, 500));

        for (int row = 0; row < GRID_SIZE; row++) {
            for (int col = 0; col < GRID_SIZE; col++) {
                SquarePanel cell = new SquarePanel(Color.WHITE);
                grid[row][col] = cell;
                gridPanel.add(cell);   // GridLayout fills left-to-right, top-to-bottom
            }
        }
        add(gridPanel, BorderLayout.CENTER);
    }

    private void buildHUD() {
        JPanel hud = new JPanel();
        hud.setLayout(new BoxLayout(hud, BoxLayout.Y_AXIS));
        hud.setBackground(new Color(30, 30, 30));
        hud.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));
        hud.setPreferredSize(new Dimension(190, 500));

        lblPlayerName = hudLabel("Player: —");
        lblDifficulty = hudLabel("Difficulty: —");
        lblMazeType   = hudLabel("Maze: —");
        lblScore      = hudLabel("Score: 0");
        lblTime       = hudLabel("Time: 0:00");
        lblLength     = hudLabel("Length: 3");

        hud.add(Box.createVerticalStrut(8));
        hud.add(boldHudLabel("SnakePlus"));
        hud.add(Box.createVerticalStrut(18));
        hud.add(lblPlayerName);
        hud.add(Box.createVerticalStrut(6));
        hud.add(lblDifficulty);
        hud.add(Box.createVerticalStrut(6));
        hud.add(lblMazeType);
        hud.add(Box.createVerticalStrut(18));
        hud.add(boldHudLabel("Score"));
        hud.add(lblScore);
        hud.add(Box.createVerticalStrut(6));
        hud.add(boldHudLabel("Time"));
        hud.add(lblTime);
        hud.add(Box.createVerticalStrut(6));
        hud.add(boldHudLabel("Length"));
        hud.add(lblLength);
        hud.add(Box.createVerticalGlue());
        hud.add(hintLabel("P = Pause"));

        add(hud, BorderLayout.EAST);
    }

    private void buildOverlays() {
        // Game-over overlay — shown via glass pane on game over
        gameOverOverlay = new JPanel();
        gameOverOverlay.setLayout(new BoxLayout(gameOverOverlay, BoxLayout.Y_AXIS));
        gameOverOverlay.setOpaque(false);
        gameOverOverlay.setVisible(false);

        JLabel goLabel = centredLabel("GAME OVER", 28, Font.BOLD, Color.RED);
        lblGameOverScore = centredLabel("Score: 0", 22, Font.BOLD, Color.WHITE);

        JButton btnPlayAgain = UiHelper.primaryBtn("Play Again", UiHelper.BTN_GREEN);
        btnPlayAgain.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPlayAgain.setMaximumSize(new Dimension(200, 40));
        btnPlayAgain.addActionListener(e -> restartGame());

        JButton btnMenu = UiHelper.primaryBtn("Main Menu", UiHelper.BTN_BLUE);
        btnMenu.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnMenu.setMaximumSize(new Dimension(200, 40));
        btnMenu.addActionListener(e -> {
            hideGameOver();
            frame.showCard("menu");
        });

        gameOverOverlay.add(Box.createVerticalGlue());
        gameOverOverlay.add(goLabel);
        gameOverOverlay.add(Box.createVerticalStrut(10));
        gameOverOverlay.add(lblGameOverScore);
        gameOverOverlay.add(Box.createVerticalStrut(20));
        gameOverOverlay.add(btnPlayAgain);
        gameOverOverlay.add(Box.createVerticalStrut(8));
        gameOverOverlay.add(btnMenu);
        gameOverOverlay.add(Box.createVerticalGlue());

        // Pause overlay
        pauseOverlay = new JPanel(new GridBagLayout());
        pauseOverlay.setOpaque(false);
        pauseOverlay.setVisible(false);
        JLabel pauseLabel = new JLabel("PAUSED — Press P to resume");
        pauseLabel.setFont(new Font("Arial", Font.BOLD, 16));
        pauseLabel.setForeground(Color.WHITE);
        pauseOverlay.add(pauseLabel);
    }

    // ── Label factories ───────────────────────────────────────────────────────

    private JLabel hudLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.LIGHT_GRAY);
        l.setFont(new Font("Arial", Font.PLAIN, 13));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel boldHudLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel hintLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(100, 100, 100));
        l.setFont(new Font("Arial", Font.ITALIC, 11));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel centredLabel(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Arial", style, size));
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    // ── Entry point ───────────────────────────────────────────────────────────

    /**
     * Called by MainFrame.showCard("game").
     * Reads difficulty + maze from MainMenuPanel, creates a fresh engine,
     * wires it up, and starts the session.
     */
    public void startGame() {
        // Stop any previous session
        if (this.engine != null && !this.engine.isGameOver()) {
            this.engine.processGameOver();
        }

        // Remove old keyboard listeners
        for (java.awt.event.KeyListener kl : getKeyListeners()) {
            removeKeyListener(kl);
        }

        hideGameOver();

        // Read settings from MainMenuPanel
        MainMenuPanel menu = frame.getMainMenuPanel();
        Difficulty diff = (menu != null) ? menu.getSelectedDifficulty() : Difficulty.NORMAL;
        MazeType   maze = (menu != null) ? menu.getSelectedMaze()       : MazeType.EMPTY;

        // Build engine
        GameDataManager gdm = new GameDataManager(frame.getDb());
        this.engine = new GameEngine(gdm);
        this.engine.setDifficulty(diff);
        this.engine.setMap(maze);
        this.engine.setPanelCallback(this);

        // Update player name label
        String name = SessionManager.getInstance().getCurrentUserName();
        lblPlayerName.setText("Player: " + (name != null ? name : "—"));

        // Keyboard
        setFocusable(true);
        playerLabel.setText(name != null ? name : "---");
        addKeyListener(new KeyboardListenerNew(engine));
        requestFocusInWindow();

        engine.initSession();
    }

    private void restartGame() {
        hideGameOver();
        requestFocusInWindow();
        if (engine != null) engine.initSession();
    }

    // ── GameEngine.GamePanelCallback ──────────────────────────────────────────

    @Override
    public void setCellColor(int row, int col, int colorIndex) {
        // Board reads from engine directly; just request repaint
        if (board != null) board.repaint();
    }

    @Override
    public void updateHUD(int score, int elapsedSeconds, int snakeLen,
                        Difficulty difficulty, MazeType mazeType) {
        scoreLabel.setText("Score: " + score);
        lengthLabel.setText(String.valueOf(snakeLen));
        int m = elapsedSeconds / 60, s = elapsedSeconds % 60;
        timeLabel.setText(String.format("%d:%02d", m, s));
        if (difficulty != null)
            diffLabel.setText(difficulty.name().charAt(0)
                + difficulty.name().substring(1).toLowerCase());
        if (mazeType != null)
            mazeLabel.setText(mazeType == MazeType.EMPTY ? "Empty" : "Obstacles");
        playerLabel.setText(SessionManager.getInstance().getCurrentUserName());
    }

    @Override
    public void onGameOver(int finalScore) {
        scoreLabel.setText("Score: " + finalScore);
        board.repaint();
        // If you want the glass-pane overlay, call showGameOver() here too
    }

    // ── Overlay management ────────────────────────────────────────────────────

    private void showGameOver() {
        // Use the frame's glass pane for the semi-transparent overlay
        JPanel glass = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0, 0, 0, 160));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        glass.setOpaque(false);
        gameOverOverlay.setVisible(true);
        glass.add(gameOverOverlay);
        frame.setGlassPane(glass);
        glass.setVisible(true);
    }

    private void hideGameOver() {
        Component gp = frame.getGlassPane();
        if (gp != null) gp.setVisible(false);
        gameOverOverlay.setVisible(false);
    }

    // ── Getters for tests ─────────────────────────────────────────────────────

    public SquarePanel[][] getGrid()          { return grid; }
    public JLabel getLblScore()               { return lblScore; }
    public JLabel getLblTime()                { return lblTime; }
    public JLabel getLblLength()              { return lblLength; }
    public JLabel getLblPlayerName()          { return lblPlayerName; }
    public JLabel getLblDifficulty()          { return lblDifficulty; }
    public JLabel getLblMazeType()            { return lblMazeType; }
    public JPanel getGameOverOverlay()        { return gameOverOverlay; }
    public JPanel getPauseOverlay()           { return pauseOverlay; }
}
