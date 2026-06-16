import java.util.ArrayList;

public class ScriptedDecisionProvider implements PlayerDecisionProvider {
    private final ArrayList<Integer> cardChoices = new ArrayList<>();
    private final ArrayList<Boolean> drawnChoices = new ArrayList<>();
    private final ArrayList<String> colors = new ArrayList<>();

    public void addCardChoice(int choice) {
        cardChoices.add(choice);
    }

    public void addDrawnChoice(boolean playDrawn) {
        drawnChoices.add(playDrawn);
    }

    public void addColor(String color) {
        colors.add(color);
    }

    public int chooseCard(GameState state, int playerIndex) {
        if (cardChoices.isEmpty()) {
            return BotStrategy.chooseBotCard(state.hand(playerIndex), state.upCard(), state.calledColor());
        }
        return cardChoices.removeFirst();
    }

    public boolean shouldPlayDrawnCard(GameState state, int playerIndex, String drawnCard) {
        if (drawnChoices.isEmpty()) {
            return true;
        }
        return drawnChoices.removeFirst();
    }

    public String chooseColor(GameState state, int playerIndex) {
        if (colors.isEmpty()) {
            return BotStrategy.chooseBotColor(state.hand(playerIndex));
        }
        return colors.removeFirst();
    }
}