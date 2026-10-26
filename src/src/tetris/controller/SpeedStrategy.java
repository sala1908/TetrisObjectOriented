package tetris.controller;

/** Strategy mapping the current level to the gravity delay. */
public interface SpeedStrategy {
    int delayMillis(int level);
}
