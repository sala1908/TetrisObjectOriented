package tetris.model;

import org.junit.jupiter.api.Test;
import tetris.event.EventPublisher;
import tetris.event.GameEvent;
import tetris.event.GameEvent.ActivePieceChanged;
import tetris.event.GameEvent.GameStatusChanged;
import tetris.event.GameEvent.LinesCleared;
import tetris.event.GameEvent.ScoreChanged;
import tetris.model.piece.DefaultPieceFactory;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameModelTest {
    private final List<GameEvent> events = new ArrayList<>();

    private GameModel model(int width, int height, PieceType... sequence) {
        int[] index = {0};
        PieceSource source = () -> sequence[Math.min(index[0]++, sequence.length - 1)];
        GameModel model = new GameModel(new Board(width, height), new DefaultPieceFactory(), source,
                (lines, level) -> 100 * lines * level, new EventPublisher());
        model.addObserver(events::add);
        return model;
    }

    private <T extends GameEvent> List<T> eventsOf(Class<T> type) {
        return events.stream().filter(type::isInstance).map(type::cast).toList();
    }

    @Test
    void startAnnouncesRunningThenBoardScoreAndFirstPiece() {
        model(10, 20, PieceType.O).start();

        assertEquals(new GameStatusChanged(GameStatus.RUNNING), events.getFirst());
        assertEquals(1, eventsOf(GameEvent.BoardChanged.class).size());
        assertEquals(new ScoreChanged(0, 1, 0), eventsOf(ScoreChanged.class).getFirst());
        assertEquals(PieceType.O, eventsOf(ActivePieceChanged.class).getFirst().type());
        assertEquals(PieceType.O, eventsOf(GameEvent.NextPieceChanged.class).getFirst().type());
    }

    @Test
    void movingPublishesNewPieceCellsAndStopsAtWalls() {
        GameModel model = model(10, 20, PieceType.O);
        model.start();
        events.clear();

        model.moveLeft();
        ActivePieceChanged moved = eventsOf(ActivePieceChanged.class).getLast();
        assertTrue(moved.cells().stream().allMatch(p -> p.x() >= 0));

        for (int i = 0; i < 10; i++) {
            model.moveLeft();
        }
        events.clear();
        model.moveLeft();
        assertTrue(events.isEmpty(), "blocked move must not publish");
    }

    @Test
    void hardDropLocksSpawnsNextAndAwardsDropPoints() {
        GameModel model = model(10, 20, PieceType.O, PieceType.T);
        model.start();
        events.clear();

        model.hardDrop();

        assertEquals(1, eventsOf(GameEvent.BoardChanged.class).size());
        assertEquals(2 * 18, eventsOf(ScoreChanged.class).getLast().score());
        assertEquals(PieceType.T, eventsOf(ActivePieceChanged.class).getLast().type());
    }

    @Test
    void holdStoresPieceAndSpawnsNextThenSwapsBackOncePerPiece() {
        GameModel model = model(10, 20, PieceType.O, PieceType.T, PieceType.I);
        model.start();
        events.clear();

        model.hold();
        assertEquals(PieceType.O, eventsOf(GameEvent.HeldPieceChanged.class).getLast().type());
        assertEquals(PieceType.T, eventsOf(ActivePieceChanged.class).getLast().type());

        events.clear();
        model.hold();
        assertTrue(events.isEmpty(), "second hold before locking is ignored");

        model.hardDrop();
        events.clear();
        model.hold();
        assertEquals(PieceType.I, eventsOf(GameEvent.HeldPieceChanged.class).getLast().type());
        assertEquals(PieceType.O, eventsOf(ActivePieceChanged.class).getLast().type());
    }

    @Test
    void holdDoesNothingWhenDisabled() {
        GameModel model = model(10, 20, PieceType.O, PieceType.T);
        model.setHoldEnabled(false);
        model.start();
        events.clear();

        model.hold();

        assertTrue(events.isEmpty());
    }

    @Test
    void completingARowClearsItAndScoresViaStrategy() {
        GameModel model = model(4, 6, PieceType.I, PieceType.O);
        model.start();
        events.clear();

        model.hardDrop();

        assertEquals(1, eventsOf(LinesCleared.class).getFirst().count());
        ScoreChanged last = eventsOf(ScoreChanged.class).getLast();
        assertEquals(100 + 2 * 4, last.score());
        assertEquals(1, last.lines());
        BoardView board = eventsOf(GameEvent.BoardChanged.class).getFirst().board();
        assertFalse(board.cellAt(0, 5).isPresent());
    }

    @Test
    void commandsAreIgnoredWhilePaused() {
        GameModel model = model(10, 20, PieceType.O);
        model.start();
        model.togglePause();
        events.clear();

        model.moveLeft();
        model.rotate();
        model.hardDrop();
        model.tick();

        assertTrue(events.isEmpty());
        model.togglePause();
        assertEquals(new GameStatusChanged(GameStatus.RUNNING), events.getLast());
    }

    @Test
    void stackingToTheTopEndsTheGame() {
        GameModel model = model(4, 6, PieceType.O);
        model.start();
        for (int i = 0; i < 10; i++) {
            model.hardDrop();
        }

        assertEquals(new GameStatusChanged(GameStatus.GAME_OVER), eventsOf(GameStatusChanged.class).getLast());
        events.clear();
        model.tick();
        assertTrue(events.isEmpty());
    }

    @Test
    void startAfterGameOverResetsState() {
        GameModel model = model(4, 6, PieceType.O);
        model.start();
        for (int i = 0; i < 10; i++) {
            model.hardDrop();
        }
        events.clear();

        model.start();

        assertInstanceOf(GameStatusChanged.class, events.getFirst());
        assertEquals(new ScoreChanged(0, 1, 0), eventsOf(ScoreChanged.class).getFirst());
        assertEquals(GameStatus.RUNNING, eventsOf(GameStatusChanged.class).getLast().status());
    }
}
