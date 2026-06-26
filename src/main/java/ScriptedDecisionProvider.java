import java.util.ArrayList;

public class ScriptedDecisionProvider implements PlayerDecisionProvider {
    private final ArrayList<Integer> cardChoices = new ArrayList<Integer>();
    private final ArrayList<Boolean> drawnChoices = new ArrayList<Boolean>();
    private final ArrayList<String> colors = new ArrayList<String>();
    private final ArrayList<Boolean> unoCalls = new ArrayList<Boolean>();

    public void addCardChoice(int choice) {
        cardChoices.add(choice);
    }

    public void addDrawnChoice(boolean playDrawn) {
        drawnChoices.add(playDrawn);
    }

    public void addColor(String color) {
        colors.add(color);
    }

    public void addUnoCall(boolean callUno) {
        unoCalls.add(callUno);
    }

    public int chooseCard(GameState state, int playerIndex) {
        if (cardChoices.isEmpty()) {
            return BotStrategy.chooseBotCard(state.hand(playerIndex), state.upCard(), state.calledColor());
        }
        return cardChoices.remove(0);
    }

    public boolean shouldPlayDrawnCard(GameState state, int playerIndex, String drawnCard) {
        if (drawnChoices.isEmpty()) {
            return true;
        }
        return drawnChoices.remove(0);
    }

    public String chooseColor(GameState state, int playerIndex) {
        if (colors.isEmpty()) {
            return BotStrategy.chooseBotColor(state.hand(playerIndex));
        }
        return colors.remove(0);
    }

    public boolean shouldCallUno(GameState state, int playerIndex, String playedCard) {
        if (unoCalls.isEmpty()) {
            return true;
        }
        return unoCalls.remove(0);
    }
}