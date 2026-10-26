package tetris.event;

/** Something observers can subscribe to. The model implements this by delegating to an {@link EventPublisher}. */
public interface Subject {
    void addObserver(GameObserver observer);

    void removeObserver(GameObserver observer);
}
