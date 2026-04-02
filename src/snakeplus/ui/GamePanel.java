package snakeplus.ui;

import snakeplus.core.SquarePanel;
import snakeplus.core.KeyboardListenerNew;
import snakeplus.extension.*;

import javax.swing.*;
import java.awt.*;

/**
 * Game screen — 20x20 grid (CENTER) + HUD side panel (EAST).
 * A3 Section 15.3, UC-08.  Owner: Part 5.
 * Test cases: TC-18 (initSession), TC-22 (HUD), ITC-03
 *
 * Implements GameEngine.GamePanelCallback so GameEngine can push
 * cell updates and HUD values without holding a Swing reference.
 *
 * Entry point: startGame() — called by MainFrame.showCard("game").
 */
public class GamePanel extends JPanel implements GameEngine.GamePanelCallback {

    private static final int GRID_SIZE = GameEngine.GRID_SIZE;

    private static final Color[] CELL_COLORS = {
        Color.DARK_GRAY,  // 0 = snake
        Color.BLUE,       // 1 = food
        Color.WHITE,      // 2 = empty
        Color.GRAY        // 3 = obstacle (Phase 0 addition)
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

    public GamePanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        buildGrid();
        buildHUD();
        buildOverlays();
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
        if (row < 0 || row >= GRID_SIZE || col < 0 || col >= GRID_SIZE) return;
        if (colorIndex < 0 || colorIndex >= CELL_COLORS.length) return;
        grid[row][col].ChangeColor(CELL_COLORS[colorIndex]);
    }

    @Override
    public void updateHUD(int score, int elapsedSeconds, int snakeLen,
                          Difficulty difficulty, MazeType mazeType) {
        lblScore.setText("Score: " + score);
        lblLength.setText("Length: " + snakeLen);
        int m = elapsedSeconds / 60, s = elapsedSeconds % 60;
        lblTime.setText(String.format("Time: %d:%02d", m, s));
        if (difficulty != null) {
            String d = difficulty.name().charAt(0) + difficulty.name().substring(1).toLowerCase();
            lblDifficulty.setText("Difficulty: " + d);
        }
        if (mazeType != null) {
            lblMazeType.setText("Maze: " + (mazeType == MazeType.EMPTY ? "Empty" : "Obstacles"));
        }
    }

    @Override
    public void onGameOver(int finalScore) {
        lblGameOverScore.setText("Score: " + finalScore);
        showGameOver();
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
