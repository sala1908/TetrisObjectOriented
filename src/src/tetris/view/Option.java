package tetris.view;

/** A named choice shown on the start screen. */
public record Option<T>(String name, T value) {
    @Override
    public String toString() {
        return name;
    }
}
