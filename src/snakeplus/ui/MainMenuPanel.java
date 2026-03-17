package snakeplus.ui;

import javax.swing.JPanel;

/**
 * Main menu — shown after login. Buttons vary by role.
 * A3 Section 15.3, UC-03.
 * Owner: Part 4.
 *
 * Player sees: New Game, Game Difficulty, Maze Type, History, Exit
 * Admin sees: all of the above + Admin Panel button
 * Check SessionManager.getCurrentRole() to decide which buttons to show.
 */
public class MainMenuPanel extends JPanel {

    public MainMenuPanel(MainFrame frame) {
        // TODO Part 4:
        //   "New Game" → frame.showCard("game") + trigger Player.startGame()
        //   "Game Difficulty" → cycle or select Easy/Normal/Hard
        //   "Maze Type" → cycle or select Empty/Obstacles
        //   "History" → frame.showCard("history")
        //   "Admin Panel" → frame.showCard("admin") (only if role == ADMIN)
        //   "Exit" → System.exit(0) or logout + frame.showCard("login")
    }
}
