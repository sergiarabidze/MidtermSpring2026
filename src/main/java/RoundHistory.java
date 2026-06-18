public class RoundHistory {
    private final int roundNumber;
    private final int winnerIndex;
    private final int pointsAwarded;
    private final int turnsTaken;
    private final boolean safetyLimitReached;

    public RoundHistory(int roundNumber, int winnerIndex, int pointsAwarded, int turnsTaken, boolean safetyLimitReached) {
        this.roundNumber = roundNumber;
        this.winnerIndex = winnerIndex;
        this.pointsAwarded = pointsAwarded;
        this.turnsTaken = turnsTaken;
        this.safetyLimitReached = safetyLimitReached;
    }

    public int roundNumber() { return roundNumber; }
    public int winnerIndex() { return winnerIndex; }
    public int pointsAwarded() { return pointsAwarded; }
    public int turnsTaken() { return turnsTaken; }
    public boolean safetyLimitReached() { return safetyLimitReached; }
}