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

## 2026-11-30 — UI prototype
- **Goal:** Build a clickable HTML prototype, click through it, and write docs/04-ui-prototype.md.
- **What I asked for:** A prototype of all screens, then several rounds of changes as I played it.
- **How I steered / corrected Claude:**
  - I chose errors in red in the status bar for 8 seconds, with the window title copying the status bar
    (but not errors). (D17)
  - Claude recommended a separate History window. I chose a tab instead and asked Claude to grill me on
    why it recommended something else. Claude admitted it was mostly because the class design already
    said HistoryWindow. (D18)
  - I wrote my own New Game confirm messages. (D19)
  - I picked a 1-second CPU "thinking" pause, asked whether it broke the project rules, and added test 19
    (clicking during the pause). (D20)
  - I asked Claude to explain "status bar" and "What I changed" in CSC110 terms, and what F and D numbers mean.
  - I tried a Forced Delete swap (D21), then rolled it back because it made the game too easy. Claude
    recommended removing Forced Delete completely (D23); I chose to keep the original D6 version because it
    shows the rules more clearly, and had Claude note it's redundant in case I want less code later. (D24)
  - Claude found that only X can ever get a Forced Delete, so I agreed the CPU's part is built only with
    F19, to avoid dead code. (D22)
  - I added the yellow Choice Turn board and a Quick Restart stretch goal (F21, D25).
  - I saved PROTO1, PROTO2, and PROTO3 to GitHub for safe keeping.
  - I caught that test 20's "same names" was unclear, that Clear Data → Both said "Delete 0 games", and
    noticed the demo story list didn't match the file (Claude had shortened it in chat). I changed
    the Choice Turn message to "PLAYERNAME's Choice Turn: place or delete · Move X". (D26)
  - I reported deleting my own piece in Two Player mode. Claude tested it and couldn't reproduce it;
    likely I clicked on the other player's Choice Turn (move 10).
- **What I learned:** A prototype is a cheap place to change my mind. Some rules sound good but make the game
  too easy. Counting pieces shows only X can ever get a Forced Delete. And I learned how to win my own game,
  which helps for the demo.
- **Next:** /build-feature (Board, Move, Game + the first Swing window).

## 2026-12-01 — Board and Move (build step 1)
- **Goal:** Build the Board (4×4 grid, 10 Lines, winner, full board) and Move classes, with tests.
- **What I asked for:** The next steps after the prototype, then /build-feature. I said "go" on Claude's
  plan to build Board + Move first (no UI yet) and asked for Main.java to be explained at the same time.
- **How I steered / corrected Claude:**
  - I ran /explain-it before any Board code existed; Claude pointed out there was nothing to explain yet,
    so I chose to build first and explain after.
  - I asked Claude to explain Board.lineCol with examples: whether it's a method in Board and which
    "else" the comment meant. Claude walked through Lines 2, 5, and 8 with tables.
  - I paused the quiz to check that my plan-design-prototype deliverable was really done and how to find
    the tag on GitHub, and asked what is due on Dec 6 (nothing official; it's my own plan's target).
  - I asked to be quizzed on Main.java before checkpointing. I questioned a suggested answer ("because
    it's static") and gave my own reasoning (EXIT_ON_CLOSE belongs to JFrame, beyond frame itself). Claude
    explained that this is what static means, and that "scope" is a different idea.
- **What I learned:** An if / else if / else chain runs only the first true branch, and the final else
  means "none of the above" (Line 9). lineRow + lineCol let one loop visit all 10 Lines. I worked out
  that Line 9 covers (0,3), (1,2), (2,1), (3,0). In Main.java, `new` only builds the window in memory;
  frame.setVisible(true) shows it. EXIT_ON_CLOSE is a constant (final, ALL_CAPS), and static means it
  belongs to the class, so I reach it with JFrame.EXIT_ON_CLOSE, like Board.SIZE.
- **Next:** /build-feature for Game (turn order, taken square, Choice Turn, delete, Forced Delete,
  win/draw).

## 2026-12-02 — Game class + first Swing window (F1)
- **Goal:** Build Game (turn order, taken square, win, draw, lock after the game ends) and the first
  real window: a 4×4 board and a status bar in Two Player mode.
- **What I asked for:** /build-feature. I said "go" on the plan to leave Choice Turns and deletes for F2,
  and asked to confirm that we build features little by little.
- **How I steered / corrected Claude:**
  - I changed the error display from 8 seconds to 4 seconds (D27, replacing part of D17).
  - I asked Claude to launch the app and repeat the manual tests, then ran it myself and reported
    all 3 passing, plus that the board locks after a draw too.
- **What I learned:** Game doesn't store whose turn it is. The move number is moves.size() + 1, and
  odd = X, even = O, so the turn can't get out of step with the board. A test should fail first
  (with a stub) to prove it checks something real. Changing a decision means a new line in decisions.md.
- **Next:** /build-feature F2 Choice Turns (yellow board, place-or-delete on 7, 10, 13…, Forced Delete,
  real draw rule + draw test).

## 2026-12-02 — Choice Turns + Forced Delete (F2)
- **Goal:** Build Choice Turns (place or delete on moves 7, 10, 13…), Forced Delete on a full board,
  the real Draw rule, and a yellow board on Choice Turns.
- **What I asked for:** /build-feature. I said "go" on the plan (3 tests first, then Game, then BoardPanel).
- **How I steered / corrected Claude:**
  - During manual testing, I found two messages cut off with "…": the move 8 delete error lost the last
    "3" of "13", and the Forced Delete message was cut off too. I asked for smaller text. Claude shrank
    the font from 15 to 13 and made long messages wrap onto a second line.
  - I asked Claude to show the Try it steps again and to relaunch the app when I forgot to test, then
    checked manual tests 4, 5, 6 and 8 myself.
- **What I learned:** At the end of a move, updateResult() calls isChoiceTurn() for the *next* move,
  because the move was already added to the list. A full board with a Choice Turn next is a Forced
  Delete, not a Draw. A click calls play(), which decides between place and delete.
- **Next:** /build-feature F3 Status bar (and try manual test 7, a Draw on a normal turn).

## 2026-12-03 — GameManager, New Game dialog, name rules (F3 + F4)
- **Goal:** Start Two Player games with real names through a new GameManager class and a New Game dialog
  with a confirm first (D19). F3 (status bar) was already done by F2, except "what the CPU just did",
  which moves to F5.
- **What I asked for:** /build-feature. I said "go" on the plan (3 name-rule tests, GameManager,
  NewGameDialog, New Game button).
- **How I steered / corrected Claude:**
  - Claude asked whether name checks should ignore capitals. I said yes, but "cpu" should be allowed.
  - Claude said "Feature done" before I had tried the app. I stopped it ("the feature's not done, I
    didn't try the app yet") and asked it to open the app.
  - After trying it, I changed the rule: "Sam" and "sam" must be allowed. Then I corrected a misstatement:
    only exactly "CPU" is rejected, and "cpu"/"Cpu" are allowed. Claude updated the tests, code and D28 each time.
  - I tested the final version in the app and reported everything working (manual test 17).
- **What I learned:** validateNames runs before the old game moves to unfinishedGames, so a bad name
  changes nothing. Swapping them would put the old game in two places at once (check first, then change).
  equals vs equalsIgnoreCase decides whether capitals matter.
- **Next:** /build-feature F5 Computer opponent (steps 6 → 2 → 4 → 3), plus the "CPU did…" status message.

## 2026-12-05 — Computer opponent (F5)
- **Goal:** Make Vs Computer playable: the CPU wins if it can, deletes the Most Crucial Piece on a fork
  (Choice Turn only), blocks a Threat, or else places randomly. A 1-second "CPU is thinking…" pause (D20).
- **What I asked for:** /build-feature. Claude proposed a plan with 3 tests (win, block, fork-delete).
- **How I steered / corrected Claude:**
  - Before saying go, I asked what "on a tie the first one found (scanning row by row, top-left first)"
    meant. Claude explained the tie rule and why it keeps the CPU predictable and testable. I kept it
    as-is, then said "go".
  - I asked Claude to launch the app, then tested it myself and reported everything working (manual tests 9, 10, 19).
- **What I learned:** In makeMove the win check must come before the block check, otherwise the CPU would
  block instead of taking a win (the takesTheWinningSquare test catches this). Only a *higher* count
  replaces "best so far", so ties go to the first piece found.
- **Next:** /build-feature F6 + F7: game record, and New Game keeping History.

## 2026-12-05 — History list + game record (F6 + F7)
- **Goal:** Keep finished games in a History list and make sure a game left mid-play goes to Unfinished
  Games, so each game is in exactly one place. F7 (game record) was already covered by `Game` (names,
  mode, result, moves).
- **What I asked for:** /build-feature. Claude suggested combining F6 and F7 because F7 was basically
  done. I agreed ("go") and asked whether combining partly done features is more efficient. Claude said
  yes when one is nearly done, but combined steps are harder to review.
- **How I steered / corrected Claude:**
  - After running the app, I reported that the CPU wasn't continuing its lines and asked Claude to rework
    its logic. Claude checked and found nothing was broken: step 5 (Extend, F5b) had never been built.
  - I asked whether F5b is a Must. It's a Should, so I decided to finish the Must features first and
    build F5b later.
- **What I learned:** In `recordIfFinished()`, the `!historyCompletedGames.contains(currentGame)` check
  stops the same game being added again on every click after a win, which would count one win several
  times in Totals.
- **Next:** /build-feature F8 History screen + filters. F5b later. When it's built, the open rule is
  whether the CPU needs at least 1 piece in a line before it extends (recommended) or always picks a line.

## 2026-12-05 — Autosave + load on startup (F11)
- **Goal:** Save every game to `data/` after every change and load it all back on startup; ship sample data
  so the instructor sees real history on first run.
- **What I asked for:** "How many features are left?", then /build-feature. Claude proposed F11 with two
  options for the sample file. I picked A (separate `data/sample-save.txt`; my own save file is git-ignored)
  and asked Claude to grill me on that choice.
- **How I steered / corrected Claude:**
  - In the grill I asked Claude to explain Q1 (getting the sample back) more clearly, and asked whether the
    sample's moves were swapped since it's the CPU's turn (they aren't: X has moved twice, O once).
  - I added a feature: a finished game's status bar now ends with "Game saved in History." (D30).
  - While testing I noticed the sample file had been renamed ("Tic-Tac-Toe Game Results.txt") and asked
    Claude to change it back before re-asking the test questions.
  - I ran the app and confirmed manual checks 1, 3 and 4 (CPU resumes, "Game saved in History.", empty
    board after restart) first. Then I asked Claude to open the save file and asked where to find it in
    Finder, so I could check check 2 myself (the finished game is saved once, as COMPLETED).
- **What I learned:** load() rebuilds each game by replaying its moves through place/delete, so the board,
  turn and result always agree, and a line with an illegal move gets rejected.
- **Next:** /build-feature F8 History screen + filters, then F9, F10, F12 before the Dec 7 feature freeze.

## 2026-12-06 — History screen + filters (F8)
- **Goal:** A History tab that lists completed and unfinished games, filtered by player name or by mode.
- **What I asked for:** "How many Must features are left?", then a time estimate per feature to check I could
  do 2 today and 2 tomorrow and still make the Dec 7 freeze. Then "go" on the F8 mini-plan.
- **How I steered / corrected Claude:**
  - I asked for the "No games match." message that Claude had only offered as an option.
  - I asked Claude to launch the app and give me a checklist of what to test. I ran all 7 checks and
    reported the results.
  - I questioned whether a game should only move to Unfinished when a new game is actually created. Claude
    confirmed this was intentional (D10, D19: every game is in exactly one place).
  - I asked to tick manual tests 11 and 12. Claude ticked 11 but kept 12 open, because its "totals
    unchanged" part can't be tested until F10.
- **What I learned:** I first thought the filter order changes the result. It doesn't: the second filter
  runs on the first filter's output, so only games that pass both are shown, in either order.
- **Next:** /build-feature F9 Move review, then F10 (recheck manual test 12) and F12.

## 2026-12-06 — Move review (F9)
- **Goal:** Pick a past game on the History tab and see its moves in order, deletes included.
- **What I asked for:** "go" on the F9 mini-plan (one file, `HistoryPanel`, no tests since it only displays
  data). I agreed the review should also work on the Unfinished list.
- **How I steered / corrected Claude:**
  - I asked Claude to launch the app and ask me the test questions again. I ran the checks: the review, the
    filter reset and the Unfinished list all worked.
  - I said the box was too wide. Claude narrowed it from 24 to 16 columns, then I asked for about 5 more
    (21), which looked right.
  - I asked what Claude meant by the "second problem" and whether it was about resuming. Claude explained
    that it happens during review: the bad code would read from the Completed list while Unfinished is
    shown. My Resume idea (F18) will need the same `shownGames` lookup.
- **What I learned:** The table and `shownGames` always hold the same games in the same order, so row *i* is
  game *i*. Using the manager's full list would give the wrong game after filtering, or the wrong list
  altogether on Unfinished.
- **Next:** /build-feature F10 Totals (recheck manual test 12), then F12 before the Dec 7 freeze.

## 2026-12-07 — Totals per player (F10)
- **Goal:** Show each player's Wins / Losses / Draws from completed games on the History tab.
- **What I asked for:** "yes" on the F10 mini-plan (new `PlayerTotals` class, `GameManager.getTotals()`, a
  Totals table in `HistoryPanel`, 3 tests).
- **How I steered / corrected Claude:**
  - I asked Claude to launch the app and give me a checklist. I worked through all 8 checks, including
    closing and reopening the app: the Totals matched exactly, so nothing double-counts.
  - I asked whether names from unfinished games being missing from Totals was a bug, and what check 7 was
    really testing. Claude explained this is intended: `getTotals()` only reads `historyCompletedGames`.
    That check also passed manual test 12.
  - I asked whether we had to finish tonight. Claude checked the deadlines: freeze is Dec 7, final is Dec 9,
    and F12 is the last Must item.
- **What I learned:** Totals are calculated from one source (the completed games) and never stored. Each game
  is in that list once and `getTotals()` starts from zero every time, so a game can't be counted twice, even
  after reopening the app.
- **Next:** /build-feature F12 (clear messages) before the freeze.

## 2026-12-07 — Clear messages (F12)
- **Goal:** Finish F12, the last Must feature, before the Dec 7 freeze.
- **What I asked for:** "go" on the mini-plan. Claude found that every F12 message was already built and
  tested except "There is no piece there to delete.", and added one test for it
  (`deletingAnEmptySquareIsRejected`). No app code changed.
- **How I steered / corrected Claude:**
  - I asked whether clicking an empty square now shows "no piece to delete" and whether Claude had added that
    code. Claude said no: a click on an empty square always places (`Game.play`), and that message is only a
    safety check inside `Game.delete()`. I decided to keep the game working as it is (D4: place or delete
    on a Choice Turn).
- **What I learned:** A test can check a model method directly, even a path no click in the app can reach.
  The test passed straight away because the rule already existed from F2. It locks in that rule rather than
  proving new code works.
- **Next:** All Must features are done. Next, Should items: F14 "?" name-rules button or F15 highlight the
  winning squares.

## 2026-12-08 — Computer step 5: Extend (F5b)
- **Goal:** First Should feature after the freeze. The CPU builds its best Open Line instead of placing randomly.
- **What I asked for:** "go" on the mini-plan. I accepted Claude's suggested rules: ties go to the first Line
  found, and the CPU places on the first empty square in that Line. Claude added `ComputerPlayer.findExtendSquare`
  plus 2 tests (`extendsOpenLineWithMostCpuPieces`, `ignoresLinesWithPlayerPieces`). Claude's first version of the
  second test was wrong: two O's also lined up on a diagonal. Claude fixed the test, not the code.
- **How I steered / corrected Claude:**
  - I asked Claude to show the actual method code in the chat and explain it in CSC110 terms.
  - On the Check yourself question I said "don't tell me the answer" and asked for a visual. Claude gave a board
    diagram and a table tracing the loop line by line, then hints instead of answers.
  - When the hints weren't clear, I asked "what exactly is being asked?" Claude broke Part 2 into two small steps.
  - I asked Claude to open the app and give me checks. I ran all 6 and everything worked. Claude added manual
    test #21.
  - I asked for the best-so-far loop again, more simply. Claude used a "tallest person in a line" comparison.
- **What I learned:** The "best so far" pattern: start at "nothing found" (`bestLine = -1`, `bestCount = 0`),
  replace only when something is strictly better (`>`), and read the winner after the loop. Using `>` means ties
  go to the first line. Starting `bestCount` at 0 means a line needs at least one CPU piece; otherwise the method
  returns -1 and the CPU places randomly.
- **Next:** Another Should item: F14 "?" name-rules button, or F15 highlight the winning squares.

## 2026-12-09 — Final write-up, concept map top 3, README
- **Goal:** Finish the final write-up (Sections 2–5), the concept-map top 3, and the README before the deadline.
- **What I asked for:** What to do next, how long it would take, and a plan to fit 2 hours tonight.
- **How I steered / corrected Claude:**
  - I set a 2-hour limit. Claude made a timed plan that checkpoints before the slides, as a safety net.
  - I picked my own 3 steering moments (forced delete → Choice Turns, a smarter computer, a History tab) and
    wrote what Claude suggested, what I changed and why, and what happened.
  - When Claude's Section 3 questions weren't clear, I asked it to re-ask them by saying exactly what was
    required, and to explain Move's constructor and the private `moves` field first. I asked whether `moves`
    and `Move(...)` are different things.
  - When Claude's feedback was confusing, I asked which answer the mistakes were in.
  - I chose F14 ("?" name rules) and F18 (Resume Unfinished Game) for "What's next."
- **What I learned:** `Move(...)` is a constructor that builds one Move object; `moves` is Game's private
  `ArrayList` that holds many of them. `new` creates an object from a class. When a square is clicked, the work
  passes through BoardPanel → GameManager → Game → Board, and a new Move is created. Claude corrected me on these:
  I had said "Board class" instead of Board object, called methods "objects," and said "class variables"
  instead of fields.
- **Next:** /demo-prep, then slides as a PDF in `docs/`, then a final checkpoint.

## 2026-12-09 — Demo prep: demo script, slide content, slide deck
- **Goal:** Get ready for today's demo: a practice script, slide content, the deck itself, and the PDF.
- **What I asked for:** /demo-prep, then "let's make the slides first and then do the Q&A practice."
- **How I steered / corrected Claude:**
  - Claude started the Q&A practice right after writing the slide content. I changed the order: build the
    actual slides first, then practice Q&A.
  - I kept the same 3 steering moments as my write-up (Choice Turns, smarter computer, History tab), so the
    slides and write-up agree.
  - I chose to have Claude shorten my own write-up Sections 3 and 4 for the "Connecting it to class" and
    "What I learned" slides, fixing grammar only, instead of writing new answers.
  - I asked whether the PDF upload was really required before doing it. Claude showed me where the outline
    and rubric ask for it.
- **What I learned:** The PDF counts toward the slide-deck grade, and it goes in both `docs/` and Canvas.
  Reusing my write-up keeps what I say in the demo consistent with what I hand in.
- **Next:** Q&A practice (6 questions), practice out loud with a timer, and upload the PDF to Canvas.
