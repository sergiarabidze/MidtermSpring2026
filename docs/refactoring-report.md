# Refactoring Report

## What behavior was characterized before refactoring?

Before refactoring, characterization checks were used to document the existing behavior of the UNO game. The checks covered:

* Legal play matching by color, number, and action type
* Wild and wild draw four legality
* Called color behavior after wild cards
* Illegal plays
* Card point values
* Bot card priority
* Bot color selection
* Hand display format
* Score accumulation
* Edge cases around action cards and called colors

The original characterization suite passed before refactoring. After the later refactorings and added regression tests, the test suite now passes 70 characterization checks.

## What were the worst design problems?

The original implementation had several design problems:

1. **Too much responsibility in `Main.java`.**
   `Main` owned game state, deck setup, turn control, console input/output, card effects, scoring, and win detection.

2. **Global mutable state.**
   Important game data such as the deck, discard pile, hands, current player, direction, up card, and called color were stored as static fields.

3. **Game loop was difficult to test.**
   The turn loop was inside `Main.playGame()`, which made it hard to test full turn execution without running the whole console program.

4. **Card effects were inline.**
   Skip, reverse, draw two, and wild draw four behavior were handled directly inside the main turn loop.

5. **Console I/O was coupled to game rules.**
   Human input and printed output were mixed with rule execution, which made automated testing harder.

6. **Limited integration-level testing.**
   The earlier tests mostly checked individual rules and bot choices, but not full game completion or full action-card turn execution.

7. **Bot-only game could hit the safety limit.**
   A deterministic bot-only smoke run reached the 3000-turn safety limit with zero scores, meaning the game could fail to complete.

## Which refactorings were performed?

The following refactorings were performed:

### Extracted `GameState`

Mutable game data was moved out of static fields in `Main.java` into a new `GameState` class.

`GameState` now owns:

* players
* hands
* deck
* discard pile
* current player index
* direction
* up card
* called color
* game scores

This reduces global state and makes the game easier to pass into tests.

### Extracted `GameEngine`

The main game loop was moved out of `Main.playGame()` into a new `GameEngine` class.

`GameEngine` now controls:

* round setup
* turn execution
* drawing cards
* applying player decisions
* checking for round completion
* score calculation
* turn advancement

`Main.java` now mainly handles command-line setup and delegates gameplay to the engine.

### Extracted `CardEffectHandler`

Action-card behavior was moved out of the main loop into `CardEffectHandler`.

It handles:

* skip
* reverse
* draw two
* wild draw four

This makes the game loop simpler and keeps card-effect logic in one place.

### Extracted deck creation

Deck setup was moved into `DeckFactory`, so deck construction no longer lives directly in `Main.java`.

### Separated player decisions from game rules

A `PlayerDecisionProvider` interface was added so the engine does not need to know whether a player is human, bot, or scripted for tests.

Implemented decision providers include:

* `ConsolePlayerDecisionProvider`
* `ScriptedDecisionProvider`

This makes turn behavior testable without console input.

### Separated output from game rules

A `GameOutput` interface was added so the engine does not print directly to the console.

Implemented outputs include:

* `ConsoleGameOutput`
* `SilentGameOutput`

This allows tests and quiet bot runs to execute without unwanted terminal output.

### Improved bot strategy

The bot strategy was updated so bots correctly consider legal reverse cards. This fixes the bot-only safety-limit issue found during evaluation.

### Added full-game and action-card tests

Additional characterization checks were added for:

* skip effect
* reverse effect
* draw two effect
* wild draw four effect
* invalid input behavior
* full bot-game completion regression

The test suite now passes 70/70 checks.

## What behavior was intentionally preserved?

The refactoring preserved the existing gameplay behavior:

* Legal card matching still follows the same color, number, action, and wild-card rules.
* Humans can still type `draw`.
* Invalid card choices are rejected.
* Illegal card attempts are handled without corrupting game state.
* Bots still use the intended priority order.
* Bots still choose the color most represented in their hand.
* Scores are still calculated from opponents' remaining cards.
* The deck still reshuffles from the discard pile when needed.
* The `--quiet` flag still suppresses non-score output.
* The `--seed` flag still produces deterministic runs.

## What bug was fixed?

The evaluator found that a bot-only smoke run could reach the safety limit with zero scores.

This was investigated and fixed. The issue was that bot strategy did not properly consider all legal action cards, especially reverse cards. After the fix, the deterministic bot-only run completes successfully.

Example verification command:

```bash
bash scripts/run.sh --bots 3 --games 1 --quiet --seed 1
```

Expected result:

```text
Final scores:
Bot1: 0
Bot2: 0
Bot3: 57
```

## What tests were added?

The test suite was expanded from 56 checks to 70 checks.

New tests include:

* deterministic full-game completion regression
* skip card execution through the engine
* reverse card execution through the engine
* draw two execution through the engine
* wild draw four execution through the engine
* invalid input behavior through the engine

These tests cover more than isolated helper methods. They verify actual turn execution through the refactored game engine.

## What risks remain?

The main known risks are now smaller:

* The card-effect handler still uses simple branching internally for different action cards.
* More deterministic full-game tests with many seeds could be added.
* More edge cases could be tested, such as draw-pile exhaustion and two-player reverse behavior.
* The architecture is improved, but not fully strategy-pattern based for every card type.

However, the main evaluator concerns were addressed: state was moved out of `Main`, the turn loop was extracted, card effects were separated, console I/O was separated from rule execution, the bot-only safety-limit bug was fixed, and direct tests were added for action cards and full game completion.
