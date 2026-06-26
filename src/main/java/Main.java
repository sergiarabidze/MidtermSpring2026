import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        GameLogger.configure();
        int bots = 3;
        int games = 1;
        int targetScore = 0;
        boolean human = false;
        boolean quiet = false;
        boolean noSave = false;
        boolean showHistory = false;
        boolean showWins = false;
        boolean showHighScores = false;
        String jdbcUrl = null;
        long seed = System.currentTimeMillis();

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--bots") && i + 1 < args.length) {
                bots = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--games") && i + 1 < args.length) {
                games = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--target-score") && i + 1 < args.length) {
                targetScore = Integer.parseInt(args[++i]);
            } else if (args[i].equals("--human")) {
                human = true;
            } else if (args[i].equals("--quiet")) {
                quiet = true;
            } else if (args[i].equals("--no-save")) {
                noSave = true;
            } else if (args[i].equals("--history")) {
                showHistory = true;
            } else if (args[i].equals("--wins")) {
                showWins = true;
            } else if (args[i].equals("--high-scores")) {
                showHighScores = true;
            } else if (args[i].equals("--db") && i + 1 < args.length) {
                jdbcUrl = args[++i];
            } else if (args[i].equals("--seed") && i + 1 < args.length) {
                seed = Long.parseLong(args[++i]);
            } else if (args[i].equals("--self-test")) {
                CharacterizationChecks.run();
                return;
            } else if (args[i].equals("--help")) {
                printUsage();
                return;
            }
        }

        if (showHistory || showWins || showHighScores) {
            GameHistoryRepository repository = GameHistoryRepository.defaultRepository(jdbcUrl);
            if (showHistory) {
                printRecentGames(repository.recentGames(10));
            }
            if (showWins) {
                printWinCounts(repository.playerWinCounts());
            }
            if (showHighScores) {
                printHighScores(repository.highestScores(10));
            }
            return;
        }

        GameState state = new GameState();
        state.setupPlayers(bots, human);

        if (state.playerCount() < 2 || state.playerCount() > 4) {
            System.out.println("UNO needs 2 to 4 players.");
            return;
        }

        int maxRounds = games;
        if (targetScore > 0 && maxRounds < 1) {
            maxRounds = 100;
        }

        GameLogger.gameStart(state.playerCount(), maxRounds, seed);

        Timestamp startedAt = new Timestamp(System.currentTimeMillis());
        ArrayList<RoundHistory> roundHistory = new ArrayList<RoundHistory>();
        Random random = new Random(seed);
        Scanner scanner = new Scanner(System.in);
        GameOutput output = new ConsoleGameOutput(quiet);
        PlayerDecisionProvider decisions = new ConsolePlayerDecisionProvider(scanner);
        GameEngine engine = new GameEngine(state, decisions, output, random);

        int roundsPlayed = 0;
        for (int g = 1; g <= maxRounds; g++) {
            if (!quiet) {
                System.out.println("\n=== Round " + g + " ===");
            }
            GameResult result = engine.playNewRound();
            roundsPlayed++;
            roundHistory.add(new RoundHistory(g, result.winner(), result.points(), result.turnsTaken(), result.safetyLimitReached()));

            if (targetScore > 0 && state.hasScoreAtLeast(targetScore)) {
                break;
            }
        }

        GameLogger.gameEnd(roundsPlayed);

        System.out.println("\nFinal scores:");
        for (int i = 0; i < state.playerCount(); i++) {
            System.out.println(state.playerName(i) + ": " + state.score(i));
        }

        int finalWinner = state.leadingPlayerIndex();
        if (finalWinner >= 0) {
            System.out.println("Final winner: " + state.playerName(finalWinner));
        }
        if (targetScore > 0) {
            System.out.println("Target score: " + targetScore + ", rounds played: " + roundsPlayed);
        }

        if (!noSave) {
            Timestamp completedAt = new Timestamp(System.currentTimeMillis());
            GameHistorySnapshot snapshot = GameHistorySnapshot.fromState(state, roundHistory, seed, startedAt, completedAt);
            GameHistoryRepository repository = GameHistoryRepository.defaultRepository(jdbcUrl);
            long gameId = repository.saveGame(snapshot);
            System.out.println("Saved game history id: " + gameId);
        }
    }

    static String join(List<String> cards) {
        return GameState.formatHand(cards);
    }

    private static void printUsage() {
        System.out.println("Usage: java -jar target/uno-cli-1.0.0.jar [--bots N] [--games N] [--target-score N] [--human] [--quiet] [--seed N]");
        System.out.println("       java -jar target/uno-cli-1.0.0.jar --history");
        System.out.println("       java -jar target/uno-cli-1.0.0.jar --wins");
        System.out.println("       java -jar target/uno-cli-1.0.0.jar --high-scores");
        System.out.println("Options:");
        System.out.println("  --target-score N  stop multi-round play when a player reaches N points");
        System.out.println("  --no-save         run a game without saving history");
        System.out.println("  --db JDBC_URL     use a custom H2 JDBC URL");
    }

    private static void printRecentGames(List<RecentGameReport> games) {
        System.out.println("Recent games:");
        if (games.isEmpty()) {
            System.out.println("No saved games found.");
            return;
        }
        for (RecentGameReport game : games) {
            System.out.println("#" + game.getGameId()
                    + " completed=" + game.getCompletedAt()
                    + " winner=" + game.getWinnerName()
                    + " rounds=" + game.getRoundsPlayed()
                    + " winningScore=" + game.getWinningScore());
        }
    }

    private static void printWinCounts(List<PlayerWinReport> wins) {
        System.out.println("Player win counts:");
        if (wins.isEmpty()) {
            System.out.println("No players found.");
            return;
        }
        for (PlayerWinReport win : wins) {
            System.out.println(win.getPlayerName() + ": " + win.getWinCount());
        }
    }

    private static void printHighScores(List<HighScoreReport> scores) {
        System.out.println("Highest scores:");
        if (scores.isEmpty()) {
            System.out.println("No scores found.");
            return;
        }
        for (HighScoreReport score : scores) {
            System.out.println(score.getPlayerName()
                    + ": " + score.getScore()
                    + " in game #" + score.getGameId()
                    + " completed=" + score.getCompletedAt());
        }
    }
}