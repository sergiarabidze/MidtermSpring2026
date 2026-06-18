import java.util.ArrayList;

public class BotStrategy {

    public static int chooseBotCard(ArrayList<String> hand,
                                    String upCard,
                                    String calledColor) {
        // Prefer cards that affect the next player, then normal number cards, then wilds.
        int drawTwo = firstLegalRank(hand, upCard, calledColor, "DRAW_TWO");
        if (drawTwo >= 0) return drawTwo;

        int skip = firstLegalRank(hand, upCard, calledColor, "SKIP");
        if (skip >= 0) return skip;

        int reverse = firstLegalRank(hand, upCard, calledColor, "REVERSE");
        if (reverse >= 0) return reverse;

        int number = firstLegalRank(hand, upCard, calledColor, "NUMBER");
        if (number >= 0) return number;

        int wildDrawFour = firstLegalRank(hand, upCard, calledColor, "WILD_DRAW_FOUR");
        if (wildDrawFour >= 0) return wildDrawFour;

        return firstLegalRank(hand, upCard, calledColor, "WILD");
    }

    private static int firstLegalRank(ArrayList<String> hand,
                                      String upCard,
                                      String calledColor,
                                      String rank) {
        for (int i = 0; i < hand.size(); i++) {
            String card = hand.get(i);
            if (CardRules.rank(card).equals(rank) && Rules.isLegal(card, upCard, calledColor)) {
                return i;
            }
        }
        return -1;
    }

    public static String chooseBotColor(ArrayList<String> hand) {
        int r = 0, y = 0, g = 0, b = 0;
        for (String s : hand) {
            String c = CardRules.color(s);
            switch (c) {
                case "R":
                    r++;
                    break;
                case "Y":
                    y++;
                    break;
                case "G":
                    g++;
                    break;
                case "B":
                    b++;
                    break;
                default:
                    break;
            }
        }
        if (r >= y && r >= g && r >= b) return "R";
        if (y >= r && y >= g && y >= b) return "Y";
        if (g >= r && g >= y && g >= b) return "G";
        return "B";
    }
}
