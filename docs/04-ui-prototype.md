# UI Prototype
<!-- Filled with /ui-prototype. Due Mon Nov 30. -->

**Open the prototype:** `docs/prototype/index.html` (PROTO4, the submitted version).
Earlier drafts are kept for history: `PROTO1`–`PROTO3-unfinished-not-for-submission.html` (not for submission).

## Screens
One main window with two tabs, plus dialogs. It maps onto Swing as `MainWindow` (a `JFrame` with a `JTabbedPane`).

| Screen | What's on it | Requirements |
|---|---|---|
| **Game tab** (`BoardPanel`) | New Game and Restart buttons, the 4×4 board (light yellow on a Choice Turn), the status bar (whose turn, move number, Choice Turn, Forced Delete, result, what the CPU did, red errors). The window title copies the status bar. | Correct rules + visible game state; two modes; restart (F1–F5, F12, F15, F21) |
| **New Game dialog** (`NewGameDialog`) | Mode (Two Player / Vs Computer), X name, O name ("CPU" filled in for Vs Computer), "?" name rules, a red error line, Start / Cancel | Two modes; name validation (F4, F12, F14) |
| **History tab** (`HistoryPanel`) | Completed / Unfinished switch, Player and Mode filters, a game table, Move Review of the selected game, Totals (W/L/D), Resume, Clear Data | Record of games; filter; review moves; totals; save/reopen (F7–F10, F13, F18) |
| **Confirm boxes** (`JOptionPane`) | New Game confirm, Restart confirm, the Clear Data choice and its confirm | Restart without losing results (F6, F13, F21) |

## Navigation flow
- Game tab → **[New Game]** → "Create new game?" (or, mid-game, "Are you sure? Current game will be saved to unfinished games.") → **[Yes]** → New Game dialog → **[Start]** → Game tab with an empty board (an interrupted game goes to Unfinished)
- Game tab → **[Restart]** → "Restart this game? It won't be saved anywhere and won't count in Totals." → **[Yes]** → empty board, same two players and mode
- Game tab → click a square → the status bar updates → (Vs Computer) "CPU is thinking…" for 1 second → the CPU moves
- **History tab** → pick Completed or Unfinished → filter → click a game → Move Review shows its moves
- History tab → Unfinished → select a game → **[Resume]** → jumps to the Game tab with that game
- History tab → **[Clear Data]** → Completed / Unfinished / Both / Cancel → a confirm that names the count → lists cleared (the current game is never erased)

## Errors and messages
Errors show in the **status bar in red for 8 seconds**, then it goes back to the turn message. The window title never shows an error (D17). Name errors show in red inside the New Game dialog.
- Board: "That square is taken." · "You can only delete on a Choice Turn (moves 7, 10, 13...)." · "You can only delete your opponent's pieces." · "Board full: you must delete one of your opponent's pieces." · "The game is over."
- Names: "Names can't be blank." · "The two names must be different." · "\"CPU\" is only for the computer in Vs Computer mode." · "Names can't contain the | character."
- Status examples: "Sam's turn (X) · Move 5" · "Sam's Choice Turn: place or delete · Move 7" · "Board full: Sam (X) must delete one of O's pieces · Move 19" · "CPU is thinking…" · "CPU blocked you at row 2, col 3." · "Sam (X) wins!" · "Draw! The board is full."
- Clear Data: "Delete 5 completed games? Your Totals will reset & this can't be undone!" · "Delete 3 unfinished games? This can't be undone!" · "Delete these games? (3 Unfinished; 5 Completed) This can't be undone!" · "There's nothing to delete."

## Screenshots
![Game tab on a Choice Turn](images/prototype-game.png)
![History tab](images/prototype-history.png)

## What I found clicking through
<!-- Student's findings, in their words. Changes are recorded in docs/decisions.md (D17–D26). -->
- The most useful thing I found was how to win my own game. The game is hard, and it's supposed to be like that, but now that I know how to win I can show it off more easily in my demo.
- I wanted errors in the status bar in red for 8 seconds, with the window title following the status bar (but not errors). (D17)
- I wanted History as a tab instead of a separate window, and a confirm on New Game. (D18, D19)
- I wanted the CPU to "think" for 1 second, and clicks on the board to be blocked while it does. I added test 19 for this. (D20)
- I tried a Forced Delete "swap" (PROTO2), but it made the game too easy, so I rolled it back. Then I tried removing Forced Delete (PROTO3), but I went back to the original Forced Delete because it shows more clearly how the game's rules work. I noted that it's redundant, in case I want less code later. (D21, D23, D24)
- I added the yellow board on Choice Turns so they're easier to see. (D21)
- I added a Quick Restart stretch goal that doesn't save the game anywhere or count it in Totals. (F21, D25)
- Round 2: the Choice Turn message should say "PLAYERNAME's Choice Turn: place or delete · Move X", and Clear Data → Both with nothing saved should say "There's nothing to delete." (D26)
