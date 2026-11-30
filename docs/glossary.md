# Glossary
<!-- Your project's own words, agreed once so you and Claude mean the same thing. Claude adds terms
during /grill-me. Format:

**Term**: one or two sentences saying what it IS.
_Avoid_: other words that mean the same thing (so we always use one name).
-->

**Board**: the 4×4 grid of squares for one game. Each square is empty, X, or O.
_Avoid_: grid, field.

**Move**: one symbol placed on one square (row and column) by one player. A game's move history is the list of its moves in order.
_Avoid_: turn (a turn is *whose* move it is), play.

**Mode**: how a game is played: two players on one computer ("Two Player") or against the computer ("Vs Computer").
_Avoid_: type, setting.

**Choice Turn**: a turn where a player may EITHER place a piece as normal OR delete one of the opponent's pieces from the Board (not both). Recorded in the move history.
_Avoid_: delete turn, steal turn, bonus turn.

**Game Code** (stretch goal): a short text code made from a saved game's Moves. Entering it rebuilds that game up to the move before it was won.
_Avoid_: seed (fine for explaining it, but use one name in code).

**Line**: one of the 10 ways to win on the Board: 4 rows, 4 columns, 2 diagonals.
_Avoid_: row (unless it's actually a row), path.

**Forced Delete**: a Choice Turn where the Board is full, so the player has no empty square and must delete an opponent's piece. The game shows a message telling them so (D6, D24).
_Avoid_: must-delete turn.

**Threat**: a Line with 3 of one player's pieces and the 4th square empty. That player wins next placement unless stopped.
_Avoid_: danger, almost-win.

**Open Line**: a Line with zero of the opponent's pieces, so it can still be won by placing.
_Avoid_: clear line, free line.

**Most Crucial Piece**: the opponent piece that sits in the most of that opponent's Open Lines. The computer deletes this one.
_Avoid_: key piece, best piece.

**Current Game**: the one game on the Board right now. Autosaved after every move.
_Avoid_: active game, open game.

**Unfinished Game**: a game that was left before anyone won or drew, because New Game was started. Kept in the Unfinished Games list. Not counted in totals unless it is resumed and finished.
_Avoid_: abandoned game, saved game, paused game.
