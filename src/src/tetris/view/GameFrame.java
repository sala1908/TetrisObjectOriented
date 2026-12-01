package tetris.view;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;

/** Lays out the already-built panels; owns no game logic. */
public class GameFrame extends JFrame {
    private static final String HELP = "<html>&larr; &rarr; move<br>&uarr; rotate<br>&darr; soft drop"
            + "<br>Space hard drop<br>P pause<br>N new game</html>";

    private static final String START_CARD = "start";
    private static final String GAME_CARD = "game";

    private final CardLayout cards = new CardLayout();

    public GameFrame(StartPanel start, BoardPanel board, NextPiecePanel next, ScorePanel score) {
        super("Tetris");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        side.add(left(new JLabel("NEXT")));
        side.add(left(next));
        side.add(Box.createVerticalStrut(16));
        side.add(left(score));
        side.add(Box.createVerticalStrut(16));
        side.add(left(new JLabel(HELP)));

        JPanel game = new JPanel(new BorderLayout());
        game.add(board, BorderLayout.CENTER);
        game.add(side, BorderLayout.EAST);

        setLayout(cards);
        add(start, START_CARD);
        add(game, GAME_CARD);
        getRootPane().setDefaultButton(start.startButton());
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /** Replaces the start screen with the game view. */
    public void showGame() {
        cards.show(getContentPane(), GAME_CARD);
    }

    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }
}
