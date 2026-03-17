# SnakePlus - Group A1
## COMP 5541 Winter 2026

Extended from [hexadeciman/Snake](https://github.com/hexadeciman/Snake).
Original source files preserved in `src/snakeplus/core/`.

## Setup
1. Clone this repo
2. Download `sqlite-jdbc-3.45.3.0.jar` → place in `lib/`
   (https://github.com/xerial/sqlite-jdbc/releases)
3. `chmod +x build.sh run.sh`
4. `./build.sh` → produces `SnakePlus.jar`
5. `./run.sh` or `java -jar SnakePlus.jar`

## Structure
```
src/snakeplus/
├── Main.java                 ← New entry point (Phase 0)
│
├── core/                     ← ORIGINAL hexadeciman/Snake (package decl added)
│   ├── Main.java                 (kept for reference)
│   ├── Window.java
│   ├── ThreadsController.java
│   ├── DataOfSquare.java
│   ├── SquarePanel.java
│   ├── KeyboardListener.java
│   └── Tuple.java
│
├── extension/                ← All new logic from A3 design
│   ├── Difficulty.java           READY (enum)
│   ├── MazeType.java             READY (enum)
│   ├── UserRole.java             READY (enum)
│   ├── Direction.java            READY (enum)
│   ├── GameRecord.java           READY (data class)
│   ├── PasswordUtil.java         READY (utility)
│   ├── InputValidator.java       READY (utility)
│   ├── schema.sql                READY (DB schema)
│   ├── DatabaseManager.java      STUB → Parts 1, 2, 6, 7
│   ├── SessionManager.java       STUB → Part 3
│   ├── User.java                 STUB → Part 3
│   ├── Player.java               STUB → Part 3
│   ├── Administrator.java        STUB → Part 3
│   ├── GameEngine.java           STUB → Part 5
│   └── GameDataManager.java      STUB → Part 6
│
└── ui/                       ← All Swing panels
    ├── MainFrame.java            STUB → Phase 0
    ├── LoginPanel.java           STUB → Part 4
    ├── SignUpPanel.java          STUB → Part 4
    ├── MainMenuPanel.java        STUB → Part 4
    ├── GamePanel.java            STUB → Part 5
    ├── HistoryPanel.java         STUB → Part 7
    └── AdminPanel.java           STUB → Part 7
```

## Part Ownership

| Part | Builds | Tests (from A3) |
|------|--------|-----------------|
| Phase 0 | Main.java, MainFrame, Timer refactor, obstacle color in DataOfSquare | — |
| 1. DB Foundation | DatabaseManager: connection + schema methods | ITC-08 |
| 2. Auth Backend | DatabaseManager: user methods | TC-09, TC-10 |
| 3. Session+Users | SessionManager, User, Player, Administrator | TC-01–03, TC-07, TC-08, TC-11 |
| 4. Auth UI | LoginPanel, SignUpPanel, MainMenuPanel | ITC-01, ITC-02, ITC-07 |
| 5. GameEngine | GameEngine, GamePanel | TC-16–24, ITC-03 |
| 6. Data Pipeline | GameDataManager, DatabaseManager: saveGameRecord | TC-25–27, ITC-04 |
| 7. History/Admin | HistoryPanel, AdminPanel, DatabaseManager: query methods | TC-04, TC-12–15, ITC-05–06 |

## Ground Rules
- Pull before you push
- Write your unit tests alongside your implementation
- Push working code daily, even if incomplete
- Original files in `core/` stay recognizable — extend or wrap, don't delete
