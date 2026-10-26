package tetris.model;

/** Strategy for awarding points when lines are cleared. */
public interface ScoringStrategy {
    int pointsFor(int linesCleared, int level);
}
