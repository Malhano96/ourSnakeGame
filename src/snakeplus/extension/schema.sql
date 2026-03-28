-- SnakePlus Database Schema
-- Part 1 executes this on first run.
-- From A3 Sections 14.1, 14.3, 14.4, UC-01 through UC-07.

CREATE TABLE IF NOT EXISTS users (
    user_id       INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT    NOT NULL UNIQUE,
    password_hash TEXT    NOT NULL,
    salt          TEXT    NOT NULL,
    role          TEXT    NOT NULL DEFAULT 'PLAYER'
);

CREATE TABLE IF NOT EXISTS game_records (
    run_id         TEXT    PRIMARY KEY,
    user_id        INTEGER NOT NULL,
    score          INTEGER NOT NULL DEFAULT 0,
    duration       INTEGER NOT NULL DEFAULT 0,
    snake_length   INTEGER NOT NULL DEFAULT 0,
    food_consumed  INTEGER NOT NULL DEFAULT 0,
    difficulty     TEXT    NOT NULL DEFAULT 'NORMAL',
    maze_type      TEXT    NOT NULL DEFAULT 'EMPTY',
    timestamp      TEXT    NOT NULL,
    timestamp_end  TEXT,
    move_list      TEXT,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE INDEX IF NOT EXISTS idx_game_records_user ON game_records(user_id);
