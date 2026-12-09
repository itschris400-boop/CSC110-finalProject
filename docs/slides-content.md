# Slide Content: Tic-Tac-No
Build the deck in Google Slides / PowerPoint / Canva, then export it to `docs/slides.pdf` and upload it to Canvas.
Big code font, and highlight the key line in each snippet.

---

## 1. Tic-Tac-No
- Tic-tac-toe on a **4×4 board**: get **4 in a row** to win
- **Twist:** Choice Turns let you place a piece *or* delete your opponent's
- For people who find tic-tac-toe too easy and want a familiar game with more strategy
- *[Your name]* · CSC110 Final Project

**Image:** none, or a small crop of the board.

---

## 2. Features
- Two Player, or Vs Computer (the computer wins, blocks, deletes and builds lines; it isn't random)
- Choice Turns on move 7, then every 3rd move (the board turns yellow)
- History tab: completed + unfinished games, filter by player or mode
- Move Review: every move in order, including deletes
- Per-player Totals (Wins / Losses / Draws)
- Autosave: close mid-game, reopen, and keep playing

**Image:** `docs/images/screenshot.png`
**→ Switch to the live demo (`docs/demo-script.md`).**

---

## 3. How I built it (1/2)
**Choice Turns instead of a forced delete**
- Claude suggested: every few turns, a *forced* delete
- I changed it: the player **chooses** to place or delete
- So now: choices feel deliberate instead of following strict rules that make the game boring

Snippet: `Game.java`
```java
    // Choice Turns are move 7, then every 3rd move: 7, 10, 13, 16... (D4)
    public boolean isChoiceTurn() {
        int move = getMoveNumber();
        return move >= 7 && (move - 7) % 3 == 0;
    }
```

---

## 4. How I built it (2/2)
**A smarter computer instead of a random one**
- Claude suggested: start with a computer that places randomly
- I changed it: a computer with a decision order: win → delete on a fork → block → extend → random
- So now: playing alone is challenging, and the computer shows the player a strategy

Snippet: `ComputerPlayer.java`, `makeMove` (the first check: win if it can)
```java
        int square = findCompletingSquare(board, me);
        if (square != -1) {
            game.place(square / Board.SIZE, square % Board.SIZE);
            return "CPU completed a line at " + squareText(square);
        }
```

**A History tab instead of a separate window**
- Claude suggested: a separate History window
- I changed it: a tab in the same window
- So now: everything is in one window and better organized

Snippet: `MainWindow.java`
```java
        tabs.addTab("Game", new BoardPanel(manager, this));
        tabs.addTab("History", historyPanel);
```

---

## 5. Connecting it to class
*(Shortened from your write-up Section 3, in your words.)*
- **Constructor:** `Move(...)` in `Move.java` sets every value as soon as the object is built, so it's ready
  to use. Without it, the values would never be set and the code could break.
- **Private field:** `moves` in `Game` can only be changed by code inside `Game`, so no other code can
  interfere with how moves are stored. The moves are needed for History, the current game, and rebuilding
  games when the app loads, so they're best kept private.
- **Objects working together:** a click goes through `BoardPanel` → `GameManager` → `Game` → `Board`. If the
  move is legal, `Game` builds a new `Move` and adds it to `moves`. Splitting the work into classes keeps the
  code from turning into one long, disorganized program.

Snippet: `Move.java`
```java
    public Move(int number, String symbol, String action, int row, int col) {
        this.number = number;
        this.symbol = symbol;
        this.action = action;
        this.row = row;
        this.col = col;
    }
```

---

## 6. What I learned
*(Shortened from your write-up Section 4, in your words.)*
- **Programming:** storing values vs. calculating them again. Calculating from other values is simpler, but
  a value that's important and used a lot is better stored.
- **Working with AI:** Claude makes it easy to get a working product fast, but steering and correcting it
  matters, because its code can have a mind of its own.

---

## 7. Questions?
Just the title, app name, and the repo link: https://github.com/itschris400-boop/CSC110-finalProject

---

## Appendix A1: My classes
Repo: https://github.com/itschris400-boop/CSC110-finalProject

| Class | What it does |
|---|---|
| [Main](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/Main.java) | Entry point: opens the main window. |
| [Board](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/Board.java) | The 4×4 grid: stores pieces and checks the 10 Lines (4 rows, 4 columns, 2 diagonals). |
| [Move](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/Move.java) | One action (place or delete); never changes after it's made. |
| [Game](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/Game.java) | One game: players, mode, board, moves, result; owns turn, Choice Turn, win and draw rules. |
| [GameManager](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/GameManager.java) | The manager: owns the Current Game, History and Unfinished lists; checks names; builds Totals. |
| [ComputerPlayer](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/ComputerPlayer.java) | Picks the CPU's move: win → delete on a fork → block → extend → random. |
| [PlayerTotals](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/PlayerTotals.java) | One player's Wins / Losses / Draws, built fresh from completed games. |
| [GameFileStore](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/GameFileStore.java) | Saves games to a text file and loads them back by replaying the moves. |
| [MainWindow](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/MainWindow.java) | The main window: loads saved games and shows the Game and History tabs. |
| [BoardPanel](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/BoardPanel.java) | Game tab: the grid, the New Game button, the status bar; passes clicks to GameManager. |
| [NewGameDialog](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/NewGameDialog.java) | Pop-up for names and mode; shows the manager's error for a bad name. |
| [HistoryPanel](https://github.com/itschris400-boop/CSC110-finalProject/blob/main/src/HistoryPanel.java) | History tab: games table, filters, Move Review, Totals. |

---

## Appendix A2: My data
**Main fields**
| Class | Field | Type | Why this type |
|---|---|---|---|
| Game | `xName`, `oName` | `String` | Player names are text |
| Game | `mode` | `String` | `"Two Player"` or `"Vs Computer"` (String constants) |
| Game | `result` | `String` | In progress / X wins / O wins / Draw |
| Game | `board` | `Board` | An object that holds the grid |
| Game | `moves` | `ArrayList<Move>` | Grows by one each turn |
| Move | `number`, `row`, `col` | `int` | Counting and grid positions |
| Move | `symbol`, `action` | `String` | `"X"`/`"O"`, `"Place"`/`"Delete"` |
| Board | `squares` | `String[][]` | A 4×4 grid of `"X"`, `"O"` or empty |
| GameManager | `historyCompletedGames`, `unfinishedGames` | `ArrayList<Game>` | Lists of games |
| PlayerTotals | `wins`, `losses`, `draws` | `int` | Counts |

**Saved vs. calculated**
- **Saved:** where the game lives (CURRENT / COMPLETED / UNFINISHED), mode, both names, and the moves.
- **Calculated:** the board, the result, the move number, whose turn it is, and Totals. Loading replays the
  moves, so the board and result always match the moves.

**Save file** (`data/sample-save.txt`): `where|mode|X name|O name|moves`, each move = `P`lace or `D`elete `:symbol:row:col`
```
CURRENT|Vs Computer|Sam|CPU|P:X:0:0;P:O:1:1;P:X:0:1
COMPLETED|Two Player|Sam|Alex|P:X:0:0;P:O:1:0;P:X:0:1;P:O:1:1;P:X:0:2;P:O:1:2;P:X:0:3
COMPLETED|Vs Computer|Jo|CPU|P:X:0:1;P:O:0:0;P:X:1:1;P:O:1:0;P:X:3:3;P:O:2:0;P:X:2:2;P:O:3:0
UNFINISHED|Two Player|Alex|Jo|P:X:0:0;P:O:3:3;P:X:1:1;P:O:3:2;P:X:2:2;P:O:3:1;D:X:3:1
```
