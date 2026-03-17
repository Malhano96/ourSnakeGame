package snakeplus.extension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Tracks game data during play, assembles GameRecord at game over.
 * A3 Section 14.4.
 * Owner: Part 6.
 * Test cases: TC-25, TC-26, TC-27, ITC-04
 */
public class GameDataManager {

    private DatabaseManager db;
    private String runID;
    private int userID;
    private int foodCount;
    private long startTimeMillis;
    private List<Direction> moveList;

    public GameDataManager(DatabaseManager db) {
        this.db = db;
    }

    /** Initialize tracking when game starts. TC-25. */
    public void startTracking() {
        // TODO Part 6: generate runID via getTimeStamp(),
        //   get userID from SessionManager, init counters
    }

    /** Generate unique run identifier. TC-26. */
    public String getTimeStamp() {
        // TODO Part 6
        return null;
    }

    /** Record a move during gameplay. */
    public void recordMove(Direction direction) {
        // TODO Part 6
    }

    /** Record food eaten. */
    public void recordFoodEaten() {
        // TODO Part 6
    }

    /**
     * Stop tracking, assemble GameRecord, call db.saveGameRecord(). TC-27.
     * Called by GameEngine.processGameOver().
     */
    public void finalizeGameData(int finalScore, int snakeLength) {
        // TODO Part 6: compute duration, build GameRecord, save to DB
    }
}
