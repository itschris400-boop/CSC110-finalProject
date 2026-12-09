# Demo Script (about 3 minutes)

**The story:** Sam likes tic-tac-toe but finds it too easy. Sam wants to play the computer on a bigger board with a
twist, and keep track of their record.

**Reset before the demo** (so it starts the same every time):
1. Move your own saved games out of the way (this keeps them; it doesn't delete them):
   `mv data/tictacno-save.txt ~/Desktop/my-tictacno-games.txt`
2. `bash run.sh`. With no save file, the app loads `data/sample-save.txt`: Sam has 1 win, and there is
   an unfinished Sam vs CPU game on the board.
3. After class, put your games back: `mv ~/Desktop/my-tictacno-games.txt data/tictacno-save.txt`

| # | Click / do | Say (one sentence) | Requirement shown |
|---|---|---|---|
| 1 | **History** tab → point at the **Totals** table | "This is Sam: right now Sam has 1 win, 0 losses and 0 draws." | Summary / totals |
| 2 | **Game** tab | "The app saved Sam's last game automatically, so after closing and reopening, the board is still here." | Save / load |
| 3 | **New Game** → type `CPU` as X's name, pick Vs Computer, OK | "Only the computer can be called CPU, so the app rejects that name with a clear message." | **Error case 1** (bad input) |
| 4 | Change the name to `Sam` → OK | "The old game doesn't vanish. It moves to Unfinished Games, so every game is in exactly one place." | Add / state change |
| 5 | Click any square | "Watch the status bar: 'CPU is thinking…', then the computer moves." | Main feature |
| 6 | Click a square that's already taken | "You can't play on a taken square, and it's still my turn." | **Error case 2** |
| 7 | Put 3 X's in a line with the 4th square open | "The computer isn't random: it wins if it can, and otherwise it blocks my line." | Computer opponent |
| 8 | Move 7: the board turns yellow. Click one of **your own X's** | "Move 7 is my Choice Turn, so I can place or delete, but only my opponent's pieces." | Twist + error case |
| 9 | Click one of the **CPU's O's** | "So I delete the computer's most useful piece instead." | Twist (delete) |
| 10 | Keep playing (move 10 is the CPU's Choice Turn) until someone wins or it's a draw | "Every 3rd move after 7 is a Choice Turn, and on its own Choice Turn the computer can delete my piece if I have two threats." | Game result |
| 11 | **History** → Player filter `Sam`, Mode `Vs Computer` | "Filters narrow the list down to just Sam's games against the computer." | Filter / search |
| 12 | Pick the new game → **Review** | "Every move is saved in order, including the delete." | Move record |
| 13 | Point at **Totals** again | "Sam's record changed from 1-0-0. Totals are worked out fresh from the finished games, not stored." | **Total changing** |

## Backup plan
- If the app freezes or won't start: switch to the screenshot slide (`docs/images/screenshot.png`) and talk through
  the same story.
- If the game goes differently than planned (for example the CPU wins early), that's fine. Say "the computer
  blocked/won, that's the strategy working," then go on to History at step 11.
- If the board looks wrong after the reset, close the app, check that `data/tictacno-save.txt` is gone, and run
  `bash run.sh` again.
