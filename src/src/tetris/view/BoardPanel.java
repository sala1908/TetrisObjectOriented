package tetris.view;

import tetris.event.GameEvent.ActivePieceChanged;
import tetris.event.GameEvent.BoardChanged;
import tetris.event.GameEvent.GameStatusChanged;
import tetris.event.GameEvent.ScoreChanged;
import tetris.model.BoardView;
import tetris.model.GameStatus;
import tetris.model.PieceType;
import tetris.model.Position;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Color;
import java.util.List;
import java.util.Objects;

/** Draws the locked cells, the falling piece, and a pause/game-over overlay. */
public class BoardPanel extends GamePanel {
    private final int cols;
    private final int rows;
    private final int cellSize;
    private final ColorSchemeStrategy schemes;
    private ColorScheme colors;

    private BoardView board;
    private PieceType activeType;
    private List<Position> activeCells = List.of();
    private GameStatus status;

    public BoardPanel(int cols, int rows,     int cellSize, ColorSchemeStrategy schemes) {
        this.cols = cols;
        this.rows = rows;
        this.cellSize = cellSize;
            this.schemes = Objects.requireNonNull(schemes);
        setPreferredSize(new Dimension(cols * cellSize, rows * cellSize));
            applyScheme(schemes.forLevel(1));
    }

        private void applyScheme(ColorScheme scheme) {
            colors = scheme;
            setBackground(scheme.background());
        }

        @Override
        public void onScoreChanged(ScoreChanged event) {
            applyScheme(schemes.forLevel(event.level()));
            repaint();
        }
    @Override
    public void onBoardChanged(BoardChanged event) {
        board = event.board();
        repaint();
    }

    @Override
    public void onActivePieceChanged(ActivePieceChanged event) {
        activeType = event.type();
        activeCells = event.cells();
        repaint();
    }

    @Override
    public void onGameStatusChanged(GameStatusChanged event) {
        status = event.status();
        repaint();
    }

    @Override
    protected void drawContent(Graphics2D g) {
        g.setColor(colors.gridLine());
        for (int x = 1; x < cols; x++) {
            g.drawLine(x * cellSize, 0, x * cellSize, rows * cellSize);
        }
        for (int y = 1; y < rows; y++) {
            g.drawLine(0, y * cellSize, cols * cellSize, y * cellSize);
        }
        drawLockedCells(g);
        if (activeType != null && status != GameStatus.GAME_OVER) {
            for (Position p : activeCells) {
                drawCell(g, p.x() * cellSize, p.y() * cellSize, cellSize, colors.colorFor(activeType));
            }
        }
        drawOverlay(g);
    }

    private void drawLockedCells(Graphics2D g) {
        if (board == null) {
            return;
        }
        for (int y = 0; y < board.height(); y++) {
            for (int x = 0; x < board.width(); x++) {
                PieceType type = board.cellAt(x, y).orElse(null);
                if (type != null) {
                    drawCell(g, x * cellSize, y * cellSize, cellSize, colors.colorFor(type));
                }
            }
        }
    }

    private void drawOverlay(Graphics2D g) {
        if (status == null || status == GameStatus.RUNNING) {
            return;
        }
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.setColor(Color.WHITE);
        g.setFont(getFont().deriveFont(Font.BOLD, 26f));
        FontMetrics fm = g.getFontMetrics();
        String title = status == GameStatus.PAUSED ? "PAUSED" : "GAME OVER";
        g.drawString(title, (getWidth() - fm.stringWidth(title)) / 2, getHeight() / 2);
        if (status == GameStatus.GAME_OVER) {
            g.setFont(getFont().deriveFont(14f));
            fm = g.getFontMetrics();
            String hint = "Press N for a new game";
            g.drawString(hint, (getWidth() - fm.stringWidth(hint)) / 2, getHeight() / 2 + 28);
        }
    }
}
