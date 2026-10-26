package tetris.controller;

import tetris.event.GameEvent.GameStatusChanged;
import tetris.event.GameEvent.ScoreChanged;
import tetris.event.GameListener;
import tetris.model.GameControls;
import tetris.model.GameStatus;

import javax.swing.Timer;
import java.util.Objects;

/**
 * Drives gravity. It is itself an observer: it runs only while the game is RUNNING and
 * re-times itself from the level in each {@link ScoreChanged}. A Swing timer fires on the
 * event dispatch thread, the same thread as input, so the model needs no locking.
 */
public class GameLoop implements GameListener {
    private final Timer timer;
    private final SpeedStrategy speed;

    public GameLoop(GameControls controls, SpeedStrategy speed) {
        Objects.requireNonNull(controls);
        this.speed = Objects.requireNonNull(speed);
        this.timer = new Timer(speed.delayMillis(1), e -> controls.tick());
        this.timer.setCoalesce(true);
    }

    @Override
    public void onScoreChanged(ScoreChanged event) {
        int delay = speed.delayMillis(event.level());
        timer.setDelay(delay);
        timer.setInitialDelay(delay);
    }

    @Override
    public void onGameStatusChanged(GameStatusChanged event) {
        if (event.status() == GameStatus.RUNNING) {
            timer.restart();
        } else {
            timer.stop();
        }
    }
}
