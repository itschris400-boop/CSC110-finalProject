import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

// Saves the GameManager to a text file and loads it back: one game per line, fields split by |.
// Only the moves are saved. Loading replays them, so each board and result comes out exactly right (D15).
public class GameFileStore {
    public static final String CURRENT = "CURRENT";
    public static final String COMPLETED = "COMPLETED";
    public static final String UNFINISHED = "UNFINISHED";

    private String filePath;

    public GameFileStore(String filePath) {
        this.filePath = filePath;
    }

    public boolean fileExists() {
        return new File(filePath).exists();
    }

    // Writes every game to the file. Returns "" if it worked, otherwise a message for the player.
    // A finished Current Game is already in History, so it is written only once (as COMPLETED).
    public String save(GameManager manager) {
        // BEYOND CSC110: PrintWriter writes lines to a file the way System.out.println writes to the screen.
        // try/catch handles the error Java "throws" if the file can't be opened.
        try {
            PrintWriter out = new PrintWriter(filePath);
            Game current = manager.getCurrentGame();
            if (current != null && !current.isOver()) {
                out.println(gameToLine(CURRENT, current));
            }
            for (Game game : manager.getHistoryCompletedGames()) {
                out.println(gameToLine(COMPLETED, game));
            }
            for (Game game : manager.getUnfinishedGames()) {
                out.println(gameToLine(UNFINISHED, game));
            }
            out.close();
            return "";
        } catch (FileNotFoundException e) {
            return "Could not save your games to " + filePath + ".";
        }
    }

    // Reads the file and returns a manager holding every saved game. No file → an empty manager.
    public GameManager load() {
        GameManager manager = new GameManager();
        // BEYOND CSC110: a Scanner can read a file line by line, just like it reads the keyboard.
        // try/catch handles the error Java throws when the file doesn't exist.
        try {
            Scanner in = new Scanner(new File(filePath));
            while (in.hasNextLine()) {
                addLineToManager(in.nextLine(), manager);
            }
            in.close();
        } catch (FileNotFoundException e) {
            // No save file yet, so there is nothing to load.
        }
        return manager;
    }

    // Rebuilds one line's game and puts it in the right place. A broken line is skipped.
    private void addLineToManager(String line, GameManager manager) {
        String[] fields = line.split("\\|");
        if (fields.length < 4) {
            return;
        }
        Game game = lineToGame(fields);
        if (game == null) {
            return;
        }
        String list = fields[0];
        if (list.equals(CURRENT) && !game.isOver()) {
            manager.setCurrentGame(game);
        } else if (list.equals(COMPLETED) && game.isOver()) {
            manager.addCompletedGame(game);
        } else if (list.equals(UNFINISHED) && !game.isOver()) {
            manager.addUnfinishedGame(game);
        }
    }

    // fields = LIST, mode, xName, oName, and (if there are any) the moves. Returns null if anything is wrong.
    private Game lineToGame(String[] fields) {
        String mode = fields[1];
        if (!mode.equals(Game.TWO_PLAYER) && !mode.equals(Game.VS_COMPUTER)) {
            return null;
        }
        Game game = new Game(fields[2], fields[3], mode);
        if (fields.length == 4) {
            return game;
        }
        String[] moveTexts = fields[4].split(";");
        for (String moveText : moveTexts) {
            if (!replayMove(game, moveText)) {
                return null;
            }
        }
        return game;
    }

    // Replays one move like "P:X:0:3" through the Game's own rules. Returns false if the move is broken or illegal.
    private boolean replayMove(Game game, String moveText) {
        String[] parts = moveText.split(":");
        if (parts.length != 4 || !parts[1].equals(game.getCurrentSymbol())) {
            return false;
        }
        // BEYOND CSC110: parseInt throws an error if the text isn't a number; catch turns that into "broken move".
        try {
            int row = Integer.parseInt(parts[2]);
            int col = Integer.parseInt(parts[3]);
            String error = "Unknown action";
            if (parts[0].equals("P")) {
                error = game.place(row, col);
            } else if (parts[0].equals("D")) {
                error = game.delete(row, col);
            }
            return error.equals("");
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // One game → one line, e.g. "COMPLETED|Two Player|Sam|Alex|P:X:0:0;P:O:1:0".
    private String gameToLine(String list, Game game) {
        String line = list + "|" + game.getMode() + "|" + game.getXName() + "|" + game.getOName();
        ArrayList<Move> moves = game.getMoves();
        for (int i = 0; i < moves.size(); i++) {
            if (i == 0) {
                line = line + "|";
            } else {
                line = line + ";";
            }
            line = line + moveToText(moves.get(i));
        }
        return line;
    }

    // One move → "action:symbol:row:col", where action is P (place) or D (delete).
    private String moveToText(Move move) {
        String action = "P";
        if (move.isDelete()) {
            action = "D";
        }
        return action + ":" + move.getSymbol() + ":" + move.getRow() + ":" + move.getCol();
    }
}
