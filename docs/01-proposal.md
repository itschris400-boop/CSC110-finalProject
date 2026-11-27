# Project Proposal

**Name:** Christopher Le
**Project:** Arcade Game (Tic-tac-toe)
**App name:** Tic-Tac-No
**Repo link:** https://github.com/itschris400-boop/CSC110-finalProject

## My idea in two sentences
Tic-Tac-No is a 4 by 4 tic-tac-toe game where you win by getting 4 of your symbols in a row, either vertically,
horizontally, or diagonally. You can play against a friend or the computer, and every few turns a player gets to
choose to delete one of the other side's pieces instead of placing their own.

## My twist / theme
After 3 rounds of normal tic-tac-toe (6 pieces on the board), the player gets a turn where they can choose to either
delete a piece from the computer or put one down themselves. After that, the rounds continue as normal until the
third turn after the player's choice turn, when the computer gets the same choice. The computer weighs the two
options according to its current circumstance in the game: whether it would be closer to winning if it deleted a
piece or placed a piece. If the player is about to win with 4 in a row, deleting the piece that is most crucial to
the player's victory is one of its options. This goes on until either the computer or the player has won.

## Requirements checklist
Official Arcade Game (tic-tac-toe) requirements:
- [ ] Correct rules and visible game state: legal moves, alternating turns, row/column/diagonal wins, and draws
- [ ] Two modes: two local players AND a computer opponent that makes legal moves
- [ ] Restart without deleting past results
- [ ] Record of completed games: player names, mode, result, and move history
- [ ] Filter results by player or mode
- [ ] Review a past game's moves
- [ ] Calculated win/draw/loss totals, counting each completed game once
- [ ] Save and reopen the unfinished game and past results, with everything needed to resume the next move
- [ ] Reject bad input with clear messages (e.g. clicking a taken square, deleting your own piece)

## The 60-second demo I imagine
I play a game against the computer and show the mechanics: placing pieces on the 4×4 board, then the twist where I
delete one of the computer's pieces and later the computer deletes one of mine. Then I show how the game ends and
the end game results (who won and the win/draw/loss totals). To finish, I quit in the middle of a game, reopen the
app and resume it, then filter the game history by player.

## One stretch goal (if time allows)
Each saved game gets a code attached to it, like a Minecraft seed for a specific board. Entering the code in a
special field creates a new game that is exactly the same as the saved game, so you can continue it from the last
move before the computer or player won.

(The "recently completed games" list showing who won, "Player" or "CPU", is part of the required game record, so it
is in the main plan, not the stretch goal.)

## My biggest worry
The feasibility of this project and how long it will take. I'm also worried about bugs and how to make the game
save itself.

## Open questions (settle in /project-plan)
- How exactly does the computer decide between deleting and placing? (Write it as an ordered list of checks.)
- Draws: since pieces get deleted, the board may never fill up. What counts as a draw? (For example, a move limit.)
- In Two Player mode, how does the delete twist work for each player?
- After the first two deletes, does the pattern keep repeating every 3 turns?
