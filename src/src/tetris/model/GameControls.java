package tetris.model;

/** The commands the outside world (controllers, loop) may issue. Implemented by the model. */
public interface GameControls {
    /** Starts a fresh game at the most recently chosen level (1 by default). */
    void start();

    /** Starts a fresh game at the given level; later {@link #start()} calls reuse it. */
    void start(int startLevel);

    void moveLeft();

    void moveRight();

    void rotate();

    void softDrop();

    void hardDrop();

    /** Advances gravity by one row; called by the game loop. */
    void tick();

    void togglePause();

    /** Swaps the falling piece with the held one (or the next piece if none is held). */
    void hold();
}
