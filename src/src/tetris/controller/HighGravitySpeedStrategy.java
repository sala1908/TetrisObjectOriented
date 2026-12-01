package tetris.controller;

/** Faster gravity: starts at 400 ms, 40 ms faster per level, never faster than 50 ms. */
public class HighGravitySpeedStrategy implements SpeedStrategy {
    private static final int START_DELAY = 400;
    private static final int STEP = 40;
    private static final int MIN_DELAY = 50;

    @Override
    public int delayMillis(int level) {
        return Math.max(MIN_DELAY, START_DELAY - (level - 1) * STEP);
    }
}
