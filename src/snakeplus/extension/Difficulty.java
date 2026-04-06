package snakeplus.extension;

/**
 * Difficulty levels — A3 Section 14.2, Issue 8 resolution.
 * Controls snake speed (timer delay) and score multiplier.
 * Scoring: finalScore = (foodConsumed * 10) * multiplier
 */
public enum Difficulty {
    // opting for RETRO STYLE speed values that are easy to test and feel distinct,
    // rather than "realistic" speeds that are too close together to notice the
    // difference (e.g. 150ms vs 120ms)
    EASY(200, 1.0), // 5 moves/sec
    NORMAL(150, 1.5), // ~6.6 moves/sec
    HARD(100, 2.0); // 10 moves/sec (fast!)

    private final int timerDelay;
    private final double multiplier;

    Difficulty(int timerDelay, double multiplier) {
        this.timerDelay = timerDelay;
        this.multiplier = multiplier;
    }

    public int getTimerDelay() {
        return timerDelay;
    }

    public double getMultiplier() {
        return multiplier;
    }
}
