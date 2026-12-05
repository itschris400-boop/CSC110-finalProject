# Decisions
<!-- Claude adds entries during /grill-me and planning. Only the "why did you do it that way?" decisions.
Newest at the bottom. Template:

## D<number>: <short title>
**Decided:** what we chose.
**Why:** the reason, in 1-2 sentences.
**Other options:** what we didn't pick (optional).
-->

## D1: 4×4 board, 4 in a row to win
**Decided:** Tic-Tac-No uses a 4×4 grid. A player wins with 4 of their symbols in a row, column, or diagonal. A full board with no winner is a draw.
**Why:** It's my own twist on tic-tac-toe but keeps the same official rules (legal moves, alternating turns, row/column/diagonal wins, draws).
**Other options:** Classic 3×3 tic-tac-toe; Snake (harder state, more movement rules).

## D2: Computer opponent wins, blocks, or picks randomly
**Decided:** In computer mode, the computer takes a winning square if it has one, otherwise blocks the player's winning square, otherwise picks a random empty square. Build the random version first, then add win/block.
**Why:** Random legal moves meet the requirement; win/block makes the game more fun and is only a few extra loops.
**Other options:** Random only.

## D3: The "No" twist: Choice Turns (place or delete)
**Decided:** After 3 rounds (6 pieces on the board), the player gets a Choice Turn: either delete one of the computer's pieces or place a piece as normal. Three turns later, the computer gets the same choice and picks whichever option brings it closer to winning (for example, deleting the player's most crucial piece when the player is about to get 4 in a row). Play continues until someone gets 4 in a row. Exact timing and the draw rule get settled in /project-plan.
**Why:** It's what makes Tic-Tac-No mine instead of a plain bigger tic-tac-toe, and it reuses the same board and win-check rules.
**Other options:** 4×4 board only; custom theme/symbols.

## D4: Choice Turns repeat every 3rd move from move 7
**Decided:** Move 7 is the first Choice Turn, then every 3rd move after it (7, 10, 13, 16...) until someone wins or the game is a draw. Because 3 is odd, Choice Turns alternate between X and O automatically. Same rule in Two Player and Vs Computer mode.
**Why:** One simple rule (`moveNumber >= 7` and `(moveNumber - 7) % 3 == 0`) covers both modes and both players fairly.
**Other options:** Only one Choice Turn each per game.

## D5: Win/draw/loss totals per player name, plus Clear Data
**Decided:** Totals are counted per player name ("CPU" counts as a name). The app also has a Clear Data option to erase saved results.
**Why:** Per-name totals fit the "filter by player" requirement and work the same in both modes; Clear Data lets me reset for testing and demos.
**Other options:** Overall totals only (X wins / O wins / draws).

## D6: Draw = board full on a normal turn; full board on a Choice Turn forces a delete
**Decided:** The game is a draw when the board is full (no winner) and it is a normal turn, so the player can neither place nor delete. If the board is full on a Choice Turn, that player (or the computer) must delete a piece, and the game shows a clear message saying so (e.g. "Board full: you must delete one of the opponent's pieces"). No move cap.
**Why:** A draw should mean "no legal way to keep playing." Choice Turns come every 3 moves, so a delete can almost always reopen a line; only a full board on a normal turn is truly stuck. This keeps the game easy to learn but deep.
**Other options:** Draw when all 10 lines are blocked; a 40-move safety cap.

## D7: The computer's ordered list of checks (replaces D2)
**Decided:** Every computer turn, it goes down this list and does the first check that is true:
1. Forced Delete (board full on a Choice Turn) → delete the player's most crucial piece.
2. CPU has 3 in a line + empty 4th → place there (win).
3. Choice Turn only: player has 2+ threats → delete the player's most crucial piece.
4. Player has a threat (3 in a line + empty 4th) → place there (block).
5. Extend: an open line (zero player pieces) has CPU pieces → place in the open line with the most CPU pieces.
6. Otherwise → place on a random empty square.
"Most crucial piece" = the player piece in the most lines that have player pieces and no CPU pieces; ties go to the first one found.
**Why:** The computer only deletes when deleting beats placing (a fork can't be blocked by one placement), so it uses the twist smartly without being unfair. Each check is one small, testable method.
**Other options:** Always delete when the player threatens; never delete except when forced; random only.

## D8: Player name rules, with a "?" help button
**Decided:** A name is rejected (with a clear message) if it is blank, the same as the other player's name, "CPU" in Two Player mode, or contains `|`. A "?" button next to the name fields shows these rules.
**Why:** Blank or duplicate names break per-name totals, "CPU" would mix human and computer results, and `|` would break the save file's field separator. The "?" button tells players the rules before they make a mistake.

## D9: Autosave after every move; abandoned games are not recorded; Clear Data keeps the current game
**Decided:** The unfinished game is saved after every move, so closing and reopening resumes it exactly. Starting a New Game mid-game asks "Abandon this game?"; an abandoned game is not added to past results. Clear Data (after "Are you sure?") erases past results and totals only, not the unfinished game.
**Why:** Autosave means nothing is lost if the app closes, and only completed games should count toward totals ("count each completed game once").
**Other options:** Manual Save button; Clear Data erasing everything.

## D10: Unfinished Games are kept, not deleted (replaces the "abandoned" part of D9)
**Decided:** If New Game is started while a game is still in progress, that game is moved into a separate **Unfinished Games** list instead of being thrown away. Unfinished Games are saved like History but are kept apart from completed games and do not count toward totals while unfinished. Autosave after every move (D9) stays the same.
**Why:** Nothing the players did is lost, and totals stay honest because only completed games count.
**Other options:** Delete the abandoned game (old D9).

## D11: Totals are shown as Wins / Losses / Draws
**Decided:** Per-player totals are shown in the order W / L / D.
**Why:** My preference: wins and losses side by side reads more naturally.

## D12: Unfinished Games can be resumed and then count in totals; History list is named historyCompletedGames
**Decided:** An Unfinished Game can be resumed. When it is finished, it moves from `unfinishedGames` into `historyCompletedGames` and counts in player totals, once, like any completed game. In code, the list of completed games is named `historyCompletedGames`.
**Why:** Players can come back to a game they left, and its result should count. Moving it (not copying it) between lists makes sure it is counted exactly once. The longer name makes it clear the list holds only completed games.
**Other options:** View-only Unfinished Games (no resume).

## D13: Resuming swaps games; Resume is a Should feature
**Decided:** Resuming an Unfinished Game makes it the Current Game. If the old Current Game has moves, it goes into `unfinishedGames` (the two swap places). Resume is a Should feature, built after the Dec 7 feature freeze if time allows. Unfinished Games are shown as a second list in the History window, with the same filters and move review.
**Why:** No game is ever thrown away (D10), and all Must features come first. One shared window reuses the filter and review code.
**Other options:** Resume only when no game is in progress; a separate Unfinished Games window.

## D14: Vs Computer, the human is X (choose-your-symbol is a stretch goal)
**Decided:** In Vs Computer mode the human is always X and moves first, so the CPU is O. Letting the human pick X or O is a Could (stretch) feature.
**Why:** Simpler to build and test, and the human gets the first Choice Turn (move 7).

## D15: Model methods return an error message String; games are saved as their move list
**Decided:** Methods like `place(row, col)` return `""` if the move worked, or an error message to show the player. A game is saved as its move list only; on load the moves are replayed onto an empty Board to rebuild it.
**Why:** One call gives the UI both "did it work?" and "what do I say?". Saving only the moves means the board and the move list can never disagree, and replay reuses tested code.
**Other options:** `boolean` return + `getLastError()`; saving all 16 squares too.

## D16: Clear Data lets the player choose what to erase (replaces the Clear Data part of D9)
**Decided:** One Clear Data button opens a choice: *Completed games*, *Unfinished games*, *Both*, or *Cancel*. Whole lists only. The confirm message names the count: *Completed* → "Delete 5 completed games? Your Totals will reset & this can't be undone!"; *Unfinished* → "Delete 3 unfinished games? This can't be undone!"; *Both* → "Delete these games? (3 Unfinished; 5 Completed) This can't be undone!" The Current Game is never erased. If an Unfinished Game is resumed and finished after a clear, it counts in the new totals like any completed game. Deleting one chosen game is a stretch goal (F20).
**Why:** The player can reset totals without losing games they might come back to (or the other way round). Naming the count makes them stop and check.
**Other options:** Clear everything at once (old D9); separate Clear buttons; deleting single games now.

## D17: Status bar shows errors in red for 8 seconds; the window title copies the status bar
**Decided:** Errors appear in the status bar in red text. After 8 seconds the status bar goes back to the normal turn message (whose turn it is, plus "Choice Turn!" when it is one). Draw and Forced Delete messages also appear in the status bar when they happen. The window title always shows the same text as the status bar, **except errors**: during an error the title keeps the last normal message.
**Why:** The player always sees the game state in one place, and an error can't get stuck on the screen. The title stays useful, e.g. when the window is in the background.
**Other options:** a pop-up box for errors; a separate error line under the status bar; errors that stay until the next click.

## D18: History is a tab in the main window (replaces the separate HistoryWindow)
**Decided:** The main window has two tabs: **Game** and **History**. The History tab has a Completed / Unfinished switch, filters, Totals, Move Review, Resume, and Clear Data. Resuming a game switches to the Game tab automatically. `HistoryWindow` (a `JFrame`) becomes `HistoryPanel` (a `JPanel`).
**Why:** One window feels like one app, nothing gets lost behind other windows, and the History tab reloads whenever it's opened, so it's never out of date. It's easy to show in the demo.
**Other options:** a separate History window (can see the board at the same time); three tabs with Unfinished Games as its own tab.

## D19: New Game asks to confirm first
**Decided:** The New Game button is on the Game tab, above the board. When there's no game in progress, it asks "Create new game?". During a game in progress, it asks "Are you sure? Current game will be saved to unfinished games." Yes → the New Game dialog opens. No → nothing changes.
**Why:** It stops the player from leaving a game by accident, and it says where the old game goes.
**Other options:** no confirm; a New Game button in a top bar visible on every tab.

## D20: The CPU "thinks" for 1 second before it moves
**Decided:** In Vs Computer, after the player's move the status bar says "CPU is thinking…" and the CPU moves 1 second later (a Swing Timer in `BoardPanel`, marked `// BEYOND CSC110:`). Board clicks do nothing while the CPU is thinking. If the player switches tabs during the pause, the CPU still moves. If the app opens (or a game is resumed) on the CPU's turn, the CPU moves after the same 1-second pause. The model doesn't change: the timer just calls `manager.playComputerTurn()`.
**Why:** It feels more like playing a person, and the player can see their own move before the CPU answers.
**Other options:** the CPU moves instantly (simpler, nothing to guard).

## D21: Forced Delete is a swap (updates D6 and step 1 of D7)
**Decided:** On a Forced Delete the player clicks an opponent's piece, and their own piece replaces it, all in one move. It's recorded as a third Move action, `Move.REPLACE` (`R` in the save file). If the swap doesn't make 4 in a line, the board is full on a normal turn, so the game is a draw. The CPU uses its existing logic: first a swap that wins (`findCompletingSquare(board, "O", "X")`, the same method as win/block with a different `target`), otherwise the player's Most Crucial Piece. On every Choice Turn the board turns light yellow.
**Why:** Before this, a Forced Delete changed nothing: the deleted piece went straight back, and the game was a draw. Now it's a real last chance to win. A third action keeps Move Review truthful ("X replaced O at row 2, col 3"), and reusing `findCompletingSquare` keeps the CPU's decisions consistent.
**Other options:** remove Forced Delete entirely (a full board is always a draw); record the swap as a plain Delete (Move Review would be misleading); a separate `findWinningSwap` method.

## D22: The CPU's Forced Delete swap is built only with F19
**Decided:** A Forced Delete can only happen on an odd move (7, 13, 19…), and odd moves are always X. In Vs Computer the CPU is O unless F19 (choose X or O) is built. So Computer step 1, the swap from D21, is built and tested together with F19. If F19 is cut, step 1 is skipped. The player's swap (D21) is built now as part of F2.
**Why:** Code that can never run is dead code (against the project rules) and one more thing to explain. Tying it to F19 keeps the project flexible: nothing is lost if F19 is cut, and the plan is ready if it's built.
**Other options:** build step 1 now anyway, so it would sit unused until F19.

## D23: No Forced Delete. A full board is always a draw (rolls back the swap in D21, replaces D6's Forced Delete and D22)
**Decided:** The Forced Delete swap is removed. When the board is full with no winner, the game is a **Draw**, even if the next move would be a Choice Turn. There is no Forced Delete at all, so `Game.isForcedDelete()`, `Move.REPLACE`, the `R` save code, the "Board full: …" error, and Computer step 1 are all gone. D22 no longer applies, so F19 is just "choose X or O" again. The yellow Choice Turn board from D21 **stays**.
**Why:** The swap made the game too easy: it handed X a free last chance to win. Going back to the old D6 Forced Delete doesn't help either. X deletes an O, O can only put it back on the same square, and the game is a draw two moves later with the same board. Calling it a draw right away gives the same result with less code, fewer rules to explain, and fewer tests.
**Other options:** keep the swap (D21); go back to D6 exactly (two pointless moves, then a draw).

## D24: Back to the D6 Forced Delete (replaces D23)
**Decided:** As in D6: if the board is full on a Choice Turn, it's a **Forced Delete**. A message says the player must delete, and placing is blocked. The opponent can then only put a piece back on the emptied square, and the game ends in a draw on the next normal turn. The yellow Choice Turn board (D21) stays. D22 still applies: a Forced Delete only happens on X's turns, so the CPU's step 1 is built only with F19.
**Why:** It shows clearly how the game's rules fit together. The player sees a Forced Delete happen instead of the game silently ending.
**Future simplification (noted on purpose):** this Forced Delete always ends in the same board and a draw two moves later. To make the code smaller later, switch to D23: a full board is always a draw. That removes `Game.isForcedDelete()`, one error message, one check in `Game.place`, test 8's Forced Delete part, and CPU step 1.
**Other options:** D23 (no Forced Delete); D21 (swap, too easy).

## D25: Quick Restart (stretch goal F21)
**Decided:** A Restart button on the Game tab replaces the Current Game with a fresh one: same names, same mode, empty board. The thrown-away game goes into **neither** History nor Unfinished Games, so it never counts in Totals. It asks "Restart this game? It won't be saved anywhere and won't count in Totals." first (same idea as D19). If the Current Game is already finished, it's already in History and stays there: Restart just starts a rematch. A resumed Unfinished Game that gets restarted is gone for good, and the confirm warns about that. Model: `GameManager.restartCurrentGame()`. Could priority, built after every Must and Should.
**Why:** A quick do-over without cluttering History or Unfinished Games, or changing anyone's Totals.
**Other options:** no confirm (one misclick loses a game); Restart that also saves the old game to Unfinished (that's what New Game already does).

## D26: Prototype round-2 fixes: Choice Turn wording and an empty Clear Data
**Decided:** On a Choice Turn the status bar says "PLAYERNAME's Choice Turn: place or delete · Move X" (e.g. "Sam's Choice Turn: place or delete · Move 7"). If both lists are empty and the player picks Clear Data → *Both*, it says "There's nothing to delete." instead of "Delete these games? (0 Unfinished; 0 Completed)…".
**Why:** The name up front makes it obvious whose Choice Turn it is, which matters in Two Player mode where both players share one mouse. Asking to delete 0 games is confusing.
**Other options:** the old wording "Choice Turn! Sam (X): place a piece or delete one of O's".

## D27: Errors show for 4 seconds, not 8
**Decided:** Red error messages stay in the status bar for 4 seconds, then the normal turn message comes back. This replaces the "8 seconds" in D17; the rest of D17 is unchanged.
**Why:** The student asked for a shorter error display while building F1.
**Other options:** keep 8 seconds (D17).

## D28: Name checks and capital letters
**Decided:** Names are compared **exactly**, capitals included. "Sam" and "sam" are two different players, and both are allowed. Only the exact name "CPU" (all capitals) is rejected in Two Player mode; "cpu", "Cpu", etc. are allowed. Spaces at the start and end of a name are trimmed.
**Why:** The student decided after trying the app that capitals make a name different. The computer is always written exactly "CPU", so only that exact name could be mixed up with it in Totals.
**Other options:** ignore capitals for duplicates ("Sam" = "sam", the first version of this decision); reject "cpu" in any capitals (tried briefly, then dropped).

## D29: Ship a separate sample save file
**Decided:** The project ships `data/sample-save.txt` (5 example games). When the app starts, it loads `data/tictacno-save.txt` if that file exists. If not (for example, on the instructor's first download), it loads the sample instead. The first autosave then creates `tictacno-save.txt`, and from then on that file is used. `tictacno-save.txt` is in `.gitignore`, so the student's own test games never get committed.
**Why:** The instructor sees real history the first time they run the app, and the student's commits don't change every time they play a game.
**Other options:** commit `tictacno-save.txt` itself (simpler, but every game played shows up as a change in Git).

## D30: Saving rules confirmed while grilling F11
**Decided:**
- To get the sample games back (for example before the demo), delete `data/tictacno-save.txt` and start the app. There's no button for this.
- A finished Current Game is saved only once, as COMPLETED. After a restart the board is empty. To make it clear the game was kept, the status bar for a finished game adds "Game saved in History." (e.g. "Sam (X) wins! Game saved in History.").
- The sample's Current Game is waiting on the CPU, so the CPU moves about 1 second after the first launch. This shows that a loaded game carries on.
- If `tictacno-save.txt` exists but is empty or broken, nothing loads and the sample is **not** used.
**Why:** No extra code two days before feature freeze. Saving a game twice could count it twice in Totals. And if emptying everything with Clear Data (F13) brought the sample back on the next start, that would be confusing.
**Other options:** a "Load sample games" button; keep the finished board after a restart; fall back to the sample whenever nothing loads.
