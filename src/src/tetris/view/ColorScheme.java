package tetris.view;

import tetris.model.PieceType;

import java.awt.Color;

/** Strategy for how the game is coloured; inject a different one to re-theme the views. */
public interface ColorScheme {
    Color background();

    Color gridLine();

    Color colorFor(PieceType type);
}
