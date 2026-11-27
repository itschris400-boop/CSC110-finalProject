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
