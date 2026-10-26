package tetris.event;

/** Receives events from a {@link Subject}. */
@FunctionalInterface
public interface GameObserver {
    void onEvent(GameEvent event);
}
