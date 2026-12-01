package tetris.view;

import tetris.model.PieceType;

import java.awt.Color;

public class NeonColorScheme implements ColorScheme {
    @Override
    public Color background() {
        return new Color(5, 0, 15);
    }

    @Override
    public Color gridLine() {
        return new Color(40, 0, 70);
    }

    @Override
    public Color colorFor(PieceType type) {
        return switch (type) {
            case I -> new Color(0, 255, 255);
            case O -> new Color(255, 255, 0);
            case T -> new Color(255, 0, 255);
            case S -> new Color(57, 255, 20);
            case Z -> new Color(255, 20, 80);
            case J -> new Color(60, 100, 255);
            case L -> new Color(255, 130, 0);
        };
    }
}
