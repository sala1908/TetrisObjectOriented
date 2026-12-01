package tetris.model.rules;

import tetris.model.PieceSource;
import tetris.model.PieceType;

import java.util.Random;

/** Hell mode: only the square (O) and Z pieces, at random. */
public class HellPieceSource implements PieceSource {
    private static final PieceType[] WORST = {PieceType.O, PieceType.Z};

    private final Random random;

    public HellPieceSource(Random random) {
        this.random = random;
    }

    @Override
    public PieceType next() {
        return WORST[random.nextInt(WORST.length)];
    }
}
