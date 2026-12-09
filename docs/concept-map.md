# Concept Map
<!-- Mark your top 3 with ⭐ for the slides. -->

## CSC110 concepts in my code
| Concept | Where (File → method) | How it's used here |
|---|---|---|
| Classes & objects | `src/Game.java:21` → `Game(...)` | Each game is an object; `GameManager` keeps many `Game` objects in lists. |
| Constructors + `this` | `src/Move.java:13` → `Move(...)` | `this.row = row` copies each parameter into the new Move's private field. |
| Encapsulation (`private` + getters) | `src/Game.java:19` → `moves`, read by `getMoves()` (`:186`) | The move list is private, so it only changes through `place()` and `delete()`, which check the rules first. |
| Object holding other objects | `src/Game.java:18-19` → `board`, `moves` | A Game *has a* Board and an `ArrayList<Move>`; GameManager *has* Games and a ComputerPlayer. |
| `toString` | `src/Move.java:46` → `toString()` | Turns a move into text like "Move 3: X placed row 2, col 4" for the History review (it adds 1 so players see 1–4). |
| Methods with parameters & return values | `src/Board.java:73` → `countInLine(line, symbol)` | Takes a line number and a symbol, returns how many of that symbol are in the line. |
| Breaking a problem into pieces | `src/ComputerPlayer.java:14` → `makeMove()` | The CPU's choice is split into small helpers: `findCompletingSquare`, `findMostCrucialPiece`, `findExtendSquare`, `findRandomEmpty`. |
| `if / else` validation | `src/GameManager.java:22` → `validateNames()` | Rejects blank names, two identical names, "CPU" in Two Player mode, and names containing `|`. |
| Boolean logic (`&&`, `||`, `!`) | `src/Game.java:62` → `isComputerTurn()` | It's the CPU's turn only if the mode is Vs Computer **and** it's O's move **and** the game isn't over. |
| Calculations (`%`, `/`) | `src/Game.java:67` → `isChoiceTurn()` | `move >= 7 && (move - 7) % 3 == 0` is true on moves 7, 10, 13… |
| Nested `for` loops + 2D array | `src/Board.java:9, 41` → `squares`, `isFull()` | A `String[4][4]` grid; two loops check every row and column for an empty square. |
| Counter / accumulator | `src/ComputerPlayer.java:112` → `findRandomEmpty()` | Counts the empty squares (`emptyCount++`), then picks a random one of them. |
| "Best so far" search | `src/ComputerPlayer.java:93` → `findExtendSquare()` | Keeps `bestLine`/`bestCount` and replaces them only when a line has more CPU pieces. |
| `ArrayList` (add / contains / size) | `src/GameManager.java:80` → `recordIfFinished()` | Adds a finished game to history only if `contains()` says it isn't already there, so each game counts once. |
| Filtering into a new list | `src/GameManager.java:87` → `filterByPlayer()` | A for-each loop copies only the games with that player into a new `matches` list. |
| Search, then add if missing | `src/GameManager.java:146` → `findOrAddTotals()` | Looks for a player's totals in the list; makes a new `PlayerTotals` if not found. |
| `String` methods | `src/GameManager.java:23-34` → `validateNames()` | `trim()`, `equals()`, and `contains("|")` clean up and check names. |
| `String` constants for status | `src/Game.java` → `IN_PROGRESS`, `X_WINS`, `DRAW` | The result is a String constant, checked with `equals()` instead of magic text. |
| JUnit testing | `test/GameTest.java`, `test/ComputerPlayerTest.java` | Tests check model rules (wins, Choice Turns, CPU choices) without opening the window. |

## Beyond CSC110 (Claude wrote these; I can describe what they do)
| Topic | Where | What it does |
|---|---|---|
| Swing GUI + inheritance | `MainWindow`, `BoardPanel`, `HistoryPanel`, `NewGameDialog` (`extends JFrame/JPanel/JDialog`) | Builds the window, the 4×4 button grid, the tabs, and the History table. |
| Lambdas in listeners | `BoardPanel.java:69`, `HistoryPanel.java:68` | `e -> ...` is a tiny method that runs when a button is clicked. |
| Swing Timer | `BoardPanel.java:54, 57` | Hides error messages after 4 s; gives the CPU a 1-second "thinking" pause. |
| File saving / loading | `GameFileStore.java:27, 51` | `PrintWriter` writes one game per line to `data/`; `Scanner` reads it back; `split("\\|")` breaks a line into fields. |
| Exceptions (`try/catch`) | `GameFileStore.java:110` | If a saved move isn't a number, the line is skipped instead of crashing. |

## My top 3 ⭐ and why they matter (in my words)
1. ⭐ **if/else decision trees:** they make the decisions in my app, and they are how my computer player
   chooses its move (`ComputerPlayer.java`).
2. ⭐ **Classes:** my classes in `src/` hold the important information: what fields each object has, what
   information it stores, and how it is used.
3. ⭐ **Constructors:** they create objects from those classes, and every class has one (for example, `Move(...)`
   and `Game(...)`).
