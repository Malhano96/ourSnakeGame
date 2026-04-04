package snakeplus.extension;

/** Maze layouts — A3 Section 14.2. */
/*public enum MazeType {
    EMPTY(0),
    CROSS(1);
    OBSTACLES(2),       // static cross layout (tested)

    private final int id;

    MazeType(int id) { this.id = id; }

    public int getId() { return id; }

    public static MazeType fromId(int id) {
        for (MazeType m : values()) {
            if (m.id == id) return m;
        }
        return EMPTY;
    }
}*/

public enum MazeType {
    EMPTY(0, 1.0),       // No multiplier for empty maze
    CROSS(1, 2.0),      // 2x multiplier for obstacle maze (medium)
    OBSTACLES(2, 3.0);       // 3x multiplier for random maze (hard)

    private final int id;
    private final double multiplier;

    MazeType(int id, double multiplier) { 
        this.id = id;
        this.multiplier = multiplier;
    }

    public int getId() { return id; }
    public double getMultiplier() { return multiplier; }

    public static MazeType fromId(int id) {
        for (MazeType m : values()) {
            if (m.id == id) return m;
        }
        return EMPTY;
    }
}
