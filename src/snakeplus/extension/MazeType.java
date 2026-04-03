package snakeplus.extension;

/** Maze layouts — A3 Section 14.2. */
/*public enum MazeType {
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
}*/




public enum MazeType {
    EMPTY(0, 1.0),       // No multiplier for empty maze
    OBSTACLES(1, 1.5);   // 1.5x multiplier for obstacle maze (harder)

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
