package tetris.view;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;

/** Lays out the already-built panels; owns no game logic. */
public class GameFrame extends JFrame {
    private static final String HELP = "<html>&larr; &rarr; move<br>&uarr; rotate<br>&darr; soft drop"
            + "<br>Space hard drop<br>P pause<br>N new game</html>";

    public GameFrame(BoardPanel board, NextPiecePanel next, ScorePanel score) {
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

        add(board, BorderLayout.CENTER);
        add(side, BorderLayout.EAST);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }
}
