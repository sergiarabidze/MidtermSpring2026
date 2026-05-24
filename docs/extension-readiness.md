# Extension Readiness

## Which extension is best supported now?

**Adding a smarter bot strategy** is the extension best supported by
the current design.

BotStrategy is now a standalone class that receives upCard and
calledColor as parameters. It does not read global state and does not
interact with the console. A new strategy can be implemented by adding
methods to BotStrategy or by creating an alternative class alongside it
and switching which one Main calls.

## Where would that change be implemented?

The change would be entirely inside BotStrategy.java.

For example, a defensive strategy that avoids playing WILD cards unless
no other legal play exists already matches the current implementation.
A smarter strategy might:

- Track which colors opponents have played most often and call the color
  least useful to the next player after a wild.
- Prefer playing high-point cards early to reduce hand value if another
  player is close to winning.
- Hold DRAW_TWO cards until the next player has few cards remaining.

None of these changes would require touching Main, Rules, or CardRules.
The call site in Main is a single line:

    chosen = BotStrategy.chooseBotCard(hand, upCard, calledColor);

Swapping in a different strategy class or adding a strategy parameter
would require changing only that line and the method it calls.

## What still makes change difficult?

**Adding a new card type or rule variant** remains difficult. Card
effects (SKIP, REVERSE, DRAW_TWO, WILD_DRAW_FOUR) are handled by
if/else branches directly inside the playGame() loop in Main. Adding
a new effect requires editing that loop. There is no dispatch table,
no card effect interface, and no way to register a new effect without
modifying the game loop itself.

**Replacing or improving the CLI view** is partially easier but not
clean. The quiet flag and System.out.println calls are scattered
throughout playGame(). askHuman() and askColor() are still in Main.
A full view extraction would require threading a view object through
the game loop or introducing a shared output abstraction, both of which
would require significant changes to playGame().

**Testing the game loop** is still not possible without running the
full CLI. There are no seams in playGame() that allow a test to inject
a fake deck, observe output, or drive turns programmatically. Any
behavioral bug introduced in playGame() can only be caught by running
the game manually or through the existing bot smoke test.