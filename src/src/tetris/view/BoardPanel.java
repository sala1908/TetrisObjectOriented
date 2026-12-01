package tetris.view;

import tetris.event.GameEvent.ActivePieceChanged;
import tetris.event.GameEvent.BoardChanged;
import tetris.event.GameEvent.GameStatusChanged;
import tetris.event.GameEvent.DropType;
import tetris.event.GameEvent.PiecePlaced;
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
import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Draws the locked cells, the falling piece, and a pause/game-over overlay. */
public class BoardPanel extends GamePanel {
    private final int cols;
    private final int rows;
    private final int cellSize;
    private final LevelSchemeFlasher flasher;
    private ColorScheme colors;

    private BoardView board;
    private PieceType activeType;
    private List<Position> activeCells = List.of();
    private GameStatus status;
    private final List<ScorePopup> popups = new ArrayList<>();
    private final Timer popupTimer = new Timer(16, e -> animatePopups());

    public BoardPanel(int cols, int rows,     int cellSize, ColorSchemeStrategy schemes) {
        this.cols = cols;
        this.rows = rows;
        this.cellSize = cellSize;
        Objects.requireNonNull(schemes);
        setPreferredSize(new Dimension(cols * cellSize, rows * cellSize));
        flasher = new LevelSchemeFlasher(schemes, this::applyScheme);
    }

    private void applyScheme(ColorScheme scheme) {
        colors = scheme;
        setBackground(scheme.background());
        repaint();
    }

    /** Shows the scheme for the level immediately, with no flash. */
    public void resetScheme(int level) {
        flasher.reset(level);
    }

    @Override
    public void onScoreChanged(ScoreChanged event) {
        flasher.levelReached(event.level());
    }

    @Override
    public void onPiecePlaced(PiecePlaced event) {
        if (event.points() <= 0 || event.cells().isEmpty()) {
            return;
        }
        int minX = event.cells().stream().mapToInt(Position::x).min().orElse(0);
        int maxX = event.cells().stream().mapToInt(Position::x).max().orElse(0);
        int minY = event.cells().stream().mapToInt(Position::y).min().orElse(0);
        int cx = (minX + maxX + 1) * cellSize / 2;
        int cy = Math.max(minY * cellSize, 40);
        popups.add(new ScorePopup("+" + event.points(), clampX(cx), cy, event.linesCleared() >= 4, rumbleFor(event.drop())));
        popupTimer.start();
    }

    private static double rumbleFor(DropType drop) {
        return switch (drop) {
            case HARD -> 1.0;
            case SOFT -> 0.3;
            case GRAVITY -> 0.0;
        };
    }

    private int clampX(int cx) {
        int margin = 50;
        return Math.max(margin, Math.min(cols * cellSize - margin, cx));
    }

    private void animatePopups() {
        popups.removeIf(p -> !p.isAlive());
        if (popups.isEmpty()) {
            popupTimer.stop();
        }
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
        java.awt.geom.AffineTransform original = g.getTransform();
        double boardW = cols * cellSize;
        double boardH = rows * cellSize;
        double scale = Math.min(getWidth() / boardW, getHeight() / boardH);
        g.translate((getWidth() - boardW * scale) / 2, (getHeight() - boardH * scale) / 2);
        g.scale(scale, scale);
        drawBoard(g);
        g.setTransform(original);
        drawOverlay(g);
    }

    private void drawBoard(Graphics2D g) {
        g.setColor(colors.gridLine());
        for (int x = 1; x < cols; x++) {
            g.drawLine(x * cellSize, 0, x * cellSize, rows * cellSize);
        }
        for (int y = 1; y < rows; y++) {
            g.drawLine(0, y * cellSize, cols * cellSize, y * cellSize);
        }
        drawLockedCells(g);
        if (activeType != null && status != GameStatus.GAME_OVER) {
            drawGhost(g);
            for (Position p : activeCells) {
                drawCell(g, p.x() * cellSize, p.y() * cellSize, cellSize, colors.colorFor(activeType));
            }
        }
        for (ScorePopup popup : popups) {
            popup.draw(g);
        }
    }

    private void drawGhost(Graphics2D g) {
        int drop = ghostDropDistance();
        Color base = colors.colorFor(activeType);
        Color fill = new Color(base.getRed(), base.getGreen(), base.getBlue(), 70);
        for (Position p : activeCells) {
            int px = p.x() * cellSize;
            int py = (p.y() + drop) * cellSize;
            g.setColor(fill);
            g.fillRect(px + 1, py + 1, cellSize - 2, cellSize - 2);
            g.setColor(base);
            g.drawRect(px + 1, py + 1, cellSize - 3, cellSize - 3);
        }
    }

    private int ghostDropDistance() {
        int drop = 0;
        while (canShift(drop + 1)) {
            drop++;
        }
        return drop;
    }

    private boolean canShift(int dy) {
        for (Position p : activeCells) {
            int y = p.y() + dy;
            if (y >= rows || (board != null && y >= 0 && board.cellAt(p.x(), y).isPresent())) {
                return false;
            }
        }
        return true;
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
