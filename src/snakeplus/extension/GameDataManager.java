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
    // foodCount hould NOT be owned by GameDataManager, rather GameEngine
    private long startTimeMillis;
    private List<Direction> moveList;
    private LocalDateTime timestampStart;
    //private LocalDateTime timestampEnd;


    public GameDataManager(DatabaseManager db) { // db constructor
        this.db = db; 
    }

    /** Initialize tracking when game starts. TC-25. */
    public void startTracking() {
        // TODO Part 6: generate runID via getTimeStamp(),
        //  get userID from SessionManager, init counters
        
        this.timestampStart = LocalDateTime.now();
        this.runID = getTimeStamp();

        // get current user from session
        SessionManager session = SessionManager.getInstance();
        this.userID = session.getCurrentUserID();

        //initialize move list
        this.moveList = new ArrayList<>();

        // star timer
        this.startTimeMillis = System.currentTimeMillis();
    }

    /** Generate unique run identifier. TC-26. */
    public String getTimeStamp() {
        // TODO Part 6
        return LocalDateTime.now().toString().replace(":", "-") + "_" + System.currentTimeMillis(); // LocalDateTime.now() returns an LocalDateTime object (not an int), therefore, need toString(). Low chance a game is started/ended at the same time as another, but math.random added to mitigate any duplicate
    }

    /** Record a move during gameplay. */
    public void recordMove(Direction direction) {
        // TODO Part 6
        if (direction != null && moveList != null) { // Ensure a valid move is selected
        moveList.add(direction); // append to a list based on the direction input identified from GameEngine
        }
    }


    /**
     * Backwards-compatible finalization for methods that don't pass duration.
     * Uses tracking start time if available.
     */ //TODO remove this method after updating GamePanel to pass duration
    public boolean finalizeGameData(int finalScore, int snakeLength, int foodConsumed,
                                 Difficulty difficulty, MazeType mazeType) {
        int durationSeconds = 0;
        if (this.startTimeMillis > 0) {
            durationSeconds = (int) ((System.currentTimeMillis() - this.startTimeMillis) / 1000L);
            if (durationSeconds < 0) durationSeconds = 0;
        }
        return finalizeGameData(finalScore, snakeLength, foodConsumed, difficulty, mazeType, durationSeconds);
    }

    /**
     * Stop tracking, assemble GameRecord, call db.saveGameRecord(). TC-27.
     * Called by GameEngine.processGameOver().
     */
    public boolean finalizeGameData(int finalScore, int snakeLength, int foodConsumed, 
                              Difficulty difficulty, MazeType mazeType, int durationSeconds) {
    
    // Enforce safe save if tracking was never started
    if (moveList == null) {
        moveList = new ArrayList<>();
    }

    if (timestampStart == null) {
        timestampStart = LocalDateTime.now();
    }

    // USE the durationSeconds passed from GamePanel instead of calculating
    int duration = durationSeconds;  // ← CHANGE THIS
    
    // create end timestamp
    LocalDateTime timestampEnd = LocalDateTime.now();

    // convert move list into comma-separated string
    StringBuilder moveStringBuilder = new StringBuilder();
    for (int i = 0; i < moveList.size(); i++) {
        moveStringBuilder.append(moveList.get(i));
        if (i < moveList.size() - 1) {
            moveStringBuilder.append(",");
        }
    }
    String moveListString = moveStringBuilder.toString();

    // construct GameRecord
    GameRecord record = new GameRecord(
        runID,
        userID,
        finalScore,
        duration,  // Now using the passed durationSeconds
        snakeLength,
        foodConsumed,
        difficulty,
        mazeType,
        timestampStart,
        timestampEnd,
        moveListString
    );

    // save to DB
    return db.saveGameRecord(record);
}
}

