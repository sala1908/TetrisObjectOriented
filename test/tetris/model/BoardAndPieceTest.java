package tetris.model;

import org.junit.jupiter.api.Test;
import tetris.model.piece.DefaultPieceFactory;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardAndPieceTest {

    @Test
    void everyPieceHasFourDistinctCellsInEveryRotation() {
        for (PieceType type : PieceType.values()) {
            Piece piece = new DefaultPieceFactory().create(type, 3, 0);
            assertEquals(type, piece.type());
            for (int i = 0; i < 4; i++) {
                assertEquals(4, new HashSet<>(piece.cells()).size(), type + " rotation " + i);
                piece = piece.rotatedClockwise();
            }
            assertEquals(new DefaultPieceFactory().create(type, 3, 0).cells(), piece.cells());
        }
    }

    @Test
    void movedPieceIsANewShiftedInstance() {
        Piece t = new DefaultPieceFactory().create(PieceType.T, 3, 0);
        Piece moved = t.movedBy(1, 2);

        assertEquals(3, t.x());
        assertEquals(4, moved.x());
        assertEquals(2, moved.y());
        assertEquals(t.cells().size(), moved.cells().size());
    }

    @Test
    void fitsRejectsOutOfBoundsAndOccupiedCells() {
        Board board = new Board(4, 4);
        board.lock(List.of(new Position(1, 1)), PieceType.O);

        assertTrue(board.fits(List.of(new Position(0, 0))));
        assertFalse(board.fits(List.of(new Position(-1, 0))));
        assertFalse(board.fits(List.of(new Position(4, 0))));
        assertFalse(board.fits(List.of(new Position(0, 4))));
        assertFalse(board.fits(List.of(new Position(1, 1))));
    }

    @Test
    void clearFullLinesShiftsRowsAboveDown() {
        Board board = new Board(4, 4);
        board.lock(List.of(new Position(0, 3), new Position(1, 3), new Position(2, 3), new Position(3, 3),
                new Position(0, 2)), PieceType.T);

        assertEquals(1, board.clearFullLines());
        assertTrue(board.cellAt(0, 3).isPresent());
        assertFalse(board.cellAt(1, 3).isPresent());
    }

    @Test
    void clearsMultipleNonAdjacentFullLines() {
        Board board = new Board(2, 4);
        board.lock(List.of(new Position(0, 3), new Position(1, 3), new Position(0, 2),
                new Position(0, 1), new Position(1, 1)), PieceType.I);

        assertEquals(2, board.clearFullLines());
        assertTrue(board.cellAt(0, 3).isPresent());
        assertFalse(board.cellAt(1, 3).isPresent());
    }

    @Test
    void snapshotIsUnaffectedByLaterChanges() {
        Board board = new Board(4, 4);
        BoardView snapshot = board.snapshot();

        board.lock(List.of(new Position(0, 0)), PieceType.O);

        assertFalse(snapshot.cellAt(0, 0).isPresent());
        assertTrue(board.cellAt(0, 0).isPresent());
    }
}
