package snakeplus.core;

import java.util.ArrayList;
import java.awt.Color;

/**
 * ORIGINAL FILE from hexadeciman/Snake — package declaration added.
 *
 * Phase 0 DONE: added index 3 (Color.GRAY) for MazeType.OBSTACLES support (R10).
 *
 * Color indices:
 *   0 = DARK_GRAY  (snake body)
 *   1 = BLUE       (food)
 *   2 = WHITE      (empty cell)
 *   3 = GRAY       (obstacle — added Phase 0)
 *
 * GameEngine uses these same indices via its COLOR_* constants.
 */
public class DataOfSquare {

    ArrayList<Color> C = new ArrayList<Color>();
    int color;
    SquarePanel square;

    public DataOfSquare(int col) {
        C.add(Color.darkGray);  // 0 — snake
        C.add(Color.BLUE);      // 1 — food
        C.add(Color.white);     // 2 — empty
        C.add(Color.GRAY);      // 3 — obstacle (Phase 0 addition)
        color = col;
        square = new SquarePanel(C.get(color));
    }

    public void lightMeUp(int c) {
        square.ChangeColor(C.get(c));
    }
}
