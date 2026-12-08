# Project Plan: Tic-Tac-No
<!-- Due Mon Nov 30. Rules come from docs/decisions.md (D-numbers below). -->

## Requirements → features
| Requirement (official) | Feature(s) | Priority |
|---|---|---|
| Correct rules + visible game state: legal moves, alternating turns, row/col/diagonal wins, draws | F1 Board & rules, F2 Choice Turns, F3 Status bar | Must |
| Two modes: two local players AND a computer that makes legal moves | F4 Two Player mode, F5 Computer opponent | Must |
| Restart without deleting past results | F6 New Game (keeps history) | Must |
| Record of completed games: names, mode, result, move history | F7 Game record | Must |
| Filter results by player or mode | F8 History screen + filters | Must |
| Review a past game's moves | F9 Move review | Must |
| Calculated W/D/L totals, each completed game counted once | F10 Totals per player | Must |
| Save and reopen the unfinished game and past results | F11 Autosave + load | Must |
| (implied) Reject bad input with clear messages | F12 Input validation & messages | Must |

## Rules I decided
- **Board:** 4×4. Win with 4 in a line: 4 rows, 4 columns, 2 diagonals = 10 **Lines**. X always moves first. *(D1)*
- **Choice Turns:** move 7, then every 3rd move (7, 10, 13…), until the game ends. Alternates X/O automatically. On a Choice Turn the player either places a piece **or** deletes one opponent piece. *(D4)*
- **Draw:** the board is full on a normal turn. If the board is full on a Choice Turn, it's a **Forced Delete** and a message says the player must delete. No move cap. *(D6, D24)*
- **Computer** (first true check wins): *(D7)*
  1. Forced Delete → delete the player's Most Crucial Piece *(only possible when the CPU is X, so it's built with F19, D22, D24)*
  2. Can win → place there
  3. Choice Turn + player has 2+ Threats → delete the Most Crucial Piece
  4. Player has a Threat → block it
  5. Extend: place in the Open Line with the most CPU pieces
  6. Otherwise → random empty square
- **Totals:** Wins/Losses/Draws (W/L/D) per player name. *(D11)* "CPU" counts as a name. Only completed games count. *(D5, D9)*
- **Names:** reject blank names, two identical names, "CPU" in Two Player mode, and names containing `|`. A "?" button shows these rules. *(D8)*
- **Saving:** autosave after every move. *(D9)*
- **Unfinished Games:** starting a New Game mid-game moves the Current Game into the **Unfinished Games** list. It is saved and kept apart from History. It can be resumed, and once finished it counts in totals like any other game. *(D10, D12)*
- **Clear Data:** one button opens a choice: *Completed games*, *Unfinished games*, *Both*, or *Cancel*. The confirm names the count, e.g. "Delete 5 completed games? Your Totals will reset & this can't be undone!" The Current Game is never erased. *(D16)*

## Features by priority
### Must (needed for requirements)
- [x] F1 Board & rules: place on empty squares, alternate X/O, detect 4-in-a-line wins, detect draws
- [x] F2 Choice Turns: place-or-delete on move 7, 10, 13…; Forced Delete when the board is full; the board turns light yellow on a Choice Turn
- [x] F3 Status bar: whose turn, move number, "Choice Turn!", Forced Delete message, result, what the CPU just did *(the CPU part is built with F5)*
- [x] F4 Two Player mode with two names
- [x] F5 Computer opponent, steps 2, 3, 4, 6 (win, fork-delete, block, random). Step 1 is built with F19 *(D22)*
- [x] F6 New Game: keeps past results; a game in progress moves to Unfinished Games
- [x] F7 Game record: player names, mode, result, full move list (places **and** deletes)
- [x] F8 History screen: list of completed games, filter by player name or by mode
- [x] F9 Move review: pick a past game and see its moves in order
- [x] F10 W/L/D totals per player name
- [x] F11 Autosave the unfinished game + history to `data/`, load on startup; ship a sample data file
- [x] F12 Clear messages: taken square, deleting your own piece, deleting an empty square, placing during a Forced Delete, bad names
### Should (makes it good)
- [x] F5b Computer step 5 (extend its best Open Line)
- [ ] F13 Clear Data button: choose completed, unfinished, or both, with a confirm that names the count *(D16)*
- [ ] F14 "?" name-rules button
- [ ] F15 Highlight the 4 winning squares
- [ ] F18 Resume an Unfinished Game (swaps with the Current Game if it has moves) *(D12, D13)*
### Could (stretch)
- [ ] F16 Game Code: rebuild a saved game up to the move before it was won
- [ ] F17 Step-through review: watch a past game replay on the board one move at a time
- [ ] F19 Vs Computer: the human chooses X or O (default: human is X) *(D14)*, plus Computer step 1 (Forced Delete), which can only happen when the CPU is X *(D22)*
- [ ] F20 Delete one chosen game from History or Unfinished Games *(D16)*
- [ ] F21 Quick Restart button on the Game tab: a fresh board with the same players and mode. The old game is thrown away: not in History, not in Unfinished Games, not in Totals *(D25)*

## Build order
| When | Build | Done? |
|---|---|---|
| by Mon Nov 30 | Plan, class design, clickable HTML prototype | ☐ |
| Nov 30 – Dec 2 | **Model + tests:** Board, Move, Game (place, delete, turn order, Choice Turn timing, win, draw, Forced Delete). **UI:** a 4×4 button grid in Two Player mode + status bar (F1–F4, F12 board errors) | ☐ |
| Dec 2 – Dec 4 | Computer steps 6 → 2 → 4 → 3, each with tests (F5). Game record + New Game keeping history (F6, F7) | ☐ |
| Dec 4 – Dec 6 | Save/load + autosave + sample data (F11). History screen, filters, move review, totals (F8–F10). Name validation (F12) | ☐ |
| **Dec 7** | **Feature freeze:** all Must features working. Then Should items if time allows | ☐ |
| Dec 7 – Dec 9 | Bug fixes, fresh-download test of `run.sh`, write-up, concept map, slides, demo practice | ☐ |

## Risks
| Risk | What I'll do about it |
|---|---|
| Computer logic gets complicated and buggy | Build it one step at a time, simplest first (random), with a test for each step. Steps 3 and 5 can be cut back if needed |
| Win/draw checks have off-by-one bugs on the 4×4 grid | Tests for each Line type (row, column, both diagonals) and for the full-board draw |
| Save/load bugs (my stated worry) | Simple `\|` text format. A test that saves, loads, and compares. Build it by Dec 6, not at the end |
| Deletes break the move history or replay | Every Move records place vs delete. Review shows both |
| Running out of time / usage | Finish Must before any Should. Use `/checkpoint` + `/clear` after every feature |
| Instructor's download doesn't compile | Test `bash run.sh` in a fresh clone before Dec 9 |

## Manual test checklist
| # | Do this | Expect this | Pass? |
|---|---|---|---|
| 1 | New Two Player game; X clicks a square, then O clicks a square | Pieces alternate X, O; status shows whose turn it is | ☑ |
| 2 | Click a square that's already taken | Message "That square is taken"; still the same player's turn | ☑ |
| 3 | Get 4 X's in a column (then repeat with a diagonal) | "X wins!"; board stops accepting moves | ☑ |
| 4 | Play to move 7 | Board turns yellow; status says "Sam's Choice Turn: place or delete · Move 7"; deleting an O works |☑ |
| 5 | On a Choice Turn, try to delete your own piece | Message "You can only delete your opponent's pieces" |☑ |
| 6 | Try to delete on a normal turn (e.g. move 8) | Not allowed; message explains it isn't a Choice Turn |☑ |
| 7 | Fill the board, ending on a normal turn, with no winner | "Draw" | ☑ |
| 8 | Play a game with one delete, then fill the board with no winner so move 19 (a Choice Turn) starts on a full board | Forced Delete message; placing is blocked; I delete an O; O can only put it back; then "Draw" |☑ |
| 9 | Vs Computer: leave a 3-in-a-line Threat open | Computer blocks it (or deletes on a Choice Turn with a fork) | ☑ |
| 10 | Vs Computer: give the computer a winning square | Computer takes it and wins | ☑ |
| 11 | Finish a game, click New Game | New empty board; the finished game is in History | ☑ |
| 12 | New Game in the middle of a game | Old game appears in **Unfinished Games**, not History; totals unchanged | ☑ |
| 13 | History: filter by a player name, then by "Vs Computer" | Only matching games are shown | ☑ |
| 14 | Pick a past game → Review | Moves are listed in order, including deletes | ☑ |
| 15 | Check totals after 2 wins + 1 draw for one name | Shows W 2 / L 0 / D 1; reopening the app doesn't double-count | ☑ |
| 16 | Close mid-game, reopen the app | Same board, same turn, same move number; next move works | ☑ |
| 17 | Enter a blank name, two identical names, "CPU", or `a\|b` | Each is rejected with a clear message ("Sam" + "sam" is allowed; only exactly "CPU" is rejected, "cpu" is allowed, D28) | ☑ |
| 18 | Fresh download → `bash run.sh` | Compiles; sample history appears | ☑ |
| 19 | Vs Computer: click the board while the status bar says "CPU is thinking…" | Nothing happens; about 1 second later the CPU moves and it is my turn | ☑ |
| 20 | *(F21, stretch)* Mid-game, click Restart → Yes | Empty board with the same two players (X and O names unchanged) and the same mode; the old game is **not** in History or Unfinished, and Totals are unchanged | ☐ |
| 21 | *(F5b)* Vs Computer: make harmless moves, then put an X in the CPU's line | Status says "CPU built a line at…"; the new O lines up with its others in a line with no X; after I block, it builds a different line; it still blocks/wins before building | ☑ |

## Demo story (3–5 min)
1. Show History with the sample data and the per-player totals. *(test 15)*
2. Start Vs Computer and play normal moves, pointing out the status bar and "CPU is thinking…". *(1, 2, 19)*
3. Move 7: the board turns yellow and the status says it's my Choice Turn, so I delete a CPU piece. Try deleting my own piece to show the error. *(4, 5)*
4. Play a planned series of moves that sets up a fork. On its Choice Turn, the CPU deletes my Most Crucial Piece. *(9)*
5. Close the app mid-game, reopen, and keep playing. *(16)*
6. Finish the game. Show it in History, filter by my name, review its moves, show the updated totals. *(11, 13, 14)*
