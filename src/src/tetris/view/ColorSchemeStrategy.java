package tetris.view;

/** Strategy choosing the {@link ColorScheme} to use for a given level. */
public interface ColorSchemeStrategy {
    ColorScheme forLevel(int level);
}
