public class Rules {

    public static boolean isLegal(String card, String up, String call) {
        if (card.startsWith("W")) {
            return true;
        }
        if (CardRules.color(card).equals(CardRules.color(up))) {
            return true;
        }
        if (!call.equals("") && CardRules.color(card).equals(call)) {
            return true;
        }
        if (CardRules.rank(card).equals(CardRules.rank(up))
                && !CardRules.rank(card).equals("NUMBER")) {
            return true;
        }
        if (CardRules.rank(card).equals("NUMBER")
                && CardRules.rank(up).equals("NUMBER")
                && CardRules.number(card) == CardRules.number(up)) {
            return true;
        }
        return false;
    }
}