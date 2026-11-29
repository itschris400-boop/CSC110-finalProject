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
