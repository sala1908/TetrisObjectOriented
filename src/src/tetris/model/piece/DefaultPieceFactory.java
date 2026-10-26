package tetris.model.piece;

import tetris.model.Piece;
import tetris.model.PieceFactory;
import tetris.model.PieceType;

public class DefaultPieceFactory implements PieceFactory {
    @Override
    public Piece create(PieceType type, int x, int y) {
        return switch (type) {
            case I -> new IPiece(x, y, 0);
            case O -> new OPiece(x, y, 0);
            case T -> new TPiece(x, y, 0);
            case S -> new SPiece(x, y, 0);
            case Z -> new ZPiece(x, y, 0);
            case J -> new JPiece(x, y, 0);
            case L -> new LPiece(x, y, 0);
        };
    }
}
