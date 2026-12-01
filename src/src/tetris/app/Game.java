package tetris.app;

import tetris.controller.GameLoop;
import tetris.model.GameControls;
import tetris.view.GameFrame;

/** A fully wired game ready to be shown. */
public record Game(GameControls controls, GameFrame frame, GameLoop loop) {

    /** Shows the window with the start screen; the game begins when the player starts it. Call on the event dispatch thread. */
    public void run() {
        frame.setVisible(true);
    }
}
