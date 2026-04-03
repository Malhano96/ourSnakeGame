package snakeplus.ui;

import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import snakeplus.extension.DatabaseManager;
import snakeplus.extension.Difficulty;
import snakeplus.extension.MazeType;

/**
 * Application entry point / CardLayout host.
 * Cards: "login", "signup", "menu", "difficulty", "maze", "game", "history", "admin"
 *
 * Cards: "login", "signup", "menu", "game", "history", "admin"
 *
 * Updated by Part 4 (Majed): stores screen references so showCard() can
 * call lifecycle hooks (reset / refresh) on each navigation.
 *
 * Updated by Part 5 (Youcef): showCard("game") now calls gamePanel.startGame()
 * which wires the GameEngine and begins the session.
 * DifficultyPanel and MazePanel are private inner classes so no extra
 * source files are needed.
 */
public class MainFrame extends JFrame {

    private final CardLayout      cardLayout;
    private final JPanel          cardPanel;

    private final LoginPanel      loginPanel;
    private final SignUpPanel     signUpPanel;
    private final MainMenuPanel   mainMenuPanel;
    private final DifficultyPanel difficultyPanel;
    private final MazePanel       mazePanel;
    private final GamePanel       gamePanel;
    private final HistoryPanel    historyPanel;
    private final AdminPanel      adminPanel;

    private final DatabaseManager db;
    public DatabaseManager getDb() { return db; }

    public MainFrame() {
        new java.io.File("snakeplus_data").mkdirs();
        this.db = new DatabaseManager("snakeplus_data/snakeplus.db");

        cardLayout = new CardLayout();
        cardPanel  = new JPanel(cardLayout);

        loginPanel      = new LoginPanel(this);
        signUpPanel     = new SignUpPanel(this);
        mainMenuPanel   = new MainMenuPanel(this);
        difficultyPanel = new DifficultyPanel();
        mazePanel       = new MazePanel();
        gamePanel       = new GamePanel(this);
        historyPanel    = new HistoryPanel(this, false);
        adminPanel      = new AdminPanel(this);

        cardPanel.add(loginPanel,      "login");
        cardPanel.add(signUpPanel,     "signup");
        cardPanel.add(mainMenuPanel,   "menu");
        cardPanel.add(difficultyPanel, "difficulty");
        cardPanel.add(mazePanel,       "maze");
        cardPanel.add(gamePanel,       "game");
        cardPanel.add(historyPanel,    "history");
        cardPanel.add(adminPanel,      "admin");

        setContentPane(cardPanel);
        cardLayout.show(cardPanel, "login");
    }

    public void showCard(String name) {
        switch (name) {
            case "login"      -> loginPanel.reset();
            case "signup"     -> signUpPanel.reset();
            case "menu"       -> mainMenuPanel.refresh();
            case "difficulty" -> difficultyPanel.refresh();
            case "maze"       -> mazePanel.refresh();
            case "history"    -> historyPanel.refresh();
            case "admin"      -> adminPanel.refresh();
            case "game"       -> {gamePanel.initSession();
                gamePanel.requestGameFocus();  // NEW: Request focus after init
            }
        }
        cardLayout.show(cardPanel, name);
    }

    public MainMenuPanel getMainMenuPanel() { return mainMenuPanel; }

    // =========================================================================
    //  DIFFICULTY PANEL — inner class, matches DifficultyScreen in perfect ref
    //  Gradient: amber (251,191,36) → red (239,68,68)
    //  Card: 360×420, ⚡ icon, Easy/Medium/Hard buttons, Back+Save
    // =========================================================================
    private class DifficultyPanel extends JPanel {

        private static final Color GRAD_A  = new Color(251, 191,  36);
        private static final Color GRAD_B  = new Color(239,  68,  68);
        private static final Color SEL_C   = new Color( 34, 197,  94);  // green when selected
        private static final Color UNSEL_C = new Color(248, 250, 252);  // light bg when unselected

        private Difficulty selected = Difficulty.NORMAL;
        private final Map<Difficulty, JButton> btns = new LinkedHashMap<>();

        DifficultyPanel() { setLayout(new GridBagLayout()); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setPaint(new GradientPaint(0, 0, GRAD_A, getWidth(), getHeight(), GRAD_B));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        void refresh() {
            selected = mainMenuPanel.getSelectedDifficulty();
            build();
        }

        private void build() {
            removeAll(); btns.clear();
            JPanel card = makeCard(360, 450);
            //JPanel card = makeCard(360, 420);

            card.add(Box.createVerticalStrut(2));//--------------------
            card.add(centredLbl("\u26A1",              28, Font.PLAIN, new Color(234, 179, 8)));
            card.add(Box.createVerticalStrut(2));
            card.add(centredLbl("Game Difficulty",     24, Font.BOLD,  new Color(30, 41, 59)));
            card.add(Box.createVerticalStrut(4));
            card.add(centredLbl("Choose your challenge level", 13, Font.PLAIN, UiHelper.TEXT_GRAY));
            card.add(Box.createVerticalStrut(22));

            Object[][] opts = {
                { Difficulty.EASY,   "Easy",   "\uD83D\uDC22", "Slow pace"   },
                { Difficulty.NORMAL, "Medium", "\uD83D\uDC07", "Normal pace" },
                { Difficulty.HARD,   "Hard",   "\uD83D\uDE80", "Fast pace"   },
            };
            for (Object[] o : opts) {
                Difficulty d   = (Difficulty) o[0];
                JButton    btn = optionBtn((String)o[1], (String)o[2], (String)o[3],
                                           d == selected, SEL_C, UNSEL_C);
                btns.put(d, btn);
                btn.addActionListener(e -> {
                    selected = d;
                    btns.forEach((k, b) -> repaintOption(b, k == selected, SEL_C, UNSEL_C));
                });
                card.add(btn); card.add(Box.createVerticalStrut(10));
            }
            card.add(Box.createVerticalStrut(10));
            card.add(backSave(
                ()  -> showCard("menu"),
                ()  -> { mainMenuPanel.setSelectedDifficulty(selected); showCard("menu"); }
            ));
            add(card); revalidate(); repaint();
        }
    }

    // =========================================================================
    //  MAZE PANEL — inner class, matches MazeScreen in perfect ref
    //  Gradient: blue (96,165,250) → purple (168,85,247)
    //  Card: 360×340, 🧩 icon, Empty/Obstacles buttons, Back+Save
    // =========================================================================
    private class MazePanel extends JPanel {

        private static final Color GRAD_A  = new Color( 96, 165, 250);
        private static final Color GRAD_B  = new Color(168,  85, 247);
        private static final Color SEL_C   = new Color( 99, 102, 241);  // indigo when selected
        private static final Color UNSEL_C = new Color(248, 250, 252);

        private MazeType selected = MazeType.EMPTY;
        private final Map<MazeType, JButton> btns = new LinkedHashMap<>();

        MazePanel() { setLayout(new GridBagLayout()); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setPaint(new GradientPaint(0, 0, GRAD_A, getWidth(), getHeight(), GRAD_B));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }

        void refresh() {
            selected = mainMenuPanel.getSelectedMaze();
            build();
        }

        private void build() {
            removeAll(); btns.clear();
            JPanel card = makeCard(360, 370);

            card.add(centredLbl("\uD83E\uDDE9",        28, Font.PLAIN, new Color(99, 102, 241)));
            card.add(Box.createVerticalStrut(2));
            card.add(centredLbl("Maze Type",           24, Font.BOLD,  new Color(30, 41, 59)));
            card.add(Box.createVerticalStrut(4));
            card.add(centredLbl("Select your playing field", 13, Font.PLAIN, UiHelper.TEXT_GRAY));
            card.add(Box.createVerticalStrut(22));

            Object[][] opts = {
                { MazeType.EMPTY,     "Empty",     "\u2B1C", "Classic open field" },
                { MazeType.OBSTACLES, "Obstacles", "\u2B1B", "Random blocks"      },
            };
            for (Object[] o : opts) {
                MazeType m   = (MazeType) o[0];
                JButton  btn = optionBtn((String)o[1], (String)o[2], (String)o[3],
                                          m == selected, SEL_C, UNSEL_C);
                btns.put(m, btn);
                btn.addActionListener(e -> {
                    selected = m;
                    btns.forEach((k, b) -> repaintOption(b, k == selected, SEL_C, UNSEL_C));
                });
                card.add(btn); card.add(Box.createVerticalStrut(10));
            }
            card.add(Box.createVerticalStrut(10));
            card.add(backSave(
                ()  -> showCard("menu"),
                ()  -> { mainMenuPanel.setSelectedMaze(selected); showCard("menu"); }
            ));
            add(card); revalidate(); repaint();
        }
    }

    // =========================================================================
    //  SHARED HELPERS  (used by both inner panels)
    //  These are static so they don't capture the outer MainFrame instance,
    //  keeping the inner-class code clean.
    // =========================================================================

    /** White BoxLayout card with rounded border */
    private static JPanel makeCard(int w, int h) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(226, 232, 240), 1, true),
            new EmptyBorder(32, 40, 32, 40)));
        p.setPreferredSize(new Dimension(w, h));
        return p;
    }

    /** Centred label with Segoe UI Emoji font */
    private static JLabel centredLbl(String text, int size, int style, Color color) {

        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
        @Override                                             
        public Dimension getPreferredSize() {                 
            Dimension d = super.getPreferredSize();           
            d.height += 30; // prevents large emoji from clipping above title   
            return d;                                         
            }                                                 
        };                                                    


        lbl.setFont(new Font("Segoe UI Emoji", style, size));
        lbl.setForeground(color);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        return lbl;
    }

    /**
     * Large rounded selection button — label top-left, desc bottom-left, emoji right.
     * Matches selectionBtn() in the perfect reference exactly.
     */
    private static JButton optionBtn(String label, String emoji, String desc,
                                      boolean sel, Color selC, Color unselC) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                // Bold label
                g2.setColor(getForeground());
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));

                g2.drawString(label, 16, getHeight() / 2 - 1);
                // Small description — lighter when on coloured bg
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.setColor(getBackground().equals(unselC)
                    ? new Color(107, 114, 128)
                    : new Color(220, 240, 220));
                g2.drawString(desc, 16, getHeight() / 2 + 16);
                // Emoji on the right
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
                FontMetrics efm = g2.getFontMetrics();
                g2.setColor(getForeground());
                //g2.drawString(emoji, getWidth() - efm.stringWidth(emoji) - 14, getHeight() / 2 + 8);
                g2.drawString(emoji, getWidth() - efm.stringWidth(emoji) - 16, (getHeight() + efm.getAscent() - efm.getDescent()) / 2 + 2);



            }
            @Override public Dimension getPreferredSize() { return new Dimension(280, 72); }
        };
        applyOptionStyle(btn, sel, selC, unselC);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return btn;
    }

    /** Apply / update visual state of an option button (selected vs unselected) */
    private static void applyOptionStyle(JButton b, boolean sel, Color selC, Color unselC) {
        b.setBackground(sel ? selC   : unselC);
        b.setForeground(sel ? Color.WHITE : new Color(30, 41, 59));
        b.setBorderPainted(!sel);
        b.setBorder(sel
            ? BorderFactory.createEmptyBorder()
            : new LineBorder(new Color(209, 213, 219), 1, true));
    }

    private static void repaintOption(JButton b, boolean sel, Color selC, Color unselC) {
        applyOptionStyle(b, sel, selC, unselC);
        b.repaint();
    }

    /**
     * Back + Save row at the bottom of each selection screen.
     * Matches backSaveRow() in the perfect reference exactly.
     */
    private static JPanel backSave(Runnable onBack, Runnable onSave) {
        JButton back = new JButton("Back");
        back.setBackground(new Color(229, 231, 235));
        back.setForeground(new Color(55, 65, 81));
        back.setFont(new Font("Segoe UI", Font.BOLD, 13));
        back.setFocusPainted(false); back.setBorderPainted(false); back.setOpaque(true);
        back.setBorder(new EmptyBorder(10, 0, 10, 0));
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> onBack.run());

        JButton save = UiHelper.primaryBtn("Save", UiHelper.BTN_GREEN);
        save.addActionListener(e -> onSave.run());

        JPanel p = new JPanel(new GridLayout(1, 2, 10, 0));
        p.setBackground(Color.WHITE);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        p.add(back); p.add(save);
        return p;
    }
}
