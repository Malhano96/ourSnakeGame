package snakeplus.ui;

import javax.swing.JButton;
import javax.swing.JPanel;

/**
 * Game screen — the 20x20 grid + HUD side panel.
 * A3 Section 15.3, UC-08.
 * Owner: Part 5 (works closely with GameEngine).
 * Test cases: TC-18 (initSession), TC-22 (HUD), ITC-03
 *
 * Layout: BorderLayout
 *   CENTER = 20x20 GridLayout of SquarePanels (from core/DataOfSquare pattern)
 *   EAST   = HUD panel showing: Player Name, Difficulty, Maze Type, Score, Time, Snake Length
 *
 * Also handles: game-over overlay, pause overlay, KeyListener for direction + P key.
 */
public class GamePanel extends JPanel {

    public GamePanel(MainFrame frame) {
        // TODO Part 5:
        //   Build grid (CENTER) — reuse or adapt core/DataOfSquare + SquarePanel
        //   Build HUD (EAST) — JLabels for each stat
        //   Attach KeyListener for arrows + P
        //   On game over: show score + "Play Again" / "Main Menu" buttons

        // remove this when dialog is complete
        JButton back = UiHelper.primaryBtn("Back to Menu");
        back.addActionListener(e -> frame.showCard("menu"));
        add(back);
    }
}
