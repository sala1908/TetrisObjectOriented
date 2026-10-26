package tetris.event;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Reusable {@link Subject} implementation; models compose it rather than inherit from it.
 * Observers are notified in registration order; the copy-on-write list lets observers
 * unsubscribe safely while being notified.
 */
public class EventPublisher implements Subject {
    private final List<GameObserver> observers = new CopyOnWriteArrayList<>();

    @Override
    public void addObserver(GameObserver observer) {
        Objects.requireNonNull(observer, "observer");
        observers.add(observer);
    }

    @Override
    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    public void publish(GameEvent event) {
        Objects.requireNonNull(event, "event");
        for (GameObserver observer : observers) {
            observer.onEvent(event);
        }
    }
}
