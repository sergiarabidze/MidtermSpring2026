import java.util.List;

public class ConsoleGameOutput implements GameOutput {
    private final boolean quiet;

    public ConsoleGameOutput(boolean quiet) {
        this.quiet = quiet;
    }

    public void line(String message) {
        if (!quiet) {
            System.out.println(message);
        }
    }

    public void turnHeader(GameState state, String playerName, List<String> hand) {
        if (!quiet) {
            System.out.println("\nUp card: " + state.upCard()
                    + (state.calledColor().isEmpty() ? "" : " called " + state.calledColor()));
            System.out.println(playerName + " hand: " + GameState.formatHand(hand));
        }
    }
}
