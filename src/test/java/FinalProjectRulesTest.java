import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinalProjectRulesTest {

    @Test
    void classicDeckHas108CardsAndExpectedComposition() {
        ArrayList<String> deck = DeckFactory.createOrderedDeck();
        assertEquals(108, deck.size());
        assertEquals(1, count(deck, "R0"));
        assertEquals(2, count(deck, "R1"));
        assertEquals(2, count(deck, "Y9"));
        assertEquals(2, count(deck, "GS"));
        assertEquals(2, count(deck, "BR"));
        assertEquals(2, count(deck, "R+2"));
        assertEquals(4, count(deck, "W"));
        assertEquals(4, count(deck, "W4"));
    }

    @Test
    void legalPlayCoversColorNumberActionWildAndIllegalCases() {
        assertTrue(Rules.isLegal("R7", "R3", ""));
        assertTrue(Rules.isLegal("G5", "R5", ""));
        assertTrue(Rules.isLegal("BS", "YS", ""));
        assertTrue(Rules.isLegal("W", "R3", ""));
        assertTrue(Rules.isLegal("W4", "G9", ""));
        assertTrue(Rules.isLegal("B1", "W", "B"));
        assertFalse(Rules.isLegal("B7", "R3", ""));
        assertFalse(Rules.isLegal("R7", "W", "B"));
    }

    @Test
    void skipReverseDrawTwoWildAndWildDrawFourApplyInTurnFlow() {
        GameState skipState = preparedThreePlayerState("RS", "R9", "R1");
        runOneTurn(skipState, new ScriptedDecisionProvider());
        assertEquals(2, skipState.currentPlayer());

        GameState reverseState = preparedThreePlayerState("RR", "R9", "R1");
        runOneTurn(reverseState, new ScriptedDecisionProvider());
        assertEquals(-1, reverseState.direction());
        assertEquals(2, reverseState.currentPlayer());

        GameState drawTwoState = preparedThreePlayerState("R+2", "R9", "R1");
        drawTwoState.addToDeck("G1");
        drawTwoState.addToDeck("G2");
        runOneTurn(drawTwoState, new ScriptedDecisionProvider());
        assertEquals(9, drawTwoState.hand(1).size());
        assertEquals(2, drawTwoState.currentPlayer());

        ScriptedDecisionProvider wildDecision = new ScriptedDecisionProvider();
        wildDecision.addCardChoice(0);
        wildDecision.addColor("G");
        GameState wildState = preparedThreePlayerState("W", "R9", "R1");
        runOneTurn(wildState, wildDecision);
        assertEquals("G", wildState.calledColor());
        assertTrue(Rules.isLegal("G5", wildState.upCard(), wildState.calledColor()));
        assertEquals(1, wildState.currentPlayer());

        ScriptedDecisionProvider wildFourDecision = new ScriptedDecisionProvider();
        wildFourDecision.addCardChoice(0);
        wildFourDecision.addColor("B");
        GameState wildFourState = preparedThreePlayerState("W4", "R9", "R1");
        wildFourState.addToDeck("G1");
        wildFourState.addToDeck("G2");
        wildFourState.addToDeck("G3");
        wildFourState.addToDeck("G4");
        runOneTurn(wildFourState, wildFourDecision);
        assertEquals("B", wildFourState.calledColor());
        assertEquals(11, wildFourState.hand(1).size());
        assertEquals(2, wildFourState.currentPlayer());
    }

    @Test
    void drawPassAndImmediateDrawnCardPlayAreSupported() {
        GameState playDrawn = preparedThreePlayerState("B2", "B3", "R1");
        playDrawn.addToDeck("R7");
        ScriptedDecisionProvider playDrawnDecision = new ScriptedDecisionProvider();
        playDrawnDecision.addCardChoice(-1);
        playDrawnDecision.addDrawnChoice(true);
        runOneTurn(playDrawn, playDrawnDecision);
        assertEquals("R7", playDrawn.upCard());
        assertEquals(2, playDrawn.hand(0).size());
        assertEquals(1, playDrawn.currentPlayer());

        GameState passDrawn = preparedThreePlayerState("B2", "B3", "R1");
        passDrawn.addToDeck("R7");
        ScriptedDecisionProvider passDecision = new ScriptedDecisionProvider();
        passDecision.addCardChoice(-1);
        passDecision.addDrawnChoice(false);
        runOneTurn(passDrawn, passDecision);
        assertEquals("R1", passDrawn.upCard());
        assertEquals(3, passDrawn.hand(0).size());
        assertEquals(1, passDrawn.currentPlayer());
    }

    @Test
    void unoMissPenaltyDrawsTwoCards() {
        GameState state = preparedThreePlayerState("R3", "B2", "R1");
        state.addToDeck("G1");
        state.addToDeck("G2");
        ScriptedDecisionProvider decisions = new ScriptedDecisionProvider();
        decisions.addCardChoice(0);
        decisions.addUnoCall(false);
        runOneTurn(state, decisions);
        assertEquals(3, state.hand(0).size());
        assertEquals(1, state.currentPlayer());
    }

    @Test
    void scoringAndTargetScoreFlowAreSupported() {
        GameState state = new GameState();
        state.setupPlayers(3, false);
        state.hand(0).clear();
        state.hand(1).clear();
        state.hand(2).clear();
        state.hand(1).add("W4");
        state.hand(2).add("R+2");
        state.finishRound(0);
        assertEquals(70, state.score(0));
        assertEquals(0, state.leadingPlayerIndex());
        assertTrue(state.hasScoreAtLeast(40));
    }

    @Test
    void targetScoreModeStopsAfterTargetIsReached() {
        PrintStream previousOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output));
            Main.main(new String[]{"--bots", "3", "--games", "5", "--target-score", "40", "--quiet", "--seed", "1", "--no-save"});
        } finally {
            System.setOut(previousOut);
        }
        String text = output.toString();
        assertTrue(text.contains("Target score: 40"));
        assertTrue(text.contains("rounds played: 1"));
        assertTrue(text.contains("Final winner: Bot3"));
    }

    private static int count(ArrayList<String> deck, String card) {
        int count = 0;
        for (String item : deck) {
            if (item.equals(card)) {
                count++;
            }
        }
        return count;
    }

    private static GameState preparedThreePlayerState(String firstCard, String secondCard, String upCard) {
        GameState state = new GameState();
        state.setupPlayers(3, false);
        for (int i = 0; i < state.playerCount(); i++) {
            state.hand(i).clear();
        }
        state.hand(0).add(firstCard);
        state.hand(0).add(secondCard);
        state.hand(1).add("B1");
        state.hand(1).add("B2");
        state.hand(1).add("B3");
        state.hand(1).add("B4");
        state.hand(1).add("B5");
        state.hand(1).add("B6");
        state.hand(1).add("B7");
        state.hand(2).add("G1");
        state.hand(2).add("G2");
        state.hand(2).add("G3");
        state.setUpCard(upCard);
        state.setCalledColor("");
        state.setCurrentPlayer(0);
        state.clearDeckAndDiscard();
        return state;
    }

    private static void runOneTurn(GameState state, ScriptedDecisionProvider decisions) {
        GameEngine engine = new GameEngine(state, decisions, new SilentGameOutput(), new Random(1), 20);
        engine.executeOneTurn();
    }
}
