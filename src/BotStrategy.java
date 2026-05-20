import java.util.ArrayList;

public class BotStrategy {

    public static int chooseBotCard(ArrayList<String> hand,
                                    String upCard,
                                    String calledColor) {
        // Priority 1: DRAW_TWO
        for (int i = 0; i < hand.size(); i++) {
            String card = hand.get(i);
            if (CardRules.rank(card).equals("DRAW_TWO")
                    && Rules.isLegal(card, upCard, calledColor)) {
                return i;
            }
        }
        // Priority 2: SKIP
        for (int i = 0; i < hand.size(); i++) {
            String card = hand.get(i);
            if (CardRules.rank(card).equals("SKIP")
                    && Rules.isLegal(card, upCard, calledColor)) {
                return i;
            }
        }
        // Priority 3: NUMBER
        for (int i = 0; i < hand.size(); i++) {
            String card = hand.get(i);
            if (CardRules.rank(card).equals("NUMBER")
                    && Rules.isLegal(card, upCard, calledColor)) {
                return i;
            }
        }
        // Priority 4: WILD (W or W4)
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).startsWith("W")) {
                return i;
            }
        }
        return -1;
    }

    public static String chooseBotColor(ArrayList<String> hand) {
        int r = 0, y = 0, g = 0, b = 0;
        for (int i = 0; i < hand.size(); i++) {
            String c = CardRules.color(hand.get(i));
            if (c.equals("R"))      r++;
            else if (c.equals("Y")) y++;
            else if (c.equals("G")) g++;
            else if (c.equals("B")) b++;
        }
        if (r >= y && r >= g && r >= b) return "R";
        if (y >= r && y >= g && y >= b) return "Y";
        if (g >= r && g >= y && g >= b) return "G";
        return "B";
    }
}