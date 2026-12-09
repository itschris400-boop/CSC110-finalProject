# Final Write-up: Tic-Tac-No

## 1. My app
Tic-Tac-No is a version of tic-tac-toe that uses a 4x4 grid and periodic Choice Turns on top of classic
tic-tac-toe winning logic (get 4 in a row to win). Choice Turns include the option to delete or place pieces, as you decide. It differs from tic-tac-toe by adding more complexity and
twists to the normal game. This game is for people who want a complex but rewarding experience: a familiar game
that is now more complex. I picked this project to understand how tic-tac-toe would be coded in Java and to add
more complexity to the traditional game.

## 2. How I built it
1. **Choice Turns instead of a forced delete.** Claude suggested that every few turns be a forced delete where
the player must delete. I made it a choice to either place or delete, for more flexibility and complexity in the
game. Because of this, gameplay feels more flexible and choices feel more deliberate to the player, rather than
following strict rules that make the game boring.
2. **A smarter computer instead of a random one.** Claude suggested a computer player that places pieces randomly.
I chose a smarter computer that places pieces according to a decision tree that focuses on winning first, then
blocking the player. A computer that uses strategy can teach the player that same strategy, and it fit my vision
for a complex computer player. Because of this, the game is challenging and worthwhile to play by oneself.
3. **A History tab instead of a separate window.** Claude suggested a separate History window. I chose a tab to
simplify the app's interface by keeping everything in one spot. Because of this, the game takes place in a
single window that keeps information better organized than multiple windows would.

## 3. Connecting it to class
- **Constructor:** A constructor in my code is my `Move()` constructor (`Move.java`). It sets the values right
away, so as soon as an object is built its values are ready for future use; without it, the values would never be
set and the code could break. A new Move object holds which player played it, the row and column it was played in,
and the action it was (place or delete).
- **Private field:** A private field in my code is `moves` in the `Game` class. It can only be changed by code
inside the Game class, so no other code can interfere with how moves are stored and played. The moves are stored
for history, show the current game's moves so far, and are required for reconstructing games when the app loads.
Because they are so important, it is best to keep them private.
- **Objects working together:** Game's constructor creates a new `Board` object and an empty `moves` list. When a
player clicks a square in the Swing window, the objects involved are `BoardPanel`, `GameManager`, `Game`, `Board`,
and `Move`. Game's methods add Move objects to the `moves` list only if the move (sent from the Swing window)
passes a legality check. If the move is legal, Game calls Move's constructor to create a new Move object, which is
then added to the list. The work is split into classes for more flexibility, and so the code doesn't turn into one
long, disorganized program.

## 4. What I learned
This project taught me the programming idea of storing values versus calculating them again. It's simpler to
calculate values again from source material (other values), but if a value is important and used a lot, storing it
is better. Working with Claude, it's very easy to get a product of some quality delivered quickly. Steering and
correcting decisions matters to keep the code within what you expect, because the code Claude writes can
sometimes have a mind of its own.

## 5. What's next
If I had another week, I would add my Should features, a "?" button that explains the name rules (F14) and
resuming an Unfinished Game (F18), and go into the code myself to make sure it makes decisions efficiently.
