import java.util.ArrayList;
import java.util.Random;

public class CharacterizationChecks {
    private static int passed = 0;
    private static int total = 0;

    public static void run() {
        passed = 0;
        total = 0;

        checkCardRules();
        checkLegalRules();
        checkBotStrategy();
        checkFormattingAndScoring();
        checkActionEffectsThroughEngine();
        checkInvalidInputThroughEngine();
        checkFullGameCompletionRegression();

        System.out.println("Passed " + passed + "/" + total + " characterization checks.");
        if (passed < total) {
            throw new RuntimeException((total - passed) + " check(s) failed.");
        }
    }

    private static void checkCardRules() {
        expect(CardRules.color("R5").equals("R"), "color: R5 should be R");
        expect(CardRules.color("Y3").equals("Y"), "color: Y3 should be Y");
        expect(CardRules.color("G+2").equals("G"), "color: G+2 should be G");
        expect(CardRules.color("BS").equals("B"), "color: BS should be B");
        expect(CardRules.color("W").isEmpty(), "color: W should be empty");
        expect(CardRules.color("W4").isEmpty(), "color: W4 should be empty");

        expect(CardRules.rank("R5").equals("NUMBER"), "rank: R5 should be NUMBER");
        expect(CardRules.rank("G0").equals("NUMBER"), "rank: G0 should be NUMBER");
        expect(CardRules.rank("YS").equals("SKIP"), "rank: YS should be SKIP");
        expect(CardRules.rank("BR").equals("REVERSE"), "rank: BR should be REVERSE");
        expect(CardRules.rank("G+2").equals("DRAW_TWO"), "rank: G+2 should be DRAW_TWO");
        expect(CardRules.rank("W").equals("WILD"), "rank: W should be WILD");
        expect(CardRules.rank("W4").equals("WILD_DRAW_FOUR"), "rank: W4 should be WILD_DRAW_FOUR");

        expect(CardRules.number("R5") == 5, "number: R5 should be 5");
        expect(CardRules.number("B0") == 0, "number: B0 should be 0");
        expect(CardRules.number("G9") == 9, "number: G9 should be 9");
        expect(CardRules.number("YS") == -1, "number: YS should be -1");
        expect(CardRules.number("W4") == -1, "number: W4 should be -1");

        expect(CardRules.points("R0") == 0, "points: R0 should be 0");
        expect(CardRules.points("G7") == 7, "points: G7 should be 7");
        expect(CardRules.points("B9") == 9, "points: B9 should be 9");
        expect(CardRules.points("YS") == 20, "points: YS should be 20");
        expect(CardRules.points("BR") == 20, "points: BR should be 20");
        expect(CardRules.points("R+2") == 20, "points: R+2 should be 20");
        expect(CardRules.points("W") == 50, "points: W should be 50");
        expect(CardRules.points("W4") == 50, "points: W4 should be 50");
    }

    private static void checkLegalRules() {
        expect(Rules.isLegal("R2", "R9", ""), "legal: same color R");
        expect(Rules.isLegal("G5", "G3", ""), "legal: same color G");
        expect(!Rules.isLegal("B3", "R9", ""), "illegal: color mismatch");

        expect(Rules.isLegal("G9", "R9", ""), "legal: same number 9");
        expect(Rules.isLegal("B0", "Y0", ""), "legal: same number 0");
        expect(!Rules.isLegal("G9", "R8", ""), "illegal: different number");

        expect(Rules.isLegal("RS", "GS", ""), "legal: skip matches skip");
        expect(Rules.isLegal("YR", "BR", ""), "legal: reverse matches reverse");
        expect(Rules.isLegal("B+2", "R+2", ""), "legal: draw two matches draw two");
        expect(!Rules.isLegal("RS", "GR", ""), "illegal: skip does not match reverse");

        expect(Rules.isLegal("W", "R9", ""), "legal: wild on any card");
        expect(Rules.isLegal("W4", "B3", ""), "legal: W4 on any card");
        expect(Rules.isLegal("W", "W", ""), "legal: wild on wild up card");

        expect(Rules.isLegal("B3", "W", "B"), "legal: called color B");
        expect(Rules.isLegal("G5", "W4", "G"), "legal: called color G after W4");
        expect(!Rules.isLegal("R3", "W", "B"), "illegal: wrong called color");
        expect(!Rules.isLegal("R3", "W", "B"), "illegal: called color overrides up card");

        expect(!Rules.isLegal("R5", "GR", ""), "edge: number does not match reverse");
        expect(Rules.isLegal("W4", "G9", ""), "edge: W4 legal on any up card");
        expect(!Rules.isLegal("B3", "R5", ""), "edge: no called color, B3 on R5 illegal");
    }

    private static void checkBotStrategy() {
        String upCard = "R5";
        String calledColor = "";

        ArrayList<String> h1 = new ArrayList<>();
        h1.add("W");
        h1.add("RS");
        h1.add("R+2");
        h1.add("R3");
        expect(BotStrategy.chooseBotCard(h1, upCard, calledColor) == 2,
                "bot priority: draw two before skip");

        ArrayList<String> h2 = new ArrayList<>();
        h2.add("W");
        h2.add("RS");
        h2.add("R3");
        expect(BotStrategy.chooseBotCard(h2, upCard, calledColor) == 1,
                "bot priority: skip before number");

        ArrayList<String> h3 = new ArrayList<>();
        h3.add("W");
        h3.add("R3");
        expect(BotStrategy.chooseBotCard(h3, upCard, calledColor) == 1,
                "bot priority: number before wild");

        ArrayList<String> h4 = new ArrayList<>();
        h4.add("W");
        h4.add("B3");
        expect(BotStrategy.chooseBotCard(h4, upCard, calledColor) == 0,
                "bot priority: wild when nothing else");

        ArrayList<String> h5 = new ArrayList<>();
        h5.add("B3");
        h5.add("G7");
        expect(BotStrategy.chooseBotCard(h5, upCard, calledColor) == -1,
                "bot: returns -1 when no legal card");

        ArrayList<String> h6 = new ArrayList<>();
        h6.add("W");
        h6.add("RR");
        h6.add("B3");
        expect(BotStrategy.chooseBotCard(h6, upCard, calledColor) == 1,
                "bot priority: reverse before wild");

        ArrayList<String> hc1 = new ArrayList<>();
        hc1.add("B1"); hc1.add("B2"); hc1.add("R3");
        expect(BotStrategy.chooseBotColor(hc1).equals("B"), "bot color: picks most common B");

        ArrayList<String> hc2 = new ArrayList<>();
        hc2.add("R1"); hc2.add("R2"); hc2.add("R3"); hc2.add("G1");
        expect(BotStrategy.chooseBotColor(hc2).equals("R"), "bot color: picks most common R");
    }

    private static void checkFormattingAndScoring() {
        ArrayList<String> jh = new ArrayList<>();
        jh.add("R5"); jh.add("W");
        expect(Main.join(jh).equals("0:R5 1:W"), "join: format 0:R5 1:W");

        ArrayList<String> jh2 = new ArrayList<>();
        jh2.add("G+2");
        expect(Main.join(jh2).equals("0:G+2"), "join: single card no trailing space");

        int score = 0;
        score += CardRules.points("R9");
        score += CardRules.points("YS");
        score += CardRules.points("W4");
        expect(score == 79, "scoring: R9+YS+W4 should be 79");
    }

    private static void checkActionEffectsThroughEngine() {
        GameState skipState = preparedState("R5");
        skipState.hand(0).add("RS");
        skipState.hand(0).add("B1");
        skipState.hand(1).add("G1");
        skipState.hand(2).add("G2");
        ScriptedDecisionProvider skipChoices = new ScriptedDecisionProvider();
        skipChoices.addCardChoice(0);
        new GameEngine(skipState, skipChoices, new SilentGameOutput(), new Random(1)).executeOneTurn();
        expect(skipState.currentPlayer() == 2, "effect: skip moves turn past next player");

        GameState reverseState = preparedState("R5");
        reverseState.hand(0).add("RR");
        reverseState.hand(0).add("B1");
        reverseState.hand(1).add("G1");
        reverseState.hand(2).add("G2");
        ScriptedDecisionProvider reverseChoices = new ScriptedDecisionProvider();
        reverseChoices.addCardChoice(0);
        new GameEngine(reverseState, reverseChoices, new SilentGameOutput(), new Random(1)).executeOneTurn();
        expect(reverseState.direction() == -1, "effect: reverse changes direction");
        expect(reverseState.currentPlayer() == 2, "effect: reverse moves to previous player");

        GameState drawTwoState = preparedState("R5");
        drawTwoState.hand(0).add("R+2");
        drawTwoState.hand(0).add("B1");
        drawTwoState.hand(1).add("G1");
        drawTwoState.hand(2).add("G2");
        drawTwoState.addToDeck("R1");
        drawTwoState.addToDeck("Y1");
        ScriptedDecisionProvider drawTwoChoices = new ScriptedDecisionProvider();
        drawTwoChoices.addCardChoice(0);
        new GameEngine(drawTwoState, drawTwoChoices, new SilentGameOutput(), new Random(1)).executeOneTurn();
        expect(drawTwoState.hand(1).size() == 3, "effect: draw two adds two cards to next player");
        expect(drawTwoState.currentPlayer() == 2, "effect: draw two skips punished player");

        GameState wildDrawFourState = preparedState("R5");
        wildDrawFourState.hand(0).add("W4");
        wildDrawFourState.hand(0).add("B1");
        wildDrawFourState.hand(1).add("G1");
        wildDrawFourState.hand(2).add("G2");
        wildDrawFourState.addToDeck("R1");
        wildDrawFourState.addToDeck("Y1");
        wildDrawFourState.addToDeck("G3");
        wildDrawFourState.addToDeck("B4");
        ScriptedDecisionProvider wildChoices = new ScriptedDecisionProvider();
        wildChoices.addCardChoice(0);
        wildChoices.addColor("B");
        new GameEngine(wildDrawFourState, wildChoices, new SilentGameOutput(), new Random(1)).executeOneTurn();
        expect(wildDrawFourState.calledColor().equals("B"), "effect: wild draw four stores called color");
        expect(wildDrawFourState.hand(1).size() == 5, "effect: wild draw four adds four cards");
        expect(wildDrawFourState.currentPlayer() == 2, "effect: wild draw four skips punished player");
    }

    private static void checkInvalidInputThroughEngine() {
        GameState invalidState = preparedState("R5");
        invalidState.hand(0).add("R1");
        invalidState.hand(1).add("G1");
        invalidState.hand(2).add("G2");
        invalidState.addToDeck("B9");
        ScriptedDecisionProvider choices = new ScriptedDecisionProvider();
        choices.addCardChoice(99);
        new GameEngine(invalidState, choices, new SilentGameOutput(), new Random(1)).executeOneTurn();
        expect(invalidState.hand(0).size() == 2, "invalid input: player receives penalty card");
        expect(invalidState.currentPlayer() == 1, "invalid input: turn advances after penalty");
    }

    private static void checkFullGameCompletionRegression() {
        GameState state = new GameState();
        state.setupPlayers(3, false);
        GameEngine engine = new GameEngine(state,
                new ScriptedDecisionProvider(),
                new SilentGameOutput(),
                new Random(1),
                GameEngine.DEFAULT_SAFETY_LIMIT);
        GameResult result = engine.playNewRound();
        expect(!result.safetyLimitReached(), "regression: seed 1 bot-only game must not hit safety limit");
        expect(result.winner() >= 0, "regression: seed 1 bot-only game has a winner");
        expect(result.points() > 0, "regression: seed 1 bot-only game awards points");
    }

    private static GameState preparedState(String upCard) {
        GameState state = new GameState();
        state.setupPlayers(3, false);
        state.clearDeckAndDiscard();
        state.setCurrentPlayer(0);
        state.setUpCard(upCard);
        state.setCalledColor("");
        return state;
    }

    private static void expect(boolean condition, String name) {
        total++;
        if (condition) {
            passed++;
        } else {
            fail(name);
        }
    }

    private static void fail(String name) {
        throw new RuntimeException("Failed: " + name);
    }
}