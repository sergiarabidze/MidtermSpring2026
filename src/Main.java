import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    static ArrayList<String> playerNames = new ArrayList<String>();
    static ArrayList<Boolean> humanPlayers = new ArrayList<Boolean>();
    static ArrayList<ArrayList<String>> hands = new ArrayList<ArrayList<String>>();
    static ArrayList<String> deck = new ArrayList<String>();
    static ArrayList<String> discard = new ArrayList<String>();
    static int[] scores = new int[10];
    static int currentPlayer = 0;
    static int direction = 1;
    static String upCard = "";
    static String calledColor = "";
    static boolean quiet = false;
    static Random random = new Random();
    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        int bots = 3;
        int games = 1;
        boolean human = false;
        long seed = System.currentTimeMillis();

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--bots") && i + 1 < args.length) {
                bots = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--games") && i + 1 < args.length) {
                games = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--human")) {
                human = true;
            } else if (args[i].equals("--quiet")) {
                quiet = true;
            } else if (args[i].equals("--seed") && i + 1 < args.length) {
                seed = Long.parseLong(args[++i]);
            } else if (args[i].equals("--self-test")) {
                selfTest();
                return;
            } else if (args[i].equals("--help")) {
                System.out.println("Usage: scripts/run.sh [--bots N] [--games N] [--human] [--quiet] [--seed N]");
                return;
            }
        }

        random = new Random(seed);
        setupPlayers(bots, human);

        if (playerNames.size() < 2 || playerNames.size() > 4) {
            System.out.println("UNO needs 2 to 4 players.");
            return;
        }

        for (int g = 1; g <= games; g++) {
            if (!quiet) {
                System.out.println("\n=== Game " + g + " ===");
            }
            playGame();
        }

        System.out.println("\nFinal scores:");
        for (int i = 0; i < playerNames.size(); i++) {
            System.out.println(playerNames.get(i) + ": " + scores[i]);
        }
    }

    static void setupPlayers(int bots, boolean human) {
        playerNames.clear();
        humanPlayers.clear();
        hands.clear();
        if (human) {
            playerNames.add("You");
            humanPlayers.add(Boolean.TRUE);
            hands.add(new ArrayList<String>());
        }
        for (int i = 1; i <= bots; i++) {
            playerNames.add("Bot" + i);
            humanPlayers.add(Boolean.FALSE);
            hands.add(new ArrayList<String>());
        }
    }

    static void playGame() {
        deck.clear();
        String[] colors = {"R", "Y", "G", "B"};
        for (int c = 0; c < colors.length; c++) {
            deck.add(colors[c] + "0");
            for (int n = 1; n <= 9; n++) {
                deck.add(colors[c] + n);
                deck.add(colors[c] + n);
            }
            deck.add(colors[c] + "S");
            deck.add(colors[c] + "S");
            deck.add(colors[c] + "R");
            deck.add(colors[c] + "R");
            deck.add(colors[c] + "+2");
            deck.add(colors[c] + "+2");
        }
        for (int i = 0; i < 4; i++) {
            deck.add("W");
            deck.add("W4");
        }
        Collections.shuffle(deck, random);
        discard.clear();
        for (int i = 0; i < hands.size(); i++) {
            hands.get(i).clear();
        }
        for (int i = 0; i < playerNames.size(); i++) {
            for (int j = 0; j < 7; j++) {
                hands.get(i).add(draw());
            }
        }
        upCard = draw();
        while (upCard.startsWith("W")) {
            discard.add(upCard);
            upCard = draw();
        }
        calledColor = "";
        direction = 1;
        currentPlayer = random.nextInt(playerNames.size());

        int guard = 0;
        while (guard < 3000) {
            guard++;
            String name = playerNames.get(currentPlayer);
            ArrayList<String> hand = hands.get(currentPlayer);

            if (!quiet) {
                System.out.println("\nUp card: " + upCard + (calledColor.equals("") ? "" : " called " + calledColor));
                System.out.println(name + " hand: " + join(hand));
            }

            int chosen = -1;
            if (humanPlayers.get(currentPlayer).booleanValue()) {
                chosen = askHuman(hand);
            } else {
                chosen = chooseBotCard(hand);
            }

            if (chosen == -1) {
                String drawn = draw();
                hand.add(drawn);
                if (!quiet) {
                    System.out.println(name + " draws " + drawn);
                }
                if (isLegal(drawn, upCard, calledColor)) {
                    if (!humanPlayers.get(currentPlayer).booleanValue()) {
                        chosen = hand.size() - 1;
                    } else {
                        System.out.print("Play drawn card " + drawn + "? y/n: ");
                        String answer = scanner.nextLine();
                        if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
                            chosen = hand.size() - 1;
                        }
                    }
                }
            }

            if (chosen >= 0) {
                if (chosen >= hand.size()) {
                    if (!quiet) {
                        System.out.println(name + " selected an invalid index and draws a penalty card.");
                    }
                    hand.add(draw());
                    next();
                    continue;
                }

                String card = hand.get(chosen);
                boolean ok = false;
                String cardColor = color(card);
                String upColor = color(upCard);
                String cardRank = rank(card);
                String upRank = rank(upCard);

                if (card.startsWith("W")) {
                    ok = true;
                } else if (cardColor.equals(upColor)) {
                    ok = true;
                } else if (!calledColor.equals("") && cardColor.equals(calledColor)) {
                    ok = true;
                } else if (cardRank.equals(upRank) && !cardRank.equals("NUMBER")) {
                    ok = true;
                } else if (cardRank.equals("NUMBER") && upRank.equals("NUMBER") && number(card) == number(upCard)) {
                    ok = true;
                }

                if (!ok) {
                    if (!quiet) {
                        System.out.println(name + " tried illegal card " + card + " and draws a penalty card.");
                    }
                    hand.add(draw());
                    next();
                    continue;
                }

                hand.remove(chosen);
                discard.add(upCard);
                upCard = card;
                calledColor = "";
                if (!quiet) {
                    System.out.println(name + " plays " + card);
                }

                if (card.equals("W") || card.equals("W4")) {
                    if (humanPlayers.get(currentPlayer).booleanValue()) {
                        calledColor = askColor();
                    } else {
                        calledColor = chooseBotColor(hand);
                    }
                    if (!quiet) {
                        System.out.println(name + " calls " + calledColor);
                    }
                }

                if (hand.size() == 1 && !quiet) {
                    System.out.println(name + " says UNO!");
                }

                if (hand.size() == 0) {
                    int points = 0;
                    for (int i = 0; i < hands.size(); i++) {
                        if (i != currentPlayer) {
                            for (int j = 0; j < hands.get(i).size(); j++) {
                                points += points(hands.get(i).get(j));
                            }
                        }
                    }
                    scores[currentPlayer] += points;
                    if (!quiet) {
                        System.out.println(name + " wins and scores " + points);
                    }
                    return;
                }

                if (rank(card).equals("SKIP")) {
                    next();
                    next();
                } else if (rank(card).equals("REVERSE")) {
                    direction = direction * -1;
                    if (playerNames.size() == 2) {
                        next();
                        next();
                    } else {
                        next();
                    }
                } else if (rank(card).equals("DRAW_TWO")) {
                    next();
                    hands.get(currentPlayer).add(draw());
                    hands.get(currentPlayer).add(draw());
                    if (!quiet) {
                        System.out.println(playerNames.get(currentPlayer) + " draws two.");
                    }
                    next();
                } else if (rank(card).equals("WILD_DRAW_FOUR")) {
                    next();
                    for (int i = 0; i < 4; i++) {
                        hands.get(currentPlayer).add(draw());
                    }
                    if (!quiet) {
                        System.out.println(playerNames.get(currentPlayer) + " draws four.");
                    }
                    next();
                } else {
                    next();
                }
            } else {
                next();
            }
        }
        if (!quiet) {
            System.out.println("Game stopped at safety limit.");
        }
    }

    static String draw() {
        if (deck.size() == 0) {
            deck.addAll(discard);
            discard.clear();
            Collections.shuffle(deck, random);
        }
        if (deck.size() == 0) {
            return "W";
        }
        return deck.remove(0);
    }

    static int chooseBotCard(ArrayList<String> hand) {
        for (int i = 0; i < hand.size(); i++) {
            String card = hand.get(i);
            boolean ok = false;
            if (card.startsWith("W")) ok = true;
            else if (color(card).equals(color(upCard))) ok = true;
            else if (!calledColor.equals("") && color(card).equals(calledColor)) ok = true;
            else if (rank(card).equals(rank(upCard)) && !rank(card).equals("NUMBER")) ok = true;
            else if (rank(card).equals("NUMBER") && rank(upCard).equals("NUMBER") && number(card) == number(upCard)) ok = true;
            if (rank(card).equals("DRAW_TWO") && ok) {
                return i;
            }
        }
        for (int i = 0; i < hand.size(); i++) {
            String card = hand.get(i);
            boolean ok = false;
            if (card.startsWith("W")) ok = true;
            else if (color(card).equals(color(upCard))) ok = true;
            else if (!calledColor.equals("") && color(card).equals(calledColor)) ok = true;
            else if (rank(card).equals(rank(upCard)) && !rank(card).equals("NUMBER")) ok = true;
            else if (rank(card).equals("NUMBER") && rank(upCard).equals("NUMBER") && number(card) == number(upCard)) ok = true;
            if (rank(card).equals("SKIP") && ok) {
                return i;
            }
        }
        for (int i = 0; i < hand.size(); i++) {
            String card = hand.get(i);
            boolean ok = false;
            if (card.startsWith("W")) ok = true;
            else if (color(card).equals(color(upCard))) ok = true;
            else if (!calledColor.equals("") && color(card).equals(calledColor)) ok = true;
            else if (rank(card).equals(rank(upCard)) && !rank(card).equals("NUMBER")) ok = true;
            else if (rank(card).equals("NUMBER") && rank(upCard).equals("NUMBER") && number(card) == number(upCard)) ok = true;
            if (rank(card).equals("NUMBER") && ok) {
                return i;
            }
        }
        for (int i = 0; i < hand.size(); i++) {
            if (hand.get(i).startsWith("W")) {
                return i;
            }
        }
        return -1;
    }

    static int askHuman(ArrayList<String> hand) {
        while (true) {
            System.out.print("Choose card index/code or draw: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("DRAW")) {
                return -1;
            }
            try {
                int index = Integer.parseInt(input);
                if (index >= 0 && index < hand.size()) {
                    return index;
                }
            } catch (Exception ignored) {
            }
            for (int i = 0; i < hand.size(); i++) {
                if (hand.get(i).equals(input)) {
                    if (isLegal(hand.get(i), upCard, calledColor)) {
                        return i;
                    }
                    System.out.println("That card is not legal.");
                }
            }
            System.out.println("Card not found.");
        }
    }

    static String askColor() {
        while (true) {
            System.out.print("Call color R/Y/G/B: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("R")) {
                return "R";
            }
            if (input.equals("Y")) {
                return "Y";
            }
            if (input.equals("G")) {
                return "G";
            }
            if (input.equals("B")) {
                return "B";
            }
            System.out.println("Bad color.");
        }
    }

    static String chooseBotColor(ArrayList<String> hand) {
        int r = 0;
        int y = 0;
        int g = 0;
        int b = 0;
        for (int i = 0; i < hand.size(); i++) {
            String c = color(hand.get(i));
            if (c.equals("R")) {
                r++;
            } else if (c.equals("Y")) {
                y++;
            } else if (c.equals("G")) {
                g++;
            } else if (c.equals("B")) {
                b++;
            }
        }
        if (r >= y && r >= g && r >= b) {
            return "R";
        } else if (y >= r && y >= g && y >= b) {
            return "Y";
        } else if (g >= r && g >= y && g >= b) {
            return "G";
        } else {
            return "B";
        }
    }

    static boolean isLegal(String card, String up, String call) {
        if (card.startsWith("W")) {
            return true;
        }
        if (color(card).equals(color(up))) {
            return true;
        }
        if (!call.equals("") && color(card).equals(call)) {
            return true;
        }
        if (rank(card).equals(rank(up)) && !rank(card).equals("NUMBER")) {
            return true;
        }
        if (rank(card).equals("NUMBER") && rank(up).equals("NUMBER") && number(card) == number(up)) {
            return true;
        }
        return false;
    }

    static String color(String card) {
        if (card.startsWith("R")) {
            return "R";
        }
        if (card.startsWith("Y")) {
            return "Y";
        }
        if (card.startsWith("G")) {
            return "G";
        }
        if (card.startsWith("B")) {
            return "B";
        }
        return "";
    }

    static String rank(String card) {
        if (card.equals("W")) {
            return "WILD";
        }
        if (card.equals("W4")) {
            return "WILD_DRAW_FOUR";
        }
        if (card.endsWith("S")) {
            return "SKIP";
        }
        if (card.endsWith("R")) {
            return "REVERSE";
        }
        if (card.endsWith("+2")) {
            return "DRAW_TWO";
        }
        return "NUMBER";
    }

    static int number(String card) {
        if (rank(card).equals("NUMBER")) {
            return Integer.parseInt(card.substring(1));
        }
        return -1;
    }

    static int points(String card) {
        String r = rank(card);
        if (r.equals("NUMBER")) {
            return number(card);
        }
        if (r.equals("SKIP") || r.equals("REVERSE") || r.equals("DRAW_TWO")) {
            return 20;
        }
        if (r.equals("WILD") || r.equals("WILD_DRAW_FOUR")) {
            return 50;
        }
        return 0;
    }

    static void next() {
        currentPlayer += direction;
        if (currentPlayer >= playerNames.size()) {
            currentPlayer = 0;
        }
        if (currentPlayer < 0) {
            currentPlayer = playerNames.size() - 1;
        }
    }

    static String join(ArrayList<String> cards) {
        String out = "";
        for (int i = 0; i < cards.size(); i++) {
            out += i + ":" + cards.get(i);
            if (i < cards.size() - 1) {
                out += " ";
            }
        }
        return out;
    }

    static void selfTest() {
        int passed = 0;
        int total = 0;

        // ── color() ──────────────────────────────────────────────────────────
        total++; if (color("R5").equals("R"))   passed++; else fail("color: R5 should be R");
        total++; if (color("Y3").equals("Y"))   passed++; else fail("color: Y3 should be Y");
        total++; if (color("G+2").equals("G"))  passed++; else fail("color: G+2 should be G");
        total++; if (color("BS").equals("B"))   passed++; else fail("color: BS should be B");
        total++; if (color("W").equals(""))     passed++; else fail("color: W should be empty");
        total++; if (color("W4").equals(""))    passed++; else fail("color: W4 should be empty");

        // ── rank() ───────────────────────────────────────────────────────────
        total++; if (rank("R5").equals("NUMBER"))         passed++; else fail("rank: R5 should be NUMBER");
        total++; if (rank("G0").equals("NUMBER"))         passed++; else fail("rank: G0 should be NUMBER");
        total++; if (rank("YS").equals("SKIP"))           passed++; else fail("rank: YS should be SKIP");
        total++; if (rank("BR").equals("REVERSE"))        passed++; else fail("rank: BR should be REVERSE");
        total++; if (rank("G+2").equals("DRAW_TWO"))      passed++; else fail("rank: G+2 should be DRAW_TWO");
        total++; if (rank("W").equals("WILD"))            passed++; else fail("rank: W should be WILD");
        total++; if (rank("W4").equals("WILD_DRAW_FOUR")) passed++; else fail("rank: W4 should be WILD_DRAW_FOUR");

        // ── number() ─────────────────────────────────────────────────────────
        total++; if (number("R5") == 5)   passed++; else fail("number: R5 should be 5");
        total++; if (number("B0") == 0)   passed++; else fail("number: B0 should be 0");
        total++; if (number("G9") == 9)   passed++; else fail("number: G9 should be 9");
        total++; if (number("YS") == -1)  passed++; else fail("number: YS should be -1");
        total++; if (number("W4") == -1)  passed++; else fail("number: W4 should be -1");

        // ── points() ─────────────────────────────────────────────────────────
        total++; if (points("R0") == 0)   passed++; else fail("points: R0 should be 0");
        total++; if (points("G7") == 7)   passed++; else fail("points: G7 should be 7");
        total++; if (points("B9") == 9)   passed++; else fail("points: B9 should be 9");
        total++; if (points("YS") == 20)  passed++; else fail("points: YS should be 20");
        total++; if (points("BR") == 20)  passed++; else fail("points: BR should be 20");
        total++; if (points("R+2") == 20) passed++; else fail("points: R+2 should be 20");
        total++; if (points("W") == 50)   passed++; else fail("points: W should be 50");
        total++; if (points("W4") == 50)  passed++; else fail("points: W4 should be 50");

        // ── isLegal: match by color ───────────────────────────────────────────
        total++; if ( isLegal("R2", "R9", ""))  passed++; else fail("legal: same color R");
        total++; if ( isLegal("G5", "G3", ""))  passed++; else fail("legal: same color G");
        total++; if (!isLegal("B3", "R9", ""))  passed++; else fail("illegal: color mismatch");

        // ── isLegal: match by number ──────────────────────────────────────────
        total++; if ( isLegal("G9", "R9", ""))  passed++; else fail("legal: same number 9");
        total++; if ( isLegal("B0", "Y0", ""))  passed++; else fail("legal: same number 0");
        total++; if (!isLegal("G9", "R8", ""))  passed++; else fail("illegal: different number");

        // ── isLegal: match by action type ────────────────────────────────────
        total++; if ( isLegal("RS", "GS", ""))   passed++; else fail("legal: skip matches skip");
        total++; if ( isLegal("YR", "BR", ""))   passed++; else fail("legal: reverse matches reverse");
        total++; if ( isLegal("B+2", "R+2", "")) passed++; else fail("legal: draw two matches draw two");
        total++; if (!isLegal("RS", "GR", ""))   passed++; else fail("illegal: skip does not match reverse");

        // ── isLegal: wild and W4 always legal ────────────────────────────────
        total++; if (isLegal("W",  "R9", ""))  passed++; else fail("legal: wild on any card");
        total++; if (isLegal("W4", "B3", ""))  passed++; else fail("legal: W4 on any card");
        total++; if (isLegal("W",  "W",  ""))  passed++; else fail("legal: wild on wild up card");

        // ── isLegal: called color ─────────────────────────────────────────────
        total++; if ( isLegal("B3", "W",  "B")) passed++; else fail("legal: called color B");
        total++; if ( isLegal("G5", "W4", "G")) passed++; else fail("legal: called color G after W4");
        total++; if (!isLegal("R3", "W",  "B")) passed++; else fail("illegal: wrong called color");

        // ── isLegal: called color overrides up card color ─────────────────────
        // After a wild, the upCard color is irrelevant; only calledColor matters.
        // R3 on upCard=W with calledColor=B should be illegal even though W has no color.
        total++; if (!isLegal("R3", "W", "B")) passed++; else fail("illegal: R3 vs called B");

        // ── chooseBotCard: priority order ────────────────────────────────────
        // Bot should prefer DRAW_TWO > SKIP > NUMBER > WILD
        upCard = "R5";
        calledColor = "";

        ArrayList<String> h1 = new ArrayList<String>();
        h1.add("W");     // index 0 — wild (lowest priority)
        h1.add("RS");    // index 1 — skip (matches by color)
        h1.add("R+2");   // index 2 — draw two (matches by color, highest priority)
        h1.add("R3");    // index 3 — number (matches by color)
        total++; if (chooseBotCard(h1) == 2) passed++; else fail("bot priority: draw two before skip");

        ArrayList<String> h2 = new ArrayList<String>();
        h2.add("W");     // index 0 — wild
        h2.add("RS");    // index 1 — skip (matches by color)
        h2.add("R3");    // index 2 — number (matches by color)
        total++; if (chooseBotCard(h2) == 1) passed++; else fail("bot priority: skip before number");

        ArrayList<String> h3 = new ArrayList<String>();
        h3.add("W");     // index 0 — wild
        h3.add("R3");    // index 1 — number (matches by color)
        total++; if (chooseBotCard(h3) == 1) passed++; else fail("bot priority: number before wild");

        ArrayList<String> h4 = new ArrayList<String>();
        h4.add("W");     // index 0 — wild (only legal play)
        h4.add("B3");    // index 1 — illegal (no color/number match)
        total++; if (chooseBotCard(h4) == 0) passed++; else fail("bot priority: wild when nothing else");

        ArrayList<String> h5 = new ArrayList<String>();
        h5.add("B3");    // index 0 — illegal
        h5.add("G7");    // index 1 — illegal
        total++; if (chooseBotCard(h5) == -1) passed++; else fail("bot: returns -1 when no legal card");

        // ── chooseBotColor ────────────────────────────────────────────────────
        ArrayList<String> hc1 = new ArrayList<String>();
        hc1.add("B1"); hc1.add("B2"); hc1.add("R3");
        total++; if (chooseBotColor(hc1).equals("B")) passed++; else fail("bot color: picks most common B");

        ArrayList<String> hc2 = new ArrayList<String>();
        hc2.add("R1"); hc2.add("R2"); hc2.add("R3"); hc2.add("G1");
        total++; if (chooseBotColor(hc2).equals("R")) passed++; else fail("bot color: picks most common R");

        // ── join() format ─────────────────────────────────────────────────────
        ArrayList<String> jh = new ArrayList<String>();
        jh.add("R5"); jh.add("W");
        total++; if (join(jh).equals("0:R5 1:W")) passed++; else fail("join: format 0:R5 1:W");

        ArrayList<String> jh2 = new ArrayList<String>();
        jh2.add("G+2");
        total++; if (join(jh2).equals("0:G+2")) passed++; else fail("join: single card no trailing space");

        // ── scoring: sum of opponents' hands ─────────────────────────────────
        // Manually verify points accumulation matches what playGame() would do.
        int score = 0;
        score += points("R9");  // 9
        score += points("YS");  // 20
        score += points("W4");  // 50
        total++; if (score == 79) passed++; else fail("scoring: R9+YS+W4 should be 79");

        // ── edge case: number card does not match action card of same display ──
        // R5 vs GR — 5 is NUMBER, R suffix here means REVERSE not number 5
        total++; if (!isLegal("R5", "GR", "")) passed++; else fail("edge: number does not match reverse");

        // ── edge case: W4 is not matched by color/rank (always wild) ──────────
        total++; if (isLegal("W4", "G9", "")) passed++; else fail("edge: W4 legal on any up card");

        // ── edge case: called color expires after wild resolved ───────────────
        // Once calledColor is empty string, a non-matching card should be illegal
        total++; if (!isLegal("B3", "R5", "")) passed++; else fail("edge: no called color, B3 on R5 illegal");

        System.out.println("Passed " + passed + "/" + total + " characterization checks.");
        if (passed < total) {
            throw new RuntimeException((total - passed) + " check(s) failed.");
        }
    }

    static void fail(String name) {
        throw new RuntimeException("Failed: " + name);
    }
}
