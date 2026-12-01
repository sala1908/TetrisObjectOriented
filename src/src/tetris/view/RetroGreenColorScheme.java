package tetris.view;

import tetris.model.PieceType;

import java.awt.Color;

public class RetroGreenColorScheme implements ColorScheme {
    @Override
    public Color background() {
        return new Color(10, 25, 10);
    }

    @Override
    public Color gridLine() {
        return new Color(20, 50, 20);
    }

    @Override
    public Color colorFor(PieceType type) {
        return switch (type) {
            case I -> new Color(60, 255, 60);
            case O -> new Color(40, 220, 40);
            case T -> new Color(90, 255, 90);
            case S -> new Color(30, 190, 30);
            case Z -> new Color(70, 230, 70);
            case J -> new Color(50, 200, 50);
            case L -> new Color(110, 255, 110);
        };
    }
}
