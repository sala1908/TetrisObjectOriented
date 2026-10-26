package tetris.app;

import tetris.controller.GameLoop;
import tetris.model.GameControls;
import tetris.view.GameFrame;

/** A fully wired game ready to be shown. */
public record Game(GameControls controls, GameFrame frame, GameLoop loop) {

    /** Shows the window and starts the first game. Call on the event dispatch thread. */
    public void run() {
        frame.setVisible(true);
        controls.start();
    }
}
