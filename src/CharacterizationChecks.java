import java.util.ArrayList;

public class CharacterizationChecks {

    public static void run() {
        int passed = 0;
        int total = 0;

        // ── CardRules.color() ─────────────────────────────────────────────────
        total++; if (CardRules.color("R5").equals("R"))   passed++; else fail("color: R5 should be R");
        total++; if (CardRules.color("Y3").equals("Y"))   passed++; else fail("color: Y3 should be Y");
        total++; if (CardRules.color("G+2").equals("G"))  passed++; else fail("color: G+2 should be G");
        total++; if (CardRules.color("BS").equals("B"))   passed++; else fail("color: BS should be B");
        total++; if (CardRules.color("W").equals(""))     passed++; else fail("color: W should be empty");
        total++; if (CardRules.color("W4").equals(""))    passed++; else fail("color: W4 should be empty");

        // ── CardRules.rank() ──────────────────────────────────────────────────
        total++; if (CardRules.rank("R5").equals("NUMBER"))         passed++; else fail("rank: R5 should be NUMBER");
        total++; if (CardRules.rank("G0").equals("NUMBER"))         passed++; else fail("rank: G0 should be NUMBER");
        total++; if (CardRules.rank("YS").equals("SKIP"))           passed++; else fail("rank: YS should be SKIP");
        total++; if (CardRules.rank("BR").equals("REVERSE"))        passed++; else fail("rank: BR should be REVERSE");
        total++; if (CardRules.rank("G+2").equals("DRAW_TWO"))      passed++; else fail("rank: G+2 should be DRAW_TWO");
        total++; if (CardRules.rank("W").equals("WILD"))            passed++; else fail("rank: W should be WILD");
        total++; if (CardRules.rank("W4").equals("WILD_DRAW_FOUR")) passed++; else fail("rank: W4 should be WILD_DRAW_FOUR");

        // ── CardRules.number() ────────────────────────────────────────────────
        total++; if (CardRules.number("R5") == 5)  passed++; else fail("number: R5 should be 5");
        total++; if (CardRules.number("B0") == 0)  passed++; else fail("number: B0 should be 0");
        total++; if (CardRules.number("G9") == 9)  passed++; else fail("number: G9 should be 9");
        total++; if (CardRules.number("YS") == -1) passed++; else fail("number: YS should be -1");
        total++; if (CardRules.number("W4") == -1) passed++; else fail("number: W4 should be -1");

        // ── CardRules.points() ────────────────────────────────────────────────
        total++; if (CardRules.points("R0") == 0)   passed++; else fail("points: R0 should be 0");
        total++; if (CardRules.points("G7") == 7)   passed++; else fail("points: G7 should be 7");
        total++; if (CardRules.points("B9") == 9)   passed++; else fail("points: B9 should be 9");
        total++; if (CardRules.points("YS") == 20)  passed++; else fail("points: YS should be 20");
        total++; if (CardRules.points("BR") == 20)  passed++; else fail("points: BR should be 20");
        total++; if (CardRules.points("R+2") == 20) passed++; else fail("points: R+2 should be 20");
        total++; if (CardRules.points("W") == 50)   passed++; else fail("points: W should be 50");
        total++; if (CardRules.points("W4") == 50)  passed++; else fail("points: W4 should be 50");

        // ── Rules.isLegal: match by color ─────────────────────────────────────
        total++; if ( Rules.isLegal("R2", "R9", ""))  passed++; else fail("legal: same color R");
        total++; if ( Rules.isLegal("G5", "G3", ""))  passed++; else fail("legal: same color G");
        total++; if (!Rules.isLegal("B3", "R9", ""))  passed++; else fail("illegal: color mismatch");

        // ── Rules.isLegal: match by number ────────────────────────────────────
        total++; if ( Rules.isLegal("G9", "R9", ""))  passed++; else fail("legal: same number 9");
        total++; if ( Rules.isLegal("B0", "Y0", ""))  passed++; else fail("legal: same number 0");
        total++; if (!Rules.isLegal("G9", "R8", ""))  passed++; else fail("illegal: different number");

        // ── Rules.isLegal: match by action type ───────────────────────────────
        total++; if ( Rules.isLegal("RS",  "GS",  "")) passed++; else fail("legal: skip matches skip");
        total++; if ( Rules.isLegal("YR",  "BR",  "")) passed++; else fail("legal: reverse matches reverse");
        total++; if ( Rules.isLegal("B+2", "R+2", "")) passed++; else fail("legal: draw two matches draw two");
        total++; if (!Rules.isLegal("RS",  "GR",  "")) passed++; else fail("illegal: skip does not match reverse");

        // ── Rules.isLegal: wild and W4 always legal ───────────────────────────
        total++; if (Rules.isLegal("W",  "R9", "")) passed++; else fail("legal: wild on any card");
        total++; if (Rules.isLegal("W4", "B3", "")) passed++; else fail("legal: W4 on any card");
        total++; if (Rules.isLegal("W",  "W",  "")) passed++; else fail("legal: wild on wild up card");

        // ── Rules.isLegal: called color ───────────────────────────────────────
        total++; if ( Rules.isLegal("B3", "W",  "B")) passed++; else fail("legal: called color B");
        total++; if ( Rules.isLegal("G5", "W4", "G")) passed++; else fail("legal: called color G after W4");
        total++; if (!Rules.isLegal("R3", "W",  "B")) passed++; else fail("illegal: wrong called color");

        // ── Rules.isLegal: called color overrides up card color ───────────────
        // After a wild, upCard color is irrelevant; only calledColor matters.
        // R3 on upCard=W with calledColor=B is illegal even though W has no color.
        total++; if (!Rules.isLegal("R3", "W", "B")) passed++; else fail("illegal: R3 vs called B");

        // ── BotStrategy.chooseBotCard: priority order ─────────────────────────
        // Bot should prefer DRAW_TWO > SKIP > NUMBER > WILD
        Main.upCard = "R5";
        Main.calledColor = "";

        ArrayList<String> h1 = new ArrayList<String>();
        h1.add("W");    // index 0 — wild (lowest priority)
        h1.add("RS");   // index 1 — skip (matches by color)
        h1.add("R+2");  // index 2 — draw two (matches by color, highest priority)
        h1.add("R3");   // index 3 — number (matches by color)
        total++; if (BotStrategy.chooseBotCard(h1, Main.upCard, Main.calledColor) == 2) passed++;
        else fail("bot priority: draw two before skip");

        ArrayList<String> h2 = new ArrayList<String>();
        h2.add("W");    // index 0 — wild
        h2.add("RS");   // index 1 — skip (matches by color)
        h2.add("R3");   // index 2 — number (matches by color)
        total++; if (BotStrategy.chooseBotCard(h2, Main.upCard, Main.calledColor) == 1) passed++;
        else fail("bot priority: skip before number");

        ArrayList<String> h3 = new ArrayList<String>();
        h3.add("W");    // index 0 — wild
        h3.add("R3");   // index 1 — number (matches by color)
        total++; if (BotStrategy.chooseBotCard(h3, Main.upCard, Main.calledColor) == 1) passed++;
        else fail("bot priority: number before wild");

        ArrayList<String> h4 = new ArrayList<String>();
        h4.add("W");    // index 0 — wild (only legal play)
        h4.add("B3");   // index 1 — illegal (no color/number match)
        total++; if (BotStrategy.chooseBotCard(h4, Main.upCard, Main.calledColor) == 0) passed++;
        else fail("bot priority: wild when nothing else");

        ArrayList<String> h5 = new ArrayList<String>();
        h5.add("B3");   // index 0 — illegal
        h5.add("G7");   // index 1 — illegal
        total++; if (BotStrategy.chooseBotCard(h5, Main.upCard, Main.calledColor) == -1) passed++;
        else fail("bot: returns -1 when no legal card");

        // ── BotStrategy.chooseBotColor ────────────────────────────────────────
        ArrayList<String> hc1 = new ArrayList<String>();
        hc1.add("B1"); hc1.add("B2"); hc1.add("R3");
        total++; if (BotStrategy.chooseBotColor(hc1).equals("B")) passed++;
        else fail("bot color: picks most common B");

        ArrayList<String> hc2 = new ArrayList<String>();
        hc2.add("R1"); hc2.add("R2"); hc2.add("R3"); hc2.add("G1");
        total++; if (BotStrategy.chooseBotColor(hc2).equals("R")) passed++;
        else fail("bot color: picks most common R");

        // ── Main.join() format ────────────────────────────────────────────────
        ArrayList<String> jh = new ArrayList<String>();
        jh.add("R5"); jh.add("W");
        total++; if (Main.join(jh).equals("0:R5 1:W")) passed++;
        else fail("join: format 0:R5 1:W");

        ArrayList<String> jh2 = new ArrayList<String>();
        jh2.add("G+2");
        total++; if (Main.join(jh2).equals("0:G+2")) passed++;
        else fail("join: single card no trailing space");

        // ── Scoring: sum of opponents' hands ──────────────────────────────────
        int score = 0;
        score += CardRules.points("R9");  // 9
        score += CardRules.points("YS");  // 20
        score += CardRules.points("W4");  // 50
        total++; if (score == 79) passed++;
        else fail("scoring: R9+YS+W4 should be 79");

        // ── Edge case: number card does not match action card ─────────────────
        // R5 vs GR — 5 is NUMBER, R suffix means REVERSE not number 5
        total++; if (!Rules.isLegal("R5", "GR", "")) passed++;
        else fail("edge: number does not match reverse");

        // ── Edge case: W4 always legal regardless of up card ─────────────────
        total++; if (Rules.isLegal("W4", "G9", "")) passed++;
        else fail("edge: W4 legal on any up card");

        // ── Edge case: no called color, non-matching card is illegal ──────────
        total++; if (!Rules.isLegal("B3", "R5", "")) passed++;
        else fail("edge: no called color, B3 on R5 illegal");

        System.out.println("Passed " + passed + "/" + total + " characterization checks.");
        if (passed < total) {
            throw new RuntimeException((total - passed) + " check(s) failed.");
        }
    }

    private static void fail(String name) {
        throw new RuntimeException("Failed: " + name);
    }
}