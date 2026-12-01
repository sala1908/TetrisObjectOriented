package tetris.view;

import javax.swing.Timer;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Tracks the scheme for the current level. When the level changes it alternates between the
 * old and new scheme for one second, then settles on the new one.
 */
public class LevelSchemeFlasher {
    private static final int FLASH_INTERVAL_MS = 125;
    private static final int FLASH_COUNT = 8;

    private final ColorSchemeStrategy schemes;
    private final Consumer<ColorScheme> apply;
    private final Timer timer;
    private int level = 1;
    private ColorScheme oldScheme;
    private ColorScheme newScheme;
    private int ticks;

    public LevelSchemeFlasher(ColorSchemeStrategy schemes, Consumer<ColorScheme> apply) {
        this.schemes = Objects.requireNonNull(schemes);
        this.apply = Objects.requireNonNull(apply);
        this.timer = new Timer(FLASH_INTERVAL_MS, e -> tick());
        apply.accept(schemes.forLevel(level));
    }

    /** Jumps straight to the level's scheme without flashing. */
    public void reset(int newLevel) {
        timer.stop();
        level = newLevel;
        apply.accept(schemes.forLevel(level));
    }

    public void levelReached(int newLevel) {
        if (newLevel == level) {
            return;
        }
        timer.stop();
        oldScheme = schemes.forLevel(level);
        newScheme = schemes.forLevel(newLevel);
        level = newLevel;
        ticks = 0;
        tick();
        timer.start();
    }

    private void tick() {
        ticks++;
        if (ticks >= FLASH_COUNT) {
            timer.stop();
            apply.accept(newScheme);
            return;
        }
        apply.accept(ticks % 2 == 1 ? newScheme : oldScheme);
    }
}
