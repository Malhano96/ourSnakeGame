package snakeplus.extension;

import java.util.List;

/**
 * Player subclass of User.
 * A3 Section 14.1.
 * Owner: Part 3.
 * Test cases: TC-04, TC-05, TC-06
 */
public class Player extends User {

    private Difficulty activeDifficulty = Difficulty.NORMAL;
    private MazeType activeMaze = MazeType.EMPTY;

    public Player(int userID, String userName, String passwordHash) {
        super(userID, userName, passwordHash);
    }

    /** Fetch own game records. TC-04. */
    public List<GameRecord> viewPersonalHistory(DatabaseManager db) {
        return db.queryPlayerHistory(this.userID);
    }

    /** Cycle difficulty. TC-05/TC-06 use this before startGame. */
    public void selectDifficulty(Difficulty difficulty) {
        this.activeDifficulty = difficulty;
    }

    /** Cycle maze layout. */
    public void selectMazeType(MazeType maze) {
        this.activeMaze = maze;
    }

    /** Launch a game session with current settings. TC-06. */
    public GameEngine startGame(DatabaseManager db) {
        GameDataManager gdm = new GameDataManager(db);
        GameEngine engine = new GameEngine(gdm);
        engine.setDifficulty(activeDifficulty);
        engine.setMap(activeMaze);
        engine.initSession();
        return engine;
    }

    public Difficulty getActiveDifficulty() {
        return activeDifficulty;
    }

    public MazeType getActiveMaze() {
        return activeMaze;
    }
}
