import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

// The Game tab: a 4x4 grid of square buttons and a status bar.
// It passes clicks to the Game and shows the result; it never decides a rule itself.
// BEYOND CSC110: "extends JPanel" means BoardPanel is a kind of Swing panel (inheritance).
public class BoardPanel extends JPanel {
    private static final int ERROR_MILLIS = 4000;

    private Game game;
    private JFrame frame;
    private JButton[][] squareButtons;
    private JLabel statusLabel;
    private boolean errorShowing;
    private Timer errorTimer;

    public BoardPanel(Game game, JFrame frame) {
        this.game = game;
        this.frame = frame;
        this.squareButtons = new JButton[Board.SIZE][Board.SIZE];
        this.errorShowing = false;

        // BEYOND CSC110: a layout manager decides where Swing puts each part of the panel.
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildGrid(), BorderLayout.CENTER);

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        add(statusLabel, BorderLayout.SOUTH);

        // BEYOND CSC110: a Swing Timer runs code once after a delay; here it hides an error after 4 seconds.
        errorTimer = new Timer(ERROR_MILLIS, e -> clearError());
        errorTimer.setRepeats(false);

        refresh();
    }

    // Makes the 16 square buttons. Each button remembers its own row and col.
    private JPanel buildGrid() {
        JPanel grid = new JPanel(new GridLayout(Board.SIZE, Board.SIZE, 4, 4));
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                JButton button = new JButton();
                button.setFont(new Font("SansSerif", Font.BOLD, 36));
                final int r = row;
                final int c = col;
                // BEYOND CSC110: a lambda (e -> ...) is a tiny method that runs when the button is clicked.
                button.addActionListener(e -> squareClicked(r, c));
                squareButtons[row][col] = button;
                grid.add(button);
            }
        }
        return grid;
    }

    // What a click does: ask the Game to place a piece, then show an error or the new board.
    private void squareClicked(int row, int col) {
        String error = game.place(row, col);
        if (error.equals("")) {
            clearError();
        } else {
            showError(error);
        }
    }

    // Copies the board onto the buttons and updates the status bar and window title.
    private void refresh() {
        Board board = game.getBoard();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                squareButtons[row][col].setText(board.getSquare(row, col));
            }
        }
        String status = statusText();
        if (!errorShowing) {
            statusLabel.setForeground(Color.BLACK);
            statusLabel.setText(status);
        }
        frame.setTitle("Tic-Tac-No · " + status);
    }

    // The normal status message, e.g. "Sam's turn (X) · Move 3" or "Sam (X) wins!".
    private String statusText() {
        String result = game.getResult();
        if (result.equals(Game.X_WINS)) {
            return game.getXName() + " (X) wins!";
        } else if (result.equals(Game.O_WINS)) {
            return game.getOName() + " (O) wins!";
        } else if (result.equals(Game.DRAW)) {
            return "Draw! The board is full.";
        }
        return game.getCurrentPlayerName() + "'s turn (" + game.getCurrentSymbol()
                + ") · Move " + game.getMoveNumber();
    }

    // Shows an error in red in the status bar. The window title keeps the normal status (D17).
    private void showError(String message) {
        errorShowing = true;
        statusLabel.setForeground(Color.RED);
        statusLabel.setText(message);
        errorTimer.restart();
        refresh();
    }

    private void clearError() {
        errorShowing = false;
        errorTimer.stop();
        refresh();
    }
}
