import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;

// The New Game pop-up: two name fields and a mode choice.
// It asks the GameManager to start the game and shows the manager's error if a name is not allowed.
// BEYOND CSC110: "extends JDialog" means NewGameDialog is a kind of Swing pop-up window (inheritance).
public class NewGameDialog extends JDialog {
    private GameManager manager;
    private JTextField xNameField;
    private JTextField oNameField;
    private JRadioButton twoPlayerButton;
    private JLabel errorLabel;
    private boolean started;

    public NewGameDialog(JFrame owner, GameManager manager) {
        // BEYOND CSC110: "super" runs JDialog's constructor; true makes the dialog block the window until it closes.
        super(owner, "New Game", true);
        this.manager = manager;
        this.started = false;

        xNameField = new JTextField(12);
        oNameField = new JTextField(12);
        twoPlayerButton = new JRadioButton(Game.TWO_PLAYER, true);
        JRadioButton vsComputerButton = new JRadioButton(Game.VS_COMPUTER + " (coming soon)");
        vsComputerButton.setEnabled(false);
        // BEYOND CSC110: a ButtonGroup makes radio buttons work together so only one can be picked.
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(twoPlayerButton);
        modeGroup.add(vsComputerButton);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Player X name:"));
        form.add(xNameField);
        form.add(new JLabel("Player O name:"));
        form.add(oNameField);
        form.add(twoPlayerButton);
        form.add(vsComputerButton);

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(Color.RED);

        JPanel content = new JPanel(new BorderLayout(0, 8));
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(form, BorderLayout.NORTH);
        content.add(errorLabel, BorderLayout.CENTER);
        content.add(buildButtons(), BorderLayout.SOUTH);
        add(content);

        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel buildButtons() {
        JButton startButton = new JButton("Start");
        JButton cancelButton = new JButton("Cancel");
        // BEYOND CSC110: a lambda (e -> ...) is a tiny method that runs when the button is clicked.
        startButton.addActionListener(e -> startClicked());
        cancelButton.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(startButton);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancelButton);
        buttons.add(startButton);
        return buttons;
    }

    // Asks the manager to start the game. On an error the dialog stays open so the player can fix the name.
    private void startClicked() {
        String mode = Game.TWO_PLAYER;
        String error = manager.startNewGame(xNameField.getText(), oNameField.getText(), mode);
        if (error.equals("")) {
            started = true;
            dispose();
        } else {
            errorLabel.setText(error);
            pack();
        }
    }

    // True if the player clicked Start and the game was created.
    public boolean wasStarted() {
        return started;
    }
}
