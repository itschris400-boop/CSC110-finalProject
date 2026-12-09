# Tic-Tac-No

Tic-tac-toe on a 4×4 board with a twist: every few turns, a **Choice Turn** lets you place a piece *or* delete
one of your opponent's. Get 4 in a row to win. Play against a friend or a strategic computer opponent.

![Screenshot](docs/images/screenshot.png)

## How to run
Requires Java 21 or newer.
- **Windows:** double-click `run.bat`
- **Mac / Linux:** `bash run.sh`
- **Tests:** `test.bat` or `bash test.sh`

On first launch (no save file yet), sample games from `data/sample-save.txt` load so History and Totals have data.

## Features
- 4×4 board: X goes first, turns alternate, 4 in a row (across, down or diagonal) wins
- Choice Turns on moves 7, 10, 13…: place or delete (the board turns light yellow); Forced Delete when the board is full
- Two Player mode, or Vs Computer (win → delete a fork → block → extend its best line → random)
- Status bar shows whose turn it is, the move number, Choice Turns, what the computer just did, and the result
- New Game keeps past results; a game in progress moves to Unfinished Games
- History tab: filter completed games by player or mode, and review any game's moves in order
- Win / Loss / Draw totals per player
- Autosaves after every move to `data/` and reloads on startup
- Clear error messages for illegal moves and bad names

## Project documents
- [Proposal](docs/01-proposal.md) · [Plan](docs/02-project-plan.md) · [Class design](docs/03-class-design.md) · [UI prototype](docs/04-ui-prototype.md)
- [Final write-up](docs/final-writeup.md) · [Concept map](docs/concept-map.md) · [Steering log](docs/steering-log.md)

Built for CSC110 with Claude Code as a pair programmer.
