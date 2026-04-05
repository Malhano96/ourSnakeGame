package snakeplus.extension;

import java.time.LocalDateTime;

/**
 * Populates the database with sample game records for visual QA.
 * Run once: java -cp out/main:lib/sqlite-jdbc-3.51.3.0.jar snakeplus.extension.SeedData
 * Delete or ignore after QA. Not part of the deliverable.
 */
public class SeedData {

    public static void main(String[] args) {
        new java.io.File("snakeplus_data").mkdirs();
        DatabaseManager db = new DatabaseManager("snakeplus_data/snakeplus.db");
        seed(db);
        db.close();
        System.out.println("Seed complete.");
    }

    public static void seed(DatabaseManager db) {
        // 4 players + 2 admins
        String[][] users = {
            {"alice",   "AlicePass1",  "PLAYER"},
            {"bob",     "BobbyPass1",  "PLAYER"},
            {"charlie", "CharlieP1",   "PLAYER"},
            {"diana",   "DianaPass1",  "PLAYER"},
            {"admin",   "Aa12345678",  "ADMIN"},
            {"a",   "a",  "ADMIN"},
        };

        for (String[] u : users) {
            if (!db.checkUsernameExists(u[0])) {
                String salt = PasswordUtil.generateSalt();
                String hash = PasswordUtil.hash(u[1], salt);
                UserRole role = UserRole.valueOf(u[2]);
                db.createUser(u[0], hash, salt, role);
            }
        }

        int alice   = db.getUserID("alice");
        int bob     = db.getUserID("bob");
        int charlie = db.getUserID("charlie");
        int diana   = db.getUserID("diana");
        int admin   = db.getUserID("admin");
        int a       = db.getUserID("a");

        LocalDateTime now = LocalDateTime.now();

        // 51 player games — mixed users, difficulties, mazes, scores, dates
        Object[][] playerGames = {
            // {runID, userID, score, duration, snakeLen, food, Difficulty, MazeType, daysAgo}
            {"p01", alice,   150,  120, 8,  15, Difficulty.NORMAL, MazeType.EMPTY,     14},
            {"p02", alice,   320,  200, 14, 32, Difficulty.HARD,   MazeType.OBSTACLES,  13},
            {"p03", alice,   50,   30,  3,  5,  Difficulty.EASY,   MazeType.EMPTY,      12},
            {"p04", alice,   480,  280, 18, 48, Difficulty.HARD,   MazeType.OBSTACLES,  10},
            {"p05", alice,   90,   55,  5,  9,  Difficulty.EASY,   MazeType.EMPTY,       8},
            {"p06", alice,   210,  140, 10, 21, Difficulty.NORMAL, MazeType.OBSTACLES,   5},
            {"p07", alice,   175,  110, 9,  17, Difficulty.NORMAL, MazeType.EMPTY,       2},
            {"p08", alice,   60,   40,  4,  6,  Difficulty.EASY,   MazeType.OBSTACLES,   1},
            {"p09", alice,   400,  250, 16, 40, Difficulty.HARD,   MazeType.EMPTY,       0},

            {"p10", bob,     200,  90,  10, 20, Difficulty.NORMAL, MazeType.OBSTACLES,  13},
            {"p11", bob,     80,   45,  5,  8,  Difficulty.EASY,   MazeType.EMPTY,      11},
            {"p12", bob,     500,  300, 18, 50, Difficulty.HARD,   MazeType.OBSTACLES,   9},
            {"p13", bob,     130,  80,  7,  13, Difficulty.NORMAL, MazeType.EMPTY,       7},
            {"p14", bob,     340,  210, 15, 34, Difficulty.HARD,   MazeType.EMPTY,       5},
            {"p15", bob,     45,   25,  3,  4,  Difficulty.EASY,   MazeType.OBSTACLES,   3},
            {"p16", bob,     260,  170, 12, 26, Difficulty.NORMAL, MazeType.OBSTACLES,   1},
            {"p17", bob,     110,  70,  6,  11, Difficulty.EASY,   MazeType.EMPTY,       0},

            {"p18", charlie, 100,  60,  6,  10, Difficulty.NORMAL, MazeType.EMPTY,      12},
            {"p19", charlie, 420,  250, 16, 42, Difficulty.HARD,   MazeType.OBSTACLES,  10},
            {"p20", charlie, 70,   35,  4,  7,  Difficulty.EASY,   MazeType.EMPTY,       9},
            {"p21", charlie, 290,  180, 13, 29, Difficulty.HARD,   MazeType.EMPTY,       7},
            {"p22", charlie, 160,  100, 8,  16, Difficulty.NORMAL, MazeType.OBSTACLES,   5},
            {"p23", charlie, 55,   28,  3,  5,  Difficulty.EASY,   MazeType.OBSTACLES,   3},
            {"p24", charlie, 380,  230, 15, 38, Difficulty.HARD,   MazeType.OBSTACLES,   1},
            {"p25", charlie, 195,  125, 9,  19, Difficulty.NORMAL, MazeType.EMPTY,       0},

            {"p26", diana,   240,  150, 11, 24, Difficulty.NORMAL, MazeType.OBSTACLES,  11},
            {"p27", diana,   360,  220, 15, 36, Difficulty.HARD,   MazeType.EMPTY,       9},
            {"p28", diana,   85,   50,  5,  8,  Difficulty.EASY,   MazeType.EMPTY,       7},
            {"p29", diana,   140,  85,  7,  14, Difficulty.NORMAL, MazeType.EMPTY,       6},
            {"p30", diana,   440,  260, 17, 44, Difficulty.HARD,   MazeType.OBSTACLES,   4},
            {"p31", diana,   35,   20,  2,  3,  Difficulty.EASY,   MazeType.OBSTACLES,   3},
            {"p32", diana,   180,  115, 9,  18, Difficulty.NORMAL, MazeType.OBSTACLES,   2},
            {"p33", diana,   300,  190, 13, 30, Difficulty.HARD,   MazeType.EMPTY,       1},
            {"p34", diana,   95,   58,  5,  9,  Difficulty.EASY,   MazeType.EMPTY,       0},
            {"p35", diana,   220,  135, 10, 22, Difficulty.NORMAL, MazeType.EMPTY,       0},

            // CROSS layout games
            {"p36", alice,   180, 120, 9,  18, Difficulty.NORMAL, MazeType.CROSS, 15},
            {"p37", alice,   350, 220, 14, 35, Difficulty.HARD,   MazeType.CROSS, 12},
            {"p38", alice,   70,  45,  4,  7,  Difficulty.EASY,   MazeType.CROSS, 8},
            {"p39", alice,   250, 160, 11, 25, Difficulty.NORMAL, MazeType.CROSS, 3},

            {"p40", bob,     190, 125, 9,  19, Difficulty.NORMAL, MazeType.CROSS, 14},
            {"p41", bob,     420, 260, 16, 42, Difficulty.HARD,   MazeType.CROSS, 11},
            {"p42", bob,     60,  38,  4,  6,  Difficulty.EASY,   MazeType.CROSS, 7},
            {"p43", bob,     280, 180, 12, 28, Difficulty.NORMAL, MazeType.CROSS, 2},

            {"p44", charlie, 170, 110, 8,  17, Difficulty.NORMAL, MazeType.CROSS, 13},
            {"p45", charlie, 390, 240, 15, 39, Difficulty.HARD,   MazeType.CROSS, 10},
            {"p46", charlie, 55,  35,  3,  5,  Difficulty.EASY,   MazeType.CROSS, 6},
            {"p47", charlie, 230, 145, 10, 23, Difficulty.NORMAL, MazeType.CROSS, 1},

            {"p48", diana,   200, 130, 10, 20, Difficulty.NORMAL, MazeType.CROSS, 12},
            {"p49", diana,   450, 280, 17, 45, Difficulty.HARD,   MazeType.CROSS, 9},
            {"p50", diana,   75,  48,  4,  7,  Difficulty.EASY,   MazeType.CROSS, 5},
            {"p51", diana,   260, 170, 11, 26, Difficulty.NORMAL, MazeType.CROSS, 0},
        };

        for (Object[] g : playerGames) {
            LocalDateTime ts = now.minusDays((int) g[8]);
            db.saveGameRecord(new GameRecord(
                (String) g[0], (int) g[1], (int) g[2], (int) g[3],
                (int) g[4], (int) g[5], (Difficulty) g[6], (MazeType) g[7],
                ts, ts, ""
            ));
        }

        // 25 admin games
        Object[][] adminGames = {
            {"a01", admin, 180, 110, 9,  18, Difficulty.NORMAL, MazeType.EMPTY,     10},
            {"a02", admin, 350, 215, 14, 35, Difficulty.HARD,   MazeType.OBSTACLES,  8},
            {"a03", admin, 65,  38,  4,  6,  Difficulty.EASY,   MazeType.EMPTY,      7},
            {"a04", admin, 270, 165, 12, 27, Difficulty.NORMAL, MazeType.OBSTACLES,  5},
            {"a05", admin, 410, 245, 16, 41, Difficulty.HARD,   MazeType.EMPTY,      4},
            {"a06", admin, 40,  22,  3,  4,  Difficulty.EASY,   MazeType.OBSTACLES,  3},
            {"a07", admin, 310, 195, 13, 31, Difficulty.HARD,   MazeType.OBSTACLES,  2},
            {"a08", admin, 155, 95,  8,  15, Difficulty.NORMAL, MazeType.EMPTY,      1},
            {"a09", admin, 75,  42,  4,  7,  Difficulty.EASY,   MazeType.EMPTY,      0},
            {"a10", admin, 460, 275, 17, 46, Difficulty.HARD,   MazeType.OBSTACLES,  0},

            {"ua01", a, 120, 75,  7,  12, Difficulty.NORMAL, MazeType.EMPTY,      5},
            {"ua02", a, 280, 170, 12, 28, Difficulty.HARD,   MazeType.OBSTACLES,  4},
            {"ua03", a, 50,  30,  3,  5,  Difficulty.EASY,   MazeType.EMPTY,      3},
            {"ua04", a, 390, 240, 15, 39, Difficulty.HARD,   MazeType.EMPTY,      2},
            {"ua05", a, 95,  55,  5,  9,  Difficulty.EASY,   MazeType.OBSTACLES,  1},
            {"ua06", a, 220, 135, 10, 22, Difficulty.NORMAL, MazeType.OBSTACLES,  0},
            {"ua07", a, 330, 200, 14, 33, Difficulty.HARD,   MazeType.EMPTY,      0},

            // CROSS layout games
            {"a11", admin, 190, 120, 9,  19, Difficulty.NORMAL, MazeType.CROSS, 14},
            {"a12", admin, 360, 225, 14, 36, Difficulty.HARD,   MazeType.CROSS, 11},
            {"a13", admin, 65,  40,  4,  6,  Difficulty.EASY,   MazeType.CROSS, 8},
            {"a14", admin, 270, 170, 12, 27, Difficulty.NORMAL, MazeType.CROSS, 4},

            {"ua08", a, 140, 90,  7,  14, Difficulty.NORMAL, MazeType.CROSS, 13},
            {"ua09", a, 320, 200, 13, 32, Difficulty.HARD,   MazeType.CROSS, 10},
            {"ua10", a, 45,  28,  3,  4,  Difficulty.EASY,   MazeType.CROSS, 7},
            {"ua11", a, 240, 150, 11, 24, Difficulty.NORMAL, MazeType.CROSS, 2},
        };

        for (Object[] g : adminGames) {
            LocalDateTime ts = now.minusDays((int) g[8]);
            db.saveGameRecord(new GameRecord(
                (String) g[0], (int) g[1], (int) g[2], (int) g[3],
                (int) g[4], (int) g[5], (Difficulty) g[6], (MazeType) g[7],
                ts, ts, ""
            ));
        }

        System.out.println("Seeded: 6 users, 51 player games, 25 admin games");
    }
}