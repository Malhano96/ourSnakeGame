package snakeplus.extension;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;

/**
 * Unit tests for the GameRecord data holder.
 * Owner: Part 7
 */
@DisplayName("GameRecord — field accessor correctness")
class GameRecordTest {

    @Test
    @DisplayName("GameRecord getters return values passed to constructor")
    void constructorsAndGetters() {
        String runID = "run-123";
        int userID = 42;
        int score = 100;
        int duration = 120;
        int snakeLength = 6;
        int foodConsumed = 8;
        Difficulty difficulty = Difficulty.HARD;
        MazeType mazeType = MazeType.OBSTACLES;
        LocalDateTime start = LocalDateTime.now().minusSeconds(120);
        LocalDateTime end = LocalDateTime.now();
        String moves = "UP,RIGHT,DOWN";

        GameRecord record = new GameRecord(runID, userID, score, duration,
                snakeLength, foodConsumed, difficulty, mazeType,
                start, end, moves);

        assertEquals(runID, record.getRunID());
        assertEquals(userID, record.getUserID());
        assertEquals(score, record.getScore());
        assertEquals(duration, record.getDuration());
        assertEquals(snakeLength, record.getSnakeLength());
        assertEquals(foodConsumed, record.getFoodConsumed());
        assertEquals(difficulty, record.getDifficulty());
        assertEquals(mazeType, record.getMazeType());
        assertEquals(start, record.getTimestampStart());
        assertEquals(end, record.getTimestampEnd());
        assertEquals(moves, record.getMoveList());
    }
}