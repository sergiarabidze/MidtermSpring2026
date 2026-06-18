import java.sql.Timestamp;

public class GameRecord {
    private Long id;
    private Timestamp startedAt;
    private Timestamp completedAt;
    private Long finalWinnerPlayerId;
    private int roundsPlayed;
    private Long seed;
    private int playerCount;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Timestamp getStartedAt() { return startedAt; }
    public void setStartedAt(Timestamp startedAt) { this.startedAt = startedAt; }
    public Timestamp getCompletedAt() { return completedAt; }
    public void setCompletedAt(Timestamp completedAt) { this.completedAt = completedAt; }
    public Long getFinalWinnerPlayerId() { return finalWinnerPlayerId; }
    public void setFinalWinnerPlayerId(Long finalWinnerPlayerId) { this.finalWinnerPlayerId = finalWinnerPlayerId; }
    public int getRoundsPlayed() { return roundsPlayed; }
    public void setRoundsPlayed(int roundsPlayed) { this.roundsPlayed = roundsPlayed; }
    public Long getSeed() { return seed; }
    public void setSeed(Long seed) { this.seed = seed; }
    public int getPlayerCount() { return playerCount; }
    public void setPlayerCount(int playerCount) { this.playerCount = playerCount; }
}