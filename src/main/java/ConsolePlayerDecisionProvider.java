import java.util.Scanner;

public class ConsolePlayerDecisionProvider implements PlayerDecisionProvider {
    private final Scanner scanner;

    public ConsolePlayerDecisionProvider(Scanner scanner) {
        this.scanner = scanner;
    }

    public int chooseCard(GameState state, int playerIndex) {
        if (state.isHuman(playerIndex)) {
            return ConsoleInput.askHuman(scanner, state.hand(playerIndex), state.upCard(), state.calledColor());
        }
        return BotStrategy.chooseBotCard(state.hand(playerIndex), state.upCard(), state.calledColor());
    }

    public boolean shouldPlayDrawnCard(GameState state, int playerIndex, String drawnCard) {
        if (!state.isHuman(playerIndex)) {
            return true;
        }
        return ConsoleInput.askYesNo(scanner, "Play drawn card " + drawnCard + "? y/n: ");
    }

    public String chooseColor(GameState state, int playerIndex) {
        if (state.isHuman(playerIndex)) {
            return ConsoleInput.askColor(scanner);
        }
        return BotStrategy.chooseBotColor(state.hand(playerIndex));
    }

    public boolean shouldCallUno(GameState state, int playerIndex, String playedCard) {
        if (!state.isHuman(playerIndex)) {
            return true;
        }
        return ConsoleInput.askYesNo(scanner, "You have one card left. Call UNO? y/n: ");
    }
}