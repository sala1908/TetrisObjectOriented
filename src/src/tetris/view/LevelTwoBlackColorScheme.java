package tetris.view;

import tetris.model.PieceType;

import java.awt.*;

public class LevelTwoBlackColorScheme implements ColorScheme {
    @Override
    public Color background() {
        return new Color(255, 255, 255);
    }

    @Override
    public Color gridLine() {
        return new Color(89, 255, 0);
    }

    @Override
    public Color colorFor(PieceType type) {
        return switch (type) {
            case I -> new Color(0, 0, 0);
            case O -> new Color(0, 0, 0);
            case T -> new Color(0, 0, 0);
            case S -> new Color(0, 0, 0);
            case Z -> new Color(0, 0, 0);
            case J -> new Color(0, 0, 0);
            case L -> new Color(0, 0, 0);
        };
    }
}
