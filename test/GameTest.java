import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

// Tests the Game turn rules: X goes first, turns alternate, taken squares are rejected,
// and nobody can move after the game is won.
public class GameTest {

    @Test
    void turnsAlternateStartingWithX() {
        Game game = new Game("Sam", "Alex", Game.TWO_PLAYER);
        assertEquals("X", game.getCurrentSymbol());
        assertEquals("Sam", game.getCurrentPlayerName());

        assertEquals("", game.place(0, 0));
        assertEquals("X", game.getBoard().getSquare(0, 0));
        assertEquals("O", game.getCurrentSymbol());
        assertEquals("Alex", game.getCurrentPlayerName());
        assertEquals(2, game.getMoveNumber());
    }

    @Test
    void placingOnTakenSquareIsRejected() {
        Game game = new Game("Sam", "Alex", Game.TWO_PLAYER);
        game.place(0, 0);

        assertEquals("That square is taken.", game.place(0, 0));
        assertEquals("O", game.getCurrentSymbol());
        assertEquals(2, game.getMoveNumber());
    }

    @Test
    void noMovesAllowedAfterAWin() {
        Game game = new Game("Sam", "Alex", Game.TWO_PLAYER);
        // X fills the top row; O plays in the second row.
        game.place(0, 0);
        game.place(1, 0);
        game.place(0, 1);
        game.place(1, 1);
        game.place(0, 2);
        game.place(1, 2);
        game.place(0, 3);

        assertEquals(Game.X_WINS, game.getResult());
        assertTrue(game.isOver());
        assertEquals("The game is over.", game.place(3, 3));
        assertEquals(Board.EMPTY, game.getBoard().getSquare(3, 3));
    }
}
