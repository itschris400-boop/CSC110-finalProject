import java.util.ArrayList;

// One game of Tic-Tac-No: the two players, the mode, the board, every move, and the result.
// It owns the turn rules: X goes first, turns alternate, no moves on taken squares or after the game ends.
public class Game {
    public static final String TWO_PLAYER = "Two Player";
    public static final String VS_COMPUTER = "Vs Computer";

    public static final String IN_PROGRESS = "In progress";
    public static final String X_WINS = "X wins";
    public static final String O_WINS = "O wins";
    public static final String DRAW = "Draw";

    private String xName;
    private String oName;
    private String mode;
    private String result;
    private Board board;
    private ArrayList<Move> moves;

    public Game(String xName, String oName, String mode) {
        this.xName = xName;
        this.oName = oName;
        this.mode = mode;
        this.result = IN_PROGRESS;
        this.board = new Board();
        this.moves = new ArrayList<Move>();
    }

    // The move about to be played. Calculated from the list, so it can never get out of step.
    public int getMoveNumber() {
        return moves.size() + 1;
    }

    // X plays the odd moves (1, 3, 5...), O plays the even ones.
    public String getCurrentSymbol() {
        if (getMoveNumber() % 2 == 1) {
            return "X";
        }
        return "O";
    }

    public String getCurrentPlayerName() {
        if (getCurrentSymbol().equals("X")) {
            return xName;
        }
        return oName;
    }

    public boolean isOver() {
        return !result.equals(IN_PROGRESS);
    }

    // Puts the current player's piece on a square. Returns "" if it worked, or an error message.
    public String place(int row, int col) {
        if (isOver()) {
            return "The game is over.";
        }
        if (!board.isInBounds(row, col)) {
            return "That square is not on the board.";
        }
        if (!board.isEmpty(row, col)) {
            return "That square is taken.";
        }
        String symbol = getCurrentSymbol();
        board.place(row, col, symbol);
        moves.add(new Move(getMoveNumber(), symbol, Move.PLACE, row, col));
        updateResult();
        return "";
    }

    // After each move: 4 in a Line is a win; otherwise a full board is a draw.
    // (F2 will change the draw rule: a full board on a Choice Turn is a Forced Delete instead.)
    private void updateResult() {
        String winner = board.findWinner();
        if (winner.equals("X")) {
            result = X_WINS;
        } else if (winner.equals("O")) {
            result = O_WINS;
        } else if (board.isFull()) {
            result = DRAW;
        }
    }

    public String getXName() {
        return xName;
    }

    public String getOName() {
        return oName;
    }

    public String getMode() {
        return mode;
    }

    public String getResult() {
        return result;
    }

    public Board getBoard() {
        return board;
    }

    public ArrayList<Move> getMoves() {
        return moves;
    }
}
