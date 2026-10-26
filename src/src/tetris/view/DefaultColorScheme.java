package tetris.view;

import tetris.model.PieceType;

import java.awt.Color;

public class DefaultColorScheme implements ColorScheme {
    @Override
    public Color background() {
        return new Color(20, 20, 30);
    }

    @Override
    public Color gridLine() {
        return new Color(40, 40, 55);
    }

    @Override
    public Color colorFor(PieceType type) {
        return switch (type) {
            case I -> new Color(0, 200, 220);
            case O -> new Color(230, 210, 0);
            case T -> new Color(160, 60, 200);
            case S -> new Color(60, 200, 60);
            case Z -> new Color(220, 50, 50);
            case J -> new Color(50, 80, 220);
            case L -> new Color(240, 140, 20);
        };
    }
}
