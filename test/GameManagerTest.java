import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

// Tests the GameManager's name rules (D8, D28), that a valid New Game becomes the Current Game,
// and that each game ends up in exactly one place: History, Unfinished Games, or current (F6, F7).
public class GameManagerTest {

    @Test
    void rejectsBlankName() {
        GameManager manager = new GameManager();
        assertNotEquals("", manager.startNewGame("   ", "Alex", Game.TWO_PLAYER));
        assertEquals(null, manager.getCurrentGame());
    }

    @Test
    void rejectsSameNameButAllowsDifferentCapitals() {
        GameManager manager = new GameManager();
        assertNotEquals("", manager.validateNames("Sam", "Sam", Game.TWO_PLAYER));
        assertEquals("", manager.validateNames("Sam", "sam", Game.TWO_PLAYER));
    }

    @Test
    void rejectsExactCpuAndPipeButAllowsOtherCapitals() {
        GameManager manager = new GameManager();
        assertNotEquals("", manager.validateNames("CPU", "Alex", Game.TWO_PLAYER));
        assertNotEquals("", manager.validateNames("Sam", "a|b", Game.TWO_PLAYER));
        assertEquals("", manager.startNewGame("Cpu", "Alex", Game.TWO_PLAYER));
        assertEquals("Cpu", manager.getCurrentGame().getXName());
    }

    @Test
    void newGameMidGameGoesToUnfinishedNotHistory() {
        GameManager manager = new GameManager();
        manager.startNewGame("Sam", "Alex", Game.TWO_PLAYER);
        manager.playSquare(0, 0);
        Game oldGame = manager.getCurrentGame();
        manager.startNewGame("Sam", "Alex", Game.TWO_PLAYER);
        assertEquals(1, manager.getUnfinishedGames().size());
        assertEquals(oldGame, manager.getUnfinishedGames().get(0));
        assertEquals(0, manager.getHistoryCompletedGames().size());
    }

    @Test
    void finishedGameIsRecordedOnce() {
        GameManager manager = new GameManager();
        manager.startNewGame("Sam", "Alex", Game.TWO_PLAYER);
        // X fills the top row (0,0)-(0,3); O plays on row 1. X wins on move 7.
        manager.playSquare(0, 0);
        manager.playSquare(1, 0);
        manager.playSquare(0, 1);
        manager.playSquare(1, 1);
        manager.playSquare(0, 2);
        manager.playSquare(1, 2);
        manager.playSquare(0, 3);
        assertEquals(Game.X_WINS, manager.getCurrentGame().getResult());
        assertEquals(1, manager.getHistoryCompletedGames().size());

        assertNotEquals("", manager.playSquare(3, 3));
        manager.startNewGame("Sam", "Alex", Game.TWO_PLAYER);
        assertEquals(1, manager.getHistoryCompletedGames().size());
        assertEquals(0, manager.getUnfinishedGames().size());
    }
}
