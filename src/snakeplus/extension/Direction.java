package snakeplus.extension;

/**
 * Snake movement directions.
 * Replaces raw int codes in ThreadsController (1=right, 2=left, 3=top,
 * 4=bottom).
 */
public enum Direction {
    RIGHT, LEFT, UP, DOWN, NONE;

    public Direction opposite() {
        switch (this) {
            case RIGHT:
                return LEFT;
            case LEFT:
                return RIGHT;
            case UP:
                return DOWN;
            case DOWN:
                return UP;
            default:
                return NONE;
        }
    }
}
