package tetris.model;

import tetris.event.EventPublisher;
import tetris.event.GameEvent.*;
import tetris.event.GameEvent.DropType;
import tetris.event.GameObserver;
import tetris.event.Subject;

import java.util.List;
import java.util.Objects;

/**
 * Observer Pattern, GameModel Subject: BoardPanel, GamePanel, HoldPanel, Game loop are Subscribers
 * Game rules and state. Accepts commands via {@link GameControls} and announces every
 * change as a {@link tetris.event.GameEvent}; it knows nothing about any UI.
 * All collaborators are injected.
 */
public class GameModel implements GameControls, DebugControls, Subject {
    private static final int LINES_PER_LEVEL = 10;
    private static final int PIECE_BOX_WIDTH = 4;
    private static final int SOFT_RUMBLE_ROWS = 5;

    private final Board board;
    private final PieceFactory pieceFactory;
    private final PieceSource pieceSource;
    private final ScoringStrategy scoring;
    private final EventPublisher publisher;

    private GameStatus status = GameStatus.GAME_OVER;
    private Piece active;
    private PieceType next;
    private int score;
    private int lines;
    private int level = 1;
    private int startLevel = 1;
    private int dropPoints;
    private int softRows;
    private PieceType held;
    private boolean canHold = true;
    private boolean holdEnabled = true;
    private DropType dropType = DropType.GRAVITY;

    public GameModel(Board board, PieceFactory pieceFactory, PieceSource pieceSource,
                     ScoringStrategy scoring, EventPublisher publisher) {
        this.board = Objects.requireNonNull(board);
        this.pieceFactory = Objects.requireNonNull(pieceFactory);
        this.pieceSource = Objects.requireNonNull(pieceSource);
        this.scoring = Objects.requireNonNull(scoring);
        this.publisher = Objects.requireNonNull(publisher);
    }

    @Override
    public void addObserver(GameObserver observer) {
        publisher.addObserver(observer);
    }

    @Override
    public void removeObserver(GameObserver observer) {
        publisher.removeObserver(observer);
    }

    @Override
    public void start(int startLevel) {
        this.startLevel = Math.max(1, startLevel);
        start();
    }

    @Override
    public void start() {
        board.clear();
        dropPoints = 0;
        softRows = 0;
        dropType = DropType.GRAVITY;
        held = null;
        canHold = true;
        score = 0;
        lines = (startLevel - 1) * LINES_PER_LEVEL;
        level = startLevel;
        next = pieceSource.next();
        setStatus(GameStatus.RUNNING);
        publisher.publish(new BoardChanged(board.snapshot()));
        publishScore();
        publisher.publish(new HeldPieceChanged(null));
        spawn();
    }

    /** Turns the hold feature on or off; takes effect from the next hold press. */
    public void setHoldEnabled(boolean enabled) {
        this.holdEnabled = enabled;
    }

    @Override
    public void moveLeft() {
        if (isRunning()) {
            tryMove(-1, 0);
        }
    }

    @Override
    public void moveRight() {
        if (isRunning()) {
            tryMove(1, 0);
        }
    }

    @Override
    public void rotate() {
        if (!isRunning()) {
            return;
        }
        Piece rotated = active.rotatedClockwise();
        if (board.fits(rotated.cells())) {
            active = rotated;
            publishActive();
        }
    }

    @Override
    public void softDrop() {
        if (!isRunning()) {
            return;
        }
        if (tryMove(0, 1)) {
            score++;
            dropPoints++;
            softRows++;
            publishScore();
        } else {
            if (softRows >= SOFT_RUMBLE_ROWS) {
                dropType = DropType.SOFT;
            }
            lockActive();
        }
    }

    @Override
    public void hardDrop() {
        if (!isRunning()) {
            return;
        }
        int distance = 0;
        while (tryMove(0, 1)) {
            distance++;
        }
        score += 2 * distance;
        dropPoints += 2 * distance;
        dropType = DropType.HARD;
        lockActive();
    }

    @Override
    public void tick() {
        if (isRunning() && !tryMove(0, 1)) {
            lockActive();
        }
    }

    @Override
    public void togglePause() {
        switch (status) {
            case RUNNING -> setStatus(GameStatus.PAUSED);
            case PAUSED -> setStatus(GameStatus.RUNNING);
            case GAME_OVER -> { }
        }
    }

    @Override
    public void addScore(int points) {
        score = Math.max(0, score + points);
        publishScore();
    }

    @Override
    public void jumpToLevel(int target) {
        level = Math.max(1, target);
        lines = (level - 1) * LINES_PER_LEVEL;
        publishScore();
    }

    @Override
    public void hold() {
        if (!isRunning() || !holdEnabled || !canHold) {
            return;
        }
        PieceType current = active.type();
        dropPoints = 0;
        softRows = 0;
        dropType = DropType.GRAVITY;
        canHold = false;
        PieceType incoming = held;
        held = current;
        publisher.publish(new HeldPieceChanged(held));
        if (incoming == null) {
            spawn();
        } else {
            place(incoming);
        }
    }

    private boolean isRunning() {
        return status == GameStatus.RUNNING;
    }

    private boolean tryMove(int dx, int dy) {
        Piece moved = active.movedBy(dx, dy);
        if (!board.fits(moved.cells())) {
            return false;
        }
        active = moved;
        publishActive();
        return true;
    }

    private void lockActive() {
        List<Position> placedCells = active.cells();
        board.lock(placedCells, active.type());
        int cleared = board.clearFullLines();
        publisher.publish(new BoardChanged(board.snapshot()));
        int earned = dropPoints;
        dropPoints = 0;
        softRows = 0;
        DropType drop = dropType;
        dropType = DropType.GRAVITY;
        if (cleared > 0) {
            int linePoints = scoring.pointsFor(cleared, level);
            earned += linePoints;
            score += linePoints;
            lines += cleared;
            level = lines / LINES_PER_LEVEL + 1;
            publisher.publish(new LinesCleared(cleared));
        }
        canHold = true;
        publisher.publish(new PiecePlaced(earned, cleared, drop, placedCells));
        publishScore();
        spawn();
    }

    private void spawn() {
        PieceType type = next;
        next = pieceSource.next();
        publisher.publish(new NextPieceChanged(next));
        place(type);
    }

    private void place(PieceType type) {
        active = pieceFactory.create(type, (board.width() - PIECE_BOX_WIDTH) / 2, 0);
        if (board.fits(active.cells())) {
            publishActive();
        } else {
            setStatus(GameStatus.GAME_OVER);
        }
    }

    private void setStatus(GameStatus newStatus) {
        status = newStatus;
        publisher.publish(new GameStatusChanged(newStatus));
    }

    private void publishActive() {
        publisher.publish(new ActivePieceChanged(active.type(), active.cells()));
    }

    private void publishScore() {
        publisher.publish(new ScoreChanged(score, level, lines));
    }
}
