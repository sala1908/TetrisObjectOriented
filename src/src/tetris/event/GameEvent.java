package tetris.event;

import tetris.model.BoardView;
import tetris.model.GameStatus;
import tetris.model.PieceType;
import tetris.model.Position;

import java.util.List;

/** Everything the model can announce. Sealed so observers can switch exhaustively. */
public sealed interface GameEvent {

    /** The locked cells changed; carries a read-only snapshot. */
    record BoardChanged(BoardView board) implements GameEvent {
    }

    /** The falling piece spawned or moved; carries its current cells. */
    record ActivePieceChanged(PieceType type, List<Position> cells) implements GameEvent {
        public ActivePieceChanged {
            cells = List.copyOf(cells);
        }
    }

    record NextPieceChanged(PieceType type) implements GameEvent {
    }

    record LinesCleared(int count) implements GameEvent {
    }

    record ScoreChanged(int score, int level, int lines) implements GameEvent {
    }

    record GameStatusChanged(GameStatus status) implements GameEvent {
    }
}
