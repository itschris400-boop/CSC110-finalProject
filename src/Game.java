import java.util.ArrayList;

// One game of Tic-Tac-No: the two players, the mode, the board, every move, and the result.
// It owns the turn rules: X goes first, turns alternate, Choice Turns (place or delete), Forced Delete, win, and draw.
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

    public String getOpponentSymbol() {
        if (getCurrentSymbol().equals("X")) {
            return "O";
        }
        return "X";
    }

    public boolean isOver() {
        return !result.equals(IN_PROGRESS);
    }

    // In Vs Computer the human is X, so the computer plays O's turns (D14).
    public boolean isComputerTurn() {
        return mode.equals(VS_COMPUTER) && getCurrentSymbol().equals("O") && !isOver();
    }

    // Choice Turns are move 7, then every 3rd move: 7, 10, 13, 16... (D4)
    public boolean isChoiceTurn() {
        int move = getMoveNumber();
        return move >= 7 && (move - 7) % 3 == 0;
    }

    // A full board on a Choice Turn: the player must delete, because there is nowhere to place. (D6, D24)
    public boolean isForcedDelete() {
        return isChoiceTurn() && board.isFull();
    }

    // What a click does: an empty square means place, a taken square means delete.
    // Clicking your own piece on a normal turn just says the square is taken.
    public String play(int row, int col) {
        if (!board.isInBounds(row, col)) {
            return "That square is not on the board.";
        }
        if (board.isEmpty(row, col)) {
            return place(row, col);
        }
        if (!isChoiceTurn() && board.getSquare(row, col).equals(getCurrentSymbol())) {
            return "That square is taken.";
        }
        return delete(row, col);
    }

    // Puts the current player's piece on a square. Returns "" if it worked, or an error message.
    public String place(int row, int col) {
        if (isOver()) {
            return "The game is over.";
        }
        if (!board.isInBounds(row, col)) {
            return "That square is not on the board.";
        }
        if (isForcedDelete()) {
            return "Board full: you must delete one of your opponent's pieces.";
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

    // On a Choice Turn only: removes one of the opponent's pieces. Returns "" if it worked, or an error message.
    public String delete(int row, int col) {
        if (isOver()) {
            return "The game is over.";
        }
        if (!board.isInBounds(row, col)) {
            return "That square is not on the board.";
        }
        if (!isChoiceTurn()) {
            return "You can only delete on a Choice Turn (moves 7, 10, 13...).";
        }
        if (board.isEmpty(row, col)) {
            return "There is no piece there to delete.";
        }
        if (!board.getSquare(row, col).equals(getOpponentSymbol())) {
            return "You can only delete your opponent's pieces.";
        }
        String symbol = getCurrentSymbol();
        board.remove(row, col);
        moves.add(new Move(getMoveNumber(), symbol, Move.DELETE, row, col));
        updateResult();
        return "";
    }

    // After each move: 4 in a Line is a win. A full board is a draw only if the next
    // turn is a normal turn; on a Choice Turn it is a Forced Delete instead. (D6, D24)
    private void updateResult() {
        String winner = board.findWinner();
        if (winner.equals("X")) {
            result = X_WINS;
        } else if (winner.equals("O")) {
            result = O_WINS;
        } else if (board.isFull() && !isChoiceTurn()) {
            result = DRAW;
        }
    }

    // The result in words for the History table, e.g. "Sam (X) wins", "Draw", or "In progress".
    public String getResultText() {
        if (result.equals(X_WINS)) {
            return xName + " (X) wins";
        }
        if (result.equals(O_WINS)) {
            return oName + " (O) wins";
        }
        return result;
    }

    // True if this name played X or O in this game (exact capitals, D28). Used by the History filter.
    public boolean hasPlayer(String name) {
        return xName.equals(name) || oName.equals(name);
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
