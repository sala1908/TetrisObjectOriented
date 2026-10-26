package tetris.model.rules;

import tetris.model.PieceSource;
import tetris.model.PieceType;

import java.util.Random;

public class RandomPieceSource implements PieceSource {
    private static final PieceType[] TYPES = PieceType.values();

    private final Random random;

    public RandomPieceSource(Random random) {
        this.random = random;
    }

    @Override
    public PieceType next() {
        return TYPES[random.nextInt(TYPES.length)];
    }
}
