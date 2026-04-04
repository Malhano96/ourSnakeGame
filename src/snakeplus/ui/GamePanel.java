package snakeplus.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
//import java.util.Random;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
//import snakeplus.core.KeyboardListenerNew;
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

    @Override
    public void onRestart() { startGame(); }

    @Override
    public void onMenu() { frame.showCard("menu"); }

    private static final int GRID_SIZE = GameEngine.GRID_SIZE;

    // ── Grid ──────────────────────────────────────────────────────────────────
    private final SquarePanel[][] grid = new SquarePanel[GRID_SIZE][GRID_SIZE];

    // ── HUD labels ────────────────────────────────────────────────────────────
 /*   private JLabel lblDifficulty;
    private JLabel lblMazeType;
    private JLabel lblScore;
    private JLabel lblTime;
    private JLabel lblLength;
*/
    // ── Overlays ──────────────────────────────────────────────────────────────
    private JPanel gameOverOverlay;
    private JPanel pauseOverlay;

    // ── Engine ────────────────────────────────────────────────────────────────
    private GameEngine engine;
    private final MainFrame frame;

    // ── Constructor ───────────────────────────────────────────────────────────

    // Grid constants matching the perfect reference
    private static final int GRID = GRID_SIZE;
    private static final int CELL = 22;
    private static final int BOARD_PX = GRID * CELL; // 440
/*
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
*/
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
            if ((e.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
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
        snakeIcon.setBorder(new javax.swing.border.EmptyBorder(8, 0, 0, 0)); // Add top padding for emoji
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

        JButton restartBtn = UiHelper.smallBtn("Restart", new Color(59, 130, 246));
        restartBtn.addActionListener(e -> startGame());        
        JButton menuBtn = UiHelper.smallBtn("Menu", new Color(107, 114, 128));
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
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (engine != null) engine.handleKey(e.getKeyCode());
            }
        });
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
        timeLabel = UiHelper.infoTile(panel, "Time", "0:00", new Color(239, 246, 255), new Color(37, 99, 235));
        lengthLabel = UiHelper.infoTile(panel, "Snake Length", "1", new Color(240, 253, 244), new Color(21, 128, 61));
        diffLabel = UiHelper.infoTile(panel, "Difficulty", "medium", new Color(250, 245, 255), new Color(126, 34, 206));
        mazeLabel = UiHelper.infoTile(panel, "Maze Type", "empty", new Color(255, 247, 237), new Color(194, 65, 12));
        playerLabel = UiHelper.infoTile(panel, "Player", "---", new Color(249, 250, 251), new Color(55, 65, 81));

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







/*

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
*/
    // ── game over ─────────────────────────────────────────────────────────────

/*    private void processGameOver() {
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
*/
    /**
     * Delegates persistence to GameDataManager.
     * Uses the actual repo API: startTracking() + finalizeGameData(score, length,
     * food, diff, maze).
     */
    /*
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
*/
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

    /*
    private void updateHUD() {
        if (activeDifficulty == null)
            activeDifficulty = "medium";
        if (activeMaze == null)
            activeMaze = "empty";
        scoreLabel.setText("Score: " + currentScore);
        timeLabel.setText(UiHelper.formatTime(elapsedTime));
        lengthLabel.setText(String.valueOf(snake != null && !snake.isEmpty() ? snake.size() : 1));
        diffLabel.setText(UiHelper.cap(activeDifficulty));
        mazeLabel.setText(UiHelper.cap(activeMaze));
        playerLabel.setText(username != null ? username : "---");
    }
*/


    // ── UI factory helpers ────────────────────────────────────────────────────





    // ── Board canvas ──────────────────────────────────────────────────────────

    /**
     * Inner canvas that draws the 20×20 grid.
     * Matches GameEngine.GameBoard in the reference exactly:
     * - Off-white background (245, 248, 243)
     * - Sage grid lines (210, 222, 207)
     * - Dark green border (160, 185, 155)
     * - Snake: green rounded rects (34, 197, 94)
     * - Food: red circle (239, 68, 68)
     * - Obstacles: dark slate squares (71, 85, 105)
     * - Game-over overlay: black 70% with text
     * - Pause overlay: black 47% with "PAUSED"
     */
    private class Board extends JPanel {
        private static final int OFF = 1; // inner pixel offset

        Board() {
            int sz = BOARD_PX + OFF * 2;
            setPreferredSize(new Dimension(sz + 6, sz + 6));
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (engine == null) return;        // no session yet — blank board

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            // ── Background ────────────────────────────────────────────
            g2.setColor(new Color(245, 248, 243));
            g2.fillRect(OFF, OFF, BOARD_PX, BOARD_PX);

            // ── Grid lines ────────────────────────────────────────────
            g2.setColor(new Color(210, 222, 207));
            for (int i = 0; i <= GRID; i++) {
                g2.drawLine(OFF + i * CELL, OFF, OFF + i * CELL, OFF + BOARD_PX);
                g2.drawLine(OFF, OFF + i * CELL, OFF + BOARD_PX, OFF + i * CELL);
            }

            // ── Border ────────────────────────────────────────────────
            g2.setColor(new Color(160, 185, 155));
            g2.setStroke(new java.awt.BasicStroke(2));
            g2.drawRect(OFF, OFF, BOARD_PX, BOARD_PX);
            g2.setStroke(new java.awt.BasicStroke(1));

            // ── Obstacles ─────────────────────────────────────────────
            // engine.isObstacleCell() handles both obstacles (static)
            // and RANDOM (dynamic) — see Phase A.
            // Coordinate swap: engine {row, col} → Board {x=col, y=row}
            if (engine.getActiveMaze() != MazeType.EMPTY) {
                g2.setColor(new Color(71, 85, 105));
                for (int r = 0; r < GRID; r++)
                    for (int c = 0; c < GRID; c++)
                        if (engine.isObstacleCell(r, c))
                            g2.fillRect(OFF + c * CELL + 1,      // x = col
                                        OFF + r * CELL + 1,      // y = row
                                        CELL - 2, CELL - 2);
            }

            // ── Snake ─────────────────────────────────────────────────
            // engine returns {row, col} per segment
            // Board draws: x = seg[1] (col), y = seg[0] (row)
            g2.setColor(new Color(34, 197, 94));
            for (int[] seg : engine.getSnakeBody())
                g2.fillRoundRect(OFF + seg[1] * CELL + 1,    // x = col
                                OFF + seg[0] * CELL + 1,    // y = row
                                CELL - 2, CELL - 2, 4, 4);

            // ── Food ──────────────────────────────────────────────────
            // Same swap: food[0] = row → y, food[1] = col → x
            int[] fp = engine.getFoodPos();
            if (fp != null) {
                g2.setColor(new Color(239, 68, 68));
                g2.fillOval(OFF + fp[1] * CELL + 3,          // x = col
                            OFF + fp[0] * CELL + 3,          // y = row
                            CELL - 6, CELL - 6);
            }

            // ── Overlays (mutually exclusive, priority order) ─────────

            // 1. Game over — highest priority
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
            // 2. Waiting for first key — before game starts
            else if (engine.isWaitingForFirstKey()) {
                g2.setColor(new Color(0, 0, 0, 60));
                g2.fillRect(OFF, OFF, BOARD_PX, BOARD_PX);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 22));
                drawCentred(g2, "Press any arrow key", OFF + BOARD_PX / 2 - 15);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 16));
                drawCentred(g2, "to start moving", OFF + BOARD_PX / 2 + 18);
            }
            // 3. Paused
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

        // Add fresh forwarding listener
        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (engine != null) engine.handleKey(e.getKeyCode());
            }
        });

        hideGameOver();

        // Read settings from MainMenuPanel
        MainMenuPanel menu = frame.getMainMenuPanel();
        Difficulty diff = (menu != null) ? menu.getSelectedDifficulty() : Difficulty.NORMAL;
        MazeType maze = (menu != null) ? menu.getSelectedMaze() : MazeType.EMPTY;

        // Build engine
        GameDataManager gdm = new GameDataManager(frame.getDb());
        this.engine = new GameEngine(gdm);
        this.engine.setDifficulty(diff);
        this.engine.setMap(maze);
        this.engine.setPanelCallback(this);

        // Update player name label
        String name = SessionManager.getInstance().getCurrentUserName();
        playerLabel.setText("Player: " + (name != null ? name : "—"));

        // Keyboard
        setFocusable(true);
        playerLabel.setText(name != null ? name : "---");
        SwingUtilities.invokeLater(this::requestFocusInWindow);
        
        engine.initSession();
    }

    // ── GameEngine.GamePanelCallback ──────────────────────────────────────────

    @Override
    public void setCellColor(int row, int col, int colorIndex) {
        // Board reads from engine directly; just request repaint
        if (board != null)
            board.repaint();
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
        if (board != null) board.repaint();   // ← THIS LINE
    }

    @Override
    public void onGameOver(int finalScore) {
        scoreLabel.setText("Score: " + finalScore);
        board.repaint();
    }

    // ── Overlay management ────────────────────────────────────────────────────
    private void hideGameOver() {
        Component gp = frame.getGlassPane();
        if (gp != null)
            gp.setVisible(false);
        if (gameOverOverlay != null)
            gameOverOverlay.setVisible(false);
    }

    // ── Getters for tests ─────────────────────────────────────────────────────

    public SquarePanel[][] getGrid() {
        return grid;
    }
/*
    public JLabel getLblScore() {
        return lblScore;
    }

    public JLabel getLblTime() {
        return lblTime;
    }

    public JLabel getLblLength() {
        return lblLength;
    }



    public JLabel getLblDifficulty() {
        return lblDifficulty;
    }

    public JLabel getLblMazeType() {
        return lblMazeType;
    }
*/
    public JPanel getGameOverOverlay() {
        return gameOverOverlay;
    }

    public JPanel getPauseOverlay() {
        return pauseOverlay;
    }
}
