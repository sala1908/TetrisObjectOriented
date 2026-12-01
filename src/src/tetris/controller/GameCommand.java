package tetris.controller;

import tetris.model.GameControls;

/** A user intent, executed against any {@link GameControls}. */
@FunctionalInterface
public interface GameCommand {
    GameCommand MOVE_LEFT = GameControls::moveLeft;
    GameCommand MOVE_RIGHT = GameControls::moveRight;
    GameCommand ROTATE = GameControls::rotate;
    GameCommand SOFT_DROP = GameControls::softDrop;
    GameCommand HARD_DROP = GameControls::hardDrop;
    GameCommand TOGGLE_PAUSE = GameControls::togglePause;
    GameCommand HOLD = GameControls::hold;
    GameCommand NEW_GAME = GameControls::start;

    void execute(GameControls controls);
}
