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
import tetris.controller.HighGravitySpeedStrategy;
import tetris.model.rules.HellPieceSource;
import tetris.view.BoardPanel;
import tetris.view.NeonColorScheme;
import tetris.view.Option;
import tetris.view.PastelColorScheme;
import tetris.view.RetroGreenColorScheme;
import tetris.view.ColorScheme;
import tetris.view.ColorSchemeStrategy;
import tetris.view.DefaultColorScheme;
import tetris.view.DevMenuBar;
import tetris.view.GameFrame;
import tetris.view.HoldPanel;
import tetris.view.HueShiftColorSchemeStrategy;
import tetris.view.NextPiecePanel;
import tetris.view.ScorePanel;
import tetris.view.StartPanel;
import tetris.view.SwingEventDispatchObserver;

import java.lang.management.ManagementFactory;
import java.util.List;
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
    private final Selected<SpeedStrategy> speedChoice = new Selected<>();
    private final Selected<PieceSource> pieceChoice = new Selected<>();
    private final Selected<ColorSchemeStrategy> colorChoice = new Selected<>();
    private boolean inputInstalled;
    private boolean debug = isDebugEnvironment();
    private ColorSchemeStrategy colors =
            new HueShiftColorSchemeStrategy(new DefaultColorScheme());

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

    /** Enables the dev menu. Defaults to on with -Dtetris.debug=true or when a debugger is attached. */
    public GameBuilder debug(boolean debug) {
        this.debug = debug;
        return this;
    }

    private static boolean isDebugEnvironment() {
        if (Boolean.getBoolean("tetris.debug")) {
            return true;
        }
        return ManagementFactory.getRuntimeMXBean().getInputArguments().stream()
                .anyMatch(a -> a.startsWith("-agentlib:jdwp") || a.startsWith("-Xrunjdwp"));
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
        speedChoice.value = speed;
        pieceChoice.value = pieceSource;
        colorChoice.value = colors;
        SpeedStrategy liveSpeed = level -> speedChoice.value.delayMillis(level);
        PieceSource livePieces = () -> pieceChoice.value.next();
        ColorSchemeStrategy liveColors = level -> colorChoice.value.forLevel(level);

        GameModel model = new GameModel(new Board(columns, rows), pieceFactory, livePieces,
                scoring, new EventPublisher());

        BoardPanel boardPanel = new BoardPanel(columns, rows, CELL_SIZE, liveColors);
        NextPiecePanel nextPanel = new NextPiecePanel(pieceFactory, liveColors, CELL_SIZE);
        HoldPanel holdPanel = new HoldPanel(pieceFactory, liveColors, CELL_SIZE);
        ScorePanel scorePanel = new ScorePanel();
        GameLoop loop = new GameLoop(model, liveSpeed);

        subscribe(model, boardPanel);
        subscribe(model, nextPanel);
        subscribe(model, holdPanel);
        subscribe(model, scorePanel);
        subscribe(model, loop);

        InputController input = new InputController(model, InputController.defaultBindings());
        GameFrame[] frameRef = new GameFrame[1];
        StartPanel startPanel = new StartPanel(speedOptions(), pieceOptions(), themeOptions(), choice -> {
            speedChoice.value = choice.speed();
            pieceChoice.value = choice.pieces();
            colorChoice.value = choice.colors();
            boardPanel.resetScheme(choice.level());
            nextPanel.resetScheme(choice.level());
            holdPanel.resetScheme(choice.level());
            model.setHoldEnabled(choice.holdEnabled());
            frameRef[0].setHoldVisible(choice.holdEnabled());
            if (!inputInstalled) {
                input.install(frameRef[0].getRootPane());
                inputInstalled = true;
            }
            frameRef[0].showGame();
            model.start(choice.level());
        });
        GameFrame frame = new GameFrame(startPanel, boardPanel, nextPanel, holdPanel, scorePanel);
        frameRef[0] = frame;
        if (debug) {
            frame.setJMenuBar(new DevMenuBar(model));
            frame.pack();
        }
        return new Game(model, frame, loop);
    }

    private List<Option<SpeedStrategy>> speedOptions() {
        return List.of(new Option<>("Normal", speed),
                new Option<>("High gravity", new HighGravitySpeedStrategy()));
    }

    private List<Option<PieceSource>> pieceOptions() {
        return List.of(new Option<>("Random", pieceSource),
                new Option<>("Hell mode (only O and Z)", new HellPieceSource(new Random())));
    }

    private List<Option<ColorSchemeStrategy>> themeOptions() {
        return List.of(new Option<>("Classic", colors),
                new Option<>("Neon", new HueShiftColorSchemeStrategy(new NeonColorScheme())),
                new Option<>("Pastel", new HueShiftColorSchemeStrategy(new PastelColorScheme())),
                new Option<>("Retro green", new HueShiftColorSchemeStrategy(new RetroGreenColorScheme())));
    }

    /** Mutable holder so the start screen can swap a strategy after the game is built. */
    private static final class Selected<T> {
        T value;
    }

    private static void subscribe(GameModel model, GameObserver observer) {
        model.addObserver(new SwingEventDispatchObserver(observer));
    }
}
