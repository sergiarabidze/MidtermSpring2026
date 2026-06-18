import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class GameHistoryRepositoryTest {

    @Test
    void savesGameHistoryAndSupportsRequiredReports() {
        String jdbcUrl = "jdbc:h2:mem:uno_history_" + System.nanoTime() + ";DB_CLOSE_DELAY=-1";
        GameHistoryRepository repository = GameHistoryRepository.forJdbcUrl(jdbcUrl);
        repository.initializeSchema();

        ArrayList<RoundHistory> rounds = new ArrayList<RoundHistory>();
        rounds.add(new RoundHistory(1, 2, 57, 42, false));

        GameHistorySnapshot snapshot = new GameHistorySnapshot(
                1L,
                Timestamp.valueOf("2026-06-19 00:00:00"),
                Timestamp.valueOf("2026-06-19 00:01:00"),
                Arrays.asList("Bot1", "Bot2", "Bot3"),
                Arrays.asList(0, 0, 57),
                rounds
        );

        long gameId = repository.saveGame(snapshot);

        List<RecentGameReport> recentGames = repository.recentGames(10);
        assertFalse(recentGames.isEmpty());
        assertEquals(gameId, recentGames.get(0).getGameId().longValue());
        assertEquals("Bot3", recentGames.get(0).getWinnerName());
        assertEquals(1, recentGames.get(0).getRoundsPlayed());
        assertEquals(57, recentGames.get(0).getWinningScore());

        List<PlayerWinReport> winCounts = repository.playerWinCounts();
        assertEquals("Bot3", winCounts.get(0).getPlayerName());
        assertEquals(1, winCounts.get(0).getWinCount());

        List<HighScoreReport> highScores = repository.highestScores(10);
        assertEquals("Bot3", highScores.get(0).getPlayerName());
        assertEquals(57, highScores.get(0).getScore());
        assertEquals(gameId, highScores.get(0).getGameId().longValue());
    }
}