import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

// Tests the GameManager's name rules (D8, D28) and that a valid New Game becomes the Current Game.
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
}
