package tetris.view;

import tetris.event.GameEvent;
import tetris.event.GameObserver;

import javax.swing.SwingUtilities;
import java.util.Objects;

/**
 * Adapter/decorator: lets any observer be registered with the model while guaranteeing
 * it is invoked on the Swing event dispatch thread, whichever thread published the event.
 */
public class SwingEventDispatchObserver implements GameObserver {
    private final GameObserver delegate;

    public SwingEventDispatchObserver(GameObserver delegate) {
        this.delegate = Objects.requireNonNull(delegate);
    }

    @Override
    public void onEvent(GameEvent event) {
        if (SwingUtilities.isEventDispatchThread()) {
            delegate.onEvent(event);
        } else {
            SwingUtilities.invokeLater(() -> delegate.onEvent(event));
        }
    }
}
