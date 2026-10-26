package tetris.model.rules;

import tetris.model.ScoringStrategy;

/** Classic NES-style scoring: 40/100/300/1200 times the level. */
public class ClassicScoringStrategy implements ScoringStrategy {
    private static final int[] BASE = {0, 40, 100, 300, 1200};

    @Override
    public int pointsFor(int linesCleared, int level) {
        return BASE[Math.min(linesCleared, BASE.length - 1)] * level;
    }
}
