// One action in a game: a piece placed or a piece deleted.
// A Move never changes after it is made, so it has getters but no setters.
public class Move {
    public static final String PLACE = "Place";
    public static final String DELETE = "Delete";

    private int number;
    private String symbol;
    private String action;
    private int row;
    private int col;

    public Move(int number, String symbol, String action, int row, int col) {
        this.number = number;
        this.symbol = symbol;
        this.action = action;
        this.row = row;
        this.col = col;
    }

    public int getNumber() {
        return number;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getAction() {
        return action;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public boolean isDelete() {
        return action.equals(DELETE);
    }

    // Players see rows and columns as 1-4, so add 1 to the 0-3 values used in code.
    public String toString() {
        String verb = "placed";
        if (isDelete()) {
            verb = "deleted";
        }
        return "Move " + number + ": " + symbol + " " + verb + " row " + (row + 1) + ", col " + (col + 1);
    }
}
