package tetris.model;

/** The commands the outside world (controllers, loop) may issue. Implemented by the model. */
public interface GameControls {
    /** Starts a fresh game. */
    void start();

    void moveLeft();

    void moveRight();

    void rotate();

    void softDrop();

    void hardDrop();

    /** Advances gravity by one row; called by the game loop. */
    void tick();

    void togglePause();
}
