package snakeplus.integration;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import snakeplus.extension.*;

import java.util.List;

/**
 * Integration test: Gameplay to Game Over and Data Persistence (ITC-04)
 * A3 Section 19.3, page 118.
 * Owner: Rémi (Part 6 — Data Pipeline)
 *
 * Flow: GameEngine.processGameOver()
 * → GameDataManager.finalizeGameData(score, length)
 * → db.saveGameRecord(GameRecord) → SQLite
 *
 * Score formula: (foodConsumed * 10) * difficulty.getMultiplier()
 */
@DisplayName("ITC-04: Gameplay to Game Over Data Persistence")
class GameOverDataFlowTest {

    private DatabaseManager db;
    private int testUserID;

    // Drives the snake via engine.setDirection() + engine.updateMovement() directly,
    // NOT through KeyboardListener. The listener uses enqueueDirection() (buffered,
    // drained by the game timer) and triggers beginPlay() on the first key, which
    // starts a real Swing Timer that would race with this synchronous loop. ITC-04
    // tests the GameEngine -> GameDataManager -> DB pipeline, so the listener adds
    // no value and breaks determinism.

    @BeforeEach
    void setUp() {
        db = new DatabaseManager(":memory:");
        // add salt to encode password
        String salt = PasswordUtil.generateSalt();

        testUserID = db.createUser("testUser", PasswordUtil.hash("testPassword", salt), salt, UserRole.PLAYER);

        SessionManager.getInstance().login(testUserID, "testUser", UserRole.PLAYER);

    }

    @AfterEach
    void tearDown() {
        SessionManager.getInstance().logout();
        db.close();
    }

    // helper to move the snake, since length and foodCount are private and don't
    // have setters
    private void moveTo(GameEngine engine, int targetRow, int targetCol) {
        int[] head = engine.getSnakeBody().get(engine.getSnakeBody().size() - 1);

        while (head[1] != targetCol && !engine.isGameOver()) {
            engine.setDirection(head[1] < targetCol ? Direction.RIGHT : Direction.LEFT);
            engine.updateMovement();
            head = engine.getSnakeBody().get(engine.getSnakeBody().size() - 1);
        }

        while (head[0] != targetRow && !engine.isGameOver()) {
            engine.setDirection(head[0] < targetRow ? Direction.DOWN : Direction.UP);
            engine.updateMovement();
            head = engine.getSnakeBody().get(engine.getSnakeBody().size() - 1);
        }
    }

    @Test
    @DisplayName("ITC-04: Game over saves correct record to DB")
    void itc04_gameOverSaves() {
        GameDataManager gdm = new GameDataManager(db);
        GameEngine engine = new GameEngine(gdm);

        engine.setDifficulty(Difficulty.HARD);
        engine.setMap(MazeType.EMPTY);
        engine.initSession();
        engine.clearWaitForTest();

        // Try to eat 3 food — snake may die before finishing
        for (int i = 0; i < 3 && !engine.isGameOver(); i++) {
            int[] food = engine.getFoodPos();
            moveTo(engine, food[0], food[1]);
        }

        if (!engine.isGameOver()) {
            engine.processGameOver();
        }

        List<GameRecord> records = db.queryPlayerHistory(testUserID);
        assertEquals(1, records.size());

        GameRecord record = records.get(0);

        // Verify score matches what actually happened, not what we hoped
        int actualFood = record.getFoodConsumed();
        int expectedScore = (int) (actualFood * 10 * Difficulty.HARD.getMultiplier());

        assertEquals(expectedScore, record.getScore());
        assertEquals(Difficulty.HARD, record.getDifficulty());
        assertEquals(MazeType.EMPTY, record.getMazeType());
        assertEquals(testUserID, record.getUserID());
    }

    @Test
    @DisplayName("ITC-04 boundary: score 0 still saved")
    void itc04_zeroScore() {

        GameDataManager gdm = new GameDataManager(db);
        GameEngine engine = new GameEngine(gdm);

        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);

        engine.initSession();

        // no move or food eating, end game as soon as it starts
        engine.processGameOver();

        List<GameRecord> records = db.queryPlayerHistory(testUserID);

        // check if a record was made
        assertEquals(1, records.size());

        GameRecord record = records.get(0);

        // verify score
        assertEquals(0, record.getScore());
        assertEquals(0, record.getFoodConsumed());

    }

    @Test
    @DisplayName("ITC-04: CROSS maze records correct score with 2.0 maze multiplier")
    void itc04_crossMazeMultiplierApplied() {
        GameDataManager gdm = new GameDataManager(db);
        GameEngine engine = new GameEngine(gdm);

        engine.setDifficulty(Difficulty.EASY); // multiplier = 1.0
        engine.setMap(MazeType.CROSS); // multiplier = 2.0
        engine.initSession();
        engine.clearWaitForTest();

        // Try to eat 1 food
        if (!engine.isGameOver()) {
            int[] food = engine.getFoodPos();
            moveTo(engine, food[0], food[1]);
        }

        if (!engine.isGameOver()) {
            engine.processGameOver();
        }

        List<GameRecord> records = db.queryPlayerHistory(testUserID);
        assertEquals(1, records.size());

        GameRecord record = records.get(0);
        int actualFood = record.getFoodConsumed();
        // score = foodConsumed * 10 * difficulty(1.0) * maze(2.0)
        int expectedScore = (int) (actualFood * 10 * Difficulty.EASY.getMultiplier() * MazeType.CROSS.getMultiplier());
        assertEquals(expectedScore, record.getScore(),
                "Score must apply both difficulty and maze multipliers");
        assertEquals(MazeType.CROSS, record.getMazeType());
    }

    @Test
    @DisplayName("ITC-04: duration is recorded as non-negative")
    void itc04_durationNonNegative() {
        GameDataManager gdm = new GameDataManager(db);
        GameEngine engine = new GameEngine(gdm);

        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);
        engine.initSession();
        engine.clearWaitForTest();
        engine.processGameOver();

        List<GameRecord> records = db.queryPlayerHistory(testUserID);
        assertEquals(1, records.size());
        assertTrue(records.get(0).getDuration() >= 0,
                "Duration must be zero or positive");
    }
}
