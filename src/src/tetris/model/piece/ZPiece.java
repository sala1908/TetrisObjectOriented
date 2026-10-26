package tetris.model.piece;

import tetris.model.Piece;
import tetris.model.PieceType;
import tetris.model.Position;

import java.util.List;

public final class ZPiece extends Piece {
    private static final List<Position> SHAPE = List.of(
            new Position(0, 0), new Position(1, 0), new Position(1, 1), new Position(2, 1));

    public ZPiece(int x, int y, int rotation) {
        super(x, y, rotation);
    }

    @Override
    public PieceType type() {
        return PieceType.Z;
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
        return new ZPiece(x, y, rotation);
    }
}
