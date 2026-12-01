package tetris.view;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import tetris.controller.SpeedStrategy;
import tetris.model.PieceSource;

import java.awt.Component;
import java.awt.Font;
import java.util.List;
import java.util.function.Consumer;

/** Title screen: explains scoring and controls, lets the player pick a level, waits for input. */
public class StartPanel extends JPanel {
    public static final int MAX_START_LEVEL = 20;

    private static final String SCORING = "<html><b>Scoring</b><br>"
            + "1 line: 40 &times; level<br>"
            + "2 lines: 100 &times; level<br>"
            + "3 lines: 300 &times; level<br>"
            + "4 lines (Tetris): 1200 &times; level<br>"
            + "Soft drop: 1 point per row<br>"
            + "Hard drop: 2 points per row<br>"
            + "Every 10 lines you advance a level:<br>"
            + "pieces fall faster and the colors change.</html>";
    private static final String CONTROLS = "<html><b>Controls</b><br>"
            + "&larr; &rarr; move<br>&uarr; rotate<br>&darr; soft drop<br>"
            + "Space hard drop<br>C hold piece<br>P pause<br>N new game</html>";

    private final JSpinner level = new JSpinner(new SpinnerNumberModel(1, 1, MAX_START_LEVEL, 1));
    private final JButton start = new JButton("Start Game");

    public StartPanel(List<Option<SpeedStrategy>> speeds, List<Option<PieceSource>> pieces,
                      List<Option<ColorSchemeStrategy>> themes, Consumer<StartChoice> onStart) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("TETRIS");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 40f));
        add(left(title));
        add(Box.createVerticalStrut(16));
        add(left(new JLabel(SCORING)));
        add(Box.createVerticalStrut(16));
        add(left(new JLabel(CONTROLS)));
        add(Box.createVerticalStrut(16));

        JPanel levelRow = new JPanel();
        levelRow.setLayout(new BoxLayout(levelRow, BoxLayout.X_AXIS));
        levelRow.add(new JLabel("Starting level: "));
        levelRow.add(level);
        levelRow.setMaximumSize(levelRow.getPreferredSize());
        add(left(levelRow));
        add(Box.createVerticalStrut(8));

        JComboBox<Option<SpeedStrategy>> speedBox = addChoice("Gravity: ", speeds);
        JComboBox<Option<PieceSource>> pieceBox = addChoice("Pieces: ", pieces);
        JComboBox<Option<ColorSchemeStrategy>> themeBox = addChoice("Colors: ", themes);
        JCheckBox holdBox = new JCheckBox("Allow holding a piece (C)", true);
        add(left(holdBox));
        SchemePreviewPanel preview = new SchemePreviewPanel(themes.get(0).value().forLevel(1));
        themeBox.addActionListener(e -> preview.setScheme(selected(themeBox).forLevel(1)));
        add(Box.createVerticalStrut(8));
        add(left(preview));
        add(Box.createVerticalStrut(16));

        start.addActionListener(e -> onStart.accept(new StartChoice((Integer) level.getValue(), selected(speedBox),
                selected(pieceBox), selected(themeBox), holdBox.isSelected())));
        add(left(start));
    }

    private <T> JComboBox<Option<T>> addChoice(String label, List<Option<T>> options) {
        JComboBox<Option<T>> box = new JComboBox<>(options.toArray(new Option[0]));
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.add(new JLabel(label));
        row.add(box);
        row.setMaximumSize(row.getPreferredSize());
        add(left(row));
        add(Box.createVerticalStrut(4));
        return box;
    }

    private static <T> T selected(JComboBox<Option<T>> box) {
        return ((Option<T>) box.getSelectedItem()).value();
    }

    public JButton startButton() {
        return start;
    }

    private static JComponent left(JComponent component) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        return component;
    }
}
