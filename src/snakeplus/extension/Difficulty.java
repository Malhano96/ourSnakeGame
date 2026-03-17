package snakeplus.extension;

/**
 * Difficulty levels — A3 Section 14.2, Issue 8 resolution.
 * Controls snake speed (timer delay) and score multiplier.
 * Scoring: finalScore = (foodConsumed * 10) * multiplier
 */
public enum Difficulty {
    EASY(100, 1.0),
    NORMAL(70, 1.5),
    HARD(50, 2.0);

    private final int timerDelay;
    private final double multiplier;

    Difficulty(int timerDelay, double multiplier) {
        this.timerDelay = timerDelay;
        this.multiplier = multiplier;
    }

    public int getTimerDelay() { return timerDelay; }
    public double getMultiplier() { return multiplier; }
}
