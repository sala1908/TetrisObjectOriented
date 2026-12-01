package tetris.view;

import tetris.event.GameEvent.NextPieceChanged;
import tetris.event.GameEvent.ScoreChanged;
import tetris.model.PieceFactory;
import tetris.model.PieceType;
import tetris.model.Position;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.List;
import java.util.Objects;

/** Previews the upcoming piece. Shapes come from the injected {@link PieceFactory}. */
public class NextPiecePanel extends GamePanel {
    private static final int PREVIEW_CELLS = 5;

    private final PieceFactory pieceFactory;
    private final LevelSchemeFlasher flasher;
    private final int cellSize;
    private ColorScheme colors;

    private PieceType type;
    private List<Position> cells = List.of();

    public NextPiecePanel(PieceFactory pieceFactory,     ColorSchemeStrategy schemes, int cellSize) {
        this.pieceFactory = Objects.requireNonNull(pieceFactory);
        Objects.requireNonNull(schemes);
        this.cellSize = cellSize;
        setPreferredSize(new Dimension(PREVIEW_CELLS * cellSize, PREVIEW_CELLS * cellSize));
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
    public void onNextPieceChanged(NextPieceChanged event) {
        type = event.type();
        cells = pieceFactory.create(type, 0, 0).cells();
        repaint();
    }

    @Override
    protected void drawContent(Graphics2D g) {
        if (type == null) {
            return;
        }
        int minX = cells.stream().mapToInt(Position::x).min().orElse(0);
        int minY = cells.stream().mapToInt(Position::y).min().orElse(0);
        int maxX = cells.stream().mapToInt(Position::x).max().orElse(0);
        int maxY = cells.stream().mapToInt(Position::y).max().orElse(0);
        int offsetX = (getWidth() - (maxX - minX + 1) * cellSize) / 2;
        int offsetY = (getHeight() - (maxY - minY + 1) * cellSize) / 2;
        for (Position p : cells) {
            drawCell(g, offsetX + (p.x() - minX) * cellSize, offsetY + (p.y() - minY) * cellSize,
                    cellSize, colors.colorFor(type));
        }
    }
}
