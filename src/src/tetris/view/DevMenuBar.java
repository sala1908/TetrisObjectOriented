package tetris.view;

import tetris.model.DebugControls;

import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import java.util.Objects;

/** Development-only menu bar for cheating the score and level. */
public class DevMenuBar extends JMenuBar {
    private static final int MAX_LEVEL = 20;

    public DevMenuBar(DebugControls debug) {
        Objects.requireNonNull(debug);
        JMenu menu = new JMenu("Dev");
        for (int points : new int[]{100, 1000, 10000}) {
            JMenuItem item = new JMenuItem("Add " + points + " score");
            item.addActionListener(e -> debug.addScore(points));
            menu.add(item);
        }
        menu.addSeparator();
        JMenu levels = new JMenu("Jump to level");
        for (int level = 1; level <= MAX_LEVEL; level++) {
            int target = level;
            JMenuItem item = new JMenuItem("Level " + level);
            item.addActionListener(e -> debug.jumpToLevel(target));
            levels.add(item);
        }
        menu.add(levels);
        add(menu);
        setFocusable(false);
    }
}
