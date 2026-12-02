// The 4x4 grid. It stores the pieces and answers questions about the 10 Lines
// (4 rows, 4 columns, 2 diagonals). It does not know whose turn it is; Game handles that.
public class Board {
    public static final int SIZE = 4;
    public static final int LINE_COUNT = 10;
    public static final String EMPTY = "";

    // Line numbers: 0-3 = rows, 4-7 = columns, 8 = diagonal down-right, 9 = diagonal down-left.
    private String[][] squares;

    public Board() {
        squares = new String[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                squares[row][col] = EMPTY;
            }
        }
    }

    public String getSquare(int row, int col) {
        return squares[row][col];
    }

    public boolean isInBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public boolean isEmpty(int row, int col) {
        return squares[row][col].equals(EMPTY);
    }

    // Game checks the rules before calling place or remove.
    public void place(int row, int col, String symbol) {
        squares[row][col] = symbol;
    }

    public void remove(int row, int col) {
        squares[row][col] = EMPTY;
    }

    public boolean isFull() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (isEmpty(row, col)) {
                    return false;
                }
            }
        }
        return true;
    }

    // The row of the i-th square (0-3) in a Line.
    public int lineRow(int line, int i) {
        if (line < 4) {
            return line;   // a row: the row number never changes
        }
        return i;          // columns and both diagonals go down one row per square
    }

    // The column of the i-th square (0-3) in a Line.
    public int lineCol(int line, int i) {
        if (line < 4) {
            return i;            // a row: move right one column per square
        } else if (line < 8) {
            return line - 4;     // a column: lines 4-7 are columns 0-3
        } else if (line == 8) {
            return i;            // diagonal down-right: (0,0) (1,1) (2,2) (3,3)
        } else {
            return 3 - i;        // diagonal down-left: (0,3) (1,2) (2,1) (3,0)
        }
    }

    public int countInLine(int line, String symbol) {
        int count = 0;
        for (int i = 0; i < SIZE; i++) {
            if (squares[lineRow(line, i)][lineCol(line, i)].equals(symbol)) {
                count++;
            }
        }
        return count;
    }

    // Returns the square index (row * 4 + col) of the first empty square in the Line, or -1 if none.
    public int findEmptyInLine(int line) {
        for (int i = 0; i < SIZE; i++) {
            int row = lineRow(line, i);
            int col = lineCol(line, i);
            if (isEmpty(row, col)) {
                return row * SIZE + col;
            }
        }
        return -1;
    }

    // Returns the number of the first Line with 4 of one symbol, or -1 if there is none.
    public int getWinningLine() {
        for (int line = 0; line < LINE_COUNT; line++) {
            if (countInLine(line, "X") == SIZE || countInLine(line, "O") == SIZE) {
                return line;
            }
        }
        return -1;
    }

    // Returns "X" or "O" if that symbol has 4 in a Line, or EMPTY if nobody has won.
    public String findWinner() {
        int line = getWinningLine();
        if (line == -1) {
            return EMPTY;
        }
        return squares[lineRow(line, 0)][lineCol(line, 0)];
    }
}
