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

    @Test
    void choiceTurnsAreMove7Then10And13() {
        Game game = new Game("Sam", "Alex", Game.TWO_PLAYER);
        // Fill rows 0-2 left to right (X O X O...): nobody gets 4 in a Line.
        for (int square = 0; square < 12; square++) {
            int move = game.getMoveNumber();
            boolean expected = (move == 7 || move == 10);
            assertEquals(expected, game.isChoiceTurn(), "move " + move);
            game.place(square / 4, square % 4);
        }
        assertEquals(13, game.getMoveNumber());
        assertTrue(game.isChoiceTurn());
    }

    @Test
    void deleteOnlyOpponentPieceOnChoiceTurn() {
        Game game = new Game("Sam", "Alex", Game.TWO_PLAYER);
        game.place(0, 0); // 1 X
        game.place(1, 0); // 2 O
        game.place(0, 1); // 3 X
        game.place(1, 1); // 4 O
        game.place(2, 2); // 5 X
        game.place(1, 3); // 6 O

        // Move 7 is X's Choice Turn.
        assertEquals("You can only delete your opponent's pieces.", game.delete(0, 0));
        assertEquals("", game.play(1, 0));
        assertEquals(Board.EMPTY, game.getBoard().getSquare(1, 0));
        assertTrue(game.getMoves().get(6).isDelete());

        // Move 8 is a normal turn, so O can't delete X's piece.
        assertEquals("You can only delete on a Choice Turn (moves 7, 10, 13...).", game.play(0, 0));
        assertEquals("X", game.getBoard().getSquare(0, 0));
        assertEquals(8, game.getMoveNumber());
    }

    @Test
    void deletingAnEmptySquareIsRejected() {
        Game game = new Game("Sam", "Alex", Game.TWO_PLAYER);
        // Six places in row 0 and row 1, so move 7 is X's Choice Turn.
        for (int col = 0; col < 3; col++) {
            game.place(0, col); // X
            game.place(1, col); // O
        }

        assertTrue(game.isChoiceTurn());
        assertEquals("There is no piece there to delete.", game.delete(3, 3));
        assertEquals(7, game.getMoveNumber());
    }

    @Test
    void fullBoardOnChoiceTurnIsForcedDeleteNotDraw() {
        Game game = new Game("Sam", "Alex", Game.TWO_PLAYER);
        // Ends as   X X O O / O O X X / X X O O / O O X X   (no 4 in a Line).
        game.place(0, 0);  // 1 X
        game.place(0, 2);  // 2 O
        game.place(0, 1);  // 3 X
        game.place(0, 3);  // 4 O
        game.place(1, 2);  // 5 X
        game.place(1, 0);  // 6 O
        game.delete(1, 0); // 7 X deletes (Choice Turn)
        game.place(1, 0);  // 8 O puts it back
        game.place(1, 3);  // 9 X
        game.place(1, 1);  // 10 O
        game.place(2, 0);  // 11 X
        game.place(2, 2);  // 12 O
        game.place(2, 1);  // 13 X
        game.place(2, 3);  // 14 O
        game.place(3, 2);  // 15 X
        game.place(3, 0);  // 16 O
        game.place(3, 3);  // 17 X
        game.place(3, 1);  // 18 O fills the board

        // Move 19 is a Choice Turn on a full board: Forced Delete, not a draw.
        assertEquals(Game.IN_PROGRESS, game.getResult());
        assertTrue(game.isForcedDelete());
        assertEquals("Board full: you must delete one of your opponent's pieces.", game.place(3, 1));

        assertEquals("", game.delete(3, 1)); // 19 X deletes
        assertEquals("", game.place(3, 1));  // 20 O can only put it back
        assertEquals(Game.DRAW, game.getResult());
    }
}
