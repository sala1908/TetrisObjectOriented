package tetris.model;

/** Strategy deciding which piece comes next (random, 7-bag, scripted for tests...). */
public interface PieceSource {
    PieceType next();
}
