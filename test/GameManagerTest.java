import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

// Tests the GameManager's name rules (D8, D28), that a valid New Game becomes the Current Game,
// that each game ends up in exactly one place: History, Unfinished Games, or current (F6, F7),
// that the History filters keep only the matching games (F8), and that Totals count W/L/D (F10).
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

    // Plays each {row, col} pair in order through the manager, like clicking the board.
    private void playAll(GameManager manager, int[][] squares) {
        for (int[] square : squares) {
            manager.playSquare(square[0], square[1]);
        }
    }

    // Finds one name's totals in the list, or null if that name isn't there.
    private PlayerTotals findTotals(ArrayList<PlayerTotals> totals, String name) {
        for (PlayerTotals playerTotals : totals) {
            if (playerTotals.getName().equals(name)) {
                return playerTotals;
            }
        }
        return null;
    }

    // X fills the top row while O plays on row 1. X wins on move 7.
    private static final int[][] X_WINS_TOP_ROW = {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {0, 2}, {1, 2}, {0, 3}};

    @Test
    void totalsGiveWinnerAWinAndLoserALoss() {
        GameManager manager = new GameManager();
        manager.startNewGame("Sam", "Alex", Game.TWO_PLAYER);
        playAll(manager, X_WINS_TOP_ROW);
        ArrayList<PlayerTotals> totals = manager.getTotals();
        assertEquals(1, findTotals(totals, "Sam").getWins());
        assertEquals(0, findTotals(totals, "Sam").getLosses());
        assertEquals(1, findTotals(totals, "Alex").getLosses());
        assertEquals(0, findTotals(totals, "Alex").getWins());
    }

    @Test
    void totalsGiveBothPlayersADraw() {
        GameManager manager = new GameManager();
        manager.startNewGame("Sam", "Alex", Game.TWO_PLAYER);
        // 16 places fill the board as  X X O O / O O X X / X X O O / O O X X  (no 4 in a Line).
        // Move 17 is a normal turn, so a full board is a draw.
        int[][] squares = {{0, 0}, {0, 2}, {0, 1}, {0, 3}, {1, 2}, {1, 0}, {1, 3}, {1, 1},
                {2, 0}, {2, 2}, {2, 1}, {2, 3}, {3, 2}, {3, 0}, {3, 3}, {3, 1}};
        playAll(manager, squares);
        assertEquals(Game.DRAW, manager.getCurrentGame().getResult());
        ArrayList<PlayerTotals> totals = manager.getTotals();
        assertEquals(1, findTotals(totals, "Sam").getDraws());
        assertEquals(1, findTotals(totals, "Alex").getDraws());
    }

    @Test
    void totalsSkipUnfinishedGamesAndCountEachGameOnce() {
        GameManager manager = new GameManager();
        manager.startNewGame("Sam", "Alex", Game.TWO_PLAYER);
        playAll(manager, X_WINS_TOP_ROW);
        manager.startNewGame("Jo", "Sam", Game.TWO_PLAYER);
        manager.playSquare(0, 0);
        manager.startNewGame("Sam", "Alex", Game.TWO_PLAYER);  // Jo's game goes to Unfinished
        manager.getTotals();                                  // asking twice must not double-count
        ArrayList<PlayerTotals> totals = manager.getTotals();
        assertEquals(null, findTotals(totals, "Jo"));
        assertEquals(1, findTotals(totals, "Sam").getWins());
        assertEquals(2, totals.size());
    }
}
