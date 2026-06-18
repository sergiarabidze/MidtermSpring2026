import java.util.List;

public interface GameOutput {
    void line(String message);

    void turnHeader(GameState state, String playerName, List<String> hand);
}