package tetris.view;

/** Uses the first scheme on level 1 and the second scheme from level 2 onward. */
public class LevelColorSchemeStrategy implements ColorSchemeStrategy {
    private final ColorScheme firstLevel;
    private final ColorScheme laterLevels;

    public LevelColorSchemeStrategy(ColorScheme firstLevel, ColorScheme laterLevels) {
        this.firstLevel = firstLevel;
        this.laterLevels = laterLevels;
    }

    @Override
    public ColorScheme forLevel(int level) {
        return level >= 2 ? laterLevels : firstLevel;
    }
}
