import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests the Board rules: finding 4 in a Line, and knowing when the board is full.
public class BoardTest {

    @Test
    void fourInARowOrColumnWins() {
        Board rowBoard = new Board();
        for (int col = 0; col < Board.SIZE; col++) {
            rowBoard.place(2, col, "X");
        }
        assertEquals("X", rowBoard.findWinner());
        assertEquals(2, rowBoard.getWinningLine());

        Board colBoard = new Board();
        for (int row = 0; row < Board.SIZE; row++) {
            colBoard.place(row, 1, "O");
        }
        assertEquals("O", colBoard.findWinner());
        assertEquals(5, colBoard.getWinningLine());
    }

    @Test
    void fourOnEitherDiagonalWins() {
        Board downRight = new Board();
        Board downLeft = new Board();
        for (int i = 0; i < Board.SIZE; i++) {
            downRight.place(i, i, "X");
            downLeft.place(i, 3 - i, "O");
        }
        assertEquals("X", downRight.findWinner());
        assertEquals(8, downRight.getWinningLine());
        assertEquals("O", downLeft.findWinner());
        assertEquals(9, downLeft.getWinningLine());
    }

    @Test
    void boardIsFullOnlyWhenEverySquareHasAPiece() {
        Board board = new Board();
        assertFalse(board.isFull());
        assertEquals("", board.findWinner());

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                board.place(row, col, "X");
            }
        }
        assertTrue(board.isFull());

        board.remove(0, 0);
        assertFalse(board.isFull());
    }
}
