# Final Project Report

## Overview

This project continues the midterm UNO CLI and turns it into a more complete command-line UNO product. It preserves the Assignment 4 build/logging/Docker support and the Assignment 5 H2/MyBatis persistence layer.

## Implemented UNO Rules

Implemented rule areas:

- correct 108-card UNO-style deck composition
- legal play validation by color, number, action type, and wild cards
- Skip
- Reverse
- Draw Two
- Wild
- Wild Draw Four
- draw/pass behavior with optional immediate play of the drawn card
- UNO call detection and missed-UNO two-card penalty
- round scoring
- multi-round target-score mode

Detailed rule behavior and simplifications are documented in `docs/rules-supported.md`.

## CLI Usage

Run a bot game:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 1 --quiet --seed 1
```

Run a human game:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 2 --human
```

Run a multi-round target-score game:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 20 --target-score 500
```

View saved game history from Assignment 5:

```bash
java -jar target/uno-cli-1.0.0.jar --history
java -jar target/uno-cli-1.0.0.jar --wins
java -jar target/uno-cli-1.0.0.jar --high-scores
```

## Architecture

The CLI is separated from the core rule execution:

- `Main` parses CLI arguments and coordinates game runs, target-score mode, and persistence.
- `GameState` owns players, hands, deck, discard pile, scores, current player, direction, and round state.
- `Rules` validates legal card plays.
- `CardRules` centralizes card rank, color, number, and point values.
- `DeckFactory` creates the UNO-style deck.
- `GameEngine` executes turns and draw/pass flow.
- `CardEffectHandler` handles Skip, Reverse, Draw Two, and Wild Draw Four effects.
- `PlayerDecisionProvider` separates human/bot/scripted choices from rule execution.
- `GameHistoryRepository` and `GameHistoryMapper` isolate database persistence.

This makes the rules testable without console input by using `ScriptedDecisionProvider` and `SilentGameOutput`.

## Tests Added

The test suite includes:

- `CharacterizationChecksTest`: runs the original midterm characterization checks through Maven.
- `GameHistoryRepositoryTest`: verifies H2/MyBatis persistence and required A5 reports using an isolated in-memory database.
- `FinalProjectRulesTest`: verifies final-project UNO rules, including deck composition, legal play validation, action cards, wild cards, draw/pass behavior, UNO penalty, scoring, and target-score mode.

Run all tests:

```bash
mvn test
```

## Build And Run

Build/package:

```bash
mvn package
```

Run the packaged jar:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 1 --quiet --seed 1
```

Build and run with Docker:

```bash
docker build -t uno-cli .
docker run --rm uno-cli --bots 3 --games 1 --quiet --seed 1
```

## Known Limitations

- No Wild Draw Four challenge rule.
- No draw-card stacking variant.
- Bot strategy is simple and deterministic based on current legal cards.
- CLI is text-only.
- Multi-round target mode depends on the configured maximum round count from `--games`.