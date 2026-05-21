# Refactoring Report

## What behavior was characterized before refactoring?

Before any refactoring began, characterization checks were added to
document the current behavior of the system. The checks cover:

- Legal play matching by color (e.g. R2 on R9)
- Legal play matching by number (e.g. G9 on R9)
- Legal play matching by action type (e.g. skip on skip, reverse on reverse, draw two on draw two)
- Wild and W4 always being legal regardless of up card
- Called color matching after a wild or W4 is played
- Illegal plays (color mismatch, number mismatch, wrong called color)
- All card point values: number cards score face value, action cards score 20, wilds score 50
- Bot priority order: DRAW_TWO before SKIP, SKIP before NUMBER, NUMBER before WILD, -1 if no legal card
- Bot color selection: picks the color most represented in its hand
- Hand display format produced by join()
- Score accumulation from opponent hands
- Edge cases: number card does not match action card of same suffix letter,
  W4 legal on any up card, non-matching card illegal when calledColor is empty

All 56 checks passed before and after each refactoring step.

## What were the worst design problems?

The starting code had these problems, roughly in order of severity:

1. **Duplicated legality logic.** The same five-condition block appeared
   in three places: once in the game loop, and four times inside
   chooseBotCard(). A bug fix in one place would not propagate to the others.

2. **Mixed responsibilities in Main.** Card attribute logic (color, rank,
   number, points), legal-play rules, bot decision logic, console I/O, and
   game loop orchestration all lived in one class with no boundaries.

3. **Global mutable state.** upCard, calledColor, direction, currentPlayer,
   deck, discard, and hands are all static fields on Main. Any method can
   read or write any of them at any time.

4. **Bot strategy reading global state directly.** chooseBotCard() accessed
   upCard and calledColor as globals, making it impossible to test in
   isolation without mutating Main's fields.

5. **Characterization checks inside Main.** selfTest() and fail() lived
   in the same class as the game loop, mixing test scaffolding with
   production code.

## Which refactorings were performed?

All refactoring was done in four incremental steps, each of which left
the checks passing and the CLI working.

**Commit 1 — Expand characterization checks**
Expanded selfTest() from 9 checks to 56. Added coverage for all required
behaviors before any structural change was made.

**Commit 2 — Centralize legality checks**
Replaced the duplicated five-condition ok block in playGame() and the four
repeated inline checks in chooseBotCard() with direct calls to the existing
isLegal() method. One source of truth for legality.

**Commit 3 — Extract CardRules**
Moved color(), rank(), number(), and points() from Main into a new
CardRules class with static methods. Main and all other callers updated
to use CardRules.*.

**Commit 4 — Extract Rules and BotStrategy**
Moved isLegal() into Rules. Moved chooseBotCard() and chooseBotColor()
into BotStrategy. BotStrategy takes upCard and calledColor as parameters
instead of reading global state. selfTest() updated to call through the
extracted classes.

**Commit 5 — Extract CharacterizationChecks, add docs**
Moved selfTest() and fail() from Main into CharacterizationChecks.run().
Main delegates --self-test to CharacterizationChecks. Added this report
and the extension-readiness note.

## What behavior was intentionally preserved?

All existing gameplay behavior was preserved throughout:

- Humans can type "draw" even when they hold a legal card.
- An out-of-range index causes a penalty card and turn loss.
- An illegal card attempt causes a penalty card and turn loss.
- Bot players automatically play a drawn card if it is legal.
- All hands are visible in the terminal during play.
- Bots prioritize DRAW_TWO, then SKIP, then NUMBER, then WILD.
- Bots choose the color most represented in their hand after a wild.
- Scoring sums point values of all opponent hands when a player goes out.
- The deck reshuffles from the discard pile when exhausted.
- Games stop at a 3000-turn safety limit.
- The --quiet flag suppresses all non-score output.
- The --seed flag produces deterministic games.

## What risks remain?

- **Global state in Main.** upCard, calledColor, deck, discard, hands,
  currentPlayer, and direction are still static fields. Any method that
  touches them is implicitly coupled. CharacterizationChecks sets
  Main.upCard and Main.calledColor directly for bot priority tests,
  which is a sign this coupling is not fully resolved.

- **Game loop in Main.** playGame() is still a long method that owns
  deck management, card effect execution, turn advancement, scoring,
  and win detection. Extracting these concerns would require passing
  state explicitly, which risks introducing bugs.

- **Card effects inline.** The SKIP, REVERSE, DRAW_TWO, and
  WILD_DRAW_FOUR effect branches live directly in the game loop.
  Adding a new card type requires editing playGame().

- **Console I/O not fully separated.** askHuman() and askColor() still
  live in Main alongside the game loop. They are not extracted to a
  view class, so game logic and console prompts remain coupled.

- **No integration-level tests.** The characterization checks test
  individual methods. There are no tests that drive the full game loop
  and verify output, so a bug introduced inside playGame() could go
  undetected.