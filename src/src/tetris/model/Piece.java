package tetris.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A tetromino at a position and rotation. Immutable: movement returns a new piece.
 * Template method: this class owns position/rotation maths; each subclass only
 * supplies its type, base shape and bounding-box size, and how to copy itself.
 */
public abstract class Piece {
    private static final int ROTATIONS = 4;

    private final int x;
    private final int y;
    private final int rotation;

    protected Piece(int x, int y, int rotation) {
        this.x = x;
        this.y = y;
        this.rotation = Math.floorMod(rotation, ROTATIONS);
    }

    public abstract PieceType type();

    /** Cells of the unrotated shape inside a {@link #boxSize()} square, y growing down. */
    protected abstract List<Position> baseCells();

    protected abstract int boxSize();

    /** Creates a piece of the same kind at the given placement. */
    public abstract Piece at(int x, int y, int rotation);

    /** Absolute board cells occupied by this piece. */
    public final List<Position> cells() {
        int n = boxSize();
        List<Position> result = new ArrayList<>();
        for (Position base : baseCells()) {
            int cx = base.x();
            int cy = base.y();
            for (int i = 0; i < rotation; i++) {
                int rotatedX = n - 1 - cy;
                cy = cx;
                cx = rotatedX;
            }
            result.add(new Position(x + cx, y + cy));
        }
        return List.copyOf(result);
    }

    public final Piece movedBy(int dx, int dy) {
        return at(x + dx, y + dy, rotation);
    }

    public final Piece rotatedClockwise() {
        return at(x, y, rotation + 1);
    }

    public final int x() {
        return x;
    }

    public final int y() {
        return y;
    }

    public final int rotation() {
        return rotation;
    }
}
