package tetris.view;

import tetris.event.GameListener;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Base for custom-painted views that observe the model.
 * Template method: {@link #paintComponent} is fixed; subclasses implement {@link #drawContent}.
 */
public abstract class GamePanel extends JPanel implements GameListener {

    @Override
    protected final void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            drawContent(g2);
        } finally {
            g2.dispose();
        }
    }

    protected abstract void drawContent(Graphics2D g);

    protected static void drawCell(Graphics2D g, int px, int py, int size, Color color) {
        g.setColor(color);
        g.fillRect(px + 1, py + 1, size - 2, size - 2);
        g.setColor(color.brighter());
        g.drawRect(px + 1, py + 1, size - 3, size - 3);
    }
}
