package tetris.controller;

import org.junit.jupiter.api.Test;
import tetris.model.GameControls;

import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ControllerTest {

    private static class RecordingControls implements GameControls {
        final List<String> calls = new ArrayList<>();

        public void start() { calls.add("start"); }
        public void start(int startLevel) { calls.add("start" + startLevel); }
        public void hold() { calls.add("hold"); }
        public void moveLeft() { calls.add("left"); }
        public void moveRight() { calls.add("right"); }
        public void rotate() { calls.add("rotate"); }
        public void softDrop() { calls.add("soft"); }
        public void hardDrop() { calls.add("hard"); }
        public void tick() { calls.add("tick"); }
        public void togglePause() { calls.add("pause"); }
    }

    private static void press(JPanel panel, int keyCode) {
        Object actionKey = panel.getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW)
                .get(KeyStroke.getKeyStroke(keyCode, 0));
        panel.getActionMap().get(actionKey)
                .actionPerformed(new ActionEvent(panel, ActionEvent.ACTION_PERFORMED, ""));
    }

    @Test
    void defaultBindingsTranslateKeysToControlsCalls() {
        RecordingControls controls = new RecordingControls();
        JPanel panel = new JPanel();
        new InputController(controls, InputController.defaultBindings()).install(panel);

        press(panel, KeyEvent.VK_LEFT);
        press(panel, KeyEvent.VK_RIGHT);
        press(panel, KeyEvent.VK_UP);
        press(panel, KeyEvent.VK_DOWN);
        press(panel, KeyEvent.VK_SPACE);
        press(panel, KeyEvent.VK_P);
        press(panel, KeyEvent.VK_N);

        assertEquals(List.of("left", "right", "rotate", "soft", "hard", "pause", "start"), controls.calls);
    }

    @Test
    void bindingsAreInjectable() {
        RecordingControls controls = new RecordingControls();
        JPanel panel = new JPanel();
        new InputController(controls,
                Map.of(KeyStroke.getKeyStroke(KeyEvent.VK_A, 0), GameCommand.MOVE_LEFT)).install(panel);

        press(panel, KeyEvent.VK_A);

        assertEquals(List.of("left"), controls.calls);
    }

    @Test
    void speedIncreasesWithLevelButHasAFloor() {
        SpeedStrategy speed = new LevelSpeedStrategy();

        assertEquals(800, speed.delayMillis(1));
        assertEquals(730, speed.delayMillis(2));
        assertEquals(100, speed.delayMillis(50));
    }
}
