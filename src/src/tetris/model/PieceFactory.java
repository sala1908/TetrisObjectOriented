package tetris.model;

/** Creates concrete pieces from a type; keeps the model independent of the piece subclasses. */
public interface PieceFactory {
    Piece create(PieceType type, int x, int y);
}
