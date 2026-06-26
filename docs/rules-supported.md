# Supported UNO Rules

This project implements an UNO-like ruleset based on the local final project rules reference.

## Implemented Rules

### Deck Composition

Implemented.

The deck has 108 cards:

- four colors: red, yellow, green, blue
- one `0` card in each color
- two cards for each number `1-9` in each color
- two `Skip` cards in each color
- two `Reverse` cards in each color
- two `Draw Two` cards in each color
- four `Wild` cards
- four `Wild Draw Four` cards

Card codes used by the CLI:

- red/yellow/green/blue: `R`, `Y`, `G`, `B`
- numbers: `R5`, `Y0`, `G9`
- Skip: `RS`, `YS`, `GS`, `BS`
- Reverse: `RR`, `YR`, `GR`, `BR`
- Draw Two: `R+2`, `Y+2`, `G+2`, `B+2`
- Wild: `W`
- Wild Draw Four: `W4`

### Legal Play Validation

Implemented.

A card is legal when it matches by color, number, or action type, or when it is `W` / `W4`.
After a wild card is played, the called color controls future color matching.

### Skip

Implemented.

The next player loses their turn.

### Reverse

Implemented.

Direction changes. In a two-player game, Reverse is treated consistently as a Skip-like effect.

### Draw Two

Implemented.

The next player draws two cards and loses their turn.

### Wild

Implemented.

The player chooses/calls the active color. Bots choose the color they hold most.

### Wild Draw Four

Implemented.

The player chooses/calls the active color. The next player draws four cards and loses their turn.

### Draw And Pass

Implemented.

When a player draws, the drawn card may be played immediately if legal. Human players are asked whether to play it. Bots play a legal drawn card automatically. A player may pass after drawing.

### UNO Call And Missed-UNO Penalty

Implemented with a simplified timing rule.

When a played card leaves a player with one card, the game checks whether UNO is called immediately. Bots call UNO automatically. Human players are prompted. A missed UNO call causes a two-card penalty.

### Round End And Scoring

Implemented.

A round ends when a player has no cards left. The winner receives points for cards remaining in other players' hands:

- number cards: face value
- Skip / Reverse / Draw Two: 20
- Wild / Wild Draw Four: 50

### Multi-Round Target Score

Implemented.

Use `--target-score N` with `--games N` to run multiple rounds until a player reaches the target score or the maximum round count is reached.

Example:

```bash
java -jar target/uno-cli-1.0.0.jar --bots 3 --games 20 --target-score 500
```

## Simplifications

- No Wild Draw Four challenge rule.
- No Draw Two or Wild Draw Four stacking.
- Text-only CLI.
- Simple bot strategy.
- Starting Wild / Wild Draw Four cards are redrawn into the discard pile until a non-wild starting card is found.