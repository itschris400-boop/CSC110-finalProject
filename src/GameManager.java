import java.util.ArrayList;

// The one object the UI talks to. It holds the Current Game, the History of completed games, and the
// Unfinished Games, and keeps each game in exactly one place. It checks player names, starts new games,
// and asks the ComputerPlayer to play the CPU's turns.
public class GameManager {
    public static final String CPU_NAME = "CPU";

    private Game currentGame;
    private ArrayList<Game> historyCompletedGames;
    private ArrayList<Game> unfinishedGames;
    private ComputerPlayer computer;

    public GameManager() {
        this.currentGame = null;
        this.historyCompletedGames = new ArrayList<Game>();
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
        String error = currentGame.play(row, col);
        recordIfFinished();
        return error;
    }

    // Plays the CPU's move if it is the CPU's turn. Returns what the CPU did (for the status bar), or "".
    public String playComputerTurn() {
        if (currentGame == null || !currentGame.isComputerTurn()) {
            return "";
        }
        String whatCpuDid = computer.makeMove(currentGame);
        recordIfFinished();
        return whatCpuDid;
    }

    // If the Current Game is over and not in History yet, adds it to History (so it is counted only once).
    private void recordIfFinished() {
        if (currentGame.isOver() && !historyCompletedGames.contains(currentGame)) {
            historyCompletedGames.add(currentGame);
        }
    }

    // Returns a new list with only the games that this name played in (works on either list).
    public ArrayList<Game> filterByPlayer(ArrayList<Game> games, String name) {
        ArrayList<Game> matches = new ArrayList<Game>();
        for (Game game : games) {
            if (game.hasPlayer(name)) {
                matches.add(game);
            }
        }
        return matches;
    }

    // Returns a new list with only the games played in this mode (Game.TWO_PLAYER or Game.VS_COMPUTER).
    public ArrayList<Game> filterByMode(ArrayList<Game> games, String mode) {
        ArrayList<Game> matches = new ArrayList<Game>();
        for (Game game : games) {
            if (game.getMode().equals(mode)) {
                matches.add(game);
            }
        }
        return matches;
    }

    // Every player name in History and Unfinished Games, each listed once, for the Player filter.
    public ArrayList<String> getPlayerNames() {
        ArrayList<String> names = new ArrayList<String>();
        ArrayList<Game> allGames = new ArrayList<Game>(historyCompletedGames);
        allGames.addAll(unfinishedGames);
        for (Game game : allGames) {
            if (!names.contains(game.getXName())) {
                names.add(game.getXName());
            }
            if (!names.contains(game.getOName())) {
                names.add(game.getOName());
            }
        }
        return names;
    }

    // W/L/D for every name in History, counted fresh each time from the completed games only.
    // Totals are never saved, so a game can never be counted twice. Unfinished Games don't count.
    public ArrayList<PlayerTotals> getTotals() {
        ArrayList<PlayerTotals> totals = new ArrayList<PlayerTotals>();
        for (Game game : historyCompletedGames) {
            PlayerTotals x = findOrAddTotals(totals, game.getXName());
            PlayerTotals o = findOrAddTotals(totals, game.getOName());
            if (game.getResult().equals(Game.X_WINS)) {
                x.addWin();
                o.addLoss();
            } else if (game.getResult().equals(Game.O_WINS)) {
                o.addWin();
                x.addLoss();
            } else if (game.getResult().equals(Game.DRAW)) {
                x.addDraw();
                o.addDraw();
            }
        }
        return totals;
    }

    // Returns this name's totals from the list, adding a new all-zero one first if the name isn't there yet.
    private PlayerTotals findOrAddTotals(ArrayList<PlayerTotals> totals, String name) {
        for (PlayerTotals playerTotals : totals) {
            if (playerTotals.getName().equals(name)) {
                return playerTotals;
            }
        }
        PlayerTotals newTotals = new PlayerTotals(name);
        totals.add(newTotals);
        return newTotals;
    }

    // The next three are used only by GameFileStore.load to put saved games back where they were.
    public void setCurrentGame(Game game) {
        currentGame = game;
    }

    public void addCompletedGame(Game game) {
        historyCompletedGames.add(game);
    }

    public void addUnfinishedGame(Game game) {
        unfinishedGames.add(game);
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    public ArrayList<Game> getHistoryCompletedGames() {
        return historyCompletedGames;
    }

    public ArrayList<Game> getUnfinishedGames() {
        return unfinishedGames;
    }
}
