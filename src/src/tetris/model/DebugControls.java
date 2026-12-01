package tetris.model;

/** Cheats for development; only wired up when the game is built in debug mode. */
public interface DebugControls {
    void addScore(int points);

    /** Jumps to the given level (at least 1), adjusting the line count to match. */
    void jumpToLevel(int level);
}
