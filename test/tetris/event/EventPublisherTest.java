package tetris.event;

import org.junit.jupiter.api.Test;
import tetris.event.GameEvent.LinesCleared;
import tetris.event.GameEvent.ScoreChanged;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EventPublisherTest {
    private final EventPublisher publisher = new EventPublisher();

    @Test
    void notifiesObserversInRegistrationOrder() {
        List<String> calls = new ArrayList<>();
        publisher.addObserver(e -> calls.add("first"));
        publisher.addObserver(e -> calls.add("second"));

        publisher.publish(new LinesCleared(1));

        assertEquals(List.of("first", "second"), calls);
    }

    @Test
    void removedObserverIsNotNotified() {
        List<GameEvent> received = new ArrayList<>();
        GameObserver observer = received::add;
        publisher.addObserver(observer);
        publisher.removeObserver(observer);

        publisher.publish(new LinesCleared(1));

        assertEquals(List.of(), received);
    }

    @Test
    void observerMayUnsubscribeWhileBeingNotified() {
        List<String> calls = new ArrayList<>();
        GameObserver[] selfRemoving = new GameObserver[1];
        selfRemoving[0] = e -> {
            calls.add("once");
            publisher.removeObserver(selfRemoving[0]);
        };
        publisher.addObserver(selfRemoving[0]);
        publisher.addObserver(e -> calls.add("other"));

        publisher.publish(new LinesCleared(1));
        publisher.publish(new LinesCleared(1));

        assertEquals(List.of("once", "other", "other"), calls);
    }

    @Test
    void rejectsNulls() {
        assertThrows(NullPointerException.class, () -> publisher.addObserver(null));
        assertThrows(NullPointerException.class, () -> publisher.publish(null));
    }

    @Test
    void listenerRoutesEachEventToItsTypedMethod() {
        List<String> calls = new ArrayList<>();
        GameListener listener = new GameListener() {
            @Override
            public void onScoreChanged(ScoreChanged event) {
                calls.add("score " + event.score());
            }

            @Override
            public void onLinesCleared(LinesCleared event) {
                calls.add("lines " + event.count());
            }
        };

        listener.onEvent(new ScoreChanged(40, 1, 1));
        listener.onEvent(new LinesCleared(1));
        listener.onEvent(new GameEvent.NextPieceChanged(tetris.model.PieceType.T));

        assertEquals(List.of("score 40", "lines 1"), calls);
    }
}
