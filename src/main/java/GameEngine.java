import java.util.ArrayList;
import java.util.Random;

public class GameEngine {
    public static final int DEFAULT_SAFETY_LIMIT = 3000;

    private final GameState state;
    private final PlayerDecisionProvider decisions;
    private final GameOutput output;
    private final Random random;
    private final CardEffectHandler effects;
    private final int safetyLimit;

    public GameEngine(GameState state,
                      PlayerDecisionProvider decisions,
                      GameOutput output,
                      Random random) {
        this(state, decisions, output, random, DEFAULT_SAFETY_LIMIT);
    }

    public GameEngine(GameState state,
                      PlayerDecisionProvider decisions,
                      GameOutput output,
                      Random random,
                      int safetyLimit) {
        this.state = state;
        this.decisions = decisions;
        this.output = output;
        this.random = random;
        this.effects = new CardEffectHandler(state, output, random);
        this.safetyLimit = safetyLimit;
    }

    public GameResult playNewRound() {
        state.startRound(random);
        return playPreparedRound();
    }

    public GameResult playPreparedRound() {
        while (!state.hasWinner() && state.turnsTaken() < safetyLimit) {
            executeOneTurn();
        }
        if (!state.hasWinner()) {
            state.markSafetyLimitReached();
            output.line("Game stopped at safety limit.");
            GameLogger.roundEnd("none", 0, state.turnsTaken());
        }
        return new GameResult(state.winner(), state.lastRoundPoints(), state.turnsTaken(), state.safetyLimitReached());
    }

    public void executeOneTurn() {
        state.incrementTurnsTaken();
        int player = state.currentPlayer();
        String name = state.playerName(player);
        ArrayList<String> hand = state.hand(player);

        output.turnHeader(state, name, hand);
        GameLogger.playerTurn(name, hand.size(), state.upCard(), state.calledColor());

        int chosen = decisions.chooseCard(state, player);
        if (chosen == -1) {
            chosen = drawAndMaybeChooseDrawnCard(player, hand, name);
        }

        if (chosen < 0) {
            state.advanceTurn();
            return;
        }

        if (chosen >= hand.size()) {
            output.line(name + " selected an invalid index and draws a penalty card.");
            GameLogger.invalidInput(name + " selected card index " + chosen);
            state.drawCards(player, 1, random);
            GameLogger.cardDrawn(name, 1);
            state.advanceTurn();
            return;
        }

        String card = hand.get(chosen);
        if (!Rules.isLegal(card, state.upCard(), state.calledColor())) {
            output.line(name + " tried illegal card " + card + " and draws a penalty card.");
            GameLogger.invalidInput(name + " tried illegal card " + card);
            state.drawCards(player, 1, random);
            GameLogger.cardDrawn(name, 1);
            state.advanceTurn();
            return;
        }

        playCard(player, chosen, card);
    }

    private int drawAndMaybeChooseDrawnCard(int player, ArrayList<String> hand, String name) {
        String drawn = state.draw(random);
        if (drawn == null) {
            output.line(name + " cannot draw because the deck is empty.");
            return -1;
        }
        hand.add(drawn);
        output.line(name + " draws " + drawn);
        GameLogger.cardDrawn(name, 1);
        if (Rules.isLegal(drawn, state.upCard(), state.calledColor())
                && decisions.shouldPlayDrawnCard(state, player, drawn)) {
            return hand.size() - 1;
        }
        return -1;
    }

    private void playCard(int player, int chosen, String card) {
        String name = state.playerName(player);
        ArrayList<String> hand = state.hand(player);
        hand.remove(chosen);
        state.placeOnDiscard(state.upCard());
        state.setUpCard(card);
        state.setCalledColor("");
        output.line(name + " plays " + card);
        GameLogger.cardPlayed(name, card);

        if (CardRules.rank(card).equals("WILD") || CardRules.rank(card).equals("WILD_DRAW_FOUR")) {
            String called = decisions.chooseColor(state, player);
            state.setCalledColor(called);
            output.line(name + " calls " + called);
        }

        if (hand.size() == 1) {
            boolean calledUno = decisions.shouldCallUno(state, player, card);
            if (calledUno) {
                output.line(name + " says UNO!");
            } else {
                output.line(name + " missed UNO and draws two penalty cards.");
                GameLogger.invalidInput(name + " missed UNO call");
                state.drawCards(player, 2, random);
                GameLogger.cardDrawn(name, 2);
            }
        }

        if (hand.isEmpty()) {
            state.finishRound(player);
            output.line(name + " wins and scores " + state.lastRoundPoints());
            GameLogger.roundEnd(name, state.lastRoundPoints(), state.turnsTaken());
            return;
        }

        effects.apply(card);
    }
}