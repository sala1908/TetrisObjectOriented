package tetris.view;

import tetris.controller.SpeedStrategy;
import tetris.model.PieceSource;

/** What the player picked on the start screen. */
public record StartChoice(int level, SpeedStrategy speed, PieceSource pieces, ColorSchemeStrategy colors,
                          boolean holdEnabled) {
}
