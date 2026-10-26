package tetris.view;

import org.junit.jupiter.api.Test;
import tetris.event.GameEvent.LinesCleared;

import javax.swing.SwingUtilities;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SwingEventDispatchObserverTest {

    @Test
    void deliversOnEventDispatchThreadWhenPublishedFromAnotherThread() throws Exception {
        CompletableFuture<Boolean> onEdt = new CompletableFuture<>();
        SwingEventDispatchObserver observer = new SwingEventDispatchObserver(
                e -> onEdt.complete(SwingUtilities.isEventDispatchThread()));

        assertFalse(SwingUtilities.isEventDispatchThread());
        observer.onEvent(new LinesCleared(1));

        assertTrue(onEdt.get(5, TimeUnit.SECONDS));
    }
}
