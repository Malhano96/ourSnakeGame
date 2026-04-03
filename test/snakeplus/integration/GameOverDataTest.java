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
 *   → GameDataManager.finalizeGameData(score, length)
 *   → db.saveGameRecord(GameRecord) → SQLite
 *
 * Score formula: (foodConsumed * 10) * difficulty.getMultiplier()
 */
@DisplayName("ITC-04: Gameplay to Game Over Data Persistence")
class GameOverDataTest {

    private DatabaseManager db;
    private int testUserID;

    @BeforeEach
    void setUp() {
        // TODO: db = new DatabaseManager(":memory:");
        db = new DatabaseManager(":memory:");
        // TODO: register + login user, store testUserID
        String salt = PasswordUtil.generateSalt();

        testUserID = db.createUser("testUser",PasswordUtil.hash("testPassword", salt), salt, UserRole.PLAYER);

        SessionManager.getInstance().login(testUserID,"testUser",UserRole.PLAYER);

    }

    @AfterEach
    void tearDown() {
        // TODO: db.close(); SessionManager.getInstance().logout();
        SessionManager.getInstance().logout();
        db.close();
    }


    //helper to move the snake, since length and foodCount are private and don't have setters
    private void moveTo(GameEngine engine, int targetRow, int targetCol) {
        int[] head = engine.getSnakeBody().get(engine.getSnakeBody().size() - 1);

        while (head[1] != targetCol) {
            engine.setDirection(head[1] < targetCol ? Direction.RIGHT : Direction.LEFT);
            engine.updateMovement();
            head = engine.getSnakeBody().get(engine.getSnakeBody().size() - 1);
        }

        while (head[0] != targetRow) {
            engine.setDirection(head[0] < targetRow ? Direction.DOWN : Direction.UP);
            engine.updateMovement();
            head = engine.getSnakeBody().get(engine.getSnakeBody().size() - 1);
        }
    }


    @Test
    @DisplayName("ITC-04: Game over saves correct record to DB")
    //@Disabled("Remove @Disabled once game over flow is implemented")
    void itc04_gameOverSaves() {

        GameDataManager gdm = new GameDataManager(db);
        GameEngine engine = new GameEngine(gdm);

        // TODO: set up GameEngine with HARD difficulty
        engine.setDifficulty(Difficulty.HARD);
        engine.setMap(MazeType.EMPTY);


        // TODO: initSession, simulate food eating, trigger processGameOver()
        engine.initSession();

        // Simulate gameplay
        int foodEaten = 3; ///simulate eating 3 food before dying

        //move snake until 3 food are collected
        for (int i = 0; i < foodEaten; i++) {
            int[] food = engine.getFoodPos();
            moveTo(engine, food[0], food[1]);
        }

        //end game
        engine.processGameOver();

        // TODO: List<GameRecord> records = db.queryPlayerHistory(testUserID);
       
        List<GameRecord> records = db.queryPlayerHistory(testUserID);

        // TODO: assertEquals(1, records.size());
        assertEquals(1, records.size());

        GameRecord record = records.get(0);

        // TODO: verify score = (food * 10) * 2.0
        int expectedScore = (int)(foodEaten * 10 * Difficulty.HARD.getMultiplier());

        assertEquals(expectedScore, record.getScore());
        assertEquals(foodEaten, record.getFoodConsumed());
        assertEquals(Difficulty.HARD, record.getDifficulty());
        assertEquals(MazeType.EMPTY, record.getMazeType());
        assertEquals(testUserID, record.getUserID());

    }

    @Test
    @DisplayName("ITC-04 boundary: score 0 still saved")
    //@Disabled("Remove @Disabled once game over flow is implemented")
    void itc04_zeroScore() {

        GameDataManager gdm = new GameDataManager(db);
        GameEngine engine = new GameEngine(gdm);

        engine.setDifficulty(Difficulty.NORMAL);
        engine.setMap(MazeType.EMPTY);

        // TODO: initSession, immediate processGameOver()
        engine.initSession();

        //no move or food eating, end game as soon as it starts
        engine.processGameOver();

        // TODO: List<GameRecord> records = db.queryPlayerHistory(testUserID);
        List<GameRecord> records = db.queryPlayerHistory(testUserID);

        // TODO: assertEquals(1, records.size());
        assertEquals(1, records.size());

        GameRecord record = records.get(0);

        
        // TODO: assertEquals(0, records.get(0).getScore());
        assertEquals(0, record.getScore());
        assertEquals(0, record.getFoodConsumed());

    }
}
