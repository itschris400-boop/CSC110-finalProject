import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

// The Game tab: a New Game button, a 4x4 grid of square buttons, and a status bar.
// It passes clicks to the GameManager and shows the result; it never decides a rule itself.
// In Vs Computer it waits 1 second ("CPU is thinking…") and then asks the manager to play the CPU's turn (D20).
// BEYOND CSC110: "extends JPanel" means BoardPanel is a kind of Swing panel (inheritance).
public class BoardPanel extends JPanel {
    private static final int ERROR_MILLIS = 4000;
    private static final int CPU_MILLIS = 1000;
    private static final String SAVED_NOTE = "Game saved in History.";
    private static final Color NORMAL_SQUARE = Color.WHITE;
    private static final Color CHOICE_SQUARE = new Color(255, 248, 196); // light yellow (D21)

    private GameManager manager;
    private MainWindow window;
    private JButton[][] squareButtons;
    private JLabel statusLabel;
    private boolean errorShowing;
    private Timer errorTimer;
    private boolean cpuThinking;
    private Timer cpuTimer;
    private String lastCpuAction;

    public BoardPanel(GameManager manager, MainWindow window) {
        this.manager = manager;
        this.window = window;
        this.squareButtons = new JButton[Board.SIZE][Board.SIZE];
        this.errorShowing = false;
        this.cpuThinking = false;
        this.lastCpuAction = "";

        // BEYOND CSC110: a layout manager decides where Swing puts each part of the panel.
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildGrid(), BorderLayout.CENTER);

        statusLabel = new JLabel();
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        add(statusLabel, BorderLayout.SOUTH);

        // BEYOND CSC110: a Swing Timer runs code once after a delay; here it hides an error after 4 seconds.
        errorTimer = new Timer(ERROR_MILLIS, e -> clearError());
        errorTimer.setRepeats(false);
        // BEYOND CSC110: a second Swing Timer gives the CPU its 1-second "thinking" pause before it moves.
        cpuTimer = new Timer(CPU_MILLIS, e -> cpuTimerFired());
        cpuTimer.setRepeats(false);

        refresh();
        // A loaded game might be waiting for the CPU's move.
        startCpuTurnIfNeeded();
    }

    // The row above the board that holds the New Game button.
    private JPanel buildTopBar() {
        JButton newGameButton = new JButton("New Game");
        // BEYOND CSC110: a lambda (e -> ...) is a tiny method that runs when the button is clicked.
        newGameButton.addActionListener(e -> newGameClicked());
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(newGameButton, BorderLayout.WEST);
        return topBar;
    }

    // Asks to confirm first (D19), then opens the New Game dialog.
    private void newGameClicked() {
        String question = "Create new game?";
        if (manager.hasGameInProgress()) {
            question = "Are you sure? Current game will be saved to unfinished games.";
        }
        // BEYOND CSC110: JOptionPane shows a ready-made Yes/No pop-up and tells us which button was clicked.
        int answer = JOptionPane.showConfirmDialog(window, question, "New Game", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        NewGameDialog dialog = new NewGameDialog(window, manager);
        dialog.setVisible(true);
        if (dialog.wasStarted()) {
            cpuTimer.stop();
            cpuThinking = false;
            lastCpuAction = "";
            clearError();
            autosave();
            startCpuTurnIfNeeded();
        }
    }

    // Saves after every change. If saving fails, the player sees why in the status bar.
    private void autosave() {
        String error = window.save();
        if (!error.equals("")) {
            showError(error);
        }
    }

    // Makes the 16 square buttons. Each button remembers its own row and col.
    private JPanel buildGrid() {
        JPanel grid = new JPanel(new GridLayout(Board.SIZE, Board.SIZE, 4, 4));
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                JButton button = new JButton();
                button.setFont(new Font("SansSerif", Font.BOLD, 36));
                // BEYOND CSC110: an opaque button with a plain border lets us color its background (Macs ignore it otherwise).
                button.setOpaque(true);
                button.setBorder(BorderFactory.createLineBorder(Color.GRAY));
                final int r = row;
                final int c = col;
                button.addActionListener(e -> squareClicked(r, c));
                squareButtons[row][col] = button;
                grid.add(button);
            }
        }
        return grid;
    }

    // What a click does: the GameManager passes it to the Game, which decides whether it is a place or a delete, then we show an error or the new board.
    // While the CPU is thinking, clicks do nothing (D20).
    private void squareClicked(int row, int col) {
        if (cpuThinking) {
            return;
        }
        String error = manager.playSquare(row, col);
        if (error.equals("")) {
            lastCpuAction = "";
            clearError();
            autosave();
            startCpuTurnIfNeeded();
        } else {
            showError(error);
        }
    }

    // If it is now the CPU's turn, show "CPU is thinking…" and start the 1-second timer.
    private void startCpuTurnIfNeeded() {
        Game game = manager.getCurrentGame();
        if (game != null && game.isComputerTurn()) {
            cpuThinking = true;
            cpuTimer.restart();
            refresh();
        }
    }

    // Runs when the 1-second pause ends: the CPU moves, and the status bar says what it did.
    private void cpuTimerFired() {
        cpuThinking = false;
        lastCpuAction = manager.playComputerTurn();
        refresh();
        autosave();
    }

    // Copies the board onto the buttons and updates the status bar and window title.
    // On a Choice Turn the squares turn light yellow.
    // Before the first game there is no board yet, so every square is blank.
    private void refresh() {
        Game game = manager.getCurrentGame();
        Color squareColor = NORMAL_SQUARE;
        if (game != null && game.isChoiceTurn() && !game.isOver()) {
            squareColor = CHOICE_SQUARE;
        }
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                String piece = Board.EMPTY;
                if (game != null) {
                    piece = game.getBoard().getSquare(row, col);
                }
                squareButtons[row][col].setText(piece);
                squareButtons[row][col].setBackground(squareColor);
            }
        }
        String status = statusText(game);
        if (!lastCpuAction.equals("")) {
            status = lastCpuAction + " · " + status;
        }
        if (!errorShowing) {
            setStatus(status, Color.BLACK);
        }
        window.setTitle("Tic-Tac-No · " + status);
    }

    // The normal status message, e.g. "Sam's turn (X) · Move 3", "Sam's Choice Turn: place or delete · Move 7",
    // or "Sam (X) wins! Game saved in History." (D30).
    private String statusText(Game game) {
        if (game == null) {
            return "Click New Game to start.";
        }
        String result = game.getResult();
        if (result.equals(Game.X_WINS)) {
            return game.getXName() + " (X) wins! " + SAVED_NOTE;
        } else if (result.equals(Game.O_WINS)) {
            return game.getOName() + " (O) wins! " + SAVED_NOTE;
        } else if (result.equals(Game.DRAW)) {
            return "Draw! The board is full. " + SAVED_NOTE;
        }
        if (cpuThinking) {
            return "CPU is thinking…";
        }
        String name = game.getCurrentPlayerName();
        if (game.isForcedDelete()) {
            return "Board full: " + name + " (" + game.getCurrentSymbol() + ") must delete one of "
                    + opponentName(game) + "'s pieces · Move " + game.getMoveNumber();
        }
        if (game.isChoiceTurn()) {
            return name + "'s Choice Turn: place or delete · Move " + game.getMoveNumber();
        }
        return name + "'s turn (" + game.getCurrentSymbol()
                + ") · Move " + game.getMoveNumber();
    }

    private String opponentName(Game game) {
        if (game.getCurrentSymbol().equals("X")) {
            return game.getOName();
        }
        return game.getXName();
    }

    // Shows an error in red in the status bar. The window title keeps the normal status (D17).
    private void showError(String message) {
        errorShowing = true;
        setStatus(message, Color.RED);
        errorTimer.restart();
        refresh();
    }

    // Puts text in the status bar. Long messages wrap onto a second line instead of being cut off with "...".
    private void setStatus(String text, Color color) {
        statusLabel.setForeground(color);
        // BEYOND CSC110: wrapping the text in <html> tags tells a Swing label it may wrap long lines.
        statusLabel.setText("<html>" + text + "</html>");
    }

    private void clearError() {
        errorShowing = false;
        errorTimer.stop();
        refresh();
    }
}
