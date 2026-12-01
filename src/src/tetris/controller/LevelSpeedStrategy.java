package tetris.controller;

/** Gets 70 ms faster per level, never faster than 100 ms. */

public class LevelSpeedStrategy implements SpeedStrategy {
    private static final int START_DELAY = 800;
    private static final int STEP = 70;
    private static final int MIN_DELAY = 100;

    @Override
    public int delayMillis(int level) {
        return Math.max(MIN_DELAY, START_DELAY - (level - 1) * STEP);
    }
}
