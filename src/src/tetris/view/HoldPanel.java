package tetris.view;

import tetris.event.GameEvent.HeldPieceChanged;
import tetris.model.PieceFactory;

/** Shows the piece currently held in reserve (empty when none). */
public class HoldPanel extends PiecePreviewPanel {
    public HoldPanel(PieceFactory pieceFactory, ColorSchemeStrategy schemes, int cellSize) {
        super(pieceFactory, schemes, cellSize);
    }

    @Override
    public void onHeldPieceChanged(HeldPieceChanged event) {
        showPiece(event.type());
    }
}
