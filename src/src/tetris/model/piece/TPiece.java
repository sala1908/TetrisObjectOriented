package tetris.model.piece;

import tetris.model.Piece;
import tetris.model.PieceType;
import tetris.model.Position;

import java.util.List;

public final class TPiece extends Piece {
    private static final List<Position> SHAPE = List.of(
            new Position(1, 0), new Position(0, 1), new Position(1, 1), new Position(2, 1));

    public TPiece(int x, int y, int rotation) {
        super(x, y, rotation);
    }

    @Override
    public PieceType type() {
        return PieceType.T;
    }

    @Override
    protected List<Position> baseCells() {
        return SHAPE;
    }

    @Override
    protected int boxSize() {
        return 3;
    }

    @Override
    public Piece at(int x, int y, int rotation) {
        return new TPiece(x, y, rotation);
    }
}
