public class RecentGameReport {
    private Long gameId;
    private String completedAt;
    private String winnerName;
    private int roundsPlayed;
    private int winningScore;

    public Long getGameId() { return gameId; }
    public void setGameId(Long gameId) { this.gameId = gameId; }
    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }
    public String getWinnerName() { return winnerName; }
    public void setWinnerName(String winnerName) { this.winnerName = winnerName; }
    public int getRoundsPlayed() { return roundsPlayed; }
    public void setRoundsPlayed(int roundsPlayed) { this.roundsPlayed = roundsPlayed; }
    public int getWinningScore() { return winningScore; }
    public void setWinningScore(int winningScore) { this.winningScore = winningScore; }
}