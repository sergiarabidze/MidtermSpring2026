public interface PlayerDecisionProvider {
    int chooseCard(GameState state, int playerIndex);

    boolean shouldPlayDrawnCard(GameState state, int playerIndex, String drawnCard);

    String chooseColor(GameState state, int playerIndex);

    boolean shouldCallUno(GameState state, int playerIndex, String playedCard);
}