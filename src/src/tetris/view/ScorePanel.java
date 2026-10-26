package tetris.view;

import tetris.event.GameEvent.ScoreChanged;
import tetris.event.GameListener;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridLayout;

/** Shows score, level and cleared lines. */
public class ScorePanel extends JPanel implements GameListener {
    private final JLabel score = new JLabel();
    private final JLabel level = new JLabel();
    private final JLabel lines = new JLabel();

    public ScorePanel() {
        super(new GridLayout(3, 1, 0, 4));
        add(score);
        add(level);
        add(lines);
        show(0, 1, 0);
    }

    @Override
    public void onScoreChanged(ScoreChanged event) {
        show(event.score(), event.level(), event.lines());
    }

    private void show(int scoreValue, int levelValue, int linesValue) {
        score.setText("Score: " + scoreValue);
        level.setText("Level: " + levelValue);
        lines.setText("Lines: " + linesValue);
    }
}
