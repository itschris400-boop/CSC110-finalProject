# Class Design (Data Design)
<!-- Filled with /class-design. Due Mon Nov 30. Keep this TRUE as the code changes: Claude reads it before every feature. -->

## Big picture
`GameManager` is the one object the UI talks to. It holds the **Current Game**, the list of completed
games (`historyCompletedGames`), and the list of **Unfinished Games**. It makes sure each game sits in
exactly one place. A `Game` owns its `Board` and its list of `Move`s, and it enforces every turn rule.
`ComputerPlayer` picks the CPU's moves. `GameFileStore` saves and loads everything as one `|` text file.
The UI classes only read from the model and pass clicks to `GameManager`. They never decide rules.

## Class diagram
```mermaid
classDiagram
    class Move {
        -int number
        -String symbol
        -String action
        -int row
        -int col
        +toString() String
    }
    class Board {
        -String[][] squares
        +place(row, col, symbol)
        +remove(row, col)
        +isFull() boolean
        +countInLine(line, symbol) int
        +findWinner() String
    }
    class Game {
        -String xName
        -String oName
        -String mode
        -String result
        -Board board
        -ArrayList~Move~ moves
        +play(row, col) String
        +isChoiceTurn() boolean
        +isForcedDelete() boolean
        +isOver() boolean
    }
    class ComputerPlayer {
        -Random random
        +makeMove(Game) String
    }
    class PlayerTotals {
        -String name
        -int wins
        -int losses
        -int draws
    }
    class GameManager {
        -Game currentGame
        -ArrayList~Game~ historyCompletedGames
        -ArrayList~Game~ unfinishedGames
        -ComputerPlayer computer
        +startNewGame(xName, oName, mode) String
        +playSquare(row, col) String
        +getTotals() ArrayList~PlayerTotals~
    }
    class GameFileStore {
        +save(GameManager)
        +load() GameManager
    }
    Game *-- Board : owns 1
    Game o-- Move : list of
    GameManager o-- Game : current + 2 lists
    GameManager --> ComputerPlayer : uses
    GameManager ..> PlayerTotals : builds
    ComputerPlayer ..> Game : reads, then plays
    GameFileStore ..> GameManager : saves / loads
    MainWindow --> GameManager
    MainWindow *-- BoardPanel
    MainWindow ..> NewGameDialog : opens
    MainWindow *-- HistoryPanel : History tab
```

## Classes

### `Move` — model
**Responsibility:** one action in a game: a piece placed or a piece deleted.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `number` | `int` | move number, starting at 1 |
| `symbol` | `String` | who made the move: `"X"` or `"O"` |
| `action` | `String` | `Move.PLACE` (`"Place"`) or `Move.DELETE` (`"Delete"`) |
| `row`, `col` | `int` | square, 0–3 in code (shown as 1–4 to players) |

| Method | Purpose |
|---|---|
| `Move(int number, String symbol, String action, int row, int col)` | constructor |
| getters for every field (no setters, because a Move never changes) | |
| `isDelete()` → `boolean` | true if this Move removed a piece |
| `toString()` | for review, e.g. `"Move 7: X deleted row 4, col 2"` |

**CSC110 concepts shown:** private fields, constructor, getters, `String` constants, `toString`.

### `Board` — model
**Responsibility:** the 4×4 grid. It stores pieces and answers questions about the 10 Lines. It doesn't know whose turn it is.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `squares` | `String[][]` (4×4) | each square is `Board.EMPTY` (`""`), `"X"`, or `"O"` |

Constants: `SIZE = 4`, `LINE_COUNT = 10`, `EMPTY = ""`.
Line numbers: **0–3 = rows, 4–7 = columns, 8 = diagonal ↘, 9 = diagonal ↙**.

| Method | Purpose |
|---|---|
| `Board()` constructor | fills all 16 squares with `EMPTY` |
| `getSquare(row, col)` → `String` | what is on a square |
| `isInBounds(row, col)` → `boolean` | row and col are both 0–3 |
| `isEmpty(row, col)` → `boolean` | the square has no piece |
| `place(row, col, symbol)` / `remove(row, col)` | change one square (Game checks the rules first) |
| `isFull()` → `boolean` | no empty squares |
| `lineRow(line, i)` / `lineCol(line, i)` → `int` | the row/col of the i-th square (0–3) in a Line, e.g. line 9, i=0 → row 0, col 3 |
| `countInLine(line, symbol)` → `int` | how many of `symbol` are in that Line |
| `findEmptyInLine(line)` → `int` | square index (`row*4 + col`) of the first empty square in the Line, or -1 |
| `findWinner()` → `String` | `"X"`, `"O"`, or `""` if no Line has 4 of one symbol |
| `getWinningLine()` → `int` | the winning Line number or -1 (for F15 highlighting) |

**Square index trick:** one `int` from 0–15 stands for a square. `row = index / 4`, `col = index % 4`.
This lets a method return "a square" as one number, with -1 meaning "none".

**CSC110 concepts shown:** 2D array, nested `for` loops, integer division and `%`, helper methods.

### `Game` — model
**Responsibility:** one game: the players, the mode, the board, the move history, and the result.
It owns every turn rule: alternating turns, Choice Turns, Forced Delete, win, and draw.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `xName`, `oName` | `String` | player names (O is `"CPU"` in Vs Computer) |
| `mode` | `String` | `Game.TWO_PLAYER` or `Game.VS_COMPUTER` |
| `result` | `String` | `Game.IN_PROGRESS`, `Game.X_WINS`, `Game.O_WINS`, or `Game.DRAW` |
| `board` | `Board` | this game's board |
| `moves` | `ArrayList<Move>` | every move in order (places and deletes) |

The move number and whose turn it is are **calculated from `moves.size()`**, not stored, so they can never be wrong.

| Method | Purpose |
|---|---|
| `Game(xName, oName, mode)` constructor | empty board, no moves, `IN_PROGRESS` |
| `getMoveNumber()` → `int` | `moves.size() + 1` |
| `getCurrentSymbol()` → `String` | `"X"` if the move number is odd, otherwise `"O"` |
| `getCurrentPlayerName()` → `String` | name that goes with the current symbol |
| `getOpponentSymbol()` → `String` | the other symbol (used by `delete`) |
| `isChoiceTurn()` → `boolean` | move number ≥ 7 and `(moveNumber - 7) % 3 == 0` (D4) |
| `isForcedDelete()` → `boolean` | Choice Turn **and** board full (D6, D24) |
| `isOver()` → `boolean` | result is not `IN_PROGRESS` |
| `isComputerTurn()` → `boolean` | Vs Computer mode and it's O's turn (D14) |
| `play(row, col)` → `String` | **what a click does:** empty square → `place`, taken square → `delete`. Returns `""` or an error |
| `place(row, col)` → `String` | checks: game not over, in bounds, not a Forced Delete, square empty. Then places, adds a Move, updates the result |
| `delete(row, col)` → `String` | checks: game not over, in bounds, is a Choice Turn, square not empty, square has an **opponent** piece. Then removes it, adds a Move, updates the result |
| `updateResult()` (private) | a winner → `X_WINS`/`O_WINS`. Board full and the next turn is not a Choice Turn → `DRAW` |
| `hasPlayer(name)` → `boolean` | used by filters and totals (exact capitals, D28) |
| `getResultText()` → `String` | result in words for the History table: `"Sam (X) wins"`, `"Draw"`, `"In progress"` |
| getters: names, mode, result, `getBoard()`, `getMoves()` | |

Error messages (returned as Strings, D15): `"That square is taken."` ·
`"You can only delete on a Choice Turn (moves 7, 10, 13...)."` · `"You can only delete your opponent's pieces."` ·
`"Board full: you must delete one of your opponent's pieces."` · `"There is no piece there to delete."` · `"The game is over."`

**CSC110 concepts shown:** object holding other objects (`Board`, `ArrayList<Move>`), methods returning
`String`/`boolean`, `if/else` validation, `%`, `String` constants, private helper method.

### `ComputerPlayer` — model
**Responsibility:** chooses and plays the CPU's move by going down the D7 list. Each check is one small method.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `random` | `Random` | for the random fallback (step 6) |

| Method | Purpose |
|---|---|
| `ComputerPlayer()` constructor | |
| `makeMove(Game game)` → `String` | runs steps 1–6 in order (step 1, Forced Delete, is built only with F19, D22), plays the first that applies through `game.place`/`game.delete`, and returns what it did for the status bar, e.g. `"CPU deleted your piece at row 2, col 3"` |
| `findCompletingSquare(board, symbol)` → `int` | square that finishes a Threat for `symbol`, or -1 (step 2 with `"O"`, step 4 with `"X"`) |
| `countThreats(board, symbol)` → `int` | number of Threats `symbol` has (step 3: 2+ means delete) |
| `findMostCrucialPiece(board, symbol)` → `int` | the piece of `symbol` in the most of its Open Lines; first one found wins ties (steps 1, 3) |
| `findExtendSquare(board, symbol)` → `int` | an empty square in the Open Line with the most `symbol` pieces, or -1 (step 5). Ties: first Line found; square: first empty in that Line |
| `findRandomEmpty(board)` → `int` | any empty square (step 6) |

**CSC110 concepts shown:** loops over Lines and squares, counting and "best so far" patterns, `-1` as "not found", methods that call methods.

### `PlayerTotals` — model
**Responsibility:** one player name's Wins / Losses / Draws, in that order (D11).

| Fields (all private) | Type | Meaning |
|---|---|---|
| `name` | `String` | player name |
| `wins`, `losses`, `draws` | `int` | counts |

| Method | Purpose |
|---|---|
| `PlayerTotals(String name)` constructor | all counts start at 0 |
| `addWin()`, `addLoss()`, `addDraw()` | add 1 |
| getters | |
| `toString()` | e.g. `"Sam   W 2 / L 0 / D 1"` |

**CSC110 concepts shown:** a small class with private counters and methods that change state.

### `GameManager` — manager
**Responsibility:** owns the Current Game and both game lists, and moves games between them so each game
is in exactly one place. Checks names, records finished games, filters, builds totals, clears data.
**The UI always goes through this class** for moves, so finishing a game is never missed.

| Fields (all private) | Type | Meaning |
|---|---|---|
| `currentGame` | `Game` | the game on the board, or `null` before the first game |
| `historyCompletedGames` | `ArrayList<Game>` | finished games; the only list used for totals |
| `unfinishedGames` | `ArrayList<Game>` | games left mid-play (D10) |
| `computer` | `ComputerPlayer` | plays the CPU's turns |

Constant: `CPU_NAME = "CPU"`.

| Method | Purpose |
|---|---|
| `GameManager()` constructor | no current game, empty lists |
| `validateNames(xName, oName, mode)` → `String` | D8: blank, exact same name (D28), exactly `"CPU"` (all capitals) in Two Player, contains `\|` |
| `hasGameInProgress()` → `boolean` | Current Game has moves and isn't over (picks the D19 confirm wording) |
| `startNewGame(xName, oName, mode)` → `String` | validates names. If the Current Game has moves and isn't over → it goes to `unfinishedGames`. Then a new Game becomes current |
| `playSquare(row, col)` → `String` | `currentGame.play(...)`, then `recordIfFinished()` |
| `playComputerTurn()` → `String` | `computer.makeMove(currentGame)`, then `recordIfFinished()`; returns what the CPU did |
| `recordIfFinished()` (private) | if the Current Game just ended → add it to `historyCompletedGames` |
| `resumeGame(int index)` → `String` | **Should (F18):** remove that game from `unfinishedGames`; Current Game (if it has moves) goes there; resumed game becomes current (D13) |
| `filterByPlayer(list, name)` / `filterByMode(list, mode)` → `ArrayList<Game>` | new list of matching games (works on either list) |
| `getPlayerNames()` → `ArrayList<String>` | every name in History and Unfinished Games, once each, for the Player filter |
| `getTotals()` → `ArrayList<PlayerTotals>` | count from `historyCompletedGames` every time (never saved, so never double-counted) |
| `restartCurrentGame()` | **Could (F21):** replaces the Current Game with a new Game with the same names and mode. The old game goes into **neither** list, so it never counts in Totals (D25) |
| `clearCompletedGames()` / `clearUnfinishedGames()` | D16; never touches `currentGame` |
| `setCurrentGame`, `addCompletedGame`, `addUnfinishedGame` | used only by `GameFileStore.load` |
| getters for the current game and both lists | |

**CSC110 concepts shown:** `ArrayList<Game>` add / remove / get / size, for-each loops, building and
returning a new `ArrayList`, validation returning messages, `null` checks.

### `GameFileStore` — file store
**Responsibility:** saves the manager to `data/tictacno-save.txt` and loads it back. Rebuilds each game by replaying its moves (D15).

| Method | Purpose |
|---|---|
| `GameFileStore(String filePath)` constructor | normally `"data/tictacno-save.txt"`; tests use a temporary file |
| `save(GameManager manager)` | writes one line per game (current, completed, unfinished) |
| `load()` → `GameManager` | reads lines, rebuilds games, puts each in the right place. Missing file → empty manager |
| `gameToLine(String list, Game game)` → `String` (private) | one game → one `\|` line |
| `lineToGame(String line)` → `Game` (private) | splits the line, creates the Game, replays each move with `place`/`delete`. A bad line is skipped |

**CSC110 concepts shown:** `String.split`, loops, building Strings, calling model methods. File reading and writing and
`try/catch` are marked `// BEYOND CSC110:`.

### UI classes (Swing — all marked `// BEYOND CSC110:`)
> **Build status (F10):** `HistoryPanel` shows the Completed / Unfinished switch, Player and Mode filters, and the games table
> (# · X · O · Mode · Result · Moves). Clicking a row fills a Move Review box (F9) with every move in order, deletes included; it works on both lists. Under it, a Totals table (Name · W · L · D) built from `GameManager.getTotals()` over all completed games (filters do not change it). Resume (F18) and Clear Data (F13) are not built yet.
>
> **Earlier status (F7):** `GameManager` exists with `validateNames`, `startNewGame`, `hasGameInProgress`, `playSquare`,
> `playComputerTurn`, `recordIfFinished`, `historyCompletedGames`, `unfinishedGames`, and `computer`. `ComputerPlayer` does steps 2–6 (step 5 added with F5b; step 1 is F19).
> Totals, resume, and clear come with F10, F13, F18. The app starts with no Current Game;
> the status bar says "Click New Game to start." `NewGameDialog` has no "?" button yet (F14). In Vs Computer the O name
> field is locked to "CPU". After the CPU moves, the status bar starts with what it did, e.g. "CPU blocked you at row 4, col 1 · Sam's turn (X) · Move 7".

| Class | Responsibility |
|---|---|
| `Main` | entry point: opens `MainWindow` (which does the loading) |
| `MainWindow` (extends `JFrame`) | loads `data/tictacno-save.txt`, or `data/sample-save.txt` if there is no save file yet (D29); holds the manager and store; a `JTabbedPane` with two tabs, **Game** (`BoardPanel`) and **History** (`HistoryPanel`) (D18); `saveAndRefresh()` after **every** change (autosave, D9) |
| `BoardPanel` (extends `JPanel`) | the Game tab: New Game button above the board (asks to confirm first, D19), and (F21) a Restart button (confirm, then `manager.restartCurrentGame()`, D25), 16 buttons + status bar. Click → `manager.playSquare`; then, if `isComputerTurn()`, → `manager.playComputerTurn()`. Choice Turn status: "Sam's Choice Turn: place or delete · Move 7" (D26). Errors show in red in the status bar for 4 seconds (D27); the window title copies the status bar except for errors (D17). In Vs Computer a 1-second Swing Timer runs before `playComputerTurn()`, and board clicks are ignored while "CPU is thinking…" (D20) |
| `NewGameDialog` (extends `JDialog`) | two name fields, mode choice, "?" rules button; calls `manager.startNewGame` and shows its error |
| `HistoryPanel` (extends `JPanel`) | the History tab: a Completed / Unfinished switch (D18), player/mode filters, totals, move review, Resume (F18, then switches to the Game tab), Clear Data with a confirm that names the count (D16): "Delete 5 completed games? Your Totals will reset & this can't be undone!" · "Delete 3 unfinished games? This can't be undone!" · "Delete these games? (3 Unfinished; 5 Completed) This can't be undone!" · both lists empty → "There's nothing to delete." (D26) |

## Where the rules live
| Rule | Class.method |
|---|---|
| Can't place on a taken square / off the board | `Game.place` |
| X first, then alternate | `Game.getCurrentSymbol` |
| Choice Turn on 7, 10, 13… | `Game.isChoiceTurn` |
| Delete only on a Choice Turn, only an opponent piece | `Game.delete` |
| 4 in a Line wins | `Board.findWinner`, called by `Game.updateResult` |
| Forced Delete: must delete when the board is full on a Choice Turn | `Game.isForcedDelete`, `Game.place` |
| Draw = board full on a normal turn | `Game.updateResult` |
| No moves after the game ends | `Game.place`, `Game.delete` |
| Computer's 6 checks in order | `ComputerPlayer.makeMove` |
| Name rules | `GameManager.validateNames` |
| Mid-game New Game → Unfinished Games | `GameManager.startNewGame` |
| Finished game recorded exactly once | `GameManager.recordIfFinished` |
| Resume swaps games | `GameManager.resumeGame` |
| Totals W/L/D from completed games only | `GameManager.getTotals` |
| Clear Data never touches the Current Game | `GameManager.clearCompletedGames`, `clearUnfinishedGames` |
| Autosave after every move | `MainWindow.saveAndRefresh` → `GameFileStore.save` |

## Save file format
File: `data/tictacno-save.txt` (a sample copy ships with the project). One game per line:
`LIST|mode|xName|oName|moves`
- `LIST` is `CURRENT`, `COMPLETED`, or `UNFINISHED`
- `moves` = moves separated by `;`, each move written as `action:symbol:row:col` (`P` = place, `D` = delete, rows/cols 0–3)
- A game with no moves yet has only 4 fields. The result isn't saved, because replaying the moves recalculates it.
- A finished Current Game is written only once, as `COMPLETED` (it is already in History). After a restart the board is empty until New Game.
- On load, a line that is broken or whose moves break a rule is skipped, so one bad line can't crash the app.
- The sample `data/sample-save.txt` is committed. Your own `data/tictacno-save.txt` is in `.gitignore` (D29).

```
COMPLETED|Two Player|Sam|Alex|P:X:0:0;P:O:1:0;P:X:0:1;P:O:1:1;P:X:0:2;P:O:1:2;P:X:0:3
UNFINISHED|Two Player|Alex|Jo|P:X:0:0;P:O:3:3;P:X:1:1;P:O:3:2;P:X:2:2;P:O:3:1;D:X:3:1
CURRENT|Vs Computer|Sam|CPU|P:X:0:0;P:O:1:1;P:X:0:1
```
Line 1: Sam (X) wins with the top row on move 7. Line 2: on move 7 (a Choice Turn), X deletes O's piece at row 4, col 2.

## Tests planned (model rules only)
`BoardTest`: a win on a row, a column, and each diagonal; `isFull`.
`GameTest`: taken square; Choice Turn timing; deleting your own piece; deleting on a normal turn; Forced Delete; draw.
`ComputerPlayerTest`: takes the win; blocks; deletes the Most Crucial Piece on a fork; (with F19) Forced Delete.
`GameManagerTest`: name rules; mid-game New Game → unfinished; finished game counted once; totals W/L/D; clear keeps the Current Game.
`GameFileStoreTest`: save → load round trip gives the same lists and boards.
