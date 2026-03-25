



/**
 * Player subclass of User.
 * A3 Section 14.1.
 * Owner: Part 3.
 * Test cases: TC-04, TC-05, TC-06
 */
package snakeplus.extension;

import java.util.List;

public class Player extends User {

    private Difficulty activeDifficulty = Difficulty.NORMAL;
    private MazeType activeMaze = MazeType.EMPTY;

    public Player(int userID, String userName, String passwordHash) {
        super(userID, userName, passwordHash);
    }

    public List<GameRecord> viewPersonalHistory(DatabaseManager db) {
        return db.queryPlayerHistory(this.userID);
    }

    public void selectDifficulty(Difficulty difficulty) {
        this.activeDifficulty = difficulty;
    }

    public void selectMazeType(MazeType maze) {
        this.activeMaze = maze;
    }

    public void startGame() {
        GameEngine.initSession(this.userID, this.activeDifficulty, this.activeMaze);
    }

    public Difficulty getActiveDifficulty() { return activeDifficulty; }
    public MazeType getActiveMaze() { return activeMaze; }
}
