package tetris.view;

import tetris.model.PieceType;

import java.awt.Color;

public class PastelColorScheme implements ColorScheme {
    @Override
    public Color background() {
        return new Color(250, 245, 240);
    }

    @Override
    public Color gridLine() {
        return new Color(225, 220, 215);
    }

    @Override
    public Color colorFor(PieceType type) {
        return switch (type) {
            case I -> new Color(150, 220, 230);
            case O -> new Color(250, 230, 150);
            case T -> new Color(200, 160, 220);
            case S -> new Color(160, 220, 160);
            case Z -> new Color(240, 160, 160);
            case J -> new Color(160, 180, 240);
            case L -> new Color(250, 200, 150);
        };
    }
}
