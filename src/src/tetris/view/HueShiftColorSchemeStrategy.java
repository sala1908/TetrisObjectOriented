package tetris.view;

/** Gives every level its own scheme by rotating the base scheme's hues; level 1 is the base itself. */
public class HueShiftColorSchemeStrategy implements ColorSchemeStrategy {
    // Golden-angle step keeps consecutive levels visibly different.
    private static final float STEP = 0.381966f;

    private final ColorScheme base;

    public HueShiftColorSchemeStrategy(ColorScheme base) {
        this.base = base;
    }

    @Override
    public ColorScheme forLevel(int level) {
        if (level <= 1) {
            return base;
        }
        return new HueShiftColorScheme(base, ((level - 1) * STEP) % 1f);
    }
}
