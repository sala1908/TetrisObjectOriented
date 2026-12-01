package tetris.app;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import tetris.controller.HighGravitySpeedStrategy;
import tetris.model.rules.HellPieceSource;
import tetris.view.DefaultColorScheme;
import tetris.view.StartPanel;

import javax.swing.JMenuBar;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Builds the real Swing game; skipped on machines without a display. */
class GameBuilderTest {

    private static <T> T onEdt(Supplier<T> supplier) throws Exception {
        AtomicReference<T> result = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> result.set(supplier.get()));
        return result.get();
    }

    private static void onEdt(Runnable runnable) throws Exception {
        SwingUtilities.invokeAndWait(runnable);
    }

    private static StartPanel findStartPanel(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof StartPanel panel) {
                return panel;
            }
            if (c instanceof Container inner) {
                StartPanel found = findStartPanel(inner);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void dispose(Game game) throws Exception {
        onEdt(() -> game.frame().dispose());
    }

    @Test
    void buildWithDefaultsWiresAllParts() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        Game game = onEdt(() -> new GameBuilder().debug(false).build());
        try {
            assertNotNull(game.controls());
            assertNotNull(game.frame());
            assertNotNull(game.loop());
            assertNull(game.frame().getJMenuBar());
        } finally {
            dispose(game);
        }
    }

    @Test
    void debugModeAddsDevMenu() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        Game game = onEdt(() -> new GameBuilder().debug(true).build());
        try {
            JMenuBar bar = game.frame().getJMenuBar();
            assertNotNull(bar);
            assertTrue(bar.getMenuCount() > 0);
        } finally {
            dispose(game);
        }
    }

    @Test
    void customSettingsAreAccepted() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        Game game = onEdt(() -> new GameBuilder()
                .boardSize(12, 24)
                .pieceSource(new HellPieceSource(new Random(1)))
                .scoring((lines, level) -> lines * 10)
                .speed(new HighGravitySpeedStrategy())
                .colors(new DefaultColorScheme())
                .debug(false)
                .build());
        try {
            assertNotNull(game.frame());
        } finally {
            dispose(game);
        }
    }

    @Test
    void runShowsFrameAndStartButtonStartsGame() throws Exception {
        Assumptions.assumeFalse(GraphicsEnvironment.isHeadless());
        Game game = onEdt(() -> new GameBuilder().debug(false).build());
        try {
            onEdt(game::run);
            assertTrue(game.frame().isVisible());
            StartPanel start = onEdt(() -> findStartPanel(game.frame().getContentPane()));
            assertNotNull(start);

            onEdt(() -> {
                start.startButton().doClick();
                game.controls().moveLeft();
                game.controls().rotate();
                game.controls().hold();
                game.controls().hardDrop();
                game.controls().togglePause();
                game.controls().togglePause();
                game.controls().tick();
            });
            onEdt(() -> game.controls().start());
        } finally {
            dispose(game);
        }
    }
}
