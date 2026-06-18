public class GameResult {
    private final int winner;
    private final int points;
    private final int turnsTaken;
    private final boolean safetyLimitReached;

    public GameResult(int winner, int points, int turnsTaken, boolean safetyLimitReached) {
        this.winner = winner;
        this.points = points;
        this.turnsTaken = turnsTaken;
        this.safetyLimitReached = safetyLimitReached;
    }

    public int winner() {
        return winner;
    }

    public int points() {
        return points;
    }

    public int turnsTaken() {
        return turnsTaken;
    }

    public boolean safetyLimitReached() {
        return safetyLimitReached;
    }
}