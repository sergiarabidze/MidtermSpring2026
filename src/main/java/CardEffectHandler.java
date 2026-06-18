import java.util.Random;

public class CardEffectHandler {
    private final GameState state;
    private final GameOutput output;
    private final Random random;

    public CardEffectHandler(GameState state, GameOutput output, Random random) {
        this.state = state;
        this.output = output;
        this.random = random;
    }

    public void apply(String card) {
        String rank = CardRules.rank(card);
        switch (rank) {
            case "SKIP":
                skipNextPlayer();
                break;
            case "REVERSE":
                reverseDirection();
                break;
            case "DRAW_TWO":
                drawForNextPlayer(2, "draws two.");
                break;
            case "WILD_DRAW_FOUR":
                drawForNextPlayer(4, "draws four.");
                break;
            default:
                state.advanceTurn();
                break;
        }
    }

    private void skipNextPlayer() {
        state.advanceTurn();
        state.advanceTurn();
    }

    private void reverseDirection() {
        state.reverseDirection();
        if (state.playerCount() == 2) {
            state.advanceTurn();
            state.advanceTurn();
        } else {
            state.advanceTurn();
        }
    }

    private void drawForNextPlayer(int count, String message) {
        state.advanceTurn();
        int target = state.currentPlayer();
        state.drawCards(target, count, random);
        output.line(state.playerName(target) + " " + message);
        GameLogger.cardDrawn(state.playerName(target), count);
        state.advanceTurn();
    }
}
