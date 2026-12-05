import java.util.ArrayList;

// The one object the UI talks to. It holds the Current Game and the list of Unfinished Games,
// checks player names, starts new games, and asks the ComputerPlayer to play the CPU's turns.
// (History and totals come in F6/F7/F10.)
public class GameManager {
    public static final String CPU_NAME = "CPU";

    private Game currentGame;
    private ArrayList<Game> unfinishedGames;
    private ComputerPlayer computer;

    public GameManager() {
        this.currentGame = null;
        this.unfinishedGames = new ArrayList<Game>();
        this.computer = new ComputerPlayer();
    }

    // Checks the name rules (D8, D28). Returns "" if both names are OK, otherwise a message for the player.
    public String validateNames(String xName, String oName, String mode) {
        String x = xName.trim();
        String o = oName.trim();
        if (x.equals("") || o.equals("")) {
            return "Both players need a name.";
        }
        if (x.equals(o)) {
            return "The two players need different names.";
        }
        if (mode.equals(Game.TWO_PLAYER) && (x.equals(CPU_NAME) || o.equals(CPU_NAME))) {
            return "\"CPU\" is saved for the computer. Please pick another name.";
        }
        if (x.contains("|") || o.contains("|")) {
            return "Names can't contain the | character.";
        }
        return "";
    }

    // Starts a new game if the names are OK. A game still being played moves to Unfinished Games (D10, D19).
    // Returns "" on success, otherwise the name error.
    public String startNewGame(String xName, String oName, String mode) {
        String error = validateNames(xName, oName, mode);
        if (!error.equals("")) {
            return error;
        }
        if (hasGameInProgress()) {
            unfinishedGames.add(currentGame);
        }
        currentGame = new Game(xName.trim(), oName.trim(), mode);
        return "";
    }

    // True if the Current Game has at least one move and isn't over.
    public boolean hasGameInProgress() {
        return currentGame != null && currentGame.getMoveNumber() > 1 && !currentGame.isOver();
    }

    // What a board click does. Returns "" or an error message from the Game.
    public String playSquare(int row, int col) {
        if (currentGame == null) {
            return "Click New Game to start.";
        }
        return currentGame.play(row, col);
    }

    // Plays the CPU's move if it is the CPU's turn. Returns what the CPU did (for the status bar), or "".
    public String playComputerTurn() {
        if (currentGame == null || !currentGame.isComputerTurn()) {
            return "";
        }
        return computer.makeMove(currentGame);
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    public ArrayList<Game> getUnfinishedGames() {
        return unfinishedGames;
    }
}
