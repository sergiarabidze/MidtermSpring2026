import java.io.File;
import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public final class GameLogger {
    private static final Logger LOGGER = Logger.getLogger("uno");
    private static boolean configured = false;

    private GameLogger() {
    }

    public static synchronized void configure() {
        if (configured) {
            return;
        }
        LOGGER.setUseParentHandlers(false);
        LOGGER.setLevel(Level.INFO);

        try {
            File logDirectory = new File("logs");
            if (!logDirectory.exists()) {
                logDirectory.mkdirs();
            }
            FileHandler fileHandler = new FileHandler("logs/uno.log", true);
            fileHandler.setFormatter(new SimpleFormatter());
            fileHandler.setLevel(Level.INFO);
            LOGGER.addHandler(fileHandler);
        } catch (IOException ex) {
            LOGGER.setUseParentHandlers(true);
            LOGGER.log(Level.WARNING, "Could not initialize file logging; falling back to console logging.", ex);
        }

        configured = true;
    }

    public static void gameStart(int playerCount, int games, long seed) {
        configure();
        LOGGER.info("Game start: players=" + playerCount + ", games=" + games + ", seed=" + seed);
    }

    public static void playerTurn(String playerName, int handSize, String upCard, String calledColor) {
        configure();
        String colorInfo = calledColor == null || calledColor.isEmpty() ? "none" : calledColor;
        LOGGER.info("Player turn: player=" + playerName + ", handSize=" + handSize
                + ", upCard=" + upCard + ", calledColor=" + colorInfo);
    }

    public static void cardPlayed(String playerName, String card) {
        configure();
        LOGGER.info("Card played: player=" + playerName + ", card=" + card);
    }

    public static void cardDrawn(String playerName, int count) {
        configure();
        LOGGER.info("Card drawn: player=" + playerName + ", count=" + count);
    }

    public static void invalidInput(String message) {
        configure();
        LOGGER.warning("Invalid input: " + message);
    }

    public static void roundEnd(String winnerName, int points, int turnsTaken) {
        configure();
        LOGGER.info("Round end: winner=" + winnerName + ", points=" + points + ", turnsTaken=" + turnsTaken);
    }

    public static void gameEnd(int gamesPlayed) {
        configure();
        LOGGER.info("Game end: gamesPlayed=" + gamesPlayed);
    }
}
