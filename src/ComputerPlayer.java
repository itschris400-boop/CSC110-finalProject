import java.util.Random;

// Chooses and plays the computer's move by going down the D7 list in order:
// win, delete the Most Crucial Piece on a fork (Choice Turn only), block, extend, then a random square.
// Squares are passed around as one number 0-15 (row * 4 + col), with -1 meaning "none".
public class ComputerPlayer {
    private Random random;

    public ComputerPlayer() {
        this.random = new Random();
    }

    // Plays one move for the current player and returns what it did, for the status bar.
    public String makeMove(Game game) {
        if (game.isOver()) {
            return "";
        }
        Board board = game.getBoard();
        String me = game.getCurrentSymbol();
        String player = game.getOpponentSymbol();

        int square = findCompletingSquare(board, me);
        if (square != -1) {
            game.place(square / Board.SIZE, square % Board.SIZE);
            return "CPU completed a line at " + squareText(square);
        }
        if (game.isChoiceTurn() && countThreats(board, player) >= 2) {
            square = findMostCrucialPiece(board, player);
            game.delete(square / Board.SIZE, square % Board.SIZE);
            return "CPU deleted your piece at " + squareText(square);
        }
        square = findCompletingSquare(board, player);
        if (square != -1) {
            game.place(square / Board.SIZE, square % Board.SIZE);
            return "CPU blocked you at " + squareText(square);
        }
        square = findExtendSquare(board, me);
        if (square != -1) {
            game.place(square / Board.SIZE, square % Board.SIZE);
            return "CPU built a line at " + squareText(square);
        }
        square = findRandomEmpty(board);
        game.place(square / Board.SIZE, square % Board.SIZE);
        return "CPU placed at " + squareText(square);
    }

    // The empty square that would give "symbol" 4 in a Line (finishes a Threat), or -1.
    // Used with the CPU's symbol to win (step 2) and with the player's symbol to block (step 4).
    public int findCompletingSquare(Board board, String symbol) {
        for (int line = 0; line < Board.LINE_COUNT; line++) {
            if (board.countInLine(line, symbol) == 3) {
                int empty = board.findEmptyInLine(line);
                if (empty != -1) {
                    return empty;
                }
            }
        }
        return -1;
    }

    // How many Threats "symbol" has: Lines with 3 of its pieces and the 4th square empty.
    public int countThreats(Board board, String symbol) {
        int threats = 0;
        for (int line = 0; line < Board.LINE_COUNT; line++) {
            if (board.countInLine(line, symbol) == 3 && board.findEmptyInLine(line) != -1) {
                threats++;
            }
        }
        return threats;
    }

    // The piece of "symbol" that sits in the most of its Open Lines. Squares are checked row by row
    // from the top-left, and only a HIGHER count replaces the best, so ties go to the first one found.
    public int findMostCrucialPiece(Board board, String symbol) {
        int bestSquare = -1;
        int bestCount = 0;
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (board.getSquare(row, col).equals(symbol)) {
                    int count = countOpenLinesThrough(board, row, col, symbol);
                    if (count > bestCount) {
                        bestCount = count;
                        bestSquare = row * Board.SIZE + col;
                    }
                }
            }
        }
        return bestSquare;
    }

    // An empty square in the Open Line (no pieces of the other player) with the most "symbol" pieces, or -1
    // if no Open Line has any. Ties go to the first Line found; the square is that Line's first empty one (step 5).
    public int findExtendSquare(Board board, String symbol) {
        String other = otherSymbol(symbol);
        int bestLine = -1;
        int bestCount = 0;
        for (int line = 0; line < Board.LINE_COUNT; line++) {
            int count = board.countInLine(line, symbol);
            boolean open = board.countInLine(line, other) == 0;
            if (open && count > bestCount && board.findEmptyInLine(line) != -1) {
                bestCount = count;
                bestLine = line;
            }
        }
        if (bestLine == -1) {
            return -1;
        }
        return board.findEmptyInLine(bestLine);
    }

    // Picks any empty square at random: counts the empty squares, picks a number, then walks to that one.
    public int findRandomEmpty(Board board) {
        int emptyCount = 0;
        for (int index = 0; index < Board.SIZE * Board.SIZE; index++) {
            if (board.isEmpty(index / Board.SIZE, index % Board.SIZE)) {
                emptyCount++;
            }
        }
        int pick = random.nextInt(emptyCount);
        for (int index = 0; index < Board.SIZE * Board.SIZE; index++) {
            if (board.isEmpty(index / Board.SIZE, index % Board.SIZE)) {
                if (pick == 0) {
                    return index;
                }
                pick--;
            }
        }
        return -1;
    }

    // How many Open Lines for "symbol" (Lines with none of the other player's pieces) pass through this square.
    private int countOpenLinesThrough(Board board, int row, int col, String symbol) {
        String other = otherSymbol(symbol);
        int count = 0;
        for (int line = 0; line < Board.LINE_COUNT; line++) {
            if (board.countInLine(line, other) == 0 && lineHasSquare(board, line, row, col)) {
                count++;
            }
        }
        return count;
    }

    // The opposite symbol: "X" gives "O", and "O" gives "X".
    private String otherSymbol(String symbol) {
        if (symbol.equals("X")) {
            return "O";
        }
        return "X";
    }

    // True if the square (row, col) is one of the 4 squares in this Line.
    private boolean lineHasSquare(Board board, int line, int row, int col) {
        for (int i = 0; i < Board.SIZE; i++) {
            if (board.lineRow(line, i) == row && board.lineCol(line, i) == col) {
                return true;
            }
        }
        return false;
    }

    // Shows a square the way players count, 1-4: e.g. index 13 -> "row 4, col 2".
    private String squareText(int square) {
        return "row " + (square / Board.SIZE + 1) + ", col " + (square % Board.SIZE + 1);
    }
}
