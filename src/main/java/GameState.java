import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameState {
    private final ArrayList<String> playerNames = new ArrayList<String>();
    private final ArrayList<Boolean> humanPlayers = new ArrayList<Boolean>();
    private final ArrayList<ArrayList<String>> hands = new ArrayList<ArrayList<String>>();
    private final ArrayList<String> deck = new ArrayList<String>();
    private final ArrayList<String> discard = new ArrayList<String>();
    private final int[] scores = new int[10];

    private int currentPlayer = 0;
    private int direction = 1;
    private String upCard = "";
    private String calledColor = "";
    private int winner = -1;
    private int lastRoundPoints = 0;
    private int turnsTaken = 0;
    private boolean safetyLimitReached = false;

    public void setupPlayers(int bots, boolean human) {
        playerNames.clear();
        humanPlayers.clear();
        hands.clear();
        resetScores();
        if (human) {
            addPlayer("You", true);
        }
        for (int i = 1; i <= bots; i++) {
            addPlayer("Bot" + i, false);
        }
    }

    private void resetScores() {
        for (int i = 0; i < scores.length; i++) {
            scores[i] = 0;
        }
    }

    public void addPlayer(String name, boolean human) {
        playerNames.add(name);
        humanPlayers.add(human);
        hands.add(new ArrayList<String>());
    }

    public void startRound(Random random) {
        deck.clear();
        deck.addAll(DeckFactory.createShuffledDeck(random));
        discard.clear();
        for (ArrayList<String> hand : hands) {
            hand.clear();
        }
        for (int i = 0; i < playerCount(); i++) {
            for (int j = 0; j < 7; j++) {
                String card = draw(random);
                if (card != null) {
                    hands.get(i).add(card);
                }
            }
        }
        upCard = draw(random);
        while (upCard != null && (upCard.equals("W") || upCard.equals("W4"))) {
            discard.add(upCard);
            upCard = draw(random);
        }
        if (upCard == null) {
            upCard = "R0";
        }
        calledColor = "";
        direction = 1;
        currentPlayer = random.nextInt(playerCount());
        winner = -1;
        lastRoundPoints = 0;
        turnsTaken = 0;
        safetyLimitReached = false;
    }

    public String draw(Random random) {
        if (deck.isEmpty() && !discard.isEmpty()) {
            deck.addAll(discard);
            discard.clear();
            Collections.shuffle(deck, random);
        }
        if (deck.isEmpty()) {
            return null;
        }
        return deck.remove(0);
    }

    public void drawCards(int playerIndex, int count, Random random) {
        for (int i = 0; i < count; i++) {
            String card = draw(random);
            if (card != null) {
                hand(playerIndex).add(card);
            }
        }
    }

    public void advanceTurn() {
        currentPlayer += direction;
        if (currentPlayer >= playerCount()) {
            currentPlayer = 0;
        }
        if (currentPlayer < 0) {
            currentPlayer = playerCount() - 1;
        }
    }

    public void reverseDirection() {
        direction = direction * -1;
    }

    public void placeOnDiscard(String card) {
        discard.add(card);
    }

    public void finishRound(int winnerIndex) {
        winner = winnerIndex;
        lastRoundPoints = scoreOpponentsHands(winnerIndex);
        scores[winnerIndex] += lastRoundPoints;
    }

    public int scoreOpponentsHands(int winnerIndex) {
        int points = 0;
        for (int i = 0; i < playerCount(); i++) {
            if (i != winnerIndex) {
                for (int j = 0; j < hands.get(i).size(); j++) {
                    points += CardRules.points(hands.get(i).get(j));
                }
            }
        }
        return points;
    }

    public int leadingPlayerIndex() {
        if (playerCount() == 0) {
            return -1;
        }
        int bestIndex = 0;
        int bestScore = scores[0];
        for (int i = 1; i < playerCount(); i++) {
            if (scores[i] > bestScore) {
                bestIndex = i;
                bestScore = scores[i];
            }
        }
        return bestIndex;
    }

    public int leadingScore() {
        int leader = leadingPlayerIndex();
        return leader >= 0 ? scores[leader] : 0;
    }

    public boolean hasScoreAtLeast(int targetScore) {
        return targetScore > 0 && leadingScore() >= targetScore;
    }

    public void incrementTurnsTaken() {
        turnsTaken++;
    }

    public void markSafetyLimitReached() {
        safetyLimitReached = true;
    }

    public int playerCount() {
        return playerNames.size();
    }

    public String playerName(int index) {
        return playerNames.get(index);
    }

    public boolean isHuman(int index) {
        return humanPlayers.get(index);
    }

    public ArrayList<String> hand(int index) {
        return hands.get(index);
    }

    public int currentPlayer() {
        return currentPlayer;
    }

    public void setCurrentPlayer(int currentPlayer) {
        this.currentPlayer = currentPlayer;
    }

    public int direction() {
        return direction;
    }

    public String upCard() {
        return upCard;
    }

    public void setUpCard(String upCard) {
        this.upCard = upCard;
    }

    public String calledColor() {
        return calledColor;
    }

    public void setCalledColor(String calledColor) {
        this.calledColor = calledColor;
    }

    public int score(int playerIndex) {
        return scores[playerIndex];
    }

    public int winner() {
        return winner;
    }

    public boolean hasWinner() {
        return winner >= 0;
    }

    public int lastRoundPoints() {
        return lastRoundPoints;
    }

    public int turnsTaken() {
        return turnsTaken;
    }

    public boolean safetyLimitReached() {
        return safetyLimitReached;
    }

    public int deckSize() {
        return deck.size();
    }

    public int discardSize() {
        return discard.size();
    }

    public void clearDeckAndDiscard() {
        deck.clear();
        discard.clear();
    }

    public void addToDeck(String card) {
        deck.add(card);
    }

    public void addToDiscard(String card) {
        discard.add(card);
    }

    public static String formatHand(List<String> cards) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < cards.size(); i++) {
            if (i > 0) {
                out.append(" ");
            }
            out.append(i).append(":").append(cards.get(i));
        }
        return out.toString();
    }
}