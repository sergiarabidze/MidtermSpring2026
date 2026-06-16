import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class DeckFactory {
    public static ArrayList<String> createShuffledDeck(Random random) {
        ArrayList<String> deck = createOrderedDeck();
        Collections.shuffle(deck, random);
        return deck;
    }

    public static ArrayList<String> createOrderedDeck() {
        ArrayList<String> deck = new ArrayList<>();
        String[] colors = {"R", "Y", "G", "B"};
        for (String color : colors) {
            deck.add(color + "0");
            for (int n = 1; n <= 9; n++) {
                deck.add(color + n);
                deck.add(color + n);
            }
            deck.add(color + "S");
            deck.add(color + "S");
            deck.add(color + "R");
            deck.add(color + "R");
            deck.add(color + "+2");
            deck.add(color + "+2");
        }
        for (int i = 0; i < 4; i++) {
            deck.add("W");
            deck.add("W4");
        }
        return deck;
    }
}
