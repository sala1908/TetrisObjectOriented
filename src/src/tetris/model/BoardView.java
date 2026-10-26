package tetris.model;

import java.util.Optional;

/** Read-only view of the board. Views depend on this abstraction, never on the mutable board. */
public interface BoardView {
    int width();

    int height();

    /** The type of the locked piece occupying the cell, or empty if the cell is free. */
    Optional<PieceType> cellAt(int x, int y);
}
