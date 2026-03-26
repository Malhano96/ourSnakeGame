# SnakePlus Test Suite — Group A1

## Structure

```
test/snakeplus/
├── extension/                         ← Unit tests (TC-01 to TC-27)
│   ├── UserTest.java                     TC-01, TC-02, TC-03
│   ├── PlayerTest.java                   TC-04, TC-05, TC-06
│   ├── AdministratorTest.java            TC-07, TC-08
│   ├── DatabaseManagerPlayerDBTest.java  TC-09, TC-10 + InputValidator + PasswordUtil
│   ├── UserRoleTest.java                 TC-11
│   ├── HistoryQueryTest.java             TC-12, TC-13, TC-14, TC-15
│   ├── GameEngineTest.java               TC-16 to TC-24 + Direction enum
│   └── GameDataManagerTest.java          TC-25, TC-26, TC-27
└── integration/                       ← Integration tests (ITC-01 to ITC-08)
    ├── SignUpFlowTest.java               ITC-01
    ├── LoginFlowTest.java                ITC-02
    ├── GameSetupFlowTest.java            ITC-03
    ├── GameOverDataTest.java             ITC-04
    ├── PlayerHistoryFlowTest.java        ITC-05
    ├── AdminHistoryFlowTest.java         ITC-06
    ├── InvalidLoginFlowTest.java         ITC-07
    └── DBFailureFlowTest.java            ITC-08
```

```
test/snakeplus/
└── ui/                                ← UI display logic tests
    ├── MainFrameTest.java                CardLayout navigation (6 tests)
    ├── LoginPanelTest.java               Fields, buttons, error label (5 tests)
    ├── SignUpPanelTest.java              Fields, buttons, error area (5 tests)
    ├── MainMenuPanelTest.java            Role-based button visibility (3 tests)
    ├── GamePanelTest.java                Grid, HUD, overlays (6 tests)
    ├── HistoryPanelTest.java             Table, columns, filters (6 tests)
    └── AdminPanelTest.java               Table, player column, filters (6 tests)
```

## How to use

1. Place `junit-platform-console-standalone-1.14.3.jar` in `lib/`
   Download: https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.14.3/
2. Place `sqlite-jdbc-3.51.3.0.jar` in `lib/` (same one the app uses)
3. `chmod +x build_tests.sh run_tests.sh`
4. `./build_tests.sh` — compiles all tests
5. `./run_tests.sh` — runs all tests
6. `./run_tests.sh snakeplus.extension.UserTest` — runs one test class

## Current state

All test methods are stubs marked `@Disabled`. As you implement your Part,
remove `@Disabled` from the test methods that cover your code and fill in
the test body.

Each test method has:
- The A3 test case ID in its `@DisplayName`
- A comment block with the full A3 spec (objective, steps, expected outcome)
- Comments for boundary and independent path cases

## Mocking approach

The A3 spec calls for mocking SessionManager, DatabaseManager, etc.
Since the codebase uses singletons, the simplest approach is:
- Use an in-memory SQLite database (`jdbc:sqlite::memory:`) for DB tests
- Reset SessionManager state in @BeforeEach
- For GameEngine tests that need isolation, construct instances directly

If the team decides to add Mockito, download mockito-core and byte-buddy
JARs into lib/ and update build_tests.sh. The stubs are written to work
without Mockito first, using real in-memory SQLite.

## Part ownership

| File | Part owner | A3 test cases |
|------|-----------|---------------|
| DatabaseManagerPlayerDBTest | Yiorgio (Part 1), Steven (Part 2) | TC-09, TC-10 |
| UserTest | Amin (Part 3) | TC-01, TC-02, TC-03 |
| PlayerTest | Amin (Part 3) | TC-04, TC-05, TC-06 |
| AdministratorTest | Amin (Part 3) | TC-07, TC-08 |
| UserRoleTest | Amin (Part 3) | TC-11 |
| GameEngineTest | Youcef (Part 5) | TC-16 to TC-24 |
| GameDataManagerTest | Rémi (Part 6) | TC-25, TC-26, TC-27 |
| HistoryQueryTest | Olivier (Part 7) | TC-12, TC-13, TC-14, TC-15 |
| SignUpFlowTest | Majed (Part 4) | ITC-01 |
| LoginFlowTest | Majed (Part 4) | ITC-02 |
| InvalidLoginFlowTest | Majed (Part 4) | ITC-07 |
| GameSetupFlowTest | Youcef (Part 5) | ITC-03 |
| GameOverDataTest | Rémi (Part 6) | ITC-04 |
| PlayerHistoryFlowTest | Olivier (Part 7) | ITC-05 |
| AdminHistoryFlowTest | Olivier (Part 7) | ITC-06 |
| DBFailureFlowTest | Yiorgio (Part 1) | ITC-08 |
| MainFrameTest | Phase 0 | CardLayout nav |
| LoginPanelTest | Majed (Part 4) | Display logic |
| SignUpPanelTest | Majed (Part 4) | Display logic |
| MainMenuPanelTest | Majed (Part 4) | Display logic |
| GamePanelTest | Youcef (Part 5) | Display logic |
| HistoryPanelTest | Olivier (Part 7) | Display logic |
| AdminPanelTest | Olivier (Part 7) | Display logic |
