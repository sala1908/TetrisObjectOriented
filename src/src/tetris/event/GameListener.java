package tetris.event;

import tetris.event.GameEvent.*;

/**
 * Convenience observer: dispatches each event to a typed no-op-by-default method,
 * so a view overrides only what it cares about.
 */
public interface GameListener extends GameObserver {

    @Override
    default void onEvent(GameEvent event) {
        switch (event) {
            case BoardChanged e -> onBoardChanged(e);
            case ActivePieceChanged e -> onActivePieceChanged(e);
            case NextPieceChanged e -> onNextPieceChanged(e);
            case HeldPieceChanged e -> onHeldPieceChanged(e);
            case LinesCleared e -> onLinesCleared(e);
            case PiecePlaced e -> onPiecePlaced(e);
            case ScoreChanged e -> onScoreChanged(e);
            case GameStatusChanged e -> onGameStatusChanged(e);
        }
    }

    default void onBoardChanged(BoardChanged event) {
    }

    default void onActivePieceChanged(ActivePieceChanged event) {
    }

    default void onNextPieceChanged(NextPieceChanged event) {
    }

    default void onHeldPieceChanged(HeldPieceChanged event) {
    }

    default void onLinesCleared(LinesCleared event) {
    }

    default void onPiecePlaced(PiecePlaced event) {
    }

    default void onScoreChanged(ScoreChanged event) {
    }

    default void onGameStatusChanged(GameStatusChanged event) {
    }
}
