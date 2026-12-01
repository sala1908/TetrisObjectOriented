package tetris.view;

import tetris.model.PieceType;

import java.awt.Dimension;
import java.awt.Graphics2D;

/** Shows a colour scheme: its background, grid, and one cell of every piece colour. */
public class SchemePreviewPanel extends GamePanel {
    private static final int CELL = 24;
    private static final int COLS = PieceType.values().length;
    private static final int ROWS = 3;

    private ColorScheme scheme;

    public SchemePreviewPanel(ColorScheme scheme) {
        setPreferredSize(new Dimension(COLS * CELL, ROWS * CELL));
        setScheme(scheme);
    }

    public final void setScheme(ColorScheme scheme) {
        this.scheme = scheme;
        setBackground(scheme.background());
        repaint();
    }

    @Override
    protected void drawContent(Graphics2D g) {
        g.setColor(scheme.gridLine());
        for (int x = 1; x < COLS; x++) {
            g.drawLine(x * CELL, 0, x * CELL, ROWS * CELL);
        }
        for (int y = 1; y < ROWS; y++) {
            g.drawLine(0, y * CELL, COLS * CELL, y * CELL);
        }
        int x = 0;
        for (PieceType type : PieceType.values()) {
            drawCell(g, x * CELL, CELL, CELL, scheme.colorFor(type));
            x++;
        }
    }
}
