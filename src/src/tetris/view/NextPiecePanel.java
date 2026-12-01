package tetris.view;

import tetris.event.GameEvent.NextPieceChanged;
import tetris.model.PieceFactory;

/** Previews the upcoming piece. Shapes come from the injected {@link PieceFactory}. */
public class NextPiecePanel extends PiecePreviewPanel {
    public NextPiecePanel(PieceFactory pieceFactory, ColorSchemeStrategy schemes, int cellSize) {
        super(pieceFactory, schemes, cellSize);
    }

    @Override
    public void onNextPieceChanged(NextPieceChanged event) {
        showPiece(event.type());
    }
}
