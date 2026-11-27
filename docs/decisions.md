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
