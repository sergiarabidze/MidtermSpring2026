import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameHistorySnapshot {
    private final long seed;
    private final Timestamp startedAt;
    private final Timestamp completedAt;
    private final ArrayList<String> playerNames;
    private final ArrayList<Integer> finalScores;
    private final ArrayList<RoundHistory> rounds;

    public GameHistorySnapshot(long seed,
                               Timestamp startedAt,
                               Timestamp completedAt,
                               List<String> playerNames,
                               List<Integer> finalScores,
                               List<RoundHistory> rounds) {
        this.seed = seed;
        this.startedAt = startedAt;
        this.completedAt = completedAt;
        this.playerNames = new ArrayList<String>(playerNames);
        this.finalScores = new ArrayList<Integer>(finalScores);
        this.rounds = new ArrayList<RoundHistory>(rounds);
    }

    public static GameHistorySnapshot fromState(GameState state,
                                                List<RoundHistory> rounds,
                                                long seed,
                                                Timestamp startedAt,
                                                Timestamp completedAt) {
        ArrayList<String> names = new ArrayList<String>();
        ArrayList<Integer> scores = new ArrayList<Integer>();
        for (int i = 0; i < state.playerCount(); i++) {
            names.add(state.playerName(i));
            scores.add(state.score(i));
        }
        return new GameHistorySnapshot(seed, startedAt, completedAt, names, scores, rounds);
    }

    public long seed() {
        return seed;
    }

    public Timestamp startedAt() {
        return startedAt;
    }

    public Timestamp completedAt() {
        return completedAt;
    }

    public List<String> playerNames() {
        return Collections.unmodifiableList(playerNames);
    }

    public List<Integer> finalScores() {
        return Collections.unmodifiableList(finalScores);
    }

    public List<RoundHistory> rounds() {
        return Collections.unmodifiableList(rounds);
    }

    public int finalWinnerIndex() {
        if (finalScores.isEmpty()) {
            return -1;
        }
        int bestIndex = 0;
        int bestScore = finalScores.get(0);
        for (int i = 1; i < finalScores.size(); i++) {
            if (finalScores.get(i) > bestScore) {
                bestIndex = i;
                bestScore = finalScores.get(i);
            }
        }
        return bestIndex;
    }
}