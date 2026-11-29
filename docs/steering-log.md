# Steering Log
<!-- How YOU directed Claude. /checkpoint drafts an entry at the end of each task and asks you to correct it.
Be honest and specific. The best entries show a moment you changed Claude's direction.
You'll use these in your write-up and slides. Template:

## <date> — <task>
- **Goal:**
- **What I asked for:**
- **How I steered / corrected Claude:** (rejected an idea, caught a bug, asked for simpler code, gave an example...)
- **What I learned:**
- **Next:**
-->

## 2026-11-26 — Project proposal
- **Goal:** Pick my project and write docs/01-proposal.md.
- **What I asked for:** I wanted to make a Tetris-like arcade game, and asked what to think about when naming my app.
- **How I steered / corrected Claude:**
  - Claude said a Tetris-style game isn't allowed (it's a commercial game and isn't Snake or tic-tac-toe).
    I switched to my own version of tic-tac-toe: a 4×4 board where you need 4 in a row ("Tic-Tac-No").
  - Claude recommended starting with a random computer opponent. I chose the smarter computer
    (win / block / random) for the main plan instead.
  - I designed the twist myself: every few turns, a player can delete an opponent's piece.
  - Claude wrote the twist as a forced delete turn. I corrected it: on that turn a player CHOOSES to
    either place or delete, and the computer weighs which option gets it closer to winning.
  - I picked my own stretch goal: a Game Code (like a Minecraft seed) that rebuilds a saved game.
- **What I learned:** The project rules limit what I can build (no copies of commercial games). A vague idea
  like "the computer weighs its options" has to become an ordered list of if/else checks. My twist means
  draws need their own rule, since the board may never fill up.
- **Next:** /project-plan (settle the draw rule, the computer's order of checks, and how Choice Turns work in Two Player mode).

## 2026-11-27 — Project plan
- **Goal:** Turn my proposal into docs/02-project-plan.md and settle the rules my proposal left open.
- **What I asked for:** A plan covering every official requirement, with Must/Should/Could priorities,
  a build order, and a test checklist.
- **How I steered / corrected Claude:**
  - Claude suggested a 40-move cap or "all lines blocked" as the draw rule. I rejected both: a draw is
    only when nobody can win AND nobody can delete, which became "board full on a normal turn."
  - I asked for an on-screen sign when the board fills up right before a Choice Turn (Forced Delete).
  - I wrote the computer's ordered list of checks myself. Claude pointed out it never deleted, so we
    added a delete step for forks (the player has 2+ threats) and for Forced Deletes.
  - I asked Claude to explain "most crucial piece" as a counting loop in CSC110 terms, and what "extend" means.
  - I questioned Claude's claim that the Must computer steps "use the twist." Claude admitted they
    barely do, so the fork-delete step moved from Should to Must.
  - I added a Clear Data option and a "?" button that shows the name rules.
- **What I learned:** "No possible way to win" has to become something code can check. Finding the
  most crucial piece uses the find-the-maximum loop pattern. Only completed games count toward totals.
- **Next:** /class-design.

## 2026-11-29 — Class design
- **Goal:** Design my classes and write docs/03-class-design.md.
- **What I asked for:** A list of classes and what each one stores and does, plus a class diagram, then
  answers to the open design questions.
- **How I steered / corrected Claude:**
  - Claude's plan threw away a game if New Game was clicked mid-game. I changed that: those games are
    saved in a new "Unfinished Games" list instead of being deleted.
  - I then decided Unfinished Games can be resumed, and once finished they count in totals.
  - I renamed the History list to `historyCompletedGames` and reordered totals to Wins / Losses / Draws.
  - I kept "human is always X" but added choosing your own symbol as a stretch goal next to Game Codes.
  - I asked Claude to explain its recommendations (returning an error String instead of true/false,
    and whether replaying moves costs more computing power) before I accepted them.
  - Claude offered Clear Data as "everything" or "completed only". I came up with letting the player choose
    completed, unfinished, or both, asked Claude to grill me on it, and wrote my own confirm messages.
  - I explained GameManager back to Claude twice. Claude corrected me: GameManager decides WHEN `Game` and
    `ComputerPlayer` act, not HOW, and the UI may read data but every change must go through GameManager.
- **What I learned:** One owner per rule: each rule lives in exactly one class. GameManager is the single
  doorway for changes, which is what makes sure each finished game is counted once. Moving a game
  between lists (not copying it) keeps it in one place.
- **Next:** /ui-prototype.
