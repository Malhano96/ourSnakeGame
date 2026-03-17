package snakeplus.extension;

/** Maze layouts — A3 Section 14.2. */
public enum MazeType {
    EMPTY(0),
    OBSTACLES(1);

    private final int id;

    MazeType(int id) { this.id = id; }

    public int getId() { return id; }

    public static MazeType fromId(int id) {
        for (MazeType m : values()) {
            if (m.id == id) return m;
        }
        return EMPTY;
    }
}
