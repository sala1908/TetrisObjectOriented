package tetris.app;

import tetris.controller.GameLoop;
import tetris.controller.InputController;
import tetris.controller.LevelSpeedStrategy;
import tetris.controller.SpeedStrategy;
import tetris.event.EventPublisher;
import tetris.event.GameObserver;
import tetris.model.Board;
import tetris.model.GameModel;
import tetris.model.PieceFactory;
import tetris.model.PieceSource;
import tetris.model.ScoringStrategy;
import tetris.model.piece.DefaultPieceFactory;
import tetris.model.rules.ClassicScoringStrategy;
import tetris.model.rules.RandomPieceSource;
import tetris.view.BoardPanel;
import tetris.view.ColorScheme;
import tetris.view.ColorSchemeStrategy;
import tetris.view.DefaultColorScheme;
import tetris.view.GameFrame;
import tetris.view.LevelColorSchemeStrategy;
import tetris.view.LevelTwoBlackColorScheme;
import tetris.view.NextPiecePanel;
import tetris.view.ScorePanel;
import tetris.view.SwingEventDispatchObserver;

import java.util.Random;

/**
 * Builder and composition root: assembles the model, views and controllers, injects their
 * dependencies, and subscribes each view to the model. Every setting has a default.
 */
public class GameBuilder {
    private static final int CELL_SIZE = 30;

    private int columns = 10;
    private int rows = 20;
    private PieceFactory pieceFactory = new DefaultPieceFactory();
    private PieceSource pieceSource = new RandomPieceSource(new Random());
    private ScoringStrategy scoring = new ClassicScoringStrategy();
    private SpeedStrategy speed = new LevelSpeedStrategy();
    private ColorSchemeStrategy colors =
            new LevelColorSchemeStrategy(new DefaultColorScheme(), new LevelTwoBlackColorScheme());

    public GameBuilder boardSize(int columns, int rows) {
        this.columns = columns;
        this.rows = rows;
        return this;
    }

    public GameBuilder pieceFactory(PieceFactory pieceFactory) {
        this.pieceFactory = pieceFactory;
        return this;
    }

    public GameBuilder pieceSource(PieceSource pieceSource) {
        this.pieceSource = pieceSource;
        return this;
    }

    public GameBuilder scoring(ScoringStrategy scoring) {
        this.scoring = scoring;
        return this;
    }

    public GameBuilder speed(SpeedStrategy speed) {
        this.speed = speed;
        return this;
    }

    public GameBuilder colors(ColorSchemeStrategy colors) {
        this.colors = colors;
        return this;
    }

    public GameBuilder colors(ColorScheme colors) {
        return colors(level -> colors);
    }

    /** Builds Swing components, so call on the event dispatch thread. */
    public Game build() {
        GameModel model = new GameModel(new Board(columns, rows), pieceFactory, pieceSource,
                scoring, new EventPublisher());

        BoardPanel boardPanel = new BoardPanel(columns, rows, CELL_SIZE, colors);
        NextPiecePanel nextPanel = new NextPiecePanel(pieceFactory, colors, CELL_SIZE);
        ScorePanel scorePanel = new ScorePanel();
        GameLoop loop = new GameLoop(model, speed);

        subscribe(model, boardPanel);
        subscribe(model, nextPanel);
        subscribe(model, scorePanel);
        subscribe(model, loop);

        GameFrame frame = new GameFrame(boardPanel, nextPanel, scorePanel);
        new InputController(model, InputController.defaultBindings()).install(frame.getRootPane());
        return new Game(model, frame, loop);
    }

    private static void subscribe(GameModel model, GameObserver observer) {
        model.addObserver(new SwingEventDispatchObserver(observer));
    }
}
