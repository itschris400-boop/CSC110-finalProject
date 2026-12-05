import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

// Tests that saving and loading gives back the same games in the same places (F11),
// and that a missing save file just means "nothing saved yet".
public class GameFileStoreTest {

    // BEYOND CSC110: @TempDir gives each test a fresh empty folder that JUnit deletes afterwards.
    @TempDir
    File folder;

    @Test
    void saveThenLoadGivesBackTheSameGames() {
        GameManager manager = new GameManager();
        // Unfinished game: on move 7 (a Choice Turn) X deletes O's piece at row 3, col 1.
        manager.startNewGame("Alex", "Jo", Game.TWO_PLAYER);
        playAll(manager, new int[][] {{0, 0}, {3, 3}, {1, 1}, {3, 2}, {2, 2}, {3, 1}, {3, 1}});
        // Completed game: X wins along the top row on move 7.
        manager.startNewGame("Sam", "Alex", Game.TWO_PLAYER);
        playAll(manager, new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {0, 2}, {1, 2}, {0, 3}});
        // Current game: Vs Computer with one move.
        manager.startNewGame("Sam", "CPU", Game.VS_COMPUTER);
        manager.playSquare(0, 0);

        GameFileStore store = new GameFileStore(new File(folder, "save.txt").getPath());
        store.save(manager);
        GameManager loaded = store.load();

        Game unfinished = loaded.getUnfinishedGames().get(0);
        assertEquals(1, loaded.getUnfinishedGames().size());
        assertEquals(7, unfinished.getMoves().size());
        assertTrue(unfinished.getMoves().get(6).isDelete());
        assertEquals(Board.EMPTY, unfinished.getBoard().getSquare(3, 1));

        assertEquals(1, loaded.getHistoryCompletedGames().size());
        assertEquals(Game.X_WINS, loaded.getHistoryCompletedGames().get(0).getResult());

        assertEquals(Game.VS_COMPUTER, loaded.getCurrentGame().getMode());
        assertEquals("X", loaded.getCurrentGame().getBoard().getSquare(0, 0));
    }

    @Test
    void missingFileLoadsAnEmptyManager() {
        GameFileStore store = new GameFileStore(new File(folder, "nothing-here.txt").getPath());
        GameManager loaded = store.load();
        assertEquals(null, loaded.getCurrentGame());
        assertEquals(0, loaded.getHistoryCompletedGames().size());
        assertEquals(0, loaded.getUnfinishedGames().size());
    }

    // Clicks each {row, col} square in order.
    private void playAll(GameManager manager, int[][] squares) {
        for (int[] square : squares) {
            manager.playSquare(square[0], square[1]);
        }
    }
}
