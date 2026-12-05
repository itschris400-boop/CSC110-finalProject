import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests the computer's choices (D7): it takes a win before anything else, blocks a Threat,
// and on a Choice Turn deletes the player's Most Crucial Piece when the player has 2+ Threats.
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
}
