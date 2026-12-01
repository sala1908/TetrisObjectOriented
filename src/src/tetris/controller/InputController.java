package tetris.controller;

import tetris.model.GameControls;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.Timer;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Objects;

/**
 * Adapter from Swing key presses to {@link GameCommand}s. It talks to the model only through
 * {@link GameControls}; the key map is injected so bindings are configurable.
 */
public class InputController {
    private final GameControls controls;
    private final Map<KeyStroke, GameCommand> bindings;
    private final LinkedList<GameCommand> held = new LinkedList<>();
    private final Timer repeatTimer;

    public InputController(GameControls controls, Map<KeyStroke, GameCommand> bindings) {
        this.controls = Objects.requireNonNull(controls);
        this.bindings = Map.copyOf(bindings);
        this.repeatTimer = new Timer(50, e -> repeat());
        this.repeatTimer.setInitialDelay(170);
    }

    public static Map<KeyStroke, GameCommand> defaultBindings() {
        Map<KeyStroke, GameCommand> map = new LinkedHashMap<>();
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), GameCommand.MOVE_LEFT);
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), GameCommand.MOVE_RIGHT);
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), GameCommand.ROTATE);
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), GameCommand.SOFT_DROP);
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), GameCommand.HARD_DROP);
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0), GameCommand.TOGGLE_PAUSE);
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, 0), GameCommand.HOLD);
        map.put(KeyStroke.getKeyStroke(KeyEvent.VK_N, 0), GameCommand.NEW_GAME);
        return map;
    }

    private static boolean isRepeatable(GameCommand command) {
        return command == GameCommand.MOVE_LEFT || command == GameCommand.MOVE_RIGHT
                || command == GameCommand.SOFT_DROP;
    }

    /**
     * Registers every binding on the component for whenever its window has focus. Repeatable
     * commands are driven by our own timer from press/release events, so pressing another key
     * (e.g. rotate) does not interrupt auto-repeat of a held movement key.
     */
    public void install(JComponent component) {
        int index = 0;
        for (Map.Entry<KeyStroke, GameCommand> entry : bindings.entrySet()) {
            String actionKey = "tetris-command-" + index++;
            GameCommand command = entry.getValue();
            component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(entry.getKey(), actionKey);
            if (isRepeatable(command)) {
                KeyStroke release = KeyStroke.getKeyStroke(entry.getKey().getKeyCode(),
                        entry.getKey().getModifiers(), true);
                component.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(release, actionKey + "-release");
                component.getActionMap().put(actionKey, new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        press(command);
                    }
                });
                component.getActionMap().put(actionKey + "-release", new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        release(command);
                    }
                });
            } else {
                component.getActionMap().put(actionKey, new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        command.execute(controls);
                    }
                });
            }
        }
    }

    private void press(GameCommand command) {
        if (held.contains(command)) {
            return; // OS key-repeat event; our timer handles repeating
        }
        held.add(command);
        command.execute(controls);
        repeatTimer.restart();
    }

    private void release(GameCommand command) {
        held.remove(command);
        if (held.isEmpty()) {
            repeatTimer.stop();
        }
    }

    private void repeat() {
        if (!held.isEmpty()) {
            held.getLast().execute(controls); // most recently pressed key wins
        }
    }
}
