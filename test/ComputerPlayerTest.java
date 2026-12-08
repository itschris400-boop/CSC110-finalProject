import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests the computer's choices (D7): it takes a win before anything else, blocks a Threat,
// on a Choice Turn deletes the player's Most Crucial Piece when the player has 2+ Threats,
// and otherwise extends its best Open Line.
public class ComputerPlayerTest {

    // Plays a list of squares in order, written as {row, col} pairs.
    private Game playMoves(int[][] squares) {
        Game game = new Game("Sam", "CPU", Game.VS_COMPUTER);
        for (int[] square : squares) {
            assertEquals("", game.place(square[0], square[1]));
        }
        return game;
    }

    @Test
    void takesTheWinningSquare() {
        // X has a Threat on the top row and O has a Threat on the bottom row. Winning beats blocking.
        Game game = playMoves(new int[][] {{0, 0}, {3, 0}, {0, 1}, {3, 1}, {0, 2}, {3, 2}, {1, 1}});
        new ComputerPlayer().makeMove(game);

        assertEquals("O", game.getBoard().getSquare(3, 3));
        assertEquals(Game.O_WINS, game.getResult());
    }

    @Test
    void blocksPlayerThreat() {
        // X has 3 in column 1 (row 4 empty). O has no Threat.
        Game game = playMoves(new int[][] {{0, 0}, {1, 1}, {1, 0}, {2, 2}, {2, 0}});
        new ComputerPlayer().makeMove(game);

        assertEquals("O", game.getBoard().getSquare(3, 0));
        assertEquals(Game.IN_PROGRESS, game.getResult());
    }

    @Test
    void deletesMostCrucialPieceOnForkChoiceTurn() {
        // Move 10 is O's Choice Turn. X has two Threats (top row and column 1) that share the corner piece.
        Game game = playMoves(new int[][] {
            {0, 0}, {1, 1}, {0, 1}, {1, 2}, {1, 0}, {2, 3}, {2, 0}, {3, 1}, {0, 2}});
        assertTrue(game.isChoiceTurn());
        new ComputerPlayer().makeMove(game);

        assertEquals(Board.EMPTY, game.getBoard().getSquare(0, 0));
        Move last = game.getMoves().get(game.getMoves().size() - 1);
        assertTrue(last.isDelete());
    }

    @Test
    void extendsOpenLineWithMostCpuPieces() {
        // Column 2 (players count from 1) has two O's and no X's, so it is the best Open Line.
        // Its first empty square is row 1, col 2, which is index 1.
        Board board = new Board();
        board.place(1, 1, "O");
        board.place(2, 1, "O");
        board.place(3, 3, "X");

        assertEquals(1, new ComputerPlayer().findExtendSquare(board, "O"));
    }

    @Test
    void ignoresLinesWithPlayerPieces() {
        // Row 1 has two O's but also an X, so it is not open (extending it would pick index 2).
        // Every Open Line has only one O, so the first one wins: column 1, whose first empty square is index 4.
        Board board = new Board();
        board.place(0, 0, "O");
        board.place(0, 1, "O");
        board.place(0, 3, "X");

        assertEquals(4, new ComputerPlayer().findExtendSquare(board, "O"));
    }
}
