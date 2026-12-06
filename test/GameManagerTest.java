import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

// Tests the GameManager's name rules (D8, D28), that a valid New Game becomes the Current Game,
// that each game ends up in exactly one place: History, Unfinished Games, or current (F6, F7),
// and that the History filters keep only the matching games (F8).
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

    @Test
    void filterByPlayerKeepsOnlyThatPlayersGames() {
        GameManager manager = new GameManager();
        manager.addCompletedGame(new Game("Sam", "Alex", Game.TWO_PLAYER));
        manager.addCompletedGame(new Game("Jo", "Sam", Game.TWO_PLAYER));
        manager.addCompletedGame(new Game("Alex", "Jo", Game.TWO_PLAYER));
        ArrayList<Game> samGames = manager.filterByPlayer(manager.getHistoryCompletedGames(), "Sam");
        assertEquals(2, samGames.size());
        assertEquals(0, manager.filterByPlayer(manager.getHistoryCompletedGames(), "sam").size());
    }

    @Test
    void filterByModeKeepsOnlyThatMode() {
        GameManager manager = new GameManager();
        manager.addCompletedGame(new Game("Sam", "Alex", Game.TWO_PLAYER));
        manager.addCompletedGame(new Game("Sam", GameManager.CPU_NAME, Game.VS_COMPUTER));
        ArrayList<Game> cpuGames = manager.filterByMode(manager.getHistoryCompletedGames(), Game.VS_COMPUTER);
        assertEquals(1, cpuGames.size());
        assertEquals(Game.VS_COMPUTER, cpuGames.get(0).getMode());
    }
}
