package snakeplus.extension;

import java.time.LocalDateTime;

/**
 * Data object representing a completed game session.
 * Assembled by GameDataManager.finalizeGameData() at game over.
 * Persisted by DatabaseManager.saveGameRecord().
 * Fields from A3 UC-04, UC-05, Section 14.4.
 */
public class GameRecord {

    private final String runID;
    private final int userID;
    private final int score;
    private final int duration; // seconds
    private final int snakeLength;
    private final int foodConsumed;
    private final Difficulty difficulty;
    private final MazeType mazeType;
    private final LocalDateTime timestampStart;
    private final LocalDateTime timestampEnd;
    private final String moveList; // String type instead of List<Direction> since I would like to make things more
                                   // similar to the actual db. Also Strings are immutable so technically safer as
                                   // is.

    public GameRecord(String runID, int userID, int score, int duration,
            int snakeLength, int foodConsumed, Difficulty difficulty,
            MazeType mazeType, LocalDateTime timestampStart, LocalDateTime timestampEnd,
            String moveList) {
        this.runID = runID;
        this.userID = userID;
        this.score = score;
        this.duration = duration;
        this.snakeLength = snakeLength;
        this.foodConsumed = foodConsumed;
        this.difficulty = difficulty;
        this.mazeType = mazeType;
        this.timestampStart = timestampStart;
        this.timestampEnd = timestampEnd;
        this.moveList = moveList;
    }

    public String getRunID() {
        return runID;
    }

    public int getUserID() {
        return userID;
    }

    public int getScore() {
        return score;
    }

    public int getDuration() {
        return duration;
    }

    public int getSnakeLength() {
        return snakeLength;
    }

    public int getFoodConsumed() {
        return foodConsumed;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public MazeType getMazeType() {
        return mazeType;
    }

    public LocalDateTime getTimestampStart() {
        return timestampStart;
    }

    public LocalDateTime getTimestampEnd() {
        return timestampEnd;
    }

    public String getMoveList() {
        return moveList;
    }
}
